package com.liftsafe.unit.service;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimRepository;
import com.liftsafe.service.BakimServisi;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BakimServisiTest {
    static final LocalDate BUGUN = LocalDate.of(2026, 1, 1);
    static final OturumBilgisi ADMIN = ArsivTestVerisi.yonetici(42L);
    @Mock BakimRepository repo;
    BakimServisi servis;

    @BeforeEach
    void hazirla() {
        // UTC hâlâ önceki yıldayken İstanbul'da yeni gün başladı.
        var saat = Clock.fixed(Instant.parse("2025-12-31T21:00:00Z"), ZoneId.of("Europe/Istanbul"));
        servis = new BakimServisi(repo, saat);
    }

    static Sorgu sorgu(String ara, Long asansor, Long personel, LocalDate son, Integer sayfa, Integer boyut) {
        return new Sorgu(ara, asansor, null, null, personel, null, BUGUN, son, sayfa, boyut, null, null);
    }

    @Test
    @DisplayName("Beş bakım sorgusu oturum şirketini ve İstanbul gününü kullanır")
    void oturumKapsaminiKorur() {
        var q = sorgu(null, null, null, null, null, null);
        servis.liste(ADMIN, q);
        servis.ozet(ADMIN);
        servis.performans(ADMIN);
        servis.yaklasan(ADMIN);
        servis.secenekler(ADMIN);

        // Liste boş sayfalama alanlarını güvenli varsayılanlarla tamamlar.
        verify(repo).liste(42L, BUGUN, q, 1, 10);
        verify(repo).ozet(42L, BUGUN);
        verify(repo).performans(42L, BUGUN);
        verify(repo).yaklasan(42L, BUGUN);
        verify(repo).secenekler(42L, BUGUN);
        verifyNoMoreInteractions(repo);
    }

    @Test
    void detayBelgeVeGecmisiYetkisizOkutmaz() {
        var oturum = new OturumBilgisi(2L, "A", "B", "b@example.invalid", List.of(), ADMIN.sirket());
        // Aynı oturumla hiçbir okuma işlemi depoya ulaşmamalı.
        var liste = sorgu(null, null, null, null, null, null);
        var hata = assertThrows(AsansorApiException.class, () -> servis.liste(oturum, liste));
        assertEquals(HttpStatus.FORBIDDEN, hata.getDurum());
        var q = new GecmisSorgu(null, null, null, null, null, null);
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(AsansorApiException.class,
                () -> servis.detay(oturum, 91L)).getDurum());
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(AsansorApiException.class,
                () -> servis.belge(oturum, 91L, 17L)).getDurum());
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(AsansorApiException.class,
                () -> servis.gecmis(oturum, 91L, q)).getDurum());
        verifyNoInteractions(repo);
    }

    @Test
    void sirketKapsamindaBulunmayanDetayVeBelgeyiGizler() {
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(AsansorApiException.class,
                () -> servis.detay(ADMIN, 91L)).getDurum());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(AsansorApiException.class,
                () -> servis.belge(ADMIN, 91L, 17L)).getDurum());
        verify(repo).detay(42L, BUGUN, 91L);
        verify(repo).belge(42L, 91L, 17L);
        verifyNoMoreInteractions(repo);
    }
}
