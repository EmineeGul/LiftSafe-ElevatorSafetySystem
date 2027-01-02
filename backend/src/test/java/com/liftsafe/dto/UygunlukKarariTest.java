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

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
        ",false,,0,0,DEGERLENDIRILMEDI",
        "BELIRSIZ,false,,0,0,DEGERLENDIRILMEDI",
        "UYGUN,false,,0,0,UYGUN",
        "UYGUN,true,,0,0,KOSULLU",
        "UYGUN,false,,1,0,KOSULLU",
        "UYGUN,false,DUZELTICI_ISLEM_GEREKLI,0,0,KOSULLU",
        "UYGUN,false,KRITIK_BULGU_TESPIT_EDILDI,0,0,UYGUNSUZ",
        "KOSULLU,false,,1,1,UYGUNSUZ",
        "KOSULLU,false,,0,0,KOSULLU",
        "YENIDEN_DENETIM,false,,0,0,KOSULLU",
        "KRITIK,false,,0,0,UYGUNSUZ",
        "UYGUNSUZ,true,,0,0,UYGUNSUZ"
    })
    void denetimVeBakimBulgulariKarariBelirler(String sonuc, boolean tekrar, String bakim,
                                                long acik, long kritik, Uygunluk beklenen) {
        var kayit = new UygunlukKarari(1, "D1", sonuc, tekrar, "B1", bakim, acik, kritik);

        var karar = kayit.karar();

        assertEquals(beklenen, karar);
    }
}
