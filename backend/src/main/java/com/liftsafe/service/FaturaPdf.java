package com.liftsafe.service;

import com.liftsafe.exception.AsansorApiException;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.awt.Color;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Stream;

@Service
public class FaturaPdf {
    private final String font;
    private static final Color LACIVERT=new Color(15,32,56), TURKUAZ=new Color(0,125,119),
        SOLUK=new Color(74,94,115), ACIK=new Color(237,245,248);

    public FaturaPdf(@Value("${liftsafe.pdf.font:}") String font) { this.font=font; }

    private record Sayfa(PDPageContentStream c,PDType0Font font) {
        void kutu(int x,int y,int w,int h,Color renk) throws IOException {
            c.setNonStrokingColor(renk);
            c.addRect(x,y,w,h);
            c.fill();
        }
        void yaz(int x,int y,int en,float boy,Color renk,Object veri) throws IOException {
            StringBuilder satir=new StringBuilder();
            float genislik=0;
            for (int kod:Objects.toString(veri,"—").replaceAll("\\p{C}"," ").codePoints().toArray()) {
                String harf=Character.toString(kod);
                float w;
                try { w=font.getStringWidth(harf); }
                catch (IllegalArgumentException e) { harf="?"; w=font.getStringWidth(harf); }
                if ((genislik+w)*boy>en*1000) {
                    metin(x,y,boy,renk,satir.toString());
                    y-=Math.ceil(boy+3);
                    genislik=0;
                    satir.setLength(0);
                }
                satir.append(harf);
                genislik+=w;
            }
            metin(x,y,boy,renk,satir.toString());
        }
        void metin(int x,int y,float boy,Color renk,String deger) throws IOException {
            c.beginText();
            c.setFont(font,boy);
            c.setNonStrokingColor(renk);
            c.newLineAtOffset(x,y);
            c.showText(deger);
            c.endText();
        }
    }

    byte[] uret(String ad,Map<String,Object> f) {
        try (var belge=new PDDocument(); var cikti=new ByteArrayOutputStream()) {
            var yol=Stream.of(font,"C:/Windows/Fonts/arial.ttf","/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf")
                .map(Path::of).filter(Files::isRegularFile).findFirst().orElseThrow(IOException::new);
            var sayfa=new PDPage(PDRectangle.A4);
            belge.addPage(sayfa);
            var yazi=PDType0Font.load(belge,yol.toFile());
            var para=NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));
            para.setMinimumFractionDigits(2);
            para.setMaximumFractionDigits(2);
            var tutar=(BigDecimal)f.get("tutar");
            var vergi=(BigDecimal)f.get("vergi");
            try (var c=new PDPageContentStream(belge,sayfa)) {
                var p=new Sayfa(c,yazi);
                p.kutu(0,731,596,112,LACIVERT);
                p.kutu(0,726,596,5,TURKUAZ);
                p.yaz(40,782,250,26,Color.WHITE,"LiftSafe");
                p.yaz(40,754,300,10,Color.WHITE,"FİNANS   /   FATURA DÖKÜMÜ");
                p.yaz(352,778,204,14,Color.WHITE,"FTR-"+f.get("fatura_id"));
                boolean iptal=f.get("iptal")!=null;
                p.yaz(40,693,515,12,iptal?new Color(175,40,40):TURKUAZ,iptal?
                    "İPTAL · "+f.get("iptal")+(f.get("yerine")==null?"":"   /   Yeni kayıt FTR-"+f.get("yerine")):"FATURA KAYDI");
                p.yaz(40,655,515,10,SOLUK,"ŞİRKET   /   LS-"+f.get("sirket_id"));
                p.yaz(40,634,515,11,LACIVERT,ad);
                p.kutu(40,385,515,158,ACIK);
                String[] alan={"numara","donem","tarih","vade"};
                String[] baslik={"Fatura numarası","Dönem","Düzenleme tarihi","Son ödeme tarihi"};
                for (int i=0;i<4;i++) {
                    int y=518-37*i;
                    p.yaz(55,y,132,10,SOLUK,baslik[i]);
                    p.yaz(193,y,345,10,LACIVERT,f.get(alan[i]));
                }
                p.yaz(40,343,380,11,SOLUK,"Vergi hariç tutar");
                p.yaz(355,343,194,12,LACIVERT,vergi==null?"—":para.format(tutar.subtract(vergi))+" TRY");
                p.yaz(40,310,300,11,SOLUK,"Vergi"+(f.get("vergi_orani")==null?"":"  %"+f.get("vergi_orani")));
                p.yaz(355,310,194,12,LACIVERT,vergi==null?"—":para.format(vergi)+" TRY");
                p.kutu(40,226,515,56,LACIVERT);
                p.yaz(55,249,250,12,Color.WHITE,"VERGİ DAHİL TOPLAM");
                p.yaz(330,249,215,14,Color.WHITE,para.format(tutar)+" TRY");
                p.kutu(40,115,515,2,TURKUAZ);
                p.yaz(40,92,515,10,LACIVERT,"Bu döküm resmî e-Fatura veya ödeme makbuzu değildir.");
                p.yaz(40,71,515,9,SOLUK,"Tutarlar Türk lirasıdır. Kaydı bulunmayan vergi bilgileri boş gösterilir.");
            }
            belge.save(cikti);
            return cikti.toByteArray();
        } catch (IOException | IllegalArgumentException e) {
            throw new AsansorApiException(HttpStatus.INTERNAL_SERVER_ERROR,"Fatura PDF dosyası oluşturulamadı.");
        }
    }
}
