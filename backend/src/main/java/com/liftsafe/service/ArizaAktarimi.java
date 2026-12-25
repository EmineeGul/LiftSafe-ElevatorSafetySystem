package com.liftsafe.service;

import com.liftsafe.dto.ArizaYaniti.Satir;
import com.liftsafe.exception.AsansorApiException;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Component
public class ArizaAktarimi {
    private static final String[] BASLIK = {"Arıza No", "Asansör", "Bina", "Başlık", "Tür", "Kaynak",
            "Bildirim tarihi", "Öncelik", "Personel", "İlk müdahale (sn)", "Durum"};
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
            .withZone(ZoneId.of("Europe/Istanbul"));
    private static final Pattern FORMUL = Pattern.compile("^[\\p{Z}\\p{C}]*[=+@\\-＝＋＠－]");
    private final String font;

    public ArizaAktarimi(@Value("${liftsafe.pdf.font:}") String font) { this.font = font; }

    public static MediaType tur(String bicim) {
        return switch (bicim) {
            case "csv" -> MediaType.parseMediaType("text/csv;charset=UTF-8");
            case "xlsx" -> MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            case "pdf" -> MediaType.APPLICATION_PDF;
            default -> throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Geçersiz dosya biçimi.");
        };
    }

    private static String[] alanlar(Satir r) {
        return new String[]{r.numara(), r.kod(), r.bina(), r.baslik(), r.tur().name(), r.bildirimKaynagi(),
                TARIH.format(r.bildirimZamani()), r.oncelik().name(), Objects.requireNonNullElse(r.personel(),"Atanmadı"),
                r.ilkMudahaleSaniye() == null ? "" : r.ilkMudahaleSaniye().stripTrailingZeros().toPlainString(),
                r.durum().name()};
    }

    public byte[] olustur(String bicim, List<Satir> liste) {
        return tablo(bicim, "Arıza", "Arızalar", BASLIK, liste, ArizaAktarimi::alanlar);
    }

    public <T> byte[] tablo(String bicim, String ad, String sayfaAdi, String[] baslik,
                            List<T> liste, java.util.function.Function<T,String[]> alanlar) {
        var cikti = new ByteArrayOutputStream();
        try {
            switch (bicim) {
                case "csv" -> csv(liste, cikti, baslik, alanlar);
                case "xlsx" -> excel(liste, cikti, baslik, alanlar, sayfaAdi);
                case "pdf" -> pdf(liste, cikti, baslik, alanlar, ad);
                default -> throw new IllegalArgumentException();
            }
            return cikti.toByteArray();
        } catch (IOException | RuntimeException hata) {
            throw new AsansorApiException(HttpStatus.INTERNAL_SERVER_ERROR, ad + " dosyası oluşturulamadı.");
        }
    }

    private static <T> void csv(List<T> liste, OutputStream cikti, String[] baslik,
            java.util.function.Function<T,String[]> alanlar) throws IOException {
        try (var w = new BufferedWriter(new OutputStreamWriter(cikti, StandardCharsets.UTF_8))) {
            w.write('\uFEFF');
            for (int i = -1; i < liste.size(); i++) {
                StringJoiner satir = new StringJoiner(";");
                for (String s : i < 0 ? baslik : alanlar.apply(liste.get(i))) {
                    if (FORMUL.matcher(s).find() || s.matches("(?s)^[\\t\\r\\n].*")) s = "'" + s;
                    satir.add("\"" + s.replace("\"", "\"\"") + "\"");
                }
                w.write(satir.toString());
                w.write("\r\n");
            }
        }
    }

    private static <T> void excel(List<T> liste, OutputStream cikti, String[] baslik,
            java.util.function.Function<T,String[]> alanlar, String sayfaAdi) throws IOException {
        try (var kitap = new SXSSFWorkbook()) {
            for (int bas = 0; bas < liste.size(); bas += 1048575) {
                var sayfa = kitap.createSheet(sayfaAdi + " " + (kitap.getNumberOfSheets()+1));
                sayfa.createFreezePane(0,1);
                for (int j=0; j<baslik.length; j++) sayfa.setColumnWidth(j, (j==3 ? 48 : 26)*256);
                for (int i=bas-1; i<Math.min(liste.size(), bas+1048575); i++) {
                    var satir = sayfa.createRow(i-bas+1);
                    String[] veri = i < bas ? baslik : alanlar.apply(liste.get(i));
                    // Metin hücreleri formül olarak yorumlanmaz.
                    for (int j=0; j<veri.length; j++) satir.createCell(j).setCellValue(veri[j]);
                }
            }
            kitap.write(cikti);
        }
    }

    private <T> void pdf(List<T> liste, OutputStream cikti, String[] baslik,
            java.util.function.Function<T,String[]> alanlar, String ad) throws IOException {
        Path yol = Stream.of(font, "C:/Windows/Fonts/arial.ttf", "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf")
                .map(Path::of).filter(Files::isRegularFile).findFirst().orElseThrow(IOException::new);
        try (var belge = new PDDocument()) {
            var yazi = PDType0Font.load(belge, yol.toFile());
            int i = 0;
            while (i < liste.size()) {
                var sayfa = new PDPage(PDRectangle.A4);
                belge.addPage(sayfa);
                try (var kalem = new PDPageContentStream(belge, sayfa)) {
                    kalem.beginText();
                    kalem.setFont(yazi, 12);
                    kalem.newLineAtOffset(32, 805);
                    kalem.showText("LiftSafe   /   " + ad + " Kayıtları     •     " + belge.getNumberOfPages());
                    kalem.setFont(yazi, 9);
                    int kalan = 61;
                    while (i < liste.size()) {
                        var veri = alanlar.apply(liste.get(i));
                        var satirlar = new ArrayList<String>();
                        for (int j=0; j<veri.length; j++) {
                            String metin = baslik[j] + ": " + veri[j].replaceAll("\\p{Cc}", " ");
                            StringBuilder satir = new StringBuilder();
                            float genislik = 0;
                            for (int kod : metin.codePoints().toArray()) {
                                String harf = Character.toString(kod);
                                float w;
                                try { w = yazi.getStringWidth(harf); }
                                catch (IllegalArgumentException e) { harf = "?"; w = yazi.getStringWidth(harf); }
                                if (genislik + w > 58000) {
                                    satirlar.add(satir.toString());
                                    satir.setLength(0);
                                    genislik = 0;
                                }
                                satir.append(harf);
                                genislik += w;
                            }
                            satirlar.add(satir.toString());
                        }
                        if (satirlar.size()+1 > 61) throw new IOException("Kayıt sayfaya sığmadı.");
                        if (satirlar.size()+1 > kalan) break;
                        kalem.newLineAtOffset(0,-12);
                        for (String satir : satirlar) {
                            kalem.newLineAtOffset(0,-12);
                            kalem.showText(satir);
                        }
                        kalan -= satirlar.size()+1;
                        i++;
                    }
                    kalem.endText();
                }
            }
            belge.save(cikti);
        }
    }
}
