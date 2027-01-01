package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimPlanlamaRepository;
import com.liftsafe.repository.BakimRepository;
import com.liftsafe.service.BakimPlanlamaServisi;
import com.liftsafe.service.BakimServisi;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.*;
import java.util.*;

import static com.liftsafe.dto.Bakim.Durum.*;
import static com.liftsafe.unit.service.BakimServisiTest.ADMIN;
import static com.liftsafe.unit.service.BakimServisiTest.BUGUN;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class BakimGuncellemeTest {
    private static final Clock SAAT = Clock.fixed(Instant.parse("2026-01-01T06:00:00Z"), ZoneId.of("Europe/Istanbul"));
    private static final OffsetDateTime AN = OffsetDateTime.now(SAAT);
    private static final long KIM = ADMIN.kullaniciId();
    private static final LocalTime BAS = LocalTime.of(10, 0), SON = BAS.plusHours(1);
    private static final Kapsam AYNI = new Kapsam(null, null, false, List.of(), List.of());

    private static final Kapsam KALDIR = new Kapsam(null, null, false, List.of(17L), List.of());
    private static final Guncelleme PLAN = istek(BUGUN, BAS, SON, 8L, null);

    @Mock BakimRepository repo;
    @Mock BakimPlanlamaRepository kaynak;
    private BakimServisi servis;

    @BeforeEach
    void hazirla() {
        servis = new BakimServisi(repo, SAAT);
        ReflectionTestUtils.setField(servis, "planlama", new BakimPlanlamaServisi(kaynak, SAAT));
    }

    private static Guncelleme istek(LocalDate gun, LocalTime bas, LocalTime son, Long kim, String gerekce) {
        return new Guncelleme("Fren", "NORMAL", null, 3, gun, bas, son, kim, gerekce);
    }

    private Detay detay(Durum durum, boolean serbest, Guncelleme p, long surum) {
        return new Detay(91, p.personel(), "BKM-91", p.baslik(), Tur.PERIYODIK, Oncelik.valueOf(p.oncelik()),
                durum, null, p.tarih(), p.baslangic(), p.bitis(), (int) Duration.between(p.baslangic(), p.bitis()).toMinutes(),
                null, null, 7, "A7", null, "Bina", null, null, "Ali", 0, null, null, AN.minusDays(2),
                null, null, null, null, "Hidrolik", null, p.talimat(), 1, 11L, serbest, "Kontrol", 1,
                "[]", "[17]", "Yönetici", AN.minusDays(2), surum, null, null);
    }

    private void mevcut() {
        when(repo.detay(42, BUGUN, 91)).thenReturn(Optional.of(detay(PLANLANDI, true, PLAN, 3)));
    }

    private AsansorApiException reddet(HttpStatus durum, Guncelleme p, Kapsam k) {
        var hata = assertThrows(AsansorApiException.class, () -> servis.guncelle(ADMIN, 91, p, k, List.of()));
        assertEquals(durum, hata.getDurum());
        verify(repo, never()).guncellemeGecmisi(anyLong(), anyLong(), anyLong(), any(), anyString());
        return hata;
    }

    private void yazilmadi() {
        verify(repo, never()).guncelle(anyLong(), anyLong(), anyLong(), any(), any(), any());
    }

    private void gecmis(String beklenen) throws Exception {
        var fark = ArgumentCaptor.forClass(String.class);
        verify(repo).guncellemeGecmisi(eq(42L), eq(91L), eq(KIM), eq(AN), fark.capture());
        var json = new ObjectMapper();
        assertEquals(json.readTree(beklenen), json.readTree(fark.getValue()));
    }

    @Test
    void yalnizDegisenBilgileriYazar() throws Exception {
        var gun = BUGUN;
        var eski = detay(PLANLANDI, false, istek(gun, BAS, SON, 8L, null), 3);
        var giris = new Guncelleme(" Fren testi ", "KRITIK", "Ölç", 3, null, null, null, null, null);
        var yeni = new Guncelleme("Fren testi", "KRITIK", "Ölç", 3, gun, BAS, SON, 8L, null);
        var sonuc = detay(PLANLANDI, false, yeni, 4);
        when(repo.detay(42, BUGUN, 91)).thenReturn(Optional.of(eski)).thenReturn(Optional.of(sonuc));
        when(repo.guncelle(42, 91, KIM, AN, yeni, null)).thenReturn(true);

        var guncel = servis.guncelle(ADMIN, 91, giris, AYNI, List.of());

        assertEquals(sonuc, guncel);
        verify(repo, times(2)).detay(42, BUGUN, 91);
        verify(repo).guncelle(42, 91, KIM, AN, yeni, null);
        gecmis("""
                {"baslik":{"eski":"Fren","yeni":"Fren testi"},"oncelik":{"eski":"NORMAL","yeni":"KRITIK"},
                 "talimat":{"eski":null,"yeni":"Ölç"}}
                """);
        // Kimlik, teknik sonuç ve uygunluk için ek yazma çağrısı yapılamaz.
        verifyNoMoreInteractions(repo, kaynak);
    }

    @Test
    void yetkisizBelgeSilinemez() {
        var o = new OturumBilgisi(2L, "A", "B", "b@example.invalid", List.of(), ADMIN.sirket());
        assertEquals(FORBIDDEN, assertThrows(AsansorApiException.class,
                () -> servis.guncelle(o, 91, PLAN, KALDIR, List.of())).getDurum());
        verifyNoInteractions(repo, kaynak);
    }

    @Test
    void baskaSirketinBakiminaErisemez() {
        assertEquals(NOT_FOUND, assertThrows(AsansorApiException.class,
                () -> servis.guncelle(ArsivTestVerisi.yonetici(55), 91, PLAN, KALDIR, List.of())).getDurum());
        verify(repo).detay(55, BUGUN, 91);
        verifyNoMoreInteractions(repo, kaynak);
    }

    @Test
    void kapaliVeyaDevamEdenBakimiKorur() {
        when(repo.detay(42, BUGUN, 91)).thenReturn(Optional.of(detay(TAMAMLANDI, true, PLAN, 3)));
        reddet(CONFLICT, PLAN, KALDIR);
        yazilmadi();
        verifyNoInteractions(kaynak);
    }

    @ParameterizedTest
    @CsvSource({"2", "3"})
    void eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz(long surum) {
        mevcut();
        var p = new Guncelleme("Fren", "NORMAL", null, surum, BUGUN, BAS, SON, 8L, null);
        reddet(CONFLICT, p, KALDIR);
        if (surum == 2) yazilmadi();
        else verify(repo).guncelle(42, 91, KIM, AN, p, null);
        verifyNoInteractions(kaynak);
    }
}
