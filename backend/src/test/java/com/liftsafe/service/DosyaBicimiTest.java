package com.liftsafe.service;

import com.liftsafe.exception.AsansorApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

// DosyaBicimi paket erişimlidir. Üretim sınıfının görünürlüğünü değiştirmeden sınanır.
class DosyaBicimiTest {
    @Test
    @DisplayName("Dizinler, kontrol karakterleri ve alternatif akış ayırıcıları dosya adından temizlenir")
    void guvenliEtiketOlusturulmali() {
        assertEquals("rapor___1.pdf", DosyaBicimi.temizAd("../../klasor\\rapor:\r\n1.pdf"));
        assertEquals("dosya", DosyaBicimi.temizAd("../"));
        assertEquals("dosya", DosyaBicimi.temizAd(null));
        assertEquals("a".repeat(251) + ".PDF", DosyaBicimi.temizAd("a".repeat(300) + ".PDF"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"resim.exe", "rapor.jpg.bat", "resim", "resim.png", "rapor.pdf"})
    @DisplayName("JPEG imzası tek başına farklı veya yasak bir uzantıya izin vermez")
    void uyumsuzUzantiReddedilmeli(String ad) {
        reddedilmeli(ad, new byte[]{-1, -40, -1, 0, -1, -39}, false);
    }

    @Test
    @DisplayName("WebP sadece fotoğraf olarak ve doğru RIFF uzunluğu ile kabul edilir")
    void webpBoyutuVeKapsamiDogrulanmali() {
        byte[] veri = Base64.getDecoder().decode("UklGRhoAAABXRUJQVlA4TA0AAAAvAAAAEAcQERGIiP4HAA==");
        assertEquals("image/webp", DosyaBicimi.dogrula("piksel.WEBP", veri, true));
        reddedilmeli("piksel.webp", veri, false);
        veri[4]++;
        reddedilmeli("piksel.webp", veri, true);
    }

    @Test
    @DisplayName("Başlığı doğru görünen ancak son imzası eksik dosyalar reddedilir")
    void kesilmisDosyalarReddedilmeli() {
        reddedilmeli("resim.jpeg", new byte[]{-1, -40, -1, 0, 0}, true);
        reddedilmeli("rapor.pdf", "%PDF-1.4\n1 0 obj\nendobj".getBytes(java.nio.charset.StandardCharsets.US_ASCII), false);
        byte[] png = Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=");
        png[png.length - 8] = 0;
        reddedilmeli("resim.png", png, true);
    }

    private static void reddedilmeli(String ad, byte[] veri, boolean fotograf) {
        var hata = assertThrows(AsansorApiException.class, () -> DosyaBicimi.dogrula(ad, veri, fotograf));
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, hata.getDurum());
    }
}
