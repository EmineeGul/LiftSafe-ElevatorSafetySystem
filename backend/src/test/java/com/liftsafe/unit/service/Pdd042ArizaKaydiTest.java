package com.liftsafe.unit.service;

import com.liftsafe.dto.ArizaKaydi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaKayitRepository;
import com.liftsafe.repository.ArizaRepository;
import com.liftsafe.repository.BakimPlanlamaRepository;
import com.liftsafe.service.ArizaDosyaServisi;
import com.liftsafe.service.ArizaKayitServisi;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.liftsafe.entity.ArizaOnceligi.*;
import static com.liftsafe.entity.BildirilenGuvenlikRiski.RISK_BILDIRILDI;
import static com.liftsafe.unit.service.ArsivTestVerisi.AN;
import static com.liftsafe.unit.service.ArsivTestVerisi.ID;
import static com.liftsafe.unit.service.ArsivTestVerisi.KIM;
import static com.liftsafe.unit.service.ArsivTestVerisi.SAAT;
import static com.liftsafe.unit.service.ArsivTestVerisi.SIRKET;
import static com.liftsafe.unit.service.ArsivTestVerisi.yonetici;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class Pdd042ArizaKaydiTest {
    private static final OturumBilgisi ADMIN = yonetici(SIRKET);
    private static final OffsetDateTime PLAN = AN.plusHours(2);
    private static final long TEKNISYEN = 51L;

    @Mock ArizaKayitRepository kayit;
    @Mock BakimPlanlamaRepository plan;
    @Mock ArizaRepository liste;
    @Mock ArizaDosyaServisi belgeler;
    @Mock JdbcTemplate db;
    private ArizaKayitServisi servis;

    @BeforeEach
    void hazirla() {
        servis = new ArizaKayitServisi(kayit, plan, liste, SAAT, belgeler);
    }

    private Istek istek(ArizaOnceligi oncelik, String gerekce, OffsetDateTime tespit,
                        Long personel, OffsetDateTime zaman, Integer dakika, Long bakim) {
        return new Istek(UUID.randomUUID(), ID, " Kapı ", "Kapanmıyor", ArizaTuru.KAPI_VE_KABIN_SISTEMLERI,
                oncelik, "Telefon", tespit, null, null, null, gerekce, null, RISK_BILDIRILDI,
                null, null, true, null, null, null, null, null, null, personel, zaman, dakika, null, bakim);
    }

    private Istek normal() {
        return istek(NORMAL, null, AN.minusHours(1), null, null, null, null);
    }

    private static AsansorApiException reddet(HttpStatus durum, Executable islem) {
        var hata = assertThrows(AsansorApiException.class, islem);
        assertEquals(durum, hata.getDurum());
        return hata;
    }

    private void yazilmadi() {
        verify(kayit, never()).kaydet(any());
        verifyNoInteractions(belgeler);
    }

    @Test
    void zorunluAlanlarVePersonelsizBildirim() {
        try (var fabrika = Validation.buildDefaultValidatorFactory()) {
            var dogrula = fabrika.getValidator();
            var bos = new Istek(null, null, " ", "\t", null, null, "", null,
                    null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null);
            assertEquals(Set.of("istekId", "asansorId", "baslik", "aciklama", "arizaTuru",
                    "oncelik", "bildirimKaynagi", "tespitZamani"), dogrula.validate(bos).stream()
                    .map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet()));
            assertTrue(dogrula.validate(normal()).isEmpty());
        }
    }

    @Test
    void atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz() {
        var p = istek(KRITIK, " Mahsur kalma ", AN.minusMinutes(30), TEKNISYEN, PLAN, 45, null);
        when(plan.asansorVar(SIRKET, ID, true)).thenReturn(true);
        when(plan.teknisyenVar(SIRKET, TEKNISYEN, true)).thenReturn(true);
        when(kayit.aktifGorevler(SIRKET, TEKNISYEN)).thenReturn(List.of(
                new Gorev("BAKIM", 11, "B1", "PLANLANDI", PLAN.minusHours(1), PLAN),
                new Gorev("ARIZA", 12, "A1", "MUDAHALE_BEKLIYOR", PLAN.plusMinutes(45), PLAN.plusHours(1))));
        when(kayit.kaydet(any())).thenReturn(new Yanit(89, "A2", ArizaDurumu.MUDAHALE_BEKLIYOR, AN));

        servis.olustur(ADMIN, p);

        var yakala = ArgumentCaptor.forClass(Ariza.class);
        verify(kayit).kaydet(yakala.capture());
        var a = yakala.getValue();
        assertEquals(SIRKET, a.getSirketId());
        assertEquals(KIM, a.getOlusturanKullaniciId());
        assertEquals(ID, a.getAsansorId());
        assertEquals(ArizaDurumu.MUDAHALE_BEKLIYOR, a.getDurum());
        assertEquals(TEKNISYEN, a.getSorumluPersonelId());
        assertEquals(PLAN, a.getPlanlananMudahaleZamani());
        assertNull(a.getMudahaleBaslangici());
        assertEquals(p.tespitZamani(), a.getTespitZamani());
        assertEquals(RISK_BILDIRILDI, a.getBildirilenGuvenlikRiski());
        assertEquals("Mahsur kalma", a.getOncelikGerekcesi());
        verify(plan).asansorVar(SIRKET, ID, true);
        verify(plan).teknisyenVar(SIRKET, TEKNISYEN, true);
        verify(kayit).onceki(SIRKET, KIM, a.getArizaNumarasi());
        verify(kayit).aktifGorevler(SIRKET, TEKNISYEN);
        verifyNoMoreInteractions(plan, kayit);
        verifyNoInteractions(liste);
    }

    @Test
    void teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz() {
        var o = new OturumBilgisi(TEKNISYEN, "Ali", "Test", "ali@example.invalid",
                List.of("TEKNISYEN"), ADMIN.sirket());
        var dosya = new ArizaDosyaServisi(db);
        reddet(FORBIDDEN, () -> servis.olustur(o, normal()));
        reddet(FORBIDDEN, () -> dosya.liste(o, 89));
        reddet(FORBIDDEN, () -> dosya.icerik(o, 89, 12));
        verifyNoInteractions(db, kayit, plan, liste, belgeler);
    }

    @Test
    void arsivlenmisAsansorAktifKayitSorgusundanDonmezseYazilmaz() {
        var kontrol = new BakimPlanlamaRepository(db, null);
        var arsivKontrolu = new ArizaKayitServisi(kayit, kontrol, liste, SAAT, belgeler);
        var hata = reddet(BAD_REQUEST, () -> arsivKontrolu.olustur(ADMIN, normal()));
        assertEquals(Set.of("asansorId"), hata.getAlanlar().keySet());
        verify(db).queryForList(argThat((String sql) -> sql.contains("sirket_id=? and id=?")
                && sql.contains("kayit_durumu='AKTIF'") && sql.contains("for update")),
                eq(Long.class), eq(SIRKET), eq(ID));
        yazilmadi();
    }

    @Test
    void bakimOturumSirketiVeSecilenAsansorlaEslesmeli() {
        when(plan.asansorVar(SIRKET, ID, true)).thenReturn(true);
        var p = istek(NORMAL, null, AN, null, null, null, 98L);
        var hata = reddet(BAD_REQUEST, () -> servis.olustur(ADMIN, p));
        verify(kayit).bakimVar(SIRKET, ID, 98L);
        assertEquals(Set.of("bakimId"), hata.getAlanlar().keySet());
        yazilmadi();
    }

    @ParameterizedTest
    @EnumSource(value=ArizaOnceligi.class, names={"YUKSEK","KRITIK"})
    void bosGerekceReddedilir(ArizaOnceligi oncelik) {
        var p = istek(oncelik, "  ", AN, null, null, null, null);
        var hata = reddet(BAD_REQUEST, () -> servis.olustur(ADMIN, p));
        assertEquals(Set.of("oncelikGerekcesi"), hata.getAlanlar().keySet());
        yazilmadi();
    }

    @Test
    void gelecektekiTespitVeGecmisPlanReddedilir() {
        var gelecek = istek(NORMAL, null, AN.plusSeconds(1), null, null, null, null);
        var gecmis = istek(NORMAL, null, AN.minusHours(1), null, AN.minusSeconds(1), 30, null);
        when(plan.asansorVar(SIRKET, ID, true)).thenReturn(true);
        assertEquals(Set.of("tespitZamani"), reddet(BAD_REQUEST,
                () -> servis.olustur(ADMIN, gelecek)).getAlanlar().keySet());
        assertEquals(Set.of("planlananMudahaleZamani"), reddet(BAD_REQUEST,
                () -> servis.olustur(ADMIN, gecmis)).getAlanlar().keySet());
        yazilmadi();
    }

    @ParameterizedTest
    @CsvSource({"BAKIM,PLANLANDI,-20,1", "ARIZA,MUDAHALE_BEKLIYOR,29,60"})
    void birDakikalikCakismaBileKaydiEngeller(String tur, String durum, int bas, int son) {
        var p = istek(NORMAL, null, AN, TEKNISYEN, PLAN, 30, null);
        when(plan.asansorVar(SIRKET, ID, true)).thenReturn(true);
        when(plan.teknisyenVar(SIRKET, TEKNISYEN, true)).thenReturn(true);
        when(kayit.aktifGorevler(SIRKET, TEKNISYEN)).thenReturn(List.of(
                new Gorev(tur, 12, "G1", durum, PLAN.plusMinutes(bas), PLAN.plusMinutes(son))));
        reddet(CONFLICT, () -> servis.olustur(ADMIN, p));
        yazilmadi();
    }

    @Test
    void ayniIstekteKayitVeBelgelerTekrarYazilmaz() {
        var p = normal();
        var ek = new MockMultipartFile("dosyalar", "a.png", "image/png", new byte[]{1});
        var yanit = new Yanit(89, "A1", ArizaDurumu.MUDAHALE_BEKLIYOR, AN);
        when(plan.asansorVar(SIRKET, ID, true)).thenReturn(true);
        when(kayit.kaydet(any())).thenReturn(yanit);
        servis.olustur(ADMIN, p, List.of(ek), List.of("Kabin"));
        var ilk = ArgumentCaptor.forClass(Ariza.class);
        verify(kayit).kaydet(ilk.capture());
        var numara = ilk.getValue().getArizaNumarasi();
        assertNull(ilk.getValue().getSorumluPersonelId());
        assertFalse(numara.isBlank());
        when(kayit.onceki(SIRKET, KIM, numara)).thenReturn(Optional.of(yanit));

        servis.olustur(ADMIN, p, List.of(ek), List.of("Kabin"));
        verify(kayit, times(2)).onceki(SIRKET, KIM, numara);
        verify(kayit, times(1)).kaydet(any());
        verify(belgeler).ekle(SIRKET, 89, KIM, List.of(ek), List.of("Kabin"));
        verifyNoMoreInteractions(belgeler);
    }

    @Test
    void onMbUstuDosyaOkunmadanReddedilir(@Mock MultipartFile ek) throws Exception {
        when(ek.getSize()).thenReturn(10L * 1024 * 1024 + 1);
        var dosya = new ArizaDosyaServisi(db);
        reddet(BAD_REQUEST, () -> dosya.ekle(SIRKET, 89, KIM, List.of(ek), List.of()));
        verify(ek, never()).getBytes();
        verifyNoInteractions(db);
    }

    @Test
    void pngIcerigiFarkliMimeIleBildirilemez() {
        byte[] png = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=");
        var ek = new MockMultipartFile("dosyalar", "kabin.png", "application/pdf", png);
        var dosya = new ArizaDosyaServisi(db);
        reddet(UNSUPPORTED_MEDIA_TYPE, () -> dosya.ekle(SIRKET, 89, KIM, List.of(ek), List.of()));
        verifyNoInteractions(db);
    }

    @Test
    void belgeIcerigiSirketArizaVeDosyaKapsamindaAranir() {
        var dosya = new ArizaDosyaServisi(db);
        reddet(NOT_FOUND, () -> dosya.icerik(ADMIN, 89, 12));
        verify(db).query(argThat((String sql) -> sql.contains("sirket_id=? and ariza_id=?")
                && sql.contains("and id=?")), any(RowMapper.class), eq(SIRKET), eq(89L), eq(12L));
    }
}
