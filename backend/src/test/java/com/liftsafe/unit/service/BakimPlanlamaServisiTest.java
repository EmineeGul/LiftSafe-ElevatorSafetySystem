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
import org.springframework.mock.web.MockMultipartFile;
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
    @DisplayName("Düzeltici plan için kullanılan numara atlanır, şablon kopyalanır ve yalnızca plan ile geçmiş yazılır")
    void duzelticiBakimPlanlar(@Mock JdbcTemplate db) {
        var gercek = new BakimPlanlamaServisi(new BakimPlanlamaRepository(db, null), SAAT);
        var p = istek();
        when(db.queryForList(argThat((String sql) -> sql.contains("sirket_id=? and id=? and kayit_durumu='AKTIF'")
                && !sql.contains("uygunluk")), eq(Long.class), eq(42L), eq(7L)))
                .thenReturn(List.of(7L));
        when(db.queryForList(contains("k.sirket_id=? and k.aktif and s.aktif and r.ad='TEKNISYEN'"), eq(Long.class), eq(42L), eq(8L)))
                .thenReturn(List.of(8L));
        var baslangic = p.tarih().atTime(p.baslangic()).atZone(SAAT.getZone()).toOffsetDateTime();
        var bitis = p.tarih().atTime(p.bitis()).atZone(SAAT.getZone()).toOffsetDateTime();
        when(db.queryForList(contains("from arizalar"), eq(Long.class), eq(42L), eq(bitis), eq(baslangic)))
                .thenReturn(List.of());
        when(db.queryForObject(contains("nextval"), eq(Long.class))).thenReturn(11L, 12L);
        when(db.queryForObject(contains("exists"), eq(Boolean.class), eq(42L), eq("BKM-0011"))).thenReturn(true);
        when(db.queryForList(contains("insert into bakimlar"), eq(Long.class), any(Object[].class)))
                .thenReturn(List.of(91L));

        assertEquals(PLAN, gercek.planla(ADMIN, p, List.of()));
        verify(db).queryForList(argThat((String sql) -> sql.contains("from arizalar")
                && sql.contains("sirket_id=?") && sql.contains("durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')")
                && sql.contains("planlanan_mudahale_zamani < ?") && sql.contains("interval '1 minute' > ?")),
                eq(Long.class), eq(42L), eq(bitis), eq(baslangic));

        verify(db).queryForList(argThat((String sql) -> sql.contains("'PLANLANDI'")
                && sql.contains("s.id,to_jsonb(s)") && sql.contains("s.asansor_turu=a.tur")
                && sql.contains("s.ortak") && sql.contains("s.tur=?") && sql.contains("s.id=?")
                && !sql.contains("gercek_") && !sql.contains("sonuc") && !sql.contains("tamamlanma")),
                eq(Long.class), eq(42L), eq(7L), eq("BKM-0012"), eq("Fren"), eq("DUZELTICI"),
                eq("NORMAL"), eq(BUGUN), eq(p.baslangic()), eq(p.bitis()), eq(75L), eq(8L),
                eq("Kontrol"), eq(KIM), eq(ID), eq(42L), eq(7L), eq("DUZELTICI"), eq(9L));
        verify(db).update(contains("'BAKIM_PLANLANDI'"), eq(42L), eq(91L), eq(KIM));
        verify(db, never()).update(contains("asansorler"), any(Object[].class));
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

    @ParameterizedTest
    @ValueSource(strings = {"asansor", "personel"})
    @DisplayName("Şirketin aktif asansörü veya yetkili teknisyeni bulunamazsa plan yazılmaz")
    void erisilemeyenKaynagiReddeder(String alan) {
        when(repo.asansorVar(42, 7, true)).thenReturn(alan.equals("personel"));
        if (alan.equals("personel")) when(repo.teknisyenVar(42, 8, true)).thenReturn(false);
        reddet(istek(), List.of(), alan);
        yazilmadi();
    }

    private void reddet(Istek p, List<MultipartFile> belgeler, String alan) {
        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(ADMIN, p, belgeler));
        assertEquals(BAD_REQUEST, hata.getDurum());
        assertEquals(Set.of(alan), hata.getAlanlar().keySet());
    }

    @ParameterizedTest
    @CsvSource({"-1,12:00,13:00,tarih", "0,09:59,11:00,baslangic", "0,11:00,10:59,bitis",
            "0,11:00,11:00,bitis", "1,23:50,00:10,bitis"})
    @DisplayName("Geçmiş veya aynı gün içinde ilerlemeyen aralık reddedilir")
    void zamaniDogrular(int gun, String bas, String son, String alan) {
        kaynaklariAc(true);
        reddet(istek(gun, bas, son, 0), List.of(), alan);
        yazilmadi();
    }

    @ParameterizedTest
    @CsvSource({"7,20,09:30,10:01,asansor", "20,8,11:14,12:00,personel",
            "7,20,09:00,12:00,asansor", "20,8,10:15,11:00,personel", "7,20,,,asansor"})
    @DisplayName("Kısmi, tam ve saatsiz çakışmalarda ilgili kaynak için 409 döner")
    void cakismayiReddeder(long asansor, Long personel, LocalTime bas, LocalTime son, String alan) {
        kaynaklariAc(true);
        when(repo.gorevler(42, BUGUN)).thenReturn(List.of(new Gorev(asansor, personel, bas, son)));

        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(ADMIN, istek(), List.of()));
        assertEquals(CONFLICT, hata.getDurum());
        assertEquals(Set.of(alan), hata.getAlanlar().keySet());
        yazilmadi();
    }

    @Test
    @DisplayName("Bitişik görevler programda görünür ve seçilen kaynakları engellemez")
    void bitisikGorevleriAyirir() {
        kaynaklariAc(false);
        var p = istek();
        var once = new Gorev(7, 8L, LocalTime.of(9, 0), p.baslangic());
        var sonra = new Gorev(7, 8L, p.bitis(), LocalTime.NOON);
        when(repo.gorevler(42, BUGUN)).thenReturn(List.of(once, sonra, new Gorev(3, 4L, null, null)));

        var sonuc = servis.musaitlik(ADMIN, new Aralik(7L, BUGUN, p.baslangic(), p.bitis(), 8L));
        assertFalse(sonuc.asansorDolu());
        assertEquals(Set.of(4L), sonuc.doluPersonel());
        assertEquals(List.of(once, sonra), sonuc.gorevler());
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

    @Test
    @DisplayName("Uyumlu ve erişilebilir şablon bulunmazsa geçmiş yazılmaz")
    void sablonGerekir() {
        kaynaklariAc(true);
        when(repo.kaydet(42, KIM, istek(), 75)).thenReturn(Optional.empty());
        reddet(istek(), List.of(), "sablon");
        verify(repo, never()).gecmis(anyLong(), anyLong(), anyLong());
    }

    @Test
    @DisplayName("Önceki rapor yeni bakımın referans belgesi olarak geçmişten önce kaydedilir")
    void belgeyiBaglar() {
        kaynaklariAc(true);
        var p = istek(1, "13:59", "14:00", 1);
        var veri = "%PDF-1.4\n%%EOF".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        var belge = new MockMultipartFile("belge", "rapor.pdf", "application/pdf", veri);
        when(repo.kaydet(42, KIM, p, 1)).thenReturn(Optional.of(new Yanit(91, PLAN.numara(), "Fren", p.tarih(), Durum.PLANLANDI)));

        servis.planla(ADMIN, p, List.of(belge));
        var sira = inOrder(repo);
        sira.verify(repo).belge(42, 91, Kategori.OncekiRapor, "rapor.pdf", "application/pdf", veri);
        sira.verify(repo).gecmis(42, 91, KIM);
    }

    @Test
    @DisplayName("Geçersiz belge başarı geçmişini engeller")
    void gecersizBelgeyiReddeder() {
        kaynaklariAc(true);
        var p = istek(0, "10:00", "11:15", 1);
        when(repo.kaydet(42, KIM, p, 75)).thenReturn(Optional.of(PLAN));
        var belge = new MockMultipartFile("belge", "rapor.pdf", "application/pdf", new byte[]{1});
        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(ADMIN, p, List.of(belge)));
        assertEquals(UNSUPPORTED_MEDIA_TYPE, hata.getDurum());
        assertEquals(Set.of("belgeler"), hata.getAlanlar().keySet());
        verify(repo, never()).belge(anyLong(), anyLong(), any(), any(), any(), any());
        verify(repo, never()).gecmis(anyLong(), anyLong(), anyLong());
    }

    @ParameterizedTest
    @CsvSource({"6,6,1", "1,0,1", "1,1,10485761", "2,2,5242881"})
    @DisplayName("Adet, kategori veya boyut sınırı aşılırsa kayıt başlamaz")
    void belgeSinirlariniUygular(int adet, int kategori, long boyut) {
        kaynaklariAc(true);
        var belge = mock(MultipartFile.class);
        if (adet == kategori && adet <= 5) when(belge.getSize()).thenReturn(boyut);
        reddet(istek(0, "10:00", "11:15", kategori), Collections.nCopies(adet, belge), "belgeler");
        yazilmadi();
    }

    @Test
    @DisplayName("İlk görev şirket ve asansörün açık planları arasından istenir")
    void ilkAcikGoreviSorgular(@Mock JdbcTemplate db) {
        var gercek = new BakimPlanlamaServisi(new BakimPlanlamaRepository(db, null), SAAT);
        when(db.queryForObject(argThat((String sql) -> sql.contains("min(planlanan_tarih)")
                && sql.contains("sirket_id=? and asansor_id=?")
                && sql.contains("bakim_durumu in ('PLANLANDI','DEVAM_EDIYOR')")),
                eq(LocalDate.class), eq(42L), eq(7L))).thenReturn(BUGUN);
        assertEquals(BUGUN, gercek.ilkGorev(ADMIN, 7).get("tarih"));
    }
}
