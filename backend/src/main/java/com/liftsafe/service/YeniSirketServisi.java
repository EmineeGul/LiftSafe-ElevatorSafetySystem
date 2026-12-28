package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.YeniSirket;
import com.liftsafe.dto.SirketAyarlari;
import org.springframework.web.multipart.MultipartFile;
import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import com.liftsafe.repository.SirketRepository;
import jakarta.validation.Validator;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.liftsafe.service.KullaniciEklemeServisi.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class YeniSirketServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platformAyarlari;

    private PlatformAyarServisi.Ayar politika() {
        return platformAyarlari == null ? PlatformAyarServisi.TEMEL : platformAyarlari.politika();
    }

    private static final String ROL = "SIRKET_ADMIN";
    private final JdbcTemplate db;
    private final SirketRepository sirketler;
    private final KullaniciYonetimiRepository hesaplar;
    private final PasswordEncoder encoder;
    private final Validator validator;
    private final SirketAyarServisi ayarlar;

    public YeniSirketServisi(JdbcTemplate db, SirketRepository sirketler, KullaniciYonetimiRepository hesaplar,
                             PasswordEncoder encoder, Validator validator, SirketAyarServisi ayarlar) {
        this.ayarlar = ayarlar;
        this.db = db;
        this.sirketler = sirketler;
        this.hesaplar = hesaplar;
        this.encoder = encoder;
        this.validator = validator;
    }

    private boolean profilHazir() {
        return Boolean.TRUE.equals(db.queryForObject(
                "select to_regclass('sirket_olusturma_audit') is not null", Boolean.class));
    }

    @Transactional(readOnly=true)
    public YeniSirket.Onizleme onizleme(OturumBilgisi oturum, YeniSirket f) {
        PlatformSirketServisi.yetki(oturum);
        var hatalar = new HashMap<String,String>();
        for (var ihlal : validator.validate(f)) {
            String alan = ihlal.getPropertyPath().toString();
            String mesaj = switch (ihlal.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName()) {
                case "NotBlank" -> "Zorunlu alan.";
                case "Size" -> "Alan uzunluğunu kontrol edin.";
                case "Email" -> "Geçerli bir e-posta girin.";
                case "PastOrPresent" -> "Gelecek tarih seçilemez.";
                case "PositiveOrZero" -> "Negatif değer girilemez.";
                default -> ihlal.getMessage();
            };
            hatalar.put(alan, mesaj);
        }
        if (!hatalar.containsKey("vergi") && sirketler.existsByVergiNo(f.vergi()))
            hatalar.put("vergi","Bu numara ile kayıtlı bir şirket var.");
        if (f.mersis()!=null && !hatalar.containsKey("mersis") && profilHazir()
                && Boolean.TRUE.equals(db.queryForObject(
                "select exists(select 1 from platform_sirket_profili where mersis=?)", Boolean.class,f.mersis())))
            hatalar.put("mersis","MERSİS numarası kayıtlı.");
        var adlar = List.of("ad","soyad","kisa");
        for (String alan : adlar) {
            if (hatalar.containsKey(alan)) continue;
            String metin = switch (alan) {
                case "ad" -> f.ad();
                case "soyad" -> f.soyad();
                default -> f.kisa();
            };
            if (sade(metin).isEmpty()) hatalar.put(alan,"E-posta için geçerli bir ad girin.");
        }
        String posta = null;
        if (adlar.stream().noneMatch(hatalar::containsKey)) {
            String kok = epostaKoku(f.ad(),f.soyad(),f.kisa());
            int sira = 1;
            do { posta = adres(kok,sira++); } while (hesaplar.dolu(posta));
        }
        return new YeniSirket.Onizleme(posta,ROL,hatalar);
    }

    // Tekrar gönderimde aynı işlem sahibinin sonucunu döndür. Farklı isteklerde
    // vergi ve MERSİS benzersizliğinin son güvencesi veritabanı indeksleridir.
    @Transactional
    public YeniSirket.Sonuc olustur(OturumBilgisi oturum, java.util.UUID istekId, YeniSirket f, String parola,
                                    SirketAyarlari ayar, List<MultipartFile> logo, List<MultipartFile> belgeler) {
        PlatformSirketServisi.yetki(oturum);
        if (!Boolean.TRUE.equals(db.queryForObject("select to_regclass('sirket_yapilandirma') is not null",Boolean.class)))
            throw new AsansorApiException(SERVICE_UNAVAILABLE,"Kayıt altyapısı hazır değil.");
        db.queryForObject("select pg_advisory_xact_lock(?)",Object.class,istekId.getLeastSignificantBits());
        var onceki = db.query("""
                select s.id,k.id,k.eposta,s.vergi_no from sirket_olusturma_audit a
                join sirketler s on s.id=a.sirket_id
                join kullanicilar k on k.id=a.yonetici_id and k.sirket_id=s.id
                where a.islem_sahibi=? and a.istek_id=?
                """,(r,i) -> {
                    if (!r.getString(4).equals(f.vergi())) throw new AsansorApiException(CONFLICT,"İstek zaten kullanıldı.");
                    return new YeniSirket.Sonuc("LS-"+r.getLong(1),r.getLong(2),r.getString(3));
                },oturum.kullaniciId(),istekId);
        if (!onceki.isEmpty()) return onceki.get(0);
        var kontrol = onizleme(oturum,f);
        if (kontrol.hatalar().containsKey("vergi") && f.vergi()!=null && sirketler.existsByVergiNo(f.vergi()))
            throw new AsansorApiException(CONFLICT,"Vergi numarası kayıtlı.");
        if (!kontrol.hatalar().isEmpty()) throw new AsansorApiException(BAD_REQUEST,"Şirket bilgilerini kontrol edin.");
        var platform=politika();
        if (parola == null || parola.length()<platform.minimum() || parola.getBytes(StandardCharsets.UTF_8).length>72
                || !parola.matches(".*[a-z].*") || !parola.matches(".*[A-Z].*")
                || !parola.matches(".*[0-9].*") || !parola.matches(".*[^a-zA-Z0-9\\s].*"))
            throw new AsansorApiException(BAD_REQUEST,"Geçici parola kurallara uymuyor.");
        if (!profilHazir()) throw new AsansorApiException(SERVICE_UNAVAILABLE,"Şirket kayıt altyapısı hazır değil.");

        var sirket = new Sirket(f.unvan().strip(),f.vergi());
        sirket.setAktif(platform.sirketAktif());
        sirket.setEposta(f.mail());
        sirket.setTelefon(f.tel());
        sirket.setAdres(f.adres());
        long id = sirketler.saveAndFlush(sirket).getId();
        db.update("""
            insert into platform_sirket_profili(sirket_id,il,kisa_ad,sirket_turu,mersis,vergi_dairesi,
                ticaret_sicil,kurulus,ilce,mahalle,posta_kodu,web,kep,sektor,hizmet_bolgesi,tse,yetki_belgesi,
                teknik_personel,mevcut_asansor) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """,id,f.il(),f.kisa().strip(),f.tur(),f.mersis(),f.daire(),f.sicil(),f.kurulus(),f.ilce(),
                f.mahalle(),f.kod(),f.web(),f.kep(),f.sektor(),f.bolge(),f.tse(),f.yetki(),f.personel(),f.portfoy());

        // V1 benzersiz indeksi eşzamanlı e-posta çakışmalarında da son kararı verir.
        String ozet = encoder.encode(parola);
        String kok = epostaKoku(f.ad(),f.soyad(),f.kisa());
        for (int i=1; ; i++) {
            String posta = adres(kok,i);
            var ids = db.queryForList("""
                insert into kullanicilar(sirket_id,ad,soyad,eposta,parola,parola_degistirilmeli,telefon,unvan,kaydeden_id)
                values (?,?,?,?,?,true,?,?,?) on conflict (lower(eposta)) do nothing returning id
                """,Long.class,id,f.ad().strip(),f.soyad().strip(),posta,ozet,f.cep(),f.gorev(),oturum.kullaniciId());
            if (ids.isEmpty()) continue;
            long kisi = ids.get(0);
            if (hesaplar.rolAta(kisi,Set.of(ROL))!=1)
                throw new AsansorApiException(CONFLICT,"Şirket yöneticisi rolü atanamadı.");
            hesaplar.hareket(id,kisi,"İlk şirket yöneticisi oluşturuldu · " + ROL);
            db.update("insert into sirket_olusturma_audit(sirket_id,yonetici_id,islem_sahibi,istek_id) values (?,?,?,?)",
                    id,kisi,oturum.kullaniciId(),istekId);
            ayarlar.kaydet(oturum,id,ayar,logo,belgeler);
            return new YeniSirket.Sonuc("LS-"+id,kisi,posta);
        }
    }
}
