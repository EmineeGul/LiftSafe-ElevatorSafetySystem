package com.liftsafe.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.BakimTaslak;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.*;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
public class BakimTaslakServisi {
    public record Alanlar(String islemler, String genel, String sorunlar, String duzeltmeler,
                          String oneriler, String notlar) {
        public List<String> eksikler() {
            var eksik = new ArrayList<String>();
            if (islemler.isBlank()) eksik.add("Gerçekleştirilen bakım işlemleri");
            if (genel.isBlank()) eksik.add("Genel bakım açıklaması");
            return eksik;
        }
    }
    public record Istek(Long version, Alanlar alanlar) {}
    public record Taslak(long version, Alanlar alanlar, OffsetDateTime tarih, List<String> eksikler) {}
    public record Oneri(Sonuc sonuc, String gerekce, long zorunluEksik) {}
    private record Teknik(String genel, String sorunlar, String duzeltmeler, String notlar) {}
    private static final String ONEK = "LiftSafe:taslak:v1:";
    private final BakimServisi bakim;
    private final BakimRepository repo;
    private final BakimTaslakRepository taslaklar;
    private final BakimBulguRepository bulgular;
    private final ObjectMapper json;
    private final Clock saat;

    public BakimTaslakServisi(BakimServisi bakim, BakimRepository repo, BakimTaslakRepository taslaklar,
                              BakimBulguRepository bulgular, ObjectMapper json, Clock saat) {
        this.bakim = bakim;
        this.repo = repo;
        this.taslaklar = taslaklar;
        this.bulgular = bulgular;
        this.json = json;
        this.saat = saat;
    }

    private long yetki(OturumBilgisi o, long id, boolean kilitle) {
        long s = bakim.teknisyenSirketi(o);
        if (bakim.gorev(s,o.kullaniciId(),id,kilitle) != Durum.DEVAM_EDIYOR)
            throw new AsansorApiException(CONFLICT,"Bakım devam etmiyor.");
        return s;
    }

    private String metin(String s) { return s == null ? "" : s; }

    private Taslak yanit(BakimTaslak t) {
        String genel = metin(t.getGenelAciklama());
        var veri = new Teknik(genel,"","","");
        if (genel.startsWith(ONEK)) {
            try {
                veri = json.readValue(genel.substring(ONEK.length()),Teknik.class);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Taslak okunamadı.",e);
            }
        }
        var a = new Alanlar(metin(t.getYapilanIslemler()),veri.genel(),veri.sorunlar(),
                veri.duzeltmeler(),metin(t.getOneriler()),veri.notlar());
        return new Taslak(t.getId() == null ? -1 : t.getVersion(),a,t.getIslemTarihi(),a.eksikler());
    }

    public Taslak getir(OturumBilgisi o, long id) {
        long s = yetki(o,id,false);
        return yanit(taslaklar.findBySirketIdAndBakimId(s,id).orElseGet(() -> new BakimTaslak(s,id)));
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Taslak kaydet(OturumBilgisi o, long id, Istek istek) {
        long s = yetki(o,id,true);
        if (istek.version() == null || istek.alanlar() == null)
            throw new AsansorApiException(BAD_REQUEST,"Taslak ve sürüm gerekli.");
        var t = taslaklar.findBySirketIdAndBakimId(s,id).orElseGet(() -> new BakimTaslak(s,id));
        var eski = yanit(t);
        var v = istek.alanlar();
        var a = new Alanlar(metin(v.islemler()),metin(v.genel()),metin(v.sorunlar()),
                metin(v.duzeltmeler()),metin(v.oneriler()),metin(v.notlar()));
        if (t.getId() != null && eski.alanlar().equals(a)) return eski;
        if (istek.version() != eski.version())
            throw new AsansorApiException(CONFLICT,"Taslak değişti. Sunucudaki kayıtla karşılaştırın.");
        try {
            String genel = ONEK + json.writeValueAsString(new Teknik(a.genel(),a.sorunlar(),a.duzeltmeler(),a.notlar()));
            t.duzenle(o.kullaniciId(),OffsetDateTime.now(saat),a.islemler(),genel,a.oneriler());
            return yanit(taslaklar.saveAndFlush(t));
        } catch (JsonProcessingException e) {
            throw new AsansorApiException(BAD_REQUEST,"Taslak metni geçersiz.");
        }
    }

    boolean gecerli(KontrolMaddesi m) {
        boolean gerekce = m.aciklama() != null && !m.aciklama().isBlank();
        return switch (m.sonuc()) {
            case "UYGUN" -> true;
            case "UYGUN_DEGIL" -> gerekce;
            case "UYGULANAMAZ" -> m.uygulanamazIzni() && gerekce;
            default -> false;
        };
    }

    public Oneri oneri(OturumBilgisi o, long id) {
        long s = yetki(o,id,false);
        var maddeler = repo.maddeler(s,id,null);
        var kayitlar = bulgular.findBySirketIdAndBakimId(s,id);
        return hesapla(maddeler,kayitlar);
    }

    Oneri hesapla(List<KontrolMaddesi> maddeler, List<com.liftsafe.entity.BakimBulgu> kayitlar) {
        long eksik = maddeler.stream().filter(m -> !m.uygulanamazIzni() && !gecerli(m)).count();
        if (kayitlar.stream().anyMatch(b -> "KRITIK".equals(b.getOncelik())))
            return new Oneri(Sonuc.KRITIK_BULGU_TESPIT_EDILDI,"Kritik teknik bulgu kaydedildi.",eksik);
        // V8'de tüm teknik bulgular açıktır.
        boolean sorun = maddeler.stream().anyMatch(m -> "UYGUN_DEGIL".equals(m.sonuc()));
        if (sorun || !kayitlar.isEmpty())
            return new Oneri(Sonuc.DUZELTICI_ISLEM_GEREKLI,
                    sorun ? "Kontrol sırasında sorun tespit edildi." : "Açık teknik bulgu var.",eksik);
        if (maddeler.stream().noneMatch(this::gecerli) || maddeler.stream().anyMatch(m ->
                !gecerli(m) && !(m.uygulanamazIzni() && "DEGERLENDIRILMEDI".equals(m.sonuc()))))
            return new Oneri(null,"Geçerli değerlendirmeler tamamlanmadan sorunsuz sonuç önerilemez.",eksik);
        return new Oneri(Sonuc.SORUN_TESPIT_EDILMEDI,"Kontroller tamamlandı, sorun veya açık bulgu yok.",0);
    }
}
