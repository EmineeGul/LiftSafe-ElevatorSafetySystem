package com.liftsafe.unit.repository;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.repository.BakimRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BakimRepositoryTest {
    static final LocalDate BUGUN = LocalDate.of(2026, 1, 17);
    static final Map<String, Object> KAPSAM = Map.of("sirket", 42L, "bugun", BUGUN);
    @Mock NamedParameterJdbcTemplate db;
    @InjectMocks BakimRepository repo;
    @Captor ArgumentCaptor<String> sql;
    @Captor ArgumentCaptor<Map<String, Object>> parametreler;

    // Üretilen parametre adının sıra numarasına bağımlı olmadan bağlanan değeri denetle.
    void filtre(String kosul, Object beklenen) {
        var eslesme = Pattern.compile(Pattern.quote(kosul) + " :(\\w+)").matcher(sql.getValue());
        assertTrue(eslesme.find(), kosul);
        assertEquals(beklenen, parametreler.getValue().get(eslesme.group(1)));
    }

    @Test
    @DisplayName("Sayım ve liste aynı birleşik filtreleri kullanır, kısmi son sayfa sayılır")
    void filtreleriVeSayfalariHesaplar() {
        var ilk = BUGUN.minusDays(2);
        var q = new Sorgu("  A%_  ", 91L, Tur.PERIYODIK, Durum.GECIKTI, 83L,
                Oncelik.YUKSEK, ilk, BUGUN, 3, 25, Sira.tarih, Yon.ASC);
        when(db.queryForObject(anyString(), anyMap(), eq(Long.class))).thenReturn(51L);

        var liste = repo.liste(42L, BUGUN, q, 3, 25);

        assertEquals(3, liste.sayfaSayisi());
        assertEquals(3, liste.sayfa());
        assertEquals(25, liste.sayfaBoyutu());
        assertEquals(51L, liste.toplam());
        verify(db).queryForObject(sql.capture(), parametreler.capture(), eq(Long.class));
        String sayim = sql.getValue();
        var sayimDegerleri = parametreler.getValue();
        verify(db).query(sql.capture(), parametreler.capture(), ArgumentMatchers.<DataClassRowMapper<Satir>>any());
        assertThat(sql.getValue()).contains(sayim.replace("count(*)", "*"),
                "b.sirket_id=:sirket", "lower(:ara)", "order by tarih asc, id desc").doesNotContain("A%_");
        assertThat(parametreler.getValue()).containsAllEntriesOf(KAPSAM).containsAllEntriesOf(sayimDegerleri)
                .containsEntry("ara", "A%_").containsEntry("ofset", 50L).containsEntry("limit", 25);
        filtre("asansor_id =", 91L);
        filtre("sorumlu_personel_id =", 83L);
        filtre("tur =", "PERIYODIK");
        filtre("durum =", "GECIKTI");
        filtre("oncelik =", "YUKSEK");
        filtre("tarih >=", ilk);
        filtre("tarih <=", BUGUN);
    }

    @Test
    @DisplayName("Boş arama filtre eklemez, boş listede sayfa sayısı sıfırdır")
    void bosListeyiOlusturur() {
        var q = new Sorgu("  ", null, null, null, null, null, null, null, null, null, null, null);
        when(db.queryForObject(anyString(), anyMap(), eq(Long.class))).thenReturn(0L);

        var liste = repo.liste(42L, BUGUN, q, 1, 10);

        assertEquals(new Liste(List.of(), 0, 0, 1, 10), liste);
        verify(db).query(contains("order by numara desc, id desc"), parametreler.capture(), ArgumentMatchers.<DataClassRowMapper<Satir>>any());
        assertThat(parametreler.getValue()).doesNotContainKey("ara").containsEntry("ofset", 0L);
    }

    @Test
    @DisplayName("Özet durumları bir kez toplar ve yalnız geciken gruptan farklı asansör sayısını alır")
    void durumlariToplar() {
        // Aynı asansörün birden çok geciken işi olabilir.
        when(db.queryForList(anyString(), eq(KAPSAM))).thenReturn(List.of(
                grup("PLANLANDI", 2, 2), grup("GECIKTI", 5, 3), grup("DEVAM_EDIYOR", 4, 4),
                grup("TAMAMLANDI", 7, 6), grup("IPTAL_EDILDI", 1, 1)));

        var ozet = repo.ozet(42L, BUGUN);

        assertEquals(3L, ozet.gecikenAsansor());
        assertEquals(Map.of("PLANLANDI", 2L, "GECIKTI", 5L, "DEVAM_EDIYOR", 4L,
                "TAMAMLANDI", 7L, "IPTAL_EDILDI", 1L, "toplam", 19L), ozet.sayilar());
    }

    static Map<String, Object> grup(String durum, long adet, long farkli) {
        return Map.of("durum", durum, "adet", adet, "farkli", farkli);
    }

    @Test
    @DisplayName("Kayıt yoksa eksik gruplar dahil bütün sayaçlar sıfırdır")
    void bosOzetiTamamlar() {
        var ozet = repo.ozet(42L, BUGUN);
        assertEquals(0L, ozet.gecikenAsansor());
        assertEquals(Map.of("PLANLANDI", 0L, "GECIKTI", 0L, "DEVAM_EDIYOR", 0L,
                "TAMAMLANDI", 0L, "IPTAL_EDILDI", 0L, "toplam", 0L), ozet.sayilar());
    }

    @Test
    @DisplayName("Ocak ayındaki altı aylık pencere önceki yılın ağustos başından başlar")
    void yilGecisindeIlkAyiBulur() {
        repo.performans(42L, BUGUN);
        verify(db).query(anyString(), parametreler.capture(), ArgumentMatchers.<DataClassRowMapper<Ay>>any());
        assertThat(parametreler.getValue()).containsAllEntriesOf(KAPSAM)
                .containsEntry("ilk", LocalDate.of(2025, 8, 1));
    }

    @Test
    @DisplayName("Arşiv ve pasif etiketli seçenekler doğru gruplara ve sorgu gününe bağlanır")
    void gecmisSecenekleriniAyirir() {
        var asansor = new Secenek(91L, "A · Merkez (Arşiv)");
        var personel = new Secenek(83L, "Ada Test (Pasif)");
        when(db.query(contains("from asansorler"), eq(KAPSAM), ArgumentMatchers.<DataClassRowMapper<Secenek>>any()))
                .thenReturn(List.of(asansor));
        when(db.query(contains("from kullanicilar"), eq(KAPSAM), ArgumentMatchers.<DataClassRowMapper<Secenek>>any()))
                .thenReturn(List.of(personel));

        var sonuc = repo.secenekler(42L, BUGUN);

        assertEquals(new Secenekler(List.of(asansor), List.of(personel), BUGUN), sonuc);
    }
}
