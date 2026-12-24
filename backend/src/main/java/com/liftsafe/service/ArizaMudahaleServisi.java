package com.liftsafe.service;

import com.liftsafe.dto.ArizaMudahalesi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.Ariza;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaMudahaleRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Clock;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import static com.liftsafe.entity.ArizaDurumu.*;

@Service
@Validated
public class ArizaMudahaleServisi {
    private final ArizaMudahaleRepository repo;
    private final Clock saat;
    private final ArizaDosyaServisi belgeler;

    public ArizaMudahaleServisi(ArizaMudahaleRepository repo, Clock saat, ArizaDosyaServisi belgeler) {
        this.belgeler = belgeler;
        this.repo = repo;
        this.saat = saat;
    }

    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public Yanit getir(OturumBilgisi oturum, long id) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        return repo.oku(repo.getir(sirket, id, false).orElseThrow(AsansorServisi::bulunamadi));
    }

    private Ariza kilitle(OturumBilgisi oturum, long id, long surum) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        var ariza = repo.getir(sirket, id, true).orElseThrow(AsansorServisi::bulunamadi);
        if (ariza.getVersion() != surum) {
            throw new AsansorApiException(HttpStatus.CONFLICT, "Arıza değişti. Kaydı yenileyin.");
        }
        if (ariza.getDurum() != MUDAHALE_BEKLIYOR && ariza.getDurum() != MUDAHALE_EDILIYOR) {
            throw new AsansorApiException(HttpStatus.CONFLICT, "Kapalı arızaya müdahale eklenemez.");
        }
        return ariza;
    }

    @Transactional
    public Yanit yukle(OturumBilgisi oturum, long id, @Valid @NotNull Kanit kanit, List<MultipartFile> dosyalar) {
        var ariza = kilitle(oturum, id, kanit.surum());
        if (dosyalar.isEmpty() || dosyalar.size() > 5)
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Bir seferde 1–5 dosya seçin.");
        ariza.setGuncelleyenKullaniciId(oturum.kullaniciId());
        ariza.setGuncellemeTarihi(OffsetDateTime.now(saat));
        long taslak = repo.taslak(ariza, oturum.kullaniciId());
        belgeler.ekle(ariza.getSirketId(), id, oturum.kullaniciId(), dosyalar,
                java.util.Collections.nCopies(dosyalar.size(), kanit.aciklama()), taslak, kanit);
        return repo.oku(ariza);
    }

    private void kontrolleriDogrula(List<Kontrol> kontroller) {
        // Uygulanamaz kontrol, uygunluk değeri boş ve gerekçesi dolu olarak saklanır.
        for (var k : kontroller) {
            if (!Boolean.TRUE.equals(k.uygun()) && (k.aciklama() == null || k.aciklama().isBlank()))
                throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Başarısız veya uygulanamaz kontrol için gerekçe girin.");
        }
    }

    @Transactional
    public Yanit teknikKaydet(OturumBilgisi oturum, long id, @NotNull @Valid TeknikKayit kayit) {
        var ariza = kilitle(oturum, id, kayit.surum());
        int adet = (kayit.inceleme() == null ? 0 : 1) + (kayit.islem() == null ? 0 : 1)
                + (kayit.tespit() == null ? 0 : 1) + (kayit.cozum() == null ? 0 : 1)
                + (kayit.kontroller() == null ? 0 : 1);
        if (kayit.kontroller() != null) kontrolleriDogrula(kayit.kontroller());
        var c = kayit.cozum();
        if (c != null) {
            boolean basarili = c.teknikSonuc() == TeknikSonuc.COZUMLENDI;
            String metin = basarili ? c.cozumAciklamasi() : c.gerekce();
            if (metin == null || metin.isBlank())
                throw new AsansorApiException(HttpStatus.BAD_REQUEST,
                        basarili ? "Çözüm açıklaması girin." : "Teknik sonuç gerekçesini girin.");
        }
        if (adet != 1) throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Tek bir bölüm gönderin.");
        var an = OffsetDateTime.now(saat);
        var tarih = kayit.islem() != null ? kayit.islem().islemZamani()
                : kayit.tespit() != null ? kayit.tespit().tespitZamani() : null;
        if (tarih != null && (tarih.isBefore(ariza.getBildirimZamani()) || tarih.isAfter(an))) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Tarih bildirim zamanı ile şimdi arasında olmalıdır.");
        }
        ariza.setGuncelleyenKullaniciId(oturum.kullaniciId());
        ariza.setGuncellemeTarihi(an);
        if (!repo.teknikKaydet(ariza, oturum.kullaniciId(), kayit)) throw AsansorServisi.bulunamadi();
        return repo.oku(ariza);
    }

    @Transactional
    public Yanit kaydet(OturumBilgisi oturum, long id, @NotNull @Valid Istek istek) {
        var ariza = kilitle(oturum, id, istek.surum());
        kontrolleriDogrula(istek.kontroller());
        var an = OffsetDateTime.now(saat);
        if (istek.sonuc() != Sonuc.TASLAK) {
            if (istek.yapilanIslem() == null || istek.yapilanIslem().isBlank()
                    || istek.sonucNotu() == null || istek.sonucNotu().isBlank()) {
                throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Yapılan işlem ve sonuç notu gereklidir.");
            }
            if (ariza.getMudahaleBaslangici() == null) ariza.setMudahaleBaslangici(an);
            ariza.setDurum(MUDAHALE_EDILIYOR);
            if (istek.sonuc() == Sonuc.COZULDU) {
                ariza.setDurum(COZUMLENDI);
                ariza.setCozumZamani(an);
                ariza.setCozumAciklamasi(istek.sonucNotu());
            }
        }
        // Taslakta da sürüm artar ve mevcut tetikleyici işlem geçmişini yazar.
        ariza.setGuncelleyenKullaniciId(oturum.kullaniciId());
        ariza.setGuncellemeTarihi(an);
        repo.kaydet(ariza, oturum.kullaniciId(), istek);
        return repo.oku(ariza);
    }
}
