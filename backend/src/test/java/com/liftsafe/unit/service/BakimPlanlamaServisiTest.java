package com.liftsafe.unit.service;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.BakimPlani.*;
import com.liftsafe.dto.BakimPlani.Gorev;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimPlanlamaRepository;
import com.liftsafe.service.BakimPlanlamaServisi;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class BakimPlanlamaServisiTest {
    private static final Clock SAAT = Clock.fixed(Instant.parse("2026-12-19T07:00:00Z"), ZoneId.of("Europe/Istanbul"));
    private static final LocalDate BUGUN = LocalDate.now(SAAT);
    private static final OturumBilgisi ADMIN = ArsivTestVerisi.yonetici(42);
    private static final long KIM = ADMIN.kullaniciId();
    private static final UUID ID = UUID.randomUUID();
    private static final Yanit PLAN = new Yanit(91, "BKM-0012", "Fren", BUGUN, Durum.PLANLANDI);

    @Mock BakimPlanlamaRepository repo;
    BakimPlanlamaServisi servis;

    @BeforeEach
    void hazirla() {
        servis = new BakimPlanlamaServisi(repo, SAAT);
    }

    private Istek istek(int gun, String bas, String son, int adet) {
        return new Istek(ID, 7L, "Fren", Tur.DUZELTICI, Oncelik.NORMAL, BUGUN.plusDays(gun),
                LocalTime.parse(bas), LocalTime.parse(son), 8L, 9L, "Kontrol",
                Collections.nCopies(adet, Kategori.OncekiRapor));
    }

    private Istek istek() {
        return istek(0, "10:00", "11:15", 0);
    }

    private void kaynaklariAc(boolean kilit) {
        when(repo.asansorVar(42, 7, kilit)).thenReturn(true);
        when(repo.teknisyenVar(42, 8, kilit)).thenReturn(true);
    }

    private void yazilmadi() {
        verify(repo, never()).kaydet(anyLong(), anyLong(), any(), anyLong());
        verify(repo, never()).gecmis(anyLong(), anyLong(), anyLong());
    }

    @Test
    @DisplayName("Şirket kimliği yoksa veri erişimi başlamaz")
    void sirketKimligiGerekir() {
        var o = new OturumBilgisi(KIM, "A", "B", "a@example.invalid", ADMIN.roller(),
                new OturumBilgisi.SirketBilgisi(null, "Test"));
        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(o, istek(), List.of()));
        assertEquals(FORBIDDEN, hata.getDurum());
        verifyNoInteractions(repo);
    }

    private void reddet(Istek p, List<MultipartFile> belgeler, String alan) {
        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(ADMIN, p, belgeler));
        assertEquals(BAD_REQUEST, hata.getDurum());
        assertEquals(Set.of(alan), hata.getAlanlar().keySet());
    }

    @Test
    void zamaniDogrular() {
        kaynaklariAc(true);
        reddet(istek(-1, "12:00", "13:00", 0), List.of(), "tarih");
        yazilmadi();
    }

    @ParameterizedTest
    @CsvSource({"7,20,09:30,10:01,asansor", "20,8,11:14,12:00,personel"})
    @DisplayName("Asansör veya teknisyen çakışınca 409 döner")
    void cakismayiReddeder(long asansor, Long personel, LocalTime bas, LocalTime son, String alan) {
        kaynaklariAc(true);
        when(repo.gorevler(42, BUGUN)).thenReturn(List.of(new Gorev(asansor, personel, bas, son)));

        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(ADMIN, istek(), List.of()));
        assertEquals(CONFLICT, hata.getDurum());
        assertEquals(Set.of(alan), hata.getAlanlar().keySet());
        yazilmadi();
    }

    @Test
    @DisplayName("Aynı isteğin ikinci gönderimi ilk planı döndürür")
    void tekrarYazmaz() {
        kaynaklariAc(true);
        var p = istek();
        when(repo.onceki(42, KIM, ID)).thenReturn(Optional.empty()).thenReturn(Optional.of(PLAN));
        when(repo.kaydet(42, KIM, p, 75)).thenReturn(Optional.of(PLAN));

        assertEquals(PLAN, servis.planla(ADMIN, p, List.of()));
        assertEquals(PLAN, servis.planla(ADMIN, p, List.of()));
        verify(repo).kaydet(42, KIM, p, 75);
        verify(repo).gecmis(42, 91, KIM);
    }

    @ParameterizedTest
    @CsvSource({"09:59,11:00,baslangic", "10:00:01,11:00,baslangic",
                "10:00,11:00:01,bitis", "11:00,11:00,bitis", "11:00,10:00,bitis"})
    void gecersizSaattePlanVeGecmisYazilmaz(String bas, String son, String alan) {
        kaynaklariAc(true);
        var plan = istek(0, bas, son, 0);

        reddet(plan, List.of(), alan);

        yazilmadi();
    }

    @ParameterizedTest
    @CsvSource({"09:00,10:00", "11:15,12:00"})
    void bitisikGorevYeniPlaniEngellemez(LocalTime bas, LocalTime son) {
        kaynaklariAc(true);
        var plan = istek();
        when(repo.gorevler(42, BUGUN)).thenReturn(List.of(new Gorev(7L, 8L, bas, son)));
        when(repo.kaydet(42, KIM, plan, 75)).thenReturn(Optional.of(PLAN));

        var sonuc = servis.planla(ADMIN, plan, List.of());

        assertEquals(PLAN, sonuc);
        verify(repo, times(1)).gecmis(42, 91, KIM);
    }
}
