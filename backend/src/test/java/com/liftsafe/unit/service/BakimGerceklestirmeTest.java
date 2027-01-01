package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.BakimBulgu;
import com.liftsafe.entity.BakimTaslak;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.*;
import com.liftsafe.service.*;
import com.liftsafe.service.BakimTamamlamaServisi.Onay;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.*;
import java.util.*;

import static com.liftsafe.dto.Bakim.Durum.*;
import static com.liftsafe.dto.Bakim.Sonuc.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

class BakimGerceklestirmeTest {
    private final OffsetDateTime an = OffsetDateTime.parse("2026-12-20T22:15:00Z");
    private final Clock saat = Clock.fixed(an.toInstant(), ZoneOffset.UTC);
    private final OturumBilgisi teknisyen = kisi(1, 2, "TEKNISYEN");
    private final BakimRepository repo = mock(BakimRepository.class);
    private final BakimBulguRepository bulgular = mock(BakimBulguRepository.class);
    private final BakimTaslakRepository taslaklar = mock(BakimTaslakRepository.class);
    private final JdbcTemplate db = mock(JdbcTemplate.class);
    private final BakimServisi bakim = new BakimServisi(repo, saat);
    private final BakimBulguServisi bulgu = new BakimBulguServisi(bakim, repo, bulgular, saat, new ObjectMapper());
    private final BakimKanitServisi kanit = new BakimKanitServisi(db, bakim, repo, saat);
    private final BakimTaslakServisi taslak = new BakimTaslakServisi(bakim, repo, taslaklar, bulgular, new ObjectMapper(), saat);
    private final BakimTamamlamaServisi bitir = new BakimTamamlamaServisi(bakim, taslak, repo, bulgular, db, saat);

    private static OturumBilgisi kisi(long sirket, long id, String rol) {
        return new OturumBilgisi(id, "Ali", "Can", "a@example.invalid", List.of(rol),
                new OturumBilgisi.SirketBilgisi(sirket, "Firma"));
    }

    private void gorev(Durum durum) {
        when(repo.gorevDurumu(eq(1L), eq(2L), eq(3L), anyBoolean())).thenReturn(Optional.of(durum));
    }

    private void reddet(HttpStatus beklenen, Executable islem) {
        assertEquals(beklenen, assertThrows(AsansorApiException.class, islem).getDurum());
    }

    private KontrolMaddesi madde(String sonuc, String metin, boolean izin, String kanitTuru) {
        return new KontrolMaddesi(4, 1, 1, "Kabin", "Kapı", izin, sonuc, metin, 5, an, "Ali Can",
                !kanitTuru.isEmpty(), kanitTuru.equals("foto"), kanitTuru.equals("pdf"), 0, 0);
    }

    @Test
    void atananTeknisyenBirKezBaslatir() {
        gorev(PLANLANDI);
        var detay = mock(Detay.class);
        when(repo.detay(1, an.toLocalDate(), 3)).thenReturn(Optional.of(detay));
        doAnswer(i -> {
            when(detay.baslamaIslemi()).thenReturn(i.getArgument(3, OffsetDateTime.class));
            gorev(DEVAM_EDIYOR);
            return null;
        }).when(repo).baslat(eq(1L), eq(2L), eq(3L), any());
        assertEquals(an, bakim.baslat(teknisyen, 3).baslamaIslemi());
        var sonra = new BakimServisi(repo, Clock.offset(saat, Duration.ofMinutes(10)));
        assertEquals(an, sonra.baslat(teknisyen, 3).baslamaIslemi());
        verify(repo).baslat(anyLong(), anyLong(), anyLong(), any());
    }

    @Test
    void rolAtamaVeSirketSiniriniKorur() {
        gorev(PLANLANDI);
        reddet(FORBIDDEN, () -> bakim.baslat(kisi(1, 2, "SIRKET_ADMIN"), 3));
        reddet(NOT_FOUND, () -> bakim.baslat(kisi(1, 9, "TEKNISYEN"), 3));
        var yabanci = kisi(9, 2, "TEKNISYEN");
        reddet(NOT_FOUND, () -> bakim.baslat(yabanci, 3));
        reddet(NOT_FOUND, () -> kanit.icerik(yabanci, 3, 7));
        verifyNoInteractions(db);
        verify(repo, never()).baslat(anyLong(), anyLong(), anyLong(), any());
    }

    @Test
    void kontroluKaydederVeEskiSurumuReddeder() {
        gorev(DEVAM_EDIYOR);
        var sonuc = KontrolSonucu.UYGUN;
        var istek = new Degerlendirme(sonuc.name(), null, 4L);
        var kayit = madde(sonuc.name(), null, true, "");
        when(repo.maddeler(1, 3, 4L)).thenReturn(List.of(kayit));
        when(repo.degerlendir(1, 3, 4, 2, an, sonuc, null, 4L)).thenReturn(true, false);
        assertEquals(kayit, bakim.degerlendir(teknisyen, 3, 4, istek));
        reddet(CONFLICT, () -> bakim.degerlendir(teknisyen, 3, 4, istek));
    }

