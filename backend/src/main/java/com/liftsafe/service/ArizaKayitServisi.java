package com.liftsafe.service;

import com.liftsafe.dto.ArizaKaydi.*;
import com.liftsafe.dto.ArizaYaniti.Sorgu;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.*;
import java.util.*;

@Service
@Transactional(readOnly=true)
public class ArizaKayitServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platform;
    private IslemPolitikasi kurallar() {
        return platform==null ? IslemPolitikasi.TEMEL : platform.politika().ek();
    }

    private final ArizaKayitRepository repo;
    private final BakimPlanlamaRepository plan;
    private final ArizaRepository arizalar;
    private final Clock saat;
    private final ArizaDosyaServisi belgeler;

    public ArizaKayitServisi(ArizaKayitRepository repo, BakimPlanlamaRepository plan,
                             ArizaRepository arizalar, Clock saat, ArizaDosyaServisi belgeler) {
        this.belgeler = belgeler;
        this.repo = repo;
        this.plan = plan;
        this.arizalar = arizalar;
        this.saat = saat;
    }

    public Ozet ozet(OturumBilgisi o, long id) {
        long sirket = AsansorServisi.sirketKimligi(o);
        var asansor = plan.asansorler(sirket, "", id).stream().findFirst()
                .orElseThrow(AsansorServisi::bulunamadi);
        var sorgu = new Sorgu(null, id, null, null, null, null, null, null, null, null,
                null, null, "tarih", "DESC", 1, 3);
        return new Ozet(asansor, arizalar.liste(sirket, sorgu, 1, 3, saat.getZone(), false).kayitlar());
    }

    private static AsansorApiException hata(String alan, String mesaj) {
        return new AsansorApiException(HttpStatus.BAD_REQUEST, mesaj, Map.of(alan, mesaj));
    }

    public Musaitlik musaitlik(OturumBilgisi o, Aralik a) {
        long sirket = AsansorServisi.sirketKimligi(o);
        if (!plan.teknisyenVar(sirket, a.personelId(), false))
            throw hata("personelId", "Aktif bir teknisyen seçin.");
        return denetle(sirket, a.personelId(), a.planlananMudahaleZamani(), a.tahminiSureDakika(), null);
    }

    private Musaitlik denetle(long sirket, Long personel, OffsetDateTime baslangic, int dakika, Long haric) {
        if (baslangic.isBefore(OffsetDateTime.now(saat)) || baslangic.getYear() > 9999)
            throw hata("planlananMudahaleZamani", "Geçerli bir gelecek zaman seçin.");
        var bitis = baslangic.plusMinutes(dakika);
        if (dakika <= 0 || bitis.getYear() > 9999)
            throw hata("tahminiSureDakika", "Geçerli bir süre girin.");
        List<Gorev> gorevler = personel == null ? List.of() : repo.aktifGorevler(sirket, personel).stream()
                .filter(g -> !"ARIZA".equals(g.tur()) || !Objects.equals(haric, g.id())).toList();
        var cakisanlar = gorevler.stream().filter(g -> g.baslangic() != null && g.baslangic().isBefore(bitis)
                && (g.bitis() == null || g.bitis().isAfter(baslangic))).toList();
        return new Musaitlik(cakisanlar.isEmpty(), gorevler, cakisanlar);
    }

    // V10 UNIQUE numarası aynı zamanda şirket ve kullanıcı kapsamlı kalıcı istek anahtarıdır.
    private static String numara(long sirket, long kim, UUID istek) {
        try {
            var veri = (sirket + "/" + kim + "/" + istek).getBytes(StandardCharsets.UTF_8);
            return "ARZ-" + HexFormat.of().withUpperCase().formatHex(MessageDigest.getInstance("SHA-256").digest(veri), 0, 20);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Yanit olustur(OturumBilgisi o, Istek p) {
        return olustur(o, p, List.of(), List.of());
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Yanit olustur(OturumBilgisi o, Istek p, List<MultipartFile> dosyalar, List<String> aciklamalar) {
        long sirket = AsansorServisi.sirketKimligi(o);
        String no = numara(sirket, o.kullaniciId(), p.istekId());
        var onceki = repo.onceki(sirket, o.kullaniciId(), no);
        if (onceki.isPresent()) return onceki.get();

        var a = new Ariza();
        a.setSirketId(sirket);
        a.setOlusturanKullaniciId(o.kullaniciId());
        a.setArizaNumarasi(no);
        a.setDurum(ArizaDurumu.MUDAHALE_BEKLIYOR);
        bilgileriUygula(a, p);
        var yanit = repo.kaydet(a);
        belgeler.ekle(sirket, yanit.id(), o.kullaniciId(), dosyalar, aciklamalar);
        return yanit;
    }

    void bilgileriDogrula(Ariza a, Istek p, boolean kilitle) {
        long sirket = a.getSirketId();
        if (p.tespitZamani().isAfter(OffsetDateTime.now(saat)) || p.tespitZamani().getYear() < 1)
            throw hata("tespitZamani", "Tespit zamanı geçerli olmalı ve gelecekte olmamalıdır.");
        if ((p.oncelik() == ArizaOnceligi.YUKSEK || p.oncelik() == ArizaOnceligi.KRITIK)
                && temizle(p.oncelikGerekcesi()) == null)
            throw hata("oncelikGerekcesi", "Yüksek ve kritik öncelikte gerekçe girin.");
        if ((p.planlananMudahaleZamani() == null) != (p.tahminiSureDakika() == null))
            throw hata("planlananMudahaleZamani", "Müdahale zamanı ve süreyi birlikte girin.");

        // Bakım planlaması ve arşivlemeyle aynı kilit sırası. Bekledikten sonra görevleri yeniden oku.
        if (!plan.asansorVar(sirket, p.asansorId(), kilitle))
            throw hata("asansorId", "Aktif bir asansör seçin.");
        if (p.sorumluPersonelId() != null && !plan.teknisyenVar(sirket, p.sorumluPersonelId(), kilitle))
            throw hata("sorumluPersonelId", "Aktif bir teknisyen seçin.");
        if (p.bakimId() != null && !(kilitle ? repo.bakimVar(sirket, p.asansorId(), p.bakimId())
                : repo.bakimVar(sirket, p.asansorId(), p.bakimId(), false)))
            throw hata("bakimId", "Seçilen asansöre ait bir bakım seçin.");
        boolean planDegisti = a.getId() == null || !Objects.equals(a.getSorumluPersonelId(), p.sorumluPersonelId())
                || !Objects.equals(a.getTahminiSureDakika(), p.tahminiSureDakika())
                || (p.planlananMudahaleZamani() != null && (a.getPlanlananMudahaleZamani() == null
                    || !p.planlananMudahaleZamani().isEqual(a.getPlanlananMudahaleZamani())));
        if (planDegisti && p.planlananMudahaleZamani()!=null) {
            int saatSiniri=kurallar().mudahaleSaat();
            if (saatSiniri>0 && p.planlananMudahaleZamani().isAfter(p.tespitZamani().plusHours(saatSiniri)))
                throw hata("planlananMudahaleZamani","Müdahale planı tespit zamanından itibaren platform sınırını aşıyor.");
        }
        if (planDegisti && p.planlananMudahaleZamani() != null && !denetle(sirket, p.sorumluPersonelId(),
                p.planlananMudahaleZamani(), p.tahminiSureDakika(), a.getId()).musait())
            throw new AsansorApiException(HttpStatus.CONFLICT, "Teknisyenin başka bir göreviyle çakışıyor.");
    }

    private static boolean ayniAn(OffsetDateTime eski, OffsetDateTime yeni) {
        return eski == null ? yeni == null : yeni != null && eski.isEqual(yeni);
    }

    // Gerekçe ve istek kimliği tek başına yeni bir geçmiş kaydı oluşturmamalı.
    static boolean ayniBilgiler(Ariza a, Istek p) {
        return Objects.equals(a.getAsansorId(), p.asansorId())
                && Objects.equals(temizle(a.getBaslik()), temizle(p.baslik()))
                && Objects.equals(temizle(a.getAciklama()), temizle(p.aciklama()))
                && Objects.equals(a.getArizaTuru(), p.arizaTuru())
                && Objects.equals(a.getOncelik(), p.oncelik())
                && Objects.equals(temizle(a.getBildirimKaynagi()), temizle(p.bildirimKaynagi()))
                && ayniAn(a.getTespitZamani(), p.tespitZamani())
                && Objects.equals(temizle(a.getTeknikGozlemler()), temizle(p.teknikGozlemler()))
                && Objects.equals(temizle(a.getBelirtiler()), temizle(p.belirtiler()))
                && Objects.equals(temizle(a.getHataKodu()), temizle(p.hataKodu()))
                && Objects.equals(temizle(a.getOncelikGerekcesi()), temizle(p.oncelikGerekcesi()))
                && Objects.equals(a.getBildirilenCalismaDurumu(), p.bildirilenCalismaDurumu())
                && Objects.equals(a.getBildirilenGuvenlikRiski(), p.bildirilenGuvenlikRiski())
                && Objects.equals(a.getKabindeMahsurKalanVar(), p.kabindeMahsurKalanVar())
                && Objects.equals(a.getYaralanmaBildirildi(), p.yaralanmaBildirildi())
                && Objects.equals(a.getAsansorDevreDisiBirakildi(), p.asansorDevreDisiBirakildi())
                && Objects.equals(a.getGuvenlikOnlemleriAlindi(), p.guvenlikOnlemleriAlindi())
                && Objects.equals(temizle(a.getEkGuvenlikBildirimi()), temizle(p.ekGuvenlikBildirimi()))
                && Objects.equals(temizle(a.getBildirenAdSoyad()), temizle(p.bildirenAdSoyad()))
                && Objects.equals(temizle(a.getBildirenTelefon()), temizle(p.bildirenTelefon()))
                && Objects.equals(temizle(a.getBildirenEposta()), temizle(p.bildirenEposta()))
                && Objects.equals(temizle(a.getBildirimKanali()), temizle(p.bildirimKanali()))
                && Objects.equals(a.getSorumluPersonelId(), p.sorumluPersonelId())
                && ayniAn(a.getPlanlananMudahaleZamani(), p.planlananMudahaleZamani())
                && Objects.equals(a.getTahminiSureDakika(), p.tahminiSureDakika())
                && Objects.equals(temizle(a.getEkTeknikTalimatlar()), temizle(p.ekTeknikTalimatlar()))
                && Objects.equals(a.getBakimId(), p.bakimId());
    }

    void bilgileriUygula(Ariza a, Istek p) {
        bilgileriDogrula(a, p, true);
        a.setAsansorId(p.asansorId());
        a.setBaslik(temizle(p.baslik()));
        a.setAciklama(temizle(p.aciklama()));
        a.setArizaTuru(p.arizaTuru());
        a.setOncelik(p.oncelik());
        a.setBildirimKaynagi(temizle(p.bildirimKaynagi()));
        a.setTespitZamani(p.tespitZamani());
        a.setTeknikGozlemler(temizle(p.teknikGozlemler()));
        a.setBelirtiler(temizle(p.belirtiler()));
        a.setHataKodu(temizle(p.hataKodu()));
        a.setOncelikGerekcesi(temizle(p.oncelikGerekcesi()));
        a.setBildirilenCalismaDurumu(p.bildirilenCalismaDurumu());
        a.setBildirilenGuvenlikRiski(p.bildirilenGuvenlikRiski());
        a.setKabindeMahsurKalanVar(p.kabindeMahsurKalanVar());
        a.setYaralanmaBildirildi(p.yaralanmaBildirildi());
        a.setAsansorDevreDisiBirakildi(p.asansorDevreDisiBirakildi());
        a.setGuvenlikOnlemleriAlindi(p.guvenlikOnlemleriAlindi());
        a.setEkGuvenlikBildirimi(temizle(p.ekGuvenlikBildirimi()));
        a.setBildirenAdSoyad(temizle(p.bildirenAdSoyad()));
        a.setBildirenTelefon(temizle(p.bildirenTelefon()));
        a.setBildirenEposta(temizle(p.bildirenEposta()));
        a.setBildirimKanali(temizle(p.bildirimKanali()));
        a.setSorumluPersonelId(p.sorumluPersonelId());
        a.setPlanlananMudahaleZamani(p.planlananMudahaleZamani());
        a.setTahminiSureDakika(p.tahminiSureDakika());
        a.setEkTeknikTalimatlar(temizle(p.ekTeknikTalimatlar()));
        a.setBakimId(p.bakimId());
    }

    private static String temizle(String alan) {
        return alan == null || alan.isBlank() ? null : alan.strip();
    }
}
