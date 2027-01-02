package com.liftsafe.service;

import org.junit.jupiter.api.Test;

import com.liftsafe.exception.AsansorApiException;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

// DosyaBicimi paket erişimlidir. Üretim sınıfının görünürlüğünü değiştirmeden sınanır.
class DosyaBicimiTest {

    @Test
    void uzunDosyaAdindaAltiHarfliUzantiKorunmaz() {
        assertEquals("x".repeat(255), DosyaBicimi.temizAd("x".repeat(256) + ".abcdef"));
    }

    @Test
    void uyumsuzUzantiReddedilmeli() {
        // Son uzantı çalıştırılabilir dosyayı gösteriyor.
        byte[] jpeg = {-1, -40, -1, 0, -1, -39};

        var hata = assertThrows(AsansorApiException.class,
                () -> DosyaBicimi.dogrula("rapor.jpg.bat", jpeg, false));

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, hata.getDurum());
         guvenliEtiketOlusturulmali();
    }

    private void guvenliEtiketOlusturulmali() {
        assertEquals("rapor___1.pdf", DosyaBicimi.temizAd("../../klasor\\rapor:\r\n1.pdf"));
        assertEquals("dosya", DosyaBicimi.temizAd("../"));
        assertEquals("dosya", DosyaBicimi.temizAd(null));
        assertEquals("a".repeat(251) + ".PDF", DosyaBicimi.temizAd("a".repeat(300) + ".PDF"));
    }
}
