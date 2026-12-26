package com.liftsafe.unit.service;

import com.liftsafe.dto.ArizaKaydi.Guncelleme;
import com.liftsafe.dto.ArizaKaydi.Istek;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaKayitRepository;
import com.liftsafe.repository.ArizaMudahaleRepository;
import com.liftsafe.service.*;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

class ArizaDuzenlemeServisiTest {
    private final ArizaMudahaleRepository kilit = mock(ArizaMudahaleRepository.class);
    private final ArizaKayitRepository depo = mock(ArizaKayitRepository.class);
    private final ArizaKayitServisi kayit = mock(ArizaKayitServisi.class);
    private final ArizaDuzenlemeServisi servis = new ArizaDuzenlemeServisi(kilit,depo,kayit,
            Clock.systemUTC(),mock(ArizaDosyaServisi.class));
    private final OturumBilgisi admin = new OturumBilgisi(1L,"A","B",null,
            List.of("SIRKET_ADMIN"),new OturumBilgisi.SirketBilgisi(2L,"Şirket"));
    private final Ariza ariza = new Ariza();
    private final Istek yeni = mock(Istek.class);

    @BeforeEach
    void bekleyenAriza() {
        ariza.setSirketId(2L);
        ariza.setAsansorId(3L);
        ariza.setDurum(ArizaDurumu.MUDAHALE_BEKLIYOR);
        ariza.setOncelik(ArizaOnceligi.NORMAL);
        when(kilit.getir(2,4,true)).thenReturn(Optional.of(ariza));
        when(yeni.baslik()).thenReturn("Kapı açılmıyor");
        when(yeni.asansorId()).thenReturn(3L);
        when(yeni.oncelik()).thenReturn(ArizaOnceligi.NORMAL);
    }

    @ParameterizedTest
    @EnumSource(value=ArizaDurumu.class, names={"COZUMLENDI","IPTAL_EDILDI"})
    void kapaliArizaDegistirilemez(ArizaDurumu durum) {
        ariza.setDurum(durum);
        reddet(CONFLICT);
    }

    @Test
    void bekleyenKayittaIslemVarsaAsansorDegistirilemez() {
        when(yeni.asansorId()).thenReturn(5L);
        when(depo.islemVar(2L,4L)).thenReturn(true);
        reddet(CONFLICT);
    }

    @Test
    void kritikOnceligeGecisGerekceIster() {
        when(yeni.oncelik()).thenReturn(ArizaOnceligi.KRITIK);
        when(yeni.oncelikGerekcesi()).thenReturn("  ");
        reddet(BAD_REQUEST);
    }

    @Test
    void yenidenAtamaIcinGenelGerekceYetmez() {
        when(yeni.sorumluPersonelId()).thenReturn(8L);
        reddet(BAD_REQUEST);
    }

    private void reddet(org.springframework.http.HttpStatus durum) {
        var g = new Guncelleme(0L,yeni,"Bildirim düzeltmesi",null);
        var hata = assertThrows(AsansorApiException.class, () -> servis.guncelle(admin,4,g));
        assertEquals(durum,hata.getDurum());
        verifyNoInteractions(kayit);
        verify(depo,never()).guncelle(any(),any());
    }
}
