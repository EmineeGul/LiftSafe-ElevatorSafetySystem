package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.BakimPlani.Gorev;
import com.liftsafe.dto.BakimPlani.Kategori;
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
import org.springframework.mock.web.MockMultipartFile;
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
    private static final Kapsam SABLON = new Kapsam(Tur.ONLEYICI, 12L, true, List.of(), List.of());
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

    private void uygun(long personel) {
        when(kaynak.asansorVar(42, 7, true)).thenReturn(true);
        when(kaynak.teknisyenVar(42, personel, true)).thenReturn(true);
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

    @ParameterizedTest
    @EnumSource(value = Durum.class, names = {"PLANLANDI", "GECIKTI"})
    void yalnizDegisenBilgileriYazar(Durum durum) throws Exception {
        var gun = durum == GECIKTI ? BUGUN.minusDays(1) : BUGUN;
        var eski = detay(durum, false, istek(gun, BAS, SON, 8L, null), 3);
        var giris = new Guncelleme(" Fren testi ", "KRITIK", "Ölç", 3, null, null, null, null, null);
        var yeni = new Guncelleme("Fren testi", "KRITIK", "Ölç", 3, gun, BAS, SON, 8L, null);
        var sonuc = detay(durum, false, yeni, 4);
        when(repo.detay(42, BUGUN, 91)).thenReturn(Optional.of(eski)).thenReturn(Optional.of(sonuc));
        when(repo.guncelle(42, 91, KIM, AN, yeni, null)).thenReturn(true);

        assertSame(sonuc, servis.guncelle(ADMIN, 91, giris, AYNI, List.of()));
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
    void normalizasyonSonrasiFarkYoksaYazmaz() {
        mevcut();
        var p = new Guncelleme(" Fren ", "NORMAL", " ", 3, null, null, null, null, "Not");
        assertEquals(detay(PLANLANDI, true, PLAN, 3), servis.guncelle(ADMIN, 91, p, AYNI, List.of()));
        verify(repo).detay(42, BUGUN, 91);
        verifyNoMoreInteractions(repo, kaynak);
    }

    @ParameterizedTest
    @MethodSource("com.liftsafe.unit.service.BakimServisiTest#yetkisizler")
    void yetkisizBelgeSilinemez(OturumBilgisi o) {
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

    @ParameterizedTest
    @EnumSource(value = Durum.class, names = {"DEVAM_EDIYOR", "TAMAMLANDI", "IPTAL_EDILDI"})
    void kapaliVeyaDevamEdenBakimiKorur(Durum durum) {
        when(repo.detay(42, BUGUN, 91)).thenReturn(Optional.of(detay(durum, true, PLAN, 3)));
        reddet(CONFLICT, PLAN, KALDIR);
        yazilmadi();
        verifyNoInteractions(kaynak);
    }

    @ParameterizedTest
    @CsvSource({"-1,10:00,11:00,tarih", "0,08:59,11:00,baslangic", "0,10:00,10:00,bitis", "0,10:00,09:59,bitis"})
    void gecersizYeniAraligiReddeder(int gun, LocalTime bas, LocalTime son, String alan) {
        mevcut();
        uygun(8);
        var hata = reddet(BAD_REQUEST, istek(BUGUN.plusDays(gun), bas, son, 8L, "Saat"), AYNI);
        assertEquals(Set.of(alan), hata.getAlanlar().keySet());
        yazilmadi();
    }

    @Test
    void uygunOlmayanTeknisyeniReddeder() {
        mevcut();
        when(kaynak.asansorVar(42, 7, true)).thenReturn(true);
        var hata = reddet(BAD_REQUEST, istek(null, null, null, 9L, "Devir"), AYNI);
        assertTrue(hata.getAlanlar().containsKey("personel"));
        verify(kaynak).teknisyenVar(42, 9, true);
        yazilmadi();
    }

    @ParameterizedTest
    @CsvSource({"7,20,asansor", "20,9,personel"})
    void digerGorevleCakismayiReddeder(long asansor, Long kim, String alan) {
        mevcut();
        uygun(9);
        when(kaynak.gorevler(42, BUGUN, 91L)).thenReturn(List.of(new Gorev(asansor, kim, BAS, SON)));
        var hata = reddet(CONFLICT, istek(null, null, null, 9L, "Devir"), AYNI);
        assertEquals(Set.of(alan), hata.getAlanlar().keySet());
        yazilmadi();
    }

    @Test
    void kendiKaydiniHaricTutupSureyiHesaplar() throws Exception {
        uygun(9);
        var p = istek(BUGUN.plusDays(1), BAS, SON.plusMinutes(15), 9L, "x".repeat(500));
        when(repo.detay(42, BUGUN, 91)).thenReturn(Optional.of(detay(PLANLANDI, true, PLAN, 3)))
                .thenReturn(Optional.of(detay(PLANLANDI, true, p, 4)));
        when(repo.guncelle(42, 91, KIM, AN, p, 75)).thenReturn(true);
        assertEquals(75, servis.guncelle(ADMIN, 91, p, AYNI, List.of()).dakika());
        verify(kaynak).gorevler(42, p.tarih(), 91L);
        verify(kaynak).arizaIleMesgul(42,
                p.tarih().atTime(BAS).atZone(SAAT.getZone()).toOffsetDateTime(),
                p.tarih().atTime(SON.plusMinutes(15)).atZone(SAAT.getZone()).toOffsetDateTime());
        verifyNoMoreInteractions(kaynak);
        gecmis("""
                {"tarih":{"eski":"2026-01-01","yeni":"2026-01-02"},"bitis":{"eski":"11:00","yeni":"11:15"},
                 "personel":{"eski":"8","yeni":"9"},"dakika":{"eski":"60","yeni":"75"},"gerekce":"%s"}
                """.formatted(p.gerekce()));
    }

    @ParameterizedTest
    @CsvSource({"true,true,false,400", "true,false,true,409", "false,true,true,400"})
    void sablonKosullariniDenetler(boolean yeni, boolean serbest, boolean onay, int kod) {
        when(repo.detay(42, BUGUN, 91)).thenReturn(Optional.of(detay(PLANLANDI, serbest, PLAN, 3)));
        reddet(HttpStatus.valueOf(kod), istek(null, null, null, null, "Tür"),
                new Kapsam(Tur.ONLEYICI, yeni ? 12L : 11L, onay, List.of(), List.of()));
        yazilmadi();
        verifyNoInteractions(kaynak);
    }

    @Test
    void uyumsuzSablondaGecmisYazmaz() {
        mevcut();
        var p = istek(BUGUN, BAS, SON, 8L, "Tür");
        when(kaynak.asansorVar(42, 7, true)).thenReturn(true);
        when(repo.guncelle(42, 91, KIM, AN, p, null)).thenReturn(true);
        assertTrue(reddet(BAD_REQUEST, p, SABLON).getAlanlar().containsKey("sablon"));
        verify(kaynak).sablonDegistir(42, 91, 7, Tur.ONLEYICI, 12L);
    }

    @ParameterizedTest
    @CsvSource({"0,false", "1,true", "501,false"})
    void gerekceZorunluluguVeSiniri(int uzunluk, boolean sablon) {
        mevcut();
        String neden = uzunluk == 0 ? null : uzunluk == 1 ? " " : "x".repeat(uzunluk);
        reddet(BAD_REQUEST, istek(null, null, null, sablon ? 8L : 9L, neden), sablon ? SABLON : AYNI);
        yazilmadi();
        verifyNoInteractions(kaynak);
    }

    @Test
    void baskaBakiminBelgesiniKaldiramaz() {
        mevcut();
        when(repo.guncelle(42, 91, KIM, AN, PLAN, null)).thenReturn(true);
        assertTrue(reddet(BAD_REQUEST, PLAN, KALDIR).getAlanlar().containsKey("belgeler"));
        verify(kaynak).belgeKaldir(42, 91, 17L);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 6})
    void kategoriEksigiBozukPdfVeAdetAsiminiReddeder(int adet) {
        mevcut();
        var k = new Kapsam(null, null, false, List.of(), Collections.nCopies(adet, Kategori.OncekiRapor));
        var pdf = new MockMultipartFile("belge", "rapor.pdf", "application/pdf", new byte[]{1});
        if (adet > 0) when(repo.guncelle(42, 91, KIM, AN, PLAN, null)).thenReturn(true);
        var hata = assertThrows(AsansorApiException.class, () ->
                servis.guncelle(ADMIN, 91, PLAN, k, Collections.nCopies(Math.max(1, adet), pdf)));
        assertEquals(adet == 1 ? UNSUPPORTED_MEDIA_TYPE : BAD_REQUEST, hata.getDurum());
        if (adet == 0) yazilmadi();
        verify(repo, never()).guncellemeGecmisi(anyLong(), anyLong(), anyLong(), any(), anyString());
        verifyNoInteractions(kaynak);
    }

    @Test
    void onayliSablonVeBelgeDegisikliginiYenidenOkuyupKaydeder() throws Exception {
        var p = istek(BUGUN, BAS, SON, 8L, " Tür ");
        var k = new Kapsam(Tur.ONLEYICI, 12L, true, List.of(17L), List.of());
        var sonuc = mock(Detay.class);
        when(sonuc.tur()).thenReturn(Tur.ONLEYICI);
        when(sonuc.sablonId()).thenReturn(12L);
        when(sonuc.sablonAdi()).thenReturn("Yeni");
        when(sonuc.sablonSurumu()).thenReturn(2);
        when(sonuc.referansBelgeleri()).thenReturn("[]");
        when(repo.detay(42, BUGUN, 91)).thenReturn(Optional.of(detay(PLANLANDI, true, PLAN, 3)))
                .thenReturn(Optional.of(sonuc));
        when(kaynak.asansorVar(42, 7, true)).thenReturn(true);
        when(repo.guncelle(42, 91, KIM, AN, p, null)).thenReturn(true);
        when(kaynak.sablonDegistir(42, 91, 7, Tur.ONLEYICI, 12L)).thenReturn(true);
        when(kaynak.belgeKaldir(42, 91, 17L)).thenReturn(true);
        assertSame(sonuc, servis.guncelle(ADMIN, 91, p, k, List.of()));
        gecmis("""
                {"tur":{"eski":"PERIYODIK","yeni":"ONLEYICI"},"sablonId":{"eski":"11","yeni":"12"},
                 "sablonAdi":{"eski":"Kontrol","yeni":"Yeni"},"sablonSurumu":{"eski":"1","yeni":"2"},
                 "referansBelgeleri":{"eski":"[17]","yeni":"[]"},"gerekce":"Tür"}
                """);
    }

    @ParameterizedTest
    @ValueSource(longs = {2, 3})
    void eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz(long surum) {
        mevcut();
        var p = new Guncelleme("Fren", "NORMAL", null, surum, BUGUN, BAS, SON, 8L, null);
        reddet(CONFLICT, p, KALDIR);
        if (surum == 2) yazilmadi();
        else verify(repo).guncelle(42, 91, KIM, AN, p, null);
        verifyNoInteractions(kaynak);
    }
}
