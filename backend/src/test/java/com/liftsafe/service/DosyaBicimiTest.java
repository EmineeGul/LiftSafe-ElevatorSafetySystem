package com.liftsafe.service;

import org.junit.jupiter.api.Test;

import com.liftsafe.exception.AsansorApiException;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

// DosyaBicimi paket erişimlidir. Üretim sınıfının görünürlüğünü değiştirmeden sınanır.
class DosyaBicimiTest {

    @Test
    void uyumsuzUzantiReddedilmeli() {
        // Son uzantı çalıştırılabilir dosyayı gösteriyor.
        byte[] jpeg = {-1, -40, -1, 0, -1, -39};

        var hata = assertThrows(AsansorApiException.class,
                () -> DosyaBicimi.dogrula("rapor.jpg.bat", jpeg, false));

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, hata.getDurum());
    }
}
