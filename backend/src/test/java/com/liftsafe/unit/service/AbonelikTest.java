package com.liftsafe.unit.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.*;
import java.time.LocalDate;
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

    @Test void altiTakvimAyiSiniriVeTersAralik() {
        String kontrol="select to_regclass('abonelik_kaynagi') is not null";
        when(db.queryForObject(kontrol,Boolean.class)).thenReturn(true);
        var ilk=LocalDate.of(2024,1,31);
        for(var son:List.of(ilk.minusDays(1),LocalDate.of(2024,7,1)))
            assertThrows(AsansorApiException.class,()->servis.panel(yetkili,ilk,son,true));
        verify(db,times(2)).queryForObject(kontrol,Boolean.class);
        verifyNoMoreInteractions(db);
    }
}
