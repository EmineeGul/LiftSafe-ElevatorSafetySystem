package com.liftsafe.service;

import com.liftsafe.dto.ArizaKaydi.Guncelleme;
import com.liftsafe.dto.ArizaKaydi.BelgeEki;
import com.liftsafe.dto.ArizaKaydi.BelgeSonucu;
import com.liftsafe.entity.Ariza;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.ArizaDurumu;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaKayitRepository;
import com.liftsafe.repository.ArizaMudahaleRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class ArizaDuzenlemeServisi {
    private final ArizaMudahaleRepository mudahaleler;
    private final ArizaKayitRepository depo;
    private final ArizaKayitServisi kayit;
    private final Clock saat;
    private final ArizaDosyaServisi belgeler;

    public ArizaDuzenlemeServisi(ArizaMudahaleRepository mudahaleler, ArizaKayitRepository depo,
                                 ArizaKayitServisi kayit, Clock saat, ArizaDosyaServisi belgeler) {
        this.belgeler = belgeler;
        this.mudahaleler = mudahaleler;
        this.depo = depo;
        this.kayit = kayit;
        this.saat = saat;
    }

    private Ariza acikAriza(OturumBilgisi oturum, long id, long surum, boolean kilitle) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        // Müdahale ve düzenleme aynı arıza satırını kilitler.
        var a = mudahaleler.getir(sirket, id, kilitle).orElseThrow(AsansorServisi::bulunamadi);
        if (a.getVersion() != surum)
            throw new AsansorApiException(HttpStatus.CONFLICT, "Arıza değişti. Kaydı yenileyin.");
        if (a.getDurum() != ArizaDurumu.MUDAHALE_BEKLIYOR && a.getDurum() != ArizaDurumu.MUDAHALE_EDILIYOR)
            throw new AsansorApiException(HttpStatus.CONFLICT, "Kapalı arıza düzenlenemez.");
        return a;
    }

    @Transactional
    public BelgeSonucu belgeEkle(OturumBilgisi oturum, long id, @NotNull @Valid BelgeEki ek,
                                  List<MultipartFile> dosyalar) {
        var a = acikAriza(oturum, id, ek.surum(), true);
        if (dosyalar.size() != ek.aciklamalar().size())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Her dosya için bir açıklama alanı gönderin.");
        // Bildirim eki hiçbir teknik kayda bağlanmaz.
        belgeler.ekle(a.getSirketId(), id, oturum.kullaniciId(), dosyalar, ek.aciklamalar());
        a.setGuncelleyenKullaniciId(oturum.kullaniciId());
        a.setGuncellemeTarihi(OffsetDateTime.now(saat));
        return depo.belgeSurumunuYaz(a);
    }

    private Ariza degisikligiDogrula(OturumBilgisi oturum, long id, Guncelleme istek, boolean kilitle) {
        var a = acikAriza(oturum, id, istek.surum(), kilitle);
        var p = istek.bilgiler();
        if (ArizaKayitServisi.ayniBilgiler(a, p))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Güncellenecek alan bulunamadı.");
        if (!a.getAsansorId().equals(p.asansorId()) && (a.getMudahaleBaslangici() != null
                || a.getDurum() == ArizaDurumu.MUDAHALE_EDILIYOR || depo.islemVar(a.getSirketId(), id)))
            throw new AsansorApiException(HttpStatus.CONFLICT, "Müdahale başladıktan sonra asansör değiştirilemez.");
        if (a.getOncelik() != p.oncelik() && (p.oncelikGerekcesi() == null || p.oncelikGerekcesi().isBlank()))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Öncelik değişikliği gerekçesini girin.");
        if (!Objects.equals(a.getSorumluPersonelId(), p.sorumluPersonelId())
                && (istek.personelGerekcesi() == null || istek.personelGerekcesi().isBlank()))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Personel değişikliği gerekçesini girin.");

        return a;
    }

    @Transactional(readOnly=true)
    public long kontrolEt(OturumBilgisi oturum, long id, @NotNull @Valid Guncelleme istek) {
        var a = degisikligiDogrula(oturum, id, istek, false);
        kayit.bilgileriDogrula(a, istek.bilgiler(), false);
        return a.getVersion();
    }

    @Transactional
    public long guncelle(OturumBilgisi oturum, long id, @NotNull @Valid Guncelleme istek) {
        var a = degisikligiDogrula(oturum, id, istek, true);
        kayit.bilgileriUygula(a, istek.bilgiler());
        a.setGuncelleyenKullaniciId(oturum.kullaniciId());
        a.setGuncellemeTarihi(OffsetDateTime.now(saat));
        depo.guncelle(a, istek);
        return a.getVersion();
    }
}
