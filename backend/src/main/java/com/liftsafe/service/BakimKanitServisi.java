package com.liftsafe.service;

import com.liftsafe.dto.Bakim.Durum;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimRepository;
import com.liftsafe.service.AsansorDosyaServisi.DosyaIcerigi;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.*;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
public class BakimKanitServisi {
    public record Kanit(long id, long maddeId, String madde, String dosyaAdi, String icerikTuru,
                        String aciklama, String yukleyen, OffsetDateTime tarih) {}
    public record Liste(List<Kanit> kayitlar, OffsetDateTime sonIslem) {}
    public record Islem(long id, OffsetDateTime tarih) {}

    private final JdbcTemplate db;
    private final BakimServisi bakim;
    private final BakimRepository repo;
    private final Clock saat;

    public BakimKanitServisi(JdbcTemplate db, BakimServisi bakim, BakimRepository repo, Clock saat) {
        this.db = db;
        this.bakim = bakim;
        this.repo = repo;
        this.saat = saat;
    }

    private long oku(OturumBilgisi o, long id) {
        if (o.roller().contains("SIRKET_ADMIN")) bakim.detay(o, id);
        else bakim.gorevDetayi(o, id);
        return o.sirket().id();
    }

    private long kilitle(OturumBilgisi o, long id) {
        long s = bakim.teknisyenSirketi(o);
        if (bakim.gorev(s, o.kullaniciId(), id, true) != Durum.DEVAM_EDIYOR)
            throw new AsansorApiException(CONFLICT, "Kanıtlar yalnızca devam eden bakımda değiştirilebilir.");
        return s;
    }

    public Liste liste(OturumBilgisi o, long id) {
        long s = oku(o, id);
        Map<Long,String> maddeler = new HashMap<>();
        repo.maddeler(s,id,null).forEach(m -> maddeler.put(m.id(),m.madde()));
        // V8'de dosya açıklaması değişmez yükleme olayının ikinci satırından başlar.
        var liste = db.query("""
            select k.id,k.madde_id,k.ad,k.mime,k.islem_tarihi,u.ad || ' ' || u.soyad yukleyen,
                   substring(g.aciklama from position(chr(10) in g.aciklama)+1) aciklama
            from bakim_kanitlari k
            join kullanicilar u on u.sirket_id=k.sirket_id and u.id=k.kullanici_id
            left join bakim_islem_gecmisi g on g.sirket_id=k.sirket_id and g.bakim_id=k.bakim_id
                and g.islem_turu='KANIT_YUKLENDI' and split_part(g.aciklama,' ',2)='#' || k.id
            where k.sirket_id=? and k.bakim_id=? order by k.id desc
            """, (r,n) -> new Kanit(r.getLong("id"),r.getLong("madde_id"),maddeler.get(r.getLong("madde_id")),
                r.getString("ad"),r.getString("mime"),r.getString("aciklama"),r.getString("yukleyen"),
                r.getObject("islem_tarihi",OffsetDateTime.class)),s,id);
        var son = db.queryForObject("""
            select max(islem_tarihi) from bakim_islem_gecmisi where sirket_id=? and bakim_id=?
            and islem_turu in ('KANIT_YUKLENDI','KANIT_KALDIRILDI')
            """,OffsetDateTime.class,s,id);
        return new Liste(liste,son);
    }

