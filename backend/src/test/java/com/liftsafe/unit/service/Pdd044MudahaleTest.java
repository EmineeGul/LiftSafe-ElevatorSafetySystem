package com.liftsafe.unit.service;

import com.liftsafe.dto.ArizaMudahalesi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.Ariza;
import com.liftsafe.entity.ArizaDurumu;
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
