package com.liftsafe.unit.service;

import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import com.liftsafe.repository.KullaniciYonetimiRepository.Yetki;
import com.liftsafe.service.ArizaAktarimi;
import com.liftsafe.service.KullaniciYonetimiServisi;
import java.time.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

class KullaniciYonetimiServisiTest {
    private final KullaniciYonetimiRepository repo = mock(KullaniciYonetimiRepository.class);
    private final ArizaAktarimi aktarim = mock(ArizaAktarimi.class);
    private final Clock saat = Clock.fixed(Instant.parse("2026-12-26T09:00:00Z"), ZoneOffset.UTC);
    private final KullaniciYonetimiServisi servis = new KullaniciYonetimiServisi(repo, saat, aktarim);
    private final OturumBilgisi.SirketBilgisi sirket = new OturumBilgisi.SirketBilgisi(7L, "A");
    private final OturumBilgisi admin = new OturumBilgisi(11L, "Ada", "Ak", null, List.of("SIRKET_ADMIN"), sirket);
    private final Sorgu filtre = new Sorgu("Ali", "TEKNISYEN", "Saha", null, Hesap.AKTIF,
            null, false, null, null, Gorev.ARIZA, DevamEden.ARIZA, true, 2, 5);

    private static void reddedilir(HttpStatus durum, Executable islem) {
        assertEquals(durum, assertThrows(AsansorApiException.class, islem).getDurum());
    }

    @Test
    void teknisyenListeyiOkuyamazVeHesapDegistiremez() {
        var kisi = new OturumBilgisi(11L, "Ada", "Ak", null, List.of("TEKNISYEN"), sirket);
        reddedilir(FORBIDDEN, () -> servis.liste(kisi, filtre));
        reddedilir(FORBIDDEN, () -> servis.hesapDegistir(kisi, 22, Hesap.PASIF));
        verifyNoInteractions(repo);
    }

    @Test
    void kendiHesabiniDegistiremez() {
        reddedilir(FORBIDDEN, () -> servis.hesapDegistir(admin, 11, Hesap.PASIF));
        verifyNoInteractions(repo);
    }

    @Test
    void sirketKapsamindaKilitlenemeyenHedefGizlenir() {
        when(repo.kilitle(7, 11, 22)).thenReturn(Optional.empty());
        reddedilir(NOT_FOUND, () -> servis.hesapDegistir(admin, 22, Hesap.PASIF));
        verify(repo).kilitle(7, 11, 22);
        verifyNoMoreInteractions(repo);
    }

    @ParameterizedTest
    @CsvSource({"PASIF,true,true,true,0,1", "PASIF,true,false,true,1,2"})
    void engellenenDegisiklikDurumVeGecmisYazmaz(Hesap istek, boolean aktif, boolean yonetici,
                                                  boolean rolVar, long acik, long yoneticiSayisi) {
        var bilgi = new Yetki(aktif, yonetici, rolVar, acik, yoneticiSayisi);
        when(repo.kilitle(7, 11, 22)).thenReturn(Optional.of(bilgi));
        reddedilir(CONFLICT, () -> servis.hesapDegistir(admin, 22, istek));
        verify(repo).kilitle(7, 11, 22);
        verifyNoMoreInteractions(repo);
    }

    @Test
    void esZamanliDegisiklikteBasariKaydiOlusmaz() {
        when(repo.kilitle(7, 11, 22)).thenReturn(Optional.of(new Yetki(true, false, true, 0, 1)));
        when(repo.durumYaz(7, 22, false)).thenReturn(false);
        reddedilir(CONFLICT, () -> servis.hesapDegistir(admin, 22, Hesap.PASIF));
        verify(repo).durumYaz(7, 22, false);
        verify(repo, never()).hareket(anyLong(), anyLong(), anyString());
    }

    @Test
    void yoneticiDurumuDegisinceIkiHesabaDaGecmisYazilir() {
        // İki yöneticiden biri pasifleştirilebilir.
        var bilgi = new Yetki(true, true, true, 0, 2);
        when(repo.kilitle(7, 11, 22)).thenReturn(Optional.of(bilgi));
        when(repo.durumYaz(7, 22, false)).thenReturn(true);

        servis.hesapDegistir(admin, 22, Hesap.PASIF);

        verify(repo).kilitle(7, 11, 22);
        verify(repo).durumYaz(7, 22, false);
        verify(repo).hareket(7, 22, "Hesap pasifleştirildi · Yönetici #11");
        verify(repo).hareket(7, 11, "Kullanıcı #22 pasifleştirildi");
        verifyNoMoreInteractions(repo);
    }

    @Test void kendiParolasiniYoneticiOlarakSifirlayamaz() {
        var s = new com.liftsafe.service.KullaniciEklemeServisi(repo,null);
        reddedilir(FORBIDDEN,()->s.parolaIslemi(admin,11,null));
        reddedilir(BAD_REQUEST,()->s.parolaIslemi(admin,22,"ş".repeat(37)));
        verifyNoInteractions(repo);
    }

    @Test
    void rolSahibiPasifHesapEtkinlestirilir() {
        var bilgi = new Yetki(false, false, true, 0, 1);
        when(repo.kilitle(7, 11, 22)).thenReturn(Optional.of(bilgi));
        when(repo.durumYaz(7, 22, true)).thenReturn(true);

        servis.hesapDegistir(admin, 22, Hesap.AKTIF);

        verify(repo).durumYaz(7, 22, true);
        verify(repo).hareket(7, 22, "Hesap etkinleştirildi · Yönetici #11");
        verify(repo).hareket(7, 11, "Kullanıcı #22 etkinleştirildi");
    }
}