    public DosyaIcerigi icerik(OturumBilgisi o, long id, long kanit) {
        long s = oku(o,id);
        return db.query("select ad,mime,icerik from bakim_kanitlari where sirket_id=? and bakim_id=? and id=?",
                (r,n) -> new DosyaIcerigi(r.getString(1),r.getString(2),r.getBytes(3)),s,id,kanit)
                .stream().findFirst().orElseThrow(() -> new AsansorApiException(NOT_FOUND,"Kanıt bulunamadı."));
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Islem yukle(OturumBilgisi o, long id, long madde, MultipartFile dosya, String metin) {
        long s = kilitle(o,id);
        if (repo.maddeler(s,id,madde).isEmpty()) throw new AsansorApiException(NOT_FOUND,"Madde bulunamadı.");
        var d = AsansorDosyaServisi.dosyayiDogrula(dosya,false);
        if (!d.ad().equals(dosya.getOriginalFilename()) || !d.ad().matches("[\\p{L}\\p{N}_-][\\p{L}\\p{M}\\p{N} _().-]*\\.[a-zA-Z]+")
                || d.ad().contains("..") || metin.length()>1000 || metin.indexOf(0)>=0)
            throw new AsansorApiException(BAD_REQUEST,"Dosya adı veya açıklama geçersiz.");
        icerigiDogrula(d);
        var eski = db.query("""
            select id,islem_tarihi from bakim_kanitlari where sirket_id=? and bakim_id=? and madde_id=?
            and kullanici_id=? and ad=? and icerik=?
            """,(r,n) -> new Islem(r.getLong(1),r.getObject(2,OffsetDateTime.class)),
                s,id,madde,o.kullaniciId(),d.ad(),d.baytlar());
        if (!eski.isEmpty()) {
            var kayit = eski.get(0);
            var onceki = liste(o,id).kayitlar().stream().filter(k -> k.id()==kayit.id()).findFirst().orElseThrow();
            if (!Objects.equals(onceki.aciklama(),metin.strip()))
                throw new AsansorApiException(CONFLICT,"Dosya başka bir açıklamayla zaten kayıtlı.");
            return kayit;
        }
        var an = OffsetDateTime.now(saat);
        long no = db.queryForObject("""
            insert into bakim_kanitlari(sirket_id,bakim_id,madde_id,kullanici_id,ad,mime,icerik,islem_tarihi)
            values (?,?,?,?,?,?,?,?) returning id
            """,Long.class,s,id,madde,o.kullaniciId(),d.ad(),d.tur(),d.baytlar(),an);
        return gecmis(s,id,o.kullaniciId(),no,an,"KANIT_YUKLENDI",madde+" · "+d.ad()+"\n"+metin.strip());
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Islem kaldir(OturumBilgisi o, long id, long no) {
        long s = kilitle(o,id);
        var bilgi = db.query("""
            delete from bakim_kanitlari where sirket_id=? and bakim_id=? and id=? returning madde_id,ad
            """,(r,n) -> r.getLong(1)+" · "+r.getString(2),s,id,no).stream().findFirst()
                .orElseThrow(() -> new AsansorApiException(NOT_FOUND,"Kanıt bulunamadı."));
        return gecmis(s,id,o.kullaniciId(),no,OffsetDateTime.now(saat),"KANIT_KALDIRILDI",bilgi);
    }

    private void icerigiDogrula(DosyaIcerigi d) {
        var hata = new AsansorApiException(UNSUPPORTED_MEDIA_TYPE,"Dosya içeriği geçersiz.");
        if (d.tur().equals("application/pdf")) {
            String pdf = new String(d.baytlar(), java.nio.charset.StandardCharsets.ISO_8859_1);
            int bas = pdf.lastIndexOf("startxref");
            if (bas < 0 || !pdf.contains(" obj") || !pdf.contains("endobj")) throw hata;
            try {
                int adres = Integer.parseInt(pdf.substring(bas+9,pdf.lastIndexOf("%%EOF")).strip());
                if (adres <= 0 || adres >= bas || !(pdf.startsWith("xref",adres)
                        || Character.isDigit(pdf.charAt(adres)))) throw hata;
            } catch (NumberFormatException e) { throw hata; }
            return;
        }
        try (var akis = new javax.imageio.stream.MemoryCacheImageInputStream(
                new java.io.ByteArrayInputStream(d.baytlar()))) {
            var okuyucular = javax.imageio.ImageIO.getImageReaders(akis);
            if (!okuyucular.hasNext()) throw hata;
            var okuyucu = okuyucular.next();
            try {
                okuyucu.setInput(akis);
                var ayar = okuyucu.getDefaultReadParam();
                int adim = Math.max(okuyucu.getWidth(0),okuyucu.getHeight(0))/1024+1;
                ayar.setSourceSubsampling(adim,adim,0,0);
                okuyucu.read(0,ayar);
            } finally { okuyucu.dispose(); }
        } catch (java.io.IOException | IllegalArgumentException e) { throw hata; }
    }

    private Islem gecmis(long s,long id,long kim,long no,OffsetDateTime an,String tur,String bilgi) {
        db.update("""
            insert into bakim_islem_gecmisi(sirket_id,bakim_id,kullanici_id,islem_turu,islem_tarihi,aciklama)
            values (?,?,?,?,?,?)
            """,s,id,kim,tur,an,"Kanıt #"+no+" · Madde "+bilgi);
        return new Islem(no,an);
    }
}
