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
        if (adet == 0) throw new AsansorApiException(HttpStatus.BAD_REQUEST, "En az bir bölüm gönderin.");
        var an = OffsetDateTime.now(saat);
        if (kayit.islem() != null) zamaniDogrula(ariza, kayit.islem().islemZamani(), an);
        if (kayit.tespit() != null) zamaniDogrula(ariza, kayit.tespit().tespitZamani(), an);
        ariza.setGuncelleyenKullaniciId(oturum.kullaniciId());
        ariza.setGuncellemeTarihi(an);
        if (!repo.teknikKaydet(ariza, oturum.kullaniciId(), kayit)) throw AsansorServisi.bulunamadi();
        return repo.oku(ariza);
    }

    private void zamaniDogrula(Ariza a, OffsetDateTime tarih, OffsetDateTime an) {
        if (tarih.isBefore(a.getBildirimZamani()) || tarih.isAfter(an))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Tarih bildirim zamanı ile şimdi arasında olmalıdır.");
    }

    @Transactional
    public Yanit tamamla(OturumBilgisi oturum, long id, @Valid @NotNull Tamamlama istek) {
        var ariza = kilitle(oturum, id, istek.surum());
        // Karar, kilit alındıktan sonra okunan kayıtlardan üretilir.
        var veri = repo.oku(ariza);
        long taslak = istek.taslakId();
        var k = veri.kayitlar().stream().filter(r -> r.id() == taslak && r.sonuc() == Sonuc.TASLAK)
                .findFirst().orElseThrow(() -> new AsansorApiException(HttpStatus.CONFLICT, "Taslak değişti."));
        var islemler = veri.islemler().stream().filter(i -> i.mudahaleId() == taslak).toList();
        var kontroller = veri.kontroller().stream().filter(i -> i.mudahaleId() == taslak).toList();
        boolean cozuldu = k.teknikSonuc() == TeknikSonuc.COZUMLENDI;
        String not = cozuldu ? k.cozumAciklamasi() : k.gerekce();
        if (k.teknikInceleme() == null || k.teknikInceleme().isBlank() || islemler.isEmpty()
                || kontroller.isEmpty() || k.teknikSonuc() == null || not == null || not.isBlank())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "İnceleme, işlem, kontrol ve teknik sonucu tamamlayın.");
        kontrolleriDogrula(kontroller.stream().map(r -> new Kontrol(r.madde(), r.uygun(), r.aciklama())).toList());
        if (cozuldu && kontroller.stream().anyMatch(r -> Boolean.FALSE.equals(r.uygun())))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Başarısız kontrol varken arıza çözümlenemez.");
        if (cozuldu && veri.bulgular().stream().anyMatch(b -> b.kapanisZamani() == null
                && b.oncelik() == com.liftsafe.entity.ArizaOnceligi.KRITIK))
            throw new AsansorApiException(HttpStatus.CONFLICT, "Açık kritik bulgu varken arıza çözümlenemez.");

        var an = OffsetDateTime.now(saat);
        var ilk = veri.islemler().get(0).islemZamani();
        if (ariza.getMudahaleBaslangici() == null || ilk.isBefore(ariza.getMudahaleBaslangici()))
            ariza.setMudahaleBaslangici(ilk);
        ariza.setDurum(cozuldu ? COZUMLENDI : MUDAHALE_EDILIYOR);
        if (cozuldu) {
            ariza.setCozumZamani(an);
            ariza.setCozumAciklamasi(not);
        }
        ariza.setGuncelleyenKullaniciId(oturum.kullaniciId());
        ariza.setGuncellemeTarihi(an);
        if (!repo.tamamla(ariza, oturum.kullaniciId(), taslak, cozuldu ? Sonuc.COZULDU : Sonuc.BASARISIZ,
                islemler.get(islemler.size() - 1).aciklama(), not))
            throw new AsansorApiException(HttpStatus.CONFLICT, "Taslak daha önce tamamlandı.");
        return repo.oku(ariza);
    }
}
