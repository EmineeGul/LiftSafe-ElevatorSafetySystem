package com.liftsafe.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidationException;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

// Paket erişimli JWT fabrikalarını Spring bağlamı açmadan, gerçek imzalama ve doğrulamayla sınar.
class GuvenlikYapilandirmasiTest {

    private static final String YAYIMCI = "LiftSafe";
    private static final String KULLANICI_ID = "7";

    private GuvenlikYapilandirmasi yapilandirma;
    private JwtEncoder kodlayici;
    private JwtDecoder cozucu;
    private Instant simdi;

    @BeforeEach
    void jwtBilesenleriniHazirla() {
        yapilandirma = new GuvenlikYapilandirmasi();
        SecretKey anahtar = testAnahtari((byte) 1);
        kodlayici = yapilandirma.jwtKodlayici(anahtar);
        cozucu = yapilandirma.jwtCozucu(anahtar);
        simdi = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    @Test
    @DisplayName("Geçerli HS256 tokenı kabul edilmeli ve kullanıcı kimliği korunmalıdır")
    void gecerliJwtKabulEdilmeli() {
        // Arrange: Test anahtarıyla geçerli süreli bir token üret.
        Instant sonaErme = simdi.plusSeconds(3600);
        String token = imzala(kodlayici, talepleriHazirla().expiresAt(sonaErme).build());

        // Act: Production yapılandırmasının gerçek JWT çözücüsünü kullan.
        Jwt jwt = cozucu.decode(token);

        // Assert: İmzalanan kimlik, yayımlayıcı ve son kullanma bilgilerini doğrula.
        assertAll(
                () -> assertEquals("HS256", jwt.getHeaders().get("alg")),
                () -> assertEquals(KULLANICI_ID, jwt.getSubject()),
                () -> assertEquals(YAYIMCI, jwt.getClaimAsString("iss")),
                () -> assertEquals(sonaErme, jwt.getExpiresAt())
        );
    }

    @Test
    @DisplayName("Bozuk JWT reddedilmelidir")
    void bozukJwtReddedilmeli() {
        // Arrange: JWT biçimine uymayan bir değer hazırla.
        String bozukToken = "jwt-degil";

        // Act ve Assert: Çözücünün bozuk değeri reddettiğini doğrula.
        assertThrows(JwtException.class, () -> cozucu.decode(bozukToken));
    }

    @Test
    @DisplayName("Farklı anahtarla imzalanmış JWT reddedilmelidir")
    void farkliAnahtarlaImzalanmisJwtReddedilmeli() {
        // Arrange: Aynı geçerli yapıyı ikinci bir test anahtarıyla imzala.
        JwtEncoder farkliKodlayici = yapilandirma.jwtKodlayici(testAnahtari((byte) 2));
        String token = imzala(farkliKodlayici, talepleriHazirla().expiresAt(simdi.plusSeconds(3600)).build());

        // Act ve Assert: Çözücünün imza uyuşmazlığını reddettiğini doğrula.
        assertThrows(JwtException.class, () -> cozucu.decode(token));
    }

    @Test
    @DisplayName("Süresi geçmiş imzalı JWT reddedilmelidir")
    void suresiDolmusJwtReddedilmeli() {
        // Arrange: Üretim ve sona erme zamanlarını geçmişte belirle. Beklemeye gerek kalmaz.
        String token = imzala(kodlayici, talepleriHazirla()
                .issuedAt(simdi.minusSeconds(7200)).expiresAt(simdi.minusSeconds(3600)).build());

        // Act ve Assert: İmzası doğru tokenın süre doğrulamasında reddedildiğini doğrula.
        assertThrows(JwtValidationException.class, () -> cozucu.decode(token));
    }

    @Test
    @DisplayName("Farklı yayımlayıcıya ait imzalı JWT reddedilmelidir")
    void farkliYayimcininJwtDegeriReddedilmeli() {
        // Arrange: Aynı anahtarla imzalanan tokenın yayımlayıcısını değiştir.
        String token = imzala(kodlayici, talepleriHazirla()
                .issuer("BaskaYayimci").expiresAt(simdi.plusSeconds(3600)).build());

        // Act ve Assert: Yayımlayıcı doğrulamasının tokenı reddettiğini doğrula.
        assertThrows(JwtValidationException.class, () -> cozucu.decode(token));
    }

    @Test
    @DisplayName("Sona erme tarihi olmayan imzalı JWT reddedilmelidir")
    void sonaErmeTarihiOlmayanJwtReddedilmeli() {
        // Arrange: Zorunlu sona erme tarihi olmadan geçerli bir imza üret.
        String token = imzala(kodlayici, talepleriHazirla().build());

        // Act ve Assert: Zorunlu token alanının eksikliği nedeniyle doğrulama hatası al.
        assertThrows(JwtValidationException.class, () -> cozucu.decode(token));
    }

    @Test
    @DisplayName("Kullanıcı kimliği olmayan imzalı JWT reddedilmelidir")
    void kimlikAlaniOlmayanJwtReddedilmeli() {
        // Arrange: Geçerli imza ve süre kullan, kullanıcı kimliği alanını ekleme.
        String token = imzala(kodlayici, JwtClaimsSet.builder().issuer(YAYIMCI)
                .issuedAt(simdi).expiresAt(simdi.plusSeconds(3600)).build());

        // Act ve Assert: Kimlik alanı eksik olan JWT'nin doğrulama hatası verdiğini doğrula.
        assertThrows(JwtValidationException.class, () -> cozucu.decode(token));
    }

    private JwtClaimsSet.Builder talepleriHazirla() {
        return JwtClaimsSet.builder().issuer(YAYIMCI).subject(KULLANICI_ID).issuedAt(simdi);
    }

    private SecretKey testAnahtari(byte ayirtEdiciBayt) {
        byte[] baytlar = new byte[32];
        Arrays.fill(baytlar, ayirtEdiciBayt);
        return yapilandirma.jwtAnahtari(Base64.getEncoder().encodeToString(baytlar));
    }

    private static String imzala(JwtEncoder kodlayici, JwtClaimsSet talepler) {
        var baslik = JwsHeader.with(MacAlgorithm.HS256).build();
        return kodlayici.encode(JwtEncoderParameters.from(baslik, talepler)).getTokenValue();
    }
}
