package com.liftsafe.unit.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.SirketDurumServisi;
import com.liftsafe.service.SirketListeServisi;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlatformSirketTest {
    @ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"2025-02-02,2025-02-01","2024-01-31,2025-01-01","2025-01-01,9999-01-01"})
    void hataliDetayDonemiSorguCalistirmaz(java.time.LocalDate ilk, java.time.LocalDate son) {
        var servis = new com.liftsafe.service.PlatformSirketServisi(db);
        assertThrows(AsansorApiException.class, () -> servis.detay(admin,2,ilk,son));
        verifyNoInteractions(db);
    }

    final JdbcTemplate db = mock(JdbcTemplate.class);
    final OturumBilgisi admin = new OturumBilgisi(1L,"A","B","",List.of("SUPER_ADMIN"),null);

    @ParameterizedTest @NullAndEmptySource @ValueSource(strings={"  \t","uzun"})
    void gecersizGerekceVeritabaninaUlasmaz(String neden) {
        String gerekce = "uzun".equals(neden) ? "x".repeat(501) : neden;
        var istek = new SirketDurumServisi.Degisiklik("Aktif","Pasif",gerekce,true,0L);
        assertThrows(AsansorApiException.class, () -> new SirketDurumServisi(db).degistir(admin,2,istek));
        verifyNoInteractions(db);
    }

    @ParameterizedTest @ValueSource(strings={"ad,ad","paket","ad,bilinmeyen"})
    void gecersizSutunTercihiKaydedilmez(String alanlar) {
        var servis = new SirketListeServisi(db,null,null);
        assertThrows(AsansorApiException.class, () -> servis.tercih(admin,List.of(alanlar.split(","))));
        verifyNoInteractions(db);
    }
}
