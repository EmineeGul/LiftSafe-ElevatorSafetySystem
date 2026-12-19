package com.liftsafe.unit.repository;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.repository.BakimRepository;
import com.liftsafe.service.AsansorDosyaServisi.DosyaIcerigi;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDate;
import java.time.OffsetDateTime;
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

    @Test
    void detayPlanKopyasiniVeKayitliSurecVerileriniSecer() {
        repo.detay(42L, BUGUN, 91L);

        verify(db).query(sql.capture(), parametreler.capture(),
                ArgumentMatchers.<DataClassRowMapper<Detay>>argThat(m -> m.getMappedClass() == Detay.class));
        assertThat(parametreler.getValue()).containsAllEntriesOf(KAPSAM).containsEntry("id", 91L);
        assertThat(sql.getValue()).contains("b.sirket_id=:sirket", "x.id=:id",
                "b.sablon_kopyasi->>'ad'", "b.sablon_kopyasi->>'surum'", "b.sablon_kopyasi->'kategoriler'",
                "d.sirket_id=b.sirket_id", "d.bakim_id=b.id", "octet_length(d.icerik)",
                "bakim_islem_gecmisi where sirket_id=:sirket and bakim_id=x.id",
                "islem_turu='BAKIM_PLANLANDI'", "yeni_durum='DEVAM_EDIYOR'", "yeni_durum='TAMAMLANDI'",
                "b.baslama_tarihi baslama", "x.gerceklesme tamamlanma")
                .doesNotContain("bakim_sablonlari", "TEKNIK_KONTROLLER_TAMAMLANDI");
    }

    @Test
    void belgeyiYalnizAyniSirketVeBakimIleEsler() {
        assertTrue(repo.belge(42L, 91L, 17L).isEmpty());
        verify(db).query(sql.capture(), parametreler.capture(), ArgumentMatchers.<RowMapper<DosyaIcerigi>>any());
        assertThat(sql.getValue()).contains("b.id=d.bakim_id", "b.sirket_id=d.sirket_id",
                "b.sirket_id=:sirket", "b.id=:id", "d.id=:belge");
        assertEquals(Map.of("sirket", 42L, "id", 91L, "belge", 17L), parametreler.getValue());
    }

    @Test
    void bakimKapsamDisindaysaGecmisSecenekleriniBileOkumaz() {
        var q = new GecmisSorgu(null, null, null, null, null, null);
        assertTrue(repo.gecmis(42L, 91L, q, 1, 10).isEmpty());
        verify(db).queryForObject(sql.capture(), parametreler.capture(), eq(Boolean.class));
        assertThat(sql.getValue()).contains("bakimlar where sirket_id=:sirket and id=:id");
        assertEquals(Map.of("sirket", 42L, "id", 91L), parametreler.getValue());
        verifyNoMoreInteractions(db);
    }

    @Test
    void gecmisIstanbulGununuVeFiltreleriSayimlaBirlikteUygular() {
        var gun = LocalDate.of(2026, 12, 31);
        var q = new GecmisSorgu(gun, gun, 83L, "BAKIM_PLANLANDI", 9, 25);
        when(db.queryForObject(anyString(), anyMap(), eq(Boolean.class))).thenReturn(true);
        when(db.queryForObject(anyString(), anyMap(), eq(Long.class))).thenReturn(26L);

        var sonuc = repo.gecmis(42L, 91L, q, 9, 25).orElseThrow();

        assertEquals(2, sonuc.sayfaSayisi());
        assertEquals(2, sonuc.sayfa());
        verify(db).queryForObject(sql.capture(), anyMap(), eq(Long.class));
        String kosul = sql.getValue().substring(sql.getValue().indexOf("from bakim_islem_gecmisi"));
        assertThat(kosul).contains("g.sirket_id=:sirket", "g.bakim_id=:id", "k.sirket_id=g.sirket_id",
                "g.islem_tarihi>=:ilk", "g.islem_tarihi<:son", "g.kullanici_id=:kisi", "g.islem_turu=:tur");
        verify(db).query(sql.capture(), anyMap(),
                ArgumentMatchers.<DataClassRowMapper<Secenek>>argThat(m -> Secenek.class.equals(m.getMappedClass())));
        assertThat(sql.getValue()).contains("g.sirket_id=:sirket", "g.bakim_id=:id").doesNotContain(":kisi", ":tur");
        verify(db).queryForList(contains("g.sirket_id=:sirket and g.bakim_id=:id"), anyMap(), eq(String.class));
        verify(db).query(sql.capture(), parametreler.capture(),
                ArgumentMatchers.<DataClassRowMapper<Islem>>argThat(m -> Islem.class.equals(m.getMappedClass())));
        assertThat(sql.getValue()).contains(kosul, "order by g.islem_tarihi desc,g.id desc");
        assertThat(parametreler.getValue()).containsEntry("sirket", 42L).containsEntry("id", 91L)
                .containsEntry("ilk", OffsetDateTime.parse("2026-12-31T00:00:00+03:00"))
                .containsEntry("son", OffsetDateTime.parse("2027-01-01T00:00:00+03:00"))
                .containsEntry("kisi", 83L).containsEntry("tur", q.tur())
                .containsEntry("ofset", 25L).containsEntry("boyut", 25);
    }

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
