package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.OturumZamanlari;
import com.liftsafe.exception.AsansorApiException;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.Base64;

@Service
@Transactional
public class ProfilServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platform;
    private IslemPolitikasi kurallar() {
        return platform==null ? IslemPolitikasi.TEMEL : platform.politika().ek();
    }

    private final JdbcTemplate db;

    public ProfilServisi(JdbcTemplate db) { this.db = db; }

    private static final String METIN = "[^\\p{Cc}]*";
    public record Degisiklik(
            @NotBlank @Size(max=100) @Pattern(regexp=METIN) String ad,
            @NotBlank @Size(max=100) @Pattern(regexp=METIN) String soyad,
            @NotBlank @Email @Size(max=254) String eposta,
            @Size(max=32) @Pattern(regexp="(?:\\+?(?=(?:[ ().-]*[0-9]){7,15}[ ().-]*$)[0-9 ().-]+)?") String telefon,
            @Size(max=100) @Pattern(regexp=METIN) String unvan,
            @Size(max=100) @Pattern(regexp=METIN) String departman,
            @Valid Tercihler tercihler) {}

    public record Tercihler(
            @NotNull @Pattern(regexp="tr") String dil,
            @NotNull @Pattern(regexp="Europe/Istanbul|UTC") String saatDilimi,
            @NotNull @Pattern(regexp="GG[.]AA[.]YYYY|YYYY-AA-GG") String tarihBicimi,
            @NotNull @Pattern(regexp="12|24") String saatBicimi,
            @NotNull @Pattern(regexp="ana-sayfa|asansorler|ayarlar") String acilis,
            @NotNull Integer boyut,
            @NotNull Boolean yaklasanBakim, @NotNull Boolean gecikenBakim,
            @NotNull Boolean yeniAriza, @NotNull @AssertTrue Boolean kritikAriza,
            @NotNull Boolean denetim, @NotNull @AssertTrue Boolean kritikBulgu,
            @NotNull Boolean uygunluk, @NotNull Boolean sistem) {}

    public record Hareket(String islem, OffsetDateTime zaman) {}
    public record SirketOzeti(String ad, boolean aktif, long aktifAsansor, long aktifKullanici,
                              String eposta, String telefon, String adres, OffsetDateTime olusturmaTarihi) {}

    public record Profil(String ad, String soyad, String eposta, String telefon, String unvan,
                         String departman, OffsetDateTime olusturmaTarihi, String fotograf,
                         Tercihler tercihler, boolean aktif, SirketOzeti sirket, List<Hareket> hareketler,java.util.Set<String> kapaliBildirimler) {}

    private static final String KAPSAM = " WHERE id=? AND sirket_id IS NOT DISTINCT FROM ? AND aktif";

    public record GuvenlikOzeti(OffsetDateTime sonGiris, OffsetDateTime parolaDegisimi,
                                boolean aktif, OturumZamanlari oturum) {}

    @Transactional(readOnly=true)
    public GuvenlikOzeti guvenlik(OturumBilgisi o, OturumZamanlari zamanlar) {
        return db.query("""
                SELECT son_basarili_giris, son_parola_degisimi, aktif FROM kullanicilar
                """ + KAPSAM, (rs, i) -> new GuvenlikOzeti(
                rs.getObject("son_basarili_giris", OffsetDateTime.class),
                rs.getObject("son_parola_degisimi", OffsetDateTime.class),
                rs.getBoolean("aktif"), zamanlar),
                o.kullaniciId(), sirket(o)).stream().findFirst().orElseThrow(this::bulunamadi);
    }

    private Long sirket(OturumBilgisi o) {
        return o.sirket() == null ? null : o.sirket().id();
    }

    private AsansorApiException bulunamadi() {
        return new AsansorApiException(HttpStatus.NOT_FOUND, "Profil bulunamadı.");
    }

    @Transactional(readOnly=true)
    public Profil getir(OturumBilgisi o) {
        var hareketler = db.query("""
                SELECT islem,zaman FROM hesap_hareketleri
                WHERE kullanici_id=? AND sirket_id IS NOT DISTINCT FROM ?
                ORDER BY zaman DESC,id DESC LIMIT 5
                """, new DataClassRowMapper<>(Hareket.class), o.kullaniciId(), sirket(o));
        SirketOzeti ozet = sirket(o) != null && o.roller().contains("SIRKET_ADMIN")
                ? db.queryForObject("""
                    SELECT s.ad,s.aktif,s.eposta,s.telefon,s.adres,s.olusturma_tarihi,
                      (SELECT count(*) FROM asansorler WHERE sirket_id=s.id AND kayit_durumu='AKTIF') AS aktif_asansor,
                      (SELECT count(*) FROM kullanicilar WHERE sirket_id=s.id AND aktif) AS aktif_kullanici
                    FROM sirketler s WHERE s.id=? AND s.aktif
                    """, new DataClassRowMapper<>(SirketOzeti.class), sirket(o)) : null;
        var politika=kurallar();
        var tercihMapper = new DataClassRowMapper<>(Tercihler.class);
        return db.query("""
                SELECT ad, soyad, eposta, telefon, unvan, departman, olusturma_tarihi,
                       aktif,dil,saat_dilimi,tarih_bicimi,saat_bicimi,acilis,boyut,
                       yaklasan_bakim,geciken_bakim,yeni_ariza,kritik_ariza,denetim,kritik_bulgu,uygunluk,sistem,
                       profil_mime, profil_fotografi FROM kullanicilar
                """ + KAPSAM, (rs, i) -> {
            byte[] veri = rs.getBytes("profil_fotografi");
            return new Profil(rs.getString("ad"), rs.getString("soyad"), rs.getString("eposta"),
                    rs.getString("telefon"), rs.getString("unvan"), rs.getString("departman"),
                    rs.getObject("olusturma_tarihi", OffsetDateTime.class),
                    veri == null ? null : "data:" + rs.getString("profil_mime") + ";base64,"
                            + Base64.getEncoder().encodeToString(veri),
                    uygula(tercihMapper.mapRow(rs, i),politika), rs.getBoolean("aktif"), ozet, hareketler,politika.kapaliBildirimler());
        }, o.kullaniciId(), sirket(o)).stream().findFirst().orElseThrow(this::bulunamadi);
    }

    private Tercihler uygula(Tercihler t,IslemPolitikasi k) {
        return new Tercihler(t.dil(),t.saatDilimi(),t.tarihBicimi(),t.saatBicimi(),t.acilis(),t.boyut(),
            k.yaklasanBakim() && t.yaklasanBakim(), k.gecikenBakim() && t.gecikenBakim(),
            k.yeniAriza() && t.yeniAriza(),t.kritikAriza(),k.denetim() && t.denetim(),t.kritikBulgu(),
            k.uygunluk() && t.uygunluk(),k.sistem() && t.sistem());
    }

    private String temizle(String alan) {
        return alan == null || alan.isBlank() ? null : alan.strip();
    }

    public Profil kaydet(OturumBilgisi o, Degisiklik d) {
        Tercihler t = d.tercihler();
        if (t != null && !List.of(5,10,20,50).contains(t.boyut()))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Geçersiz sayfa boyutu.");
        try {
            if (db.update("""
                    UPDATE kullanicilar SET ad=?, soyad=?, eposta=?, telefon=?, unvan=?, departman=?
                    """ + KAPSAM, d.ad().strip(), d.soyad().strip(), d.eposta(), temizle(d.telefon()),
                    temizle(d.unvan()), temizle(d.departman()), o.kullaniciId(), sirket(o)) != 1)
                throw bulunamadi();
        } catch (DuplicateKeyException e) {
            throw new AsansorApiException(HttpStatus.CONFLICT, "Bu e-posta adresi kullanılamıyor.");
        }
        if (t != null) {
            var k=kurallar();
            db.update("""
                    UPDATE kullanicilar SET dil=?,saat_dilimi=?,tarih_bicimi=?,saat_bicimi=?,acilis=?,boyut=?,
                    yaklasan_bakim=coalesce(?,yaklasan_bakim),geciken_bakim=coalesce(?,geciken_bakim),yeni_ariza=coalesce(?,yeni_ariza),kritik_ariza=?,denetim=coalesce(?,denetim),kritik_bulgu=?,uygunluk=coalesce(?,uygunluk),sistem=coalesce(?,sistem)
                    """ + KAPSAM, t.dil(), t.saatDilimi(), t.tarihBicimi(), t.saatBicimi(), t.acilis(), t.boyut(),
                    k.yaklasanBakim()?t.yaklasanBakim():null, k.gecikenBakim()?t.gecikenBakim():null, k.yeniAriza()?t.yeniAriza():null, t.kritikAriza(), k.denetim()?t.denetim():null, t.kritikBulgu(),
                    k.uygunluk()?t.uygunluk():null, k.sistem()?t.sistem():null, o.kullaniciId(), sirket(o));
        }
        return getir(o);
    }

    public Profil fotograf(OturumBilgisi o, MultipartFile dosya) {
        byte[] veri = null;
        String mime = null;
        if (dosya != null) {
            if (dosya.isEmpty() || dosya.getSize() > 5242880)
                throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Fotoğraf boş olamaz ve 5 MB sınırını aşamaz.");
            if (!"image/jpeg".equals(dosya.getContentType()) && !"image/png".equals(dosya.getContentType()))
                throw new AsansorApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "JPEG veya PNG fotoğraf seçin.");
            var icerik = ArizaDosyaServisi.oku(dosya);
            veri = icerik.veri();
            mime = icerik.mime();
        }
        if (db.update("UPDATE kullanicilar SET profil_fotografi=?, profil_mime=?" + KAPSAM,
                veri, mime, o.kullaniciId(), sirket(o)) != 1) throw bulunamadi();
        return getir(o);
    }
}
