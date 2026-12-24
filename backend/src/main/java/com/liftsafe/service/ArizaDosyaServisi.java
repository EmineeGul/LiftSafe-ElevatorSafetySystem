package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.ArizaMudahalesi.Kanit;
import com.liftsafe.exception.AsansorApiException;
import org.apache.pdfbox.Loader;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.*;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional(readOnly=true)
public class ArizaDosyaServisi {
    private final JdbcTemplate db;

    public ArizaDosyaServisi(JdbcTemplate db) { this.db = db; }

    public record Belge(long id, String dosyaAdi, String mimeTuru, long boyutBayt,
                        String aciklama, long yukleyenKullaniciId, OffsetDateTime yuklemeZamani,
                        Long mudahaleId, String kategori, Long islemId, Long bulguId) {}
    public record Icerik(String ad, String mime, byte[] veri) {}

    private static final long SINIR = 10L * 1024 * 1024;

    private static Icerik oku(MultipartFile dosya) {
        if (dosya.isEmpty() || dosya.getSize() > SINIR)
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Dosya boş olamaz ve 10 MB sınırını aşamaz.");
        String ad = DosyaBicimi.temizAd(dosya.getOriginalFilename());
        try {
            byte[] veri = dosya.getBytes();
            String mime = DosyaBicimi.dogrula(ad, veri, false);
            if (veri.length != dosya.getSize() || !mime.equalsIgnoreCase(dosya.getContentType()))
                throw new IOException();
            if (mime.equals("application/pdf")) {
                try (var pdf = Loader.loadPDF(veri)) {
                    if (pdf.getNumberOfPages() == 0) throw new IOException();
                }
            } else {
                try (var in = new MemoryCacheImageInputStream(new ByteArrayInputStream(veri))) {
                    var readers = ImageIO.getImageReaders(in);
                    if (!readers.hasNext()) throw new IOException();
                    var reader = readers.next();
                    try {
                        reader.setInput(in);
                        var params = reader.getDefaultReadParam();
                        // Büyük görselleri doğrularken bellekte tam çözünürlüklü kopya oluşturma.
                        params.setSourceSubsampling(1 + reader.getWidth(0)/1024, 1 + reader.getHeight(0)/1024, 0, 0);
                        reader.read(0, params);
                    } finally {
                        reader.dispose();
                    }
                }
            }
            return new Icerik(ad, mime, veri);
        } catch (IOException | IllegalArgumentException e) {
            throw new AsansorApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Dosya içeriği doğrulanamadı.");
        }
    }

    // pg1:OID:açıklama_bayt_sayısı. Büyük nesne ve V11 satırı aynı işlemde yazılır.
    @Transactional(propagation=Propagation.MANDATORY)
    public void ekle(long sirket, long ariza, long kullanici, List<MultipartFile> dosyalar, List<String> aciklamalar) {
        ekle(sirket, ariza, kullanici, dosyalar, aciklamalar, null, null);
    }

    @Transactional(propagation=Propagation.MANDATORY)
    public void ekle(long sirket, long ariza, long kullanici, List<MultipartFile> dosyalar,
                     List<String> aciklamalar, Long mudahale, Kanit kanit) {
        if (kanit != null && !Boolean.TRUE.equals(db.queryForObject("""
                select exists(select 1 from ariza_mudahaleleri m
                where m.sirket_id=? and m.ariza_id=? and m.id=? and m.sonuc='TASLAK'
                  and (cast(? as bigint) is null or exists(select 1 from ariza_teknik_islemleri i
                      where i.sirket_id=m.sirket_id and i.mudahale_id=m.id and i.id=?))
                  and (cast(? as bigint) is null or exists(select 1 from ariza_teknik_bulgulari b
                      where b.sirket_id=m.sirket_id and b.mudahale_id=m.id and b.id=?)))
                """, Boolean.class, sirket, ariza, mudahale, kanit.islemId(), kanit.islemId(),
                kanit.bulguId(), kanit.bulguId()))) throw AsansorServisi.bulunamadi();
        if (!aciklamalar.isEmpty() && aciklamalar.size() != dosyalar.size())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Açıklamalar dosya sırasıyla eşleşmelidir.");
        for (int i=0; i<dosyalar.size(); i++) {
            var d = oku(dosyalar.get(i));
            String aciklama = aciklamalar.isEmpty() ? "" : aciklamalar.get(i);
            if (aciklama == null || aciklama.indexOf(0) >= 0)
                throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Dosya açıklaması geçersiz.");
            db.update("""
                insert into ariza_bildirim_dosyalari
                  (sirket_id,ariza_id,yukleyen_kullanici_id,dosya_turu,dosya_adi,mime_turu,boyut_bayt,mudahale_id,kategori,islem_id,bulgu_id,depolama_anahtari)
                select ?,?,?,?,?,?,?,?,?,?,?,concat('pg1:',lo_from_bytea(0,notlar || cast(? as bytea)),':',octet_length(notlar))
                from (select convert_to(?, 'UTF8') notlar) x
                """, sirket, ariza, kullanici, d.mime().startsWith("image/") ? "FOTOGRAF" : "BELGE",
                    d.ad(), d.mime(), d.veri().length, mudahale, kanit == null ? null : kanit.kategori().name(),
                    kanit == null ? null : kanit.islemId(), kanit == null ? null : kanit.bulguId(), d.veri(), aciklama);
        }
    }

    private static final String KAPSAM = """
        from ariza_bildirim_dosyalari
        where sirket_id=? and ariza_id=? and depolama_anahtari like 'pg1:%'
        """;

    public List<Belge> liste(OturumBilgisi o, long ariza) {
        long sirket = AsansorServisi.sirketKimligi(o);
        if (db.queryForList("select id from arizalar where sirket_id=? and id=?", Long.class, sirket, ariza).isEmpty())
            throw AsansorServisi.bulunamadi();
        return db.query("""
            select id,mudahale_id,kategori,islem_id,bulgu_id,dosya_adi,mime_turu,boyut_bayt,yukleyen_kullanici_id,yukleme_zamani,
              convert_from(lo_get(split_part(depolama_anahtari,':',2)::oid,0,
                split_part(depolama_anahtari,':',3)::int),'UTF8') aciklama
            """ + KAPSAM + " order by id", new DataClassRowMapper<>(Belge.class), sirket, ariza);
    }

    public Icerik icerik(OturumBilgisi o, long ariza, long dosya) {
        return db.query("""
            select dosya_adi ad,mime_turu mime,lo_get(split_part(depolama_anahtari,':',2)::oid,
                split_part(depolama_anahtari,':',3)::bigint,boyut_bayt::int) veri
            """ + KAPSAM + " and id=?", new DataClassRowMapper<>(Icerik.class),
                AsansorServisi.sirketKimligi(o), ariza, dosya).stream().findFirst()
                .orElseThrow(AsansorServisi::bulunamadi);
    }
}
