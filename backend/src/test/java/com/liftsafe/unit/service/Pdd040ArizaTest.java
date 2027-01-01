package com.liftsafe.unit.service;

import com.liftsafe.controller.ArizaController;
import com.liftsafe.dto.ArizaYaniti.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaRepository;
import com.liftsafe.service.ArizaAktarimi;
import com.liftsafe.service.ArizaServisi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class Pdd040ArizaTest {
    private static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");
    private static final LocalDate GUN = LocalDate.of(2024, 2, 29);
    private final JdbcTemplate db = mock(JdbcTemplate.class);
    private final ArizaServisi servis = new ArizaServisi(new ArizaRepository(db),
            Clock.fixed(Instant.parse("2025-12-31T21:00:00Z"), BOLGE));
    private final ArizaController api = new ArizaController(servis, new ArizaAktarimi(""));
    private final OturumBilgisi admin = oturum(73L, "SIRKET_ADMIN");

    private static OturumBilgisi oturum(Long id, String rol) {
        return new OturumBilgisi(9L, "Ali", "Can", null, List.of(rol),
                new OturumBilgisi.SirketBilgisi(id, "Firma"));
    }

    private static Sorgu sorgu(Integer sayfa, Integer boyut, String sira, String yon) {
        return new Sorgu("  ", null, null, null, null, null, null, null, null, null,
                null, null, sira, yon, sayfa, boyut);
    }

    private static void reddedilir(HttpStatus durum, Executable islem) {
        assertEquals(durum, assertThrows(AsansorApiException.class, islem).getDurum());
    }

    @Test
    void yetkisizIstekVeriyeErisemez() {
        var o = oturum(73L, "PERSONEL");
        var q = sorgu(1, 10, null, null);
        reddedilir(HttpStatus.FORBIDDEN, () -> api.liste(o, q));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.aktar(o, q, "csv"));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.filtreler(o));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.istatistikler(o));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.aylik(o, 3));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.dagilim(o));
        verifyNoInteractions(db);
    }

    @Test
    void aktarimFiltreleriVeSirayiKorurSayfaSiniriniKaldirir() {
        when(db.queryForObject(anyString(), eq(Long.class), any(Object[].class))).thenReturn(0L);
        String ara = "O'Neil%_";
        var q = new Sorgu(" " + ara + " ", 3L, ArizaTuru.DIGER, ArizaOnceligi.KRITIK,
                ArizaDurumu.MUDAHALE_BEKLIYOR, true, 4L, "Telefon", GUN, GUN,
                true, false, "kod", "ASC", 3, 25);
        var sorgular = ArgumentCaptor.forClass(String.class);
        var parametreler = ArgumentCaptor.forClass(Object[].class);

        servis.liste(admin, q);
        var yanit = api.aktar(admin, q, "xlsx");

        assertEquals(HttpStatus.NO_CONTENT, yanit.getStatusCode());
        verify(db, times(2)).query(sorgular.capture(), org.mockito.ArgumentMatchers.<RowMapper<Satir>>any(), parametreler.capture());
        // Aynı şirket filtresi kullanılır. Sadece listede sayfalama vardır.
        String liste = sorgular.getAllValues().get(0).replaceAll("\\s+", " ");
        String aktarim = sorgular.getValue().replaceAll("\\s+", " ");
        assertEquals(aktarim + " limit ? offset ?", liste);
        assertTrue(aktarim.contains("where r.sirket_id=?"));
        assertTrue(aktarim.contains("a.sirket_id=r.sirket_id"));
        assertTrue(aktarim.contains("k.sirket_id=r.sirket_id"));
        assertFalse(aktarim.contains(ara));
        assertEquals(73L, parametreler.getAllValues().get(0)[0]);
        assertEquals(73L, parametreler.getValue()[0]);
        assertTrue(aktarim.endsWith("order by a.kod asc nulls last, r.id asc"));
    }
}
