package com.liftsafe.unit.service;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimRepository;
import com.liftsafe.service.BakimServisi;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.*;
import java.util.List;
import java.util.stream.Stream;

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
    @DisplayName("Filtre kimlikleri şirketi değiştirmez, tek günlük aralık ve 200 karakter kabul edilir")
    void birlesikFiltreleriKabulEder() {
        var q = new Sorgu("a".repeat(200), 91L, Tur.ONLEYICI, Durum.GECIKTI, 83L,
                Oncelik.KRITIK, BUGUN.minusDays(1), BUGUN.minusDays(1), 2, 50, Sira.tarih, Yon.ASC);
        var yonetici = ArsivTestVerisi.yonetici(55L);

        servis.liste(yonetici, q);

        verify(repo).liste(55L, BUGUN, q, 2, 50);
    }

    static Stream<OturumBilgisi> yetkisizler() {
        return Stream.of(null,
                new OturumBilgisi(1L, "A", "B", "a@example.invalid", ADMIN.roller(), null),
                new OturumBilgisi(2L, "A", "B", "b@example.invalid", List.of(), ADMIN.sirket()));
    }

    @ParameterizedTest
    @MethodSource("yetkisizler")
    @DisplayName("Oturum, şirket veya yönetici rolü eksikse veri okunmaz")
    void yetkisizErisimiReddeder(OturumBilgisi oturum) {
        var q = sorgu(null, null, null, null, null, null);
        var hata = assertThrows(AsansorApiException.class, () -> servis.liste(oturum, q));
        assertEquals(HttpStatus.FORBIDDEN, hata.getDurum());
        verifyNoInteractions(repo);
    }

    static Stream<Sorgu> gecersizler() {
        return Stream.of(
                sorgu(null, null, null, BUGUN.minusDays(1), null, null),
                sorgu("a".repeat(201), null, null, null, null, null),
                sorgu(null, 0L, null, null, null, null),
                sorgu(null, null, 0L, null, null, null),
                sorgu(null, null, null, null, 0, 10),
                sorgu(null, null, null, null, 1, 20));
    }

    @ParameterizedTest
    @MethodSource("gecersizler")
    @DisplayName("Ters tarih, uzun arama, geçersiz kimlik veya sayfalama sorgudan önce reddedilir")
    void hataliFiltreyiReddeder(Sorgu q) {
        var hata = assertThrows(AsansorApiException.class, () -> servis.liste(ADMIN, q));
        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        verifyNoInteractions(repo);
    }
}
