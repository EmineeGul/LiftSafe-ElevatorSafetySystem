package com.liftsafe.unit.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.OturumZamanlari;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.ProfilServisi;
import com.liftsafe.service.ProfilServisi.*;
import jakarta.validation.Validation;
import java.sql.ResultSet;
import java.time.*;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

class ProfilServisiTest {
    private final JdbcTemplate db = mock(JdbcTemplate.class);
    private final ProfilServisi servis = new ProfilServisi(db);
    private final OturumBilgisi hesap = new OturumBilgisi(7L, "Ada", "Test", "a@example.org",
            List.of("TEKNISYEN"), new OturumBilgisi.SirketBilgisi(9L, "Şirket"));

    private Tercihler tercihler(int boyut, boolean ariza, boolean bulgu) {
        return new Tercihler("tr","Europe/Istanbul","GG.AA.YYYY","24","ana-sayfa",boyut,
                false,false,false,ariza,false,bulgu,false,false);
    }

    private Degisiklik istek(Tercihler t) {
        return new Degisiklik(" Ada ", " Test ", "a@example.org", "+90 555 111 22 33", " ", " Teknik ", t);
    }

    @Test
    void kayittaKritikTercihlerKorunurVeGuncelProfilDonderilir() {
        var t = tercihler(50,true,true);
        var profil = new Profil("Ada","Test","a@example.org","+90 555 111 22 33",null,
                "Teknik",null,null,t,true,null,List.of(),java.util.Set.of());
        when(db.update(anyString(),any(Object[].class))).thenReturn(1);
        when(db.query(contains("FROM kullanicilar"), org.mockito.ArgumentMatchers.<RowMapper<Profil>>any(),
                eq(7L),eq(9L))).thenReturn(List.of(profil));
        assertEquals(profil,servis.kaydet(hesap,istek(t)));
        verify(db).update(contains("WHERE id=? AND sirket_id IS NOT DISTINCT FROM ? AND aktif"),
                eq("tr"),eq("Europe/Istanbul"),eq("GG.AA.YYYY"),eq("24"),eq("ana-sayfa"),eq(50),
                eq(false),eq(false),eq(false),eq(true),eq(false),eq(true),eq(false),eq(false),eq(7L),eq(9L));
    }

    @Test
    void istegeBagliBildirimlerKapatilabilirAmaIkiKritikBildirimZorunludur() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertTrue(validator.validate(istek(tercihler(10,true,true))).isEmpty());
            var ihlaller = validator.validate(istek(tercihler(10,false,false)));
            assertEquals(Set.of("tercihler.kritikAriza", "tercihler.kritikBulgu"),
                    ihlaller.stream().map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet()));
        }
    }

    @Test
    void kontrolKarakteriGecersizEpostaVeKisaTelefonReddedilir() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var d = new Degisiklik("Ada\nTest","Test","eksik@", "123456", null,null,null);
            assertEquals(Set.of("ad","eposta","telefon"), factory.getValidator().validate(d).stream()
                    .map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet()));
        }
    }

    @Test
    void desteklenmeyenBoyutKisiselBilgilerYazilmadanReddedilir() {
        assertEquals(BAD_REQUEST, assertThrows(AsansorApiException.class,
                () -> servis.kaydet(hesap, istek(tercihler(25,true,true)))).getDurum());
        verifyNoInteractions(db);
    }

    @Test
    void hesapSirkettenAyrilmissaTercihlerYazilmaz() {
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.kaydet(hesap, istek(tercihler(10,true,true))));
        assertEquals(NOT_FOUND, hata.getDurum());
        verify(db).update(contains("WHERE id=? AND sirket_id IS NOT DISTINCT FROM ? AND aktif"),
                eq("Ada"),eq("Test"),eq("a@example.org"),eq("+90 555 111 22 33"),isNull(),eq("Teknik"),eq(7L),eq(9L));
        verifyNoMoreInteractions(db);
    }

    @Test
    void cakisanEpostaIcinDigerHesapBilgisiDonmez() {
        when(db.update(anyString(), any(Object[].class))).thenThrow(new DuplicateKeyException("b@example.org"));
        var hata = assertThrows(AsansorApiException.class, () -> servis.kaydet(hesap, istek(null)));
        assertEquals(CONFLICT,hata.getDurum());
        assertFalse(hata.getMessage().contains("b@example.org"));
    }

    @Test
    void teknisyenSirketOzetineErisemezVeGecmisKendiHesabiylaSinirlidir() {
        assertEquals(NOT_FOUND,assertThrows(AsansorApiException.class, () -> servis.getir(hesap)).getDurum());
        verify(db).query(contains("WHERE kullanici_id=? AND sirket_id IS NOT DISTINCT FROM ?"),
                any(RowMapper.class),eq(7L),eq(9L));
        verify(db).query(contains("FROM kullanicilar"),any(RowMapper.class),eq(7L),eq(9L));
        verifyNoMoreInteractions(db);
    }

    @Test
    void guvenlikOzetiEksikParolaGecmisiniUydurmaz() throws Exception {
        var giris = OffsetDateTime.parse("2026-12-12T10:00Z");
        var zamanlar = new OturumZamanlari(giris.toInstant(), giris.plusHours(1).toInstant());
        var satir = mock(ResultSet.class);
        when(satir.getObject("son_basarili_giris",OffsetDateTime.class)).thenReturn(giris);
        when(satir.getBoolean("aktif")).thenReturn(true);
        when(db.query(contains("WHERE id=? AND sirket_id IS NOT DISTINCT FROM ? AND aktif"),
                org.mockito.ArgumentMatchers.<RowMapper<GuvenlikOzeti>>any(),eq(7L),eq(9L)))
                .thenAnswer(c -> List.of(c.<RowMapper<GuvenlikOzeti>>getArgument(1).mapRow(satir,0)));
        assertEquals(new GuvenlikOzeti(giris,null,true,zamanlar), servis.guvenlik(hesap,zamanlar));
    }

    @Test
    void buyukFotografBellegeAlinmadanReddedilir() throws Exception {
        var dosya = mock(MultipartFile.class);
        when(dosya.getSize()).thenReturn(5242881L);
        assertEquals(BAD_REQUEST, assertThrows(AsansorApiException.class,
                () -> servis.fotograf(hesap,dosya)).getDurum());
        verify(dosya,never()).getBytes();
        verifyNoInteractions(db);
    }

    @Test
    void gecersizYeniFotografEskiFotografiSilmez() {
        var dosya = new MockMultipartFile("dosya","profil.png","image/png",new byte[]{1,2,3});
        assertEquals(UNSUPPORTED_MEDIA_TYPE, assertThrows(AsansorApiException.class,
                () -> servis.fotograf(hesap,dosya)).getDurum());
        verifyNoInteractions(db);
    }
}