    @Test
    void tamamlanmisBakimdaKontrolVeKanitDegismez() {
        gorev(TAMAMLANDI);
        reddet(CONFLICT, () -> bakim.degerlendir(teknisyen, 3, 4, new Degerlendirme("UYGUN", null, 5L)));
        reddet(CONFLICT, () -> kanit.kaldir(teknisyen, 3, 7));
        reddet(CONFLICT, () -> kanit.yukle(teknisyen, 3, 4, new MockMultipartFile("dosya", new byte[0]), ""));
        verifyNoInteractions(db);
    }

    private void liste(KontrolMaddesi madde, String oncelik) {
        gorev(DEVAM_EDIYOR);
        when(repo.maddeler(1, 3, null)).thenReturn(List.of(madde));
        if (oncelik != null) {
            var b = new BakimBulgu(1, 3, 4, 2, an, "Kilit", "Bozuk", oncelik);
            when(bulgular.findBySirketIdAndBakimId(1, 3)).thenReturn(List.of(b));
        }
    }

    private BakimTamamlamaServisi.Ozet ozet(KontrolMaddesi m, String oncelik, String genel) {
        liste(m, oncelik);
        var t = new BakimTaslak(1, 3);
        ReflectionTestUtils.setField(t, "id", 6L);
        t.duzenle(2, an, "Yağlama", genel, "");
        when(taslaklar.findBySirketIdAndBakimId(1, 3)).thenReturn(Optional.of(t));
        var detay = mock(Detay.class);
        when(detay.asansorId()).thenReturn(8L);
        when(detay.baslama()).thenReturn(an.toLocalDate());
        when(detay.baslamaIslemi()).thenReturn(an.minusSeconds(3721));
        when(repo.detay(1, an.toLocalDate(), 3)).thenReturn(Optional.of(detay));
        when(db.queryForObject(anyString(), eq(String.class), eq(1L), eq(3L))).thenReturn("3:2:1");
        when(db.queryForObject(anyString(), eq(Integer.class), eq(1L), eq(3L))).thenReturn(1);
        return bitir.denetle(teknisyen, 3);
    }

    @Test
    void onayGuncelSurumVeOnerilenSonucGerekir() {
        var o = ozet(madde("UYGUN", null, false, ""), null, "Tam");
        assertTrue(o.eksikler().isEmpty());
        var sonuc = o.oneri().sonuc();
        reddet(BAD_REQUEST, () -> bitir.tamamla(teknisyen, 3, new Onay(false, o.version(), sonuc)));
        reddet(CONFLICT, () -> bitir.tamamla(teknisyen, 3, new Onay(true, "eski", sonuc)));
        reddet(CONFLICT, () -> bitir.tamamla(teknisyen, 3, new Onay(true, o.version(), DUZELTICI_ISLEM_GEREKLI)));
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void acikBulguylaBirKezTamamlarVeIstanbulTarihiniKullanir() {
        var o = ozet(madde("UYGUN_DEGIL", "Bozuk", false, ""), "NORMAL", "Parça gerekli");
        assertTrue(o.eksikler().isEmpty());
        var istek = new Onay(true, o.version(), DUZELTICI_ISLEM_GEREKLI);
        var bitis = OffsetDateTime.parse("2026-12-21T01:15:00+03:00");
        var gun = bitis.toLocalDate();
        when(db.update(contains("update bakimlar"), eq(gun), eq(istek.sonuc().name()), eq(bitis),
                eq(2L), eq(1L), eq(3L), eq(2L))).thenReturn(1);
        when(db.update(contains("update asansorler set son_bakim=?, sonraki_bakim="),
                eq(gun), eq(gun), eq(gun), eq(2L), eq(bitis), eq(1L), eq(8L))).thenReturn(1);
        var yanit = bitir.tamamla(teknisyen, 3, istek);
        assertEquals(new BakimTamamlamaServisi.Bitis(3, TAMAMLANDI, istek.sonuc(), bitis, 3721), yanit);
        gorev(TAMAMLANDI);
        reddet(CONFLICT, () -> bitir.tamamla(teknisyen, 3, istek));

        var yazilar = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(db, times(3)).update(yazilar.capture(), any(Object[].class));
        var komutlar = yazilar.getAllValues();
        assertTrue(komutlar.get(0).contains("bakim_durumu='TAMAMLANDI'"));
        assertTrue(komutlar.get(2).contains("BAKIM_TAMAMLANDI"));
        assertFalse(String.join(" ", komutlar).matches("(?is).*(ariza|bulgu|uygunluk|kullanim).*"));
        verify(bulgular, never()).save(any());
    }
}

