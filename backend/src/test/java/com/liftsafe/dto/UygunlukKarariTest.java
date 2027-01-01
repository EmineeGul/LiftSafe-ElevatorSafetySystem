package com.liftsafe.dto;

import com.liftsafe.entity.Asansor.Uygunluk;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UygunlukKarariTest {
    @Test
    void temizBakimOlumsuzDenetimiGecersizKilmaz() {
        UygunlukKarari karari = new UygunlukKarari(1L, "D1", "UYGUN_DEGIL", false, "B1", "SORUN_TESPIT_EDILMEDI", 0L, 0L);
        assertEquals(Uygunluk.UYGUNSUZ, karari.karar());
    }
}
