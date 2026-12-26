package com.liftsafe.unit.service;

import com.liftsafe.dto.ArizaMudahalesi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.Ariza;
import com.liftsafe.entity.ArizaDurumu;
import com.liftsafe.entity.ArizaOnceligi;
import java.time.OffsetDateTime;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaMudahaleRepository;
import com.liftsafe.service.ArizaDosyaServisi;
import com.liftsafe.service.ArizaMudahaleServisi;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class Pdd044MudahaleTest {
    private final ArizaMudahaleRepository depo = mock(ArizaMudahaleRepository.class);
    private final ArizaMudahaleServisi servis =
            new ArizaMudahaleServisi(depo, Clock.systemUTC(), mock(ArizaDosyaServisi.class));
    private final OturumBilgisi yonetici = new OturumBilgisi(1L, "Ada", "Test", "a@example.org",
            List.of("SIRKET_ADMIN"), new OturumBilgisi.SirketBilgisi(2L, "Test"));

    @Test
    void oncekiMudahaleninAcikKritikBulgusuDaKapanisiEngeller() {
        var ariza = taslakHazirla(true, null);
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.tamamla(yonetici, 3, new Tamamlama(0L, 4L)));
        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertEquals(ArizaDurumu.MUDAHALE_EDILIYOR, ariza.getDurum());
        verify(depo,never()).tamamla(any(),anyLong(),anyLong(),any(),any(),any());
    }

    @Test
    void gerekceliBasarisizKontrolBileCozumuEngeller() {
        taslakHazirla(false, OffsetDateTime.parse("2026-01-01T11:00Z"));
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.tamamla(yonetici, 3, new Tamamlama(0L, 4L)));
        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        verify(depo,never()).tamamla(any(),anyLong(),anyLong(),any(),any(),any());
    }

    @Test
    void kapananKritikBulguVeBasariliKontrolCozumeIzinVerir() {
        var ariza = taslakHazirla(true, OffsetDateTime.parse("2026-01-01T11:00Z"));
        when(depo.tamamla(ariza,1,4,Sonuc.COZULDU,"Değişim","Kilit yenilendi")).thenReturn(true);
        servis.tamamla(yonetici,3,new Tamamlama(0L,4L));
        assertEquals(ArizaDurumu.COZUMLENDI,ariza.getDurum());
        assertEquals("Kilit yenilendi",ariza.getCozumAciklamasi());
        assertNotNull(ariza.getCozumZamani());
        verify(depo,times(2)).oku(ariza);
    }

    private Ariza taslakHazirla(boolean uygun, OffsetDateTime kapanis) {
        var ariza = new Ariza();
        ariza.setDurum(ArizaDurumu.MUDAHALE_EDILIYOR);
        var an = OffsetDateTime.parse("2026-01-01T10:00Z");
        var kayit = new Kayit(4,1,an,Sonuc.TASLAK,"Kilit kontrolü",null,null,null,null,null,
                TeknikSonuc.COZUMLENDI,"Kilit yenilendi",null);
        var islem = new IslemSatiri(7,4,an,"Değişim","Tamam");
        var bulgu = new BulguSatiri(9,2,"Kilit",ArizaOnceligi.KRITIK,an.minusDays(1),kapanis);
        var kontrol = new KontrolSatiri(4,"Kilit",uygun,uygun ? null : "Kilit tutmuyor");
        when(depo.getir(2,3,true)).thenReturn(Optional.of(ariza));
        when(depo.oku(ariza)).thenReturn(new Yanit(0,0,ariza.getDurum(),List.of(kayit),
                List.of(islem),List.of(bulgu),List.of(kontrol)));
        return ariza;
    }

    @Test
    void eskiSurumTaslagiOkumadanReddedilir() {
        when(depo.getir(2, 3, true)).thenReturn(Optional.of(new Ariza()));
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.tamamla(yonetici, 3, new Tamamlama(1L, 4L)));
        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        verify(depo, never()).oku(any());
    }

    @Test
    void gerekcesizUygulanamazKontrolBirlikteGonderilenIncelemeyiDeEngeller() {
        var ariza = new Ariza();
        ariza.setDurum(ArizaDurumu.MUDAHALE_BEKLIYOR);
        when(depo.getir(2, 3, true)).thenReturn(Optional.of(ariza));
        var paket = new TeknikKayit(0L, new Inceleme("Gözlem", null, null, null),
                null, null, null, List.of(new Kontrol("Kapı", null, " ")));
        var hata = assertThrows(AsansorApiException.class, () -> servis.teknikKaydet(yonetici, 3, paket));
        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        verify(depo, never()).teknikKaydet(any(), anyLong(), any());
    }
}
