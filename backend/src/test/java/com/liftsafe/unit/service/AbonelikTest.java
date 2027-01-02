package com.liftsafe.unit.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AbonelikTest {
    private final JdbcTemplate db=mock(JdbcTemplate.class);
    private final AbonelikServisi servis=new AbonelikServisi(db,null);
    private final AbonelikYonetimServisi yaz=new AbonelikYonetimServisi(db,null,null,null,null);
    private final OturumBilgisi yetkili=new OturumBilgisi(1L,"A","B","",List.of("SUPER_ADMIN"),null);

    @Test void yetkisizIsteklerVeritabaninaUlasmaz() {
        var o=new OturumBilgisi(2L,"A","B","",List.of("SIRKET_ADMIN"),null);
        assertThrows(AccessDeniedException.class,()->servis.paket(o,1L));
        assertThrows(AccessDeniedException.class,()->servis.abonelik(o,null));
        assertThrows(AccessDeniedException.class,()->yaz.uygula(o,1,null));
        assertThrows(AccessDeniedException.class,()->yaz.paketIslemi(o,1,null));
        verifyNoInteractions(db);
    }

    @Test void eksikYonetimSemasiYazmayiEngeller() {
        assertThrows(AsansorApiException.class,()->yaz.paketIslemi(yetkili,1,null));
        verify(db).queryForObject("select to_regclass('paket_yonetim_audit') is not null",Boolean.class);
        verifyNoMoreInteractions(db);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
        "2024-02-29,2024-02-28", "2023-09-30,2024-03-01",
        "9999-01-01,9999-01-01", "0000-01-01,0000-02-01"
    })
    void gecersizAbonelikDonemindeTrendOkunmaz(java.time.LocalDate ilk, java.time.LocalDate son) {
        when(db.queryForObject(anyString(), eq(Boolean.class))).thenReturn(true);

        var hata = assertThrows(AsansorApiException.class, () -> servis.panel(yetkili, ilk, son, true));

        assertEquals(400, hata.getDurum().value());
        verify(db, never()).queryForList(anyString(), any(Object[].class));
    }
}
