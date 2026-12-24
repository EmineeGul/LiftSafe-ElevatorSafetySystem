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
        return denetle(sirket, a.personelId(), a.planlananMudahaleZamani(), a.tahminiSureDakika());
    }

    private Musaitlik denetle(long sirket, Long personel, OffsetDateTime baslangic, int dakika) {
        if (baslangic.isBefore(OffsetDateTime.now(saat)) || baslangic.getYear() > 9999)
            throw hata("planlananMudahaleZamani", "Geçerli bir gelecek zaman seçin.");
        var bitis = baslangic.plusMinutes(dakika);
        if (dakika <= 0 || bitis.getYear() > 9999)
            throw hata("tahminiSureDakika", "Geçerli bir süre girin.");
        List<Gorev> gorevler = personel == null ? List.of() : repo.aktifGorevler(sirket, personel);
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

        if (p.tespitZamani().isAfter(OffsetDateTime.now(saat)) || p.tespitZamani().getYear() < 1)
            throw hata("tespitZamani", "Tespit zamanı geçerli olmalı ve gelecekte olmamalıdır.");
        if ((p.oncelik() == ArizaOnceligi.YUKSEK || p.oncelik() == ArizaOnceligi.KRITIK)
                && temizle(p.oncelikGerekcesi()) == null)
            throw hata("oncelikGerekcesi", "Yüksek ve kritik öncelikte gerekçe girin.");
        if ((p.planlananMudahaleZamani() == null) != (p.tahminiSureDakika() == null))
            throw hata("planlananMudahaleZamani", "Müdahale zamanı ve süreyi birlikte girin.");

        // Bakım planlaması ve arşivlemeyle aynı kilit sırası. Bekledikten sonra görevleri yeniden oku.
        if (!plan.asansorVar(sirket, p.asansorId(), true))
            throw hata("asansorId", "Aktif bir asansör seçin.");
        if (p.sorumluPersonelId() != null && !plan.teknisyenVar(sirket, p.sorumluPersonelId(), true))
            throw hata("sorumluPersonelId", "Aktif bir teknisyen seçin.");
        if (p.bakimId() != null && !repo.bakimVar(sirket, p.asansorId(), p.bakimId()))
            throw hata("bakimId", "Seçilen asansöre ait bir bakım seçin.");
        if (p.planlananMudahaleZamani() != null && !denetle(sirket, p.sorumluPersonelId(),
                p.planlananMudahaleZamani(), p.tahminiSureDakika()).musait())
            throw new AsansorApiException(HttpStatus.CONFLICT, "Teknisyenin başka bir göreviyle çakışıyor.");

        var a = new Ariza();
        a.setSirketId(sirket);
        a.setOlusturanKullaniciId(o.kullaniciId());
        a.setArizaNumarasi(no);
        a.setDurum(ArizaDurumu.MUDAHALE_BEKLIYOR);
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
        var yanit = repo.kaydet(a);
        belgeler.ekle(sirket, yanit.id(), o.kullaniciId(), dosyalar, aciklamalar);
        return yanit;
    }

    private static String temizle(String alan) {
        return alan == null || alan.isBlank() ? null : alan.strip();
    }
}
