package com.liftsafe.unit.service;

import org.junit.jupiter.api.Test;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.SirketDurumServisi;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlatformSirketTest {

    final JdbcTemplate db = mock(JdbcTemplate.class);
    final OturumBilgisi admin = new OturumBilgisi(1L,"A","B","",List.of("SUPER_ADMIN"),null);

    @Test
    void gecersizGerekceVeritabaninaUlasmaz() {
        var servis = new SirketDurumServisi(db);
        var istek = new SirketDurumServisi.Degisiklik("Aktif", "Pasif", "   ", true, 0L);

        assertThrows(AsansorApiException.class, () -> servis.degistir(admin, 2, istek));
        verifyNoInteractions(db);
    }
}
