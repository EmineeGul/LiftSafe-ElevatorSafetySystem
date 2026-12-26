package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.GirisIstegi;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.Kullanici;
import com.liftsafe.entity.Rol;
import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.IsKuraliException;
import com.liftsafe.exception.KayitBulunamadiException;
import com.liftsafe.service.KimlikDogrulamaServisi;
import com.liftsafe.service.KullaniciServisi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

// Kimlik doğrulama servisinin giriş kararlarını ve oturum sözleşmesini birim düzeyinde sınar.
@ExtendWith(MockitoExtension.class)
class KimlikDogrulamaServisiTest {

    private static final String EPOSTA = "kullanici@example.invalid";
    private static final String PAROLA = "sahte-giris-parolasi";
    private static final String PAROLA_OZETI = "sahte-kullanici-ozeti";
    private static final String KARSILASTIRMA_OZETI = "sahte-karsilastirma-ozeti";
    private static final String GIRIS_HATASI = "E-posta veya şifre hatalı.";
    private static final long KULLANICI_ID = 7L;
    private static final Duration TOKEN_SURESI = Duration.ofMinutes(15);

    // Hesap aramasının ve uygunluk kontrolünün servis sınırındaki sonuçlarını verir.
    @Mock
    private KullaniciServisi kullaniciServisi;

    // Parola karşılaştırmasını denetler ve kurucunun kullandığı yapay özeti sağlar.
    @Mock
    private PasswordEncoder parolaKodlayici;

    // Girişte imzalama çağrısını ve imzalayıcıya gönderilen alanları gözlemler.
    @Mock
    private JwtEncoder jwtKodlayici;

    private KimlikDogrulamaServisi servis;
    private Kullanici kullanici;
    private GirisIstegi istek;

    @BeforeEach
    void servisiVeVeriyiHazirla() {
        when(parolaKodlayici.encode(anyString())).thenReturn(KARSILASTIRMA_OZETI);
        servis = new KimlikDogrulamaServisi(kullaniciServisi, parolaKodlayici, jwtKodlayici, TOKEN_SURESI);
        kullanici = new Kullanici("Test", "Kullanıcı", EPOSTA, PAROLA_OZETI);
        kullanici.setParolaDegistirilmeli(false);
        istek = new GirisIstegi(EPOSTA, PAROLA);
    }

    @Test
    void zorunluDegisimEskiOturumuDaEngeller() {
        kullanici.setParolaDegistirilmeli(true);
        when(kullaniciServisi.girisIcinIdIleBul(KULLANICI_ID)).thenReturn(kullanici);
        assertThrows(BadCredentialsException.class, () -> servis.oturumuDogrula("7"));
    }

    @Test
    void geciciParolaYenidenKullanilamaz() {
        kullanici.setParolaDegistirilmeli(true);
        kullanici.setRoller(Set.of(new Rol("TEKNISYEN")));
        when(kullaniciServisi.girisIcinBul(EPOSTA)).thenReturn(kullanici);
        when(parolaKodlayici.matches(PAROLA,PAROLA_OZETI)).thenReturn(true);
        assertThrows(KimlikDogrulamaServisi.ParolaDegisimiGerekli.class,
                () -> servis.girisYap(new GirisIstegi(EPOSTA,PAROLA,PAROLA,PAROLA)));
        verify(kullaniciServisi,never()).ilkParola(any(),any());
        verifyNoInteractions(jwtKodlayici);
    }

    @Test
    void yeniParolaBaytSiniriniAsamaz() {
        kullanici.setParolaDegistirilmeli(true);
        kullanici.setRoller(Set.of(new Rol("TEKNISYEN")));
        when(kullaniciServisi.girisIcinBul(EPOSTA)).thenReturn(kullanici);
        when(parolaKodlayici.matches(PAROLA,PAROLA_OZETI)).thenReturn(true);
        String uzun = "ş".repeat(37);
        assertThrows(KimlikDogrulamaServisi.ParolaDegisimiGerekli.class,
                () -> servis.girisYap(new GirisIstegi(EPOSTA,PAROLA,uzun,uzun)));
        verifyNoInteractions(jwtKodlayici);
    }

    @Test
    @DisplayName("Doğru bilgilerle giriş kullanıcı, şirket ve rolleri döndürmeli ve JWT üretmelidir")
    void dogruBilgilerleGirisOturumVeJwtDonmeli() throws Exception {
        // Arrange: Veritabanının atadığı kimlikleri test verisine ver ve olumlu bağımlılık sonuçlarını hazırla.
        ReflectionTestUtils.setField(kullanici, "id", KULLANICI_ID);
        Sirket sirket = new Sirket("Test Asansör Şirketi", "0000000000");
        ReflectionTestUtils.setField(sirket, "id", 8L);
        kullanici.setSirket(sirket);
        kullanici.setRoller(Set.of(new Rol("TEKNISYEN"), new Rol("SIRKET_ADMIN"), new Rol("TANIMSIZ")));
        when(kullaniciServisi.girisIcinBul(EPOSTA)).thenReturn(kullanici);
        when(parolaKodlayici.matches(PAROLA, PAROLA_OZETI)).thenReturn(true);
        Jwt kodlanmisToken = Jwt.withTokenValue("sahte-test-tokeni")
                .header("alg", "HS256").subject("7").build();
        when(jwtKodlayici.encode(any(JwtEncoderParameters.class))).thenReturn(kodlanmisToken);
        when(kullaniciServisi.girisiKaydet(KULLANICI_ID, 8L)).thenReturn(true);

        // Act: Giriş isteğini işle. Servis aramada e-posta çevresindeki boşlukları temizler.
        var yanit = servis.girisYap(new GirisIstegi("  " + EPOSTA + "  ", PAROLA));

        // Assert: İmzalama talebini, DTO içeriğini ve JSON'da parola bilgilerinin bulunmadığını doğrula.
        var imzalama = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtKodlayici).encode(imzalama.capture());
        verify(kullaniciServisi).girisiKaydet(KULLANICI_ID, 8L);
        var parametreler = imzalama.getValue();
        var talepler = parametreler.getClaims();
        assertAll(
                () -> assertEquals("sahte-test-tokeni", yanit.token()),
                () -> assertEquals(new OturumBilgisi(KULLANICI_ID, "Test", "Kullanıcı", EPOSTA,
                        List.of("SIRKET_ADMIN", "TEKNISYEN"),
                        new OturumBilgisi.SirketBilgisi(8L, "Test Asansör Şirketi")), yanit.kullanici()),
                () -> assertEquals("HS256", parametreler.getJwsHeader().getAlgorithm().getName()),
                () -> assertEquals("LiftSafe", talepler.getClaimAsString("iss")),
                () -> assertEquals(Long.toString(KULLANICI_ID), talepler.getSubject()),
                () -> assertEquals(Set.of("iss", "sub", "iat", "exp"), talepler.getClaims().keySet()),
                () -> assertEquals(TOKEN_SURESI, Duration.between(talepler.getIssuedAt(), talepler.getExpiresAt()))
        );
        String json = new ObjectMapper().writeValueAsString(yanit);
        assertFalse(json.contains("\"parola\""));
        assertFalse(json.contains(PAROLA));
        assertFalse(json.contains(PAROLA_OZETI));
    }

    @Test
    @DisplayName("Yanlış parola ile giriş reddedilmeli ve JWT üretilmemelidir")
    void yanlisParolaIleGirisReddedilmeli() {
        // Arrange: Hesap bulunur ancak parola özetiyle eşleşme olmaz.
        when(kullaniciServisi.girisIcinBul(EPOSTA)).thenReturn(kullanici);
        when(parolaKodlayici.matches(PAROLA, PAROLA_OZETI)).thenReturn(false);

        // Act ve Assert: Giriş reddini ve imzalayıcının çağrılmadığını doğrula.
        var hata = assertThrows(BadCredentialsException.class, () -> servis.girisYap(istek));
        assertEquals(GIRIS_HATASI, hata.getMessage());
        verify(kullaniciServisi, never()).girisiKaydet(any(), any());
        verifyNoInteractions(jwtKodlayici);
    }

    @Test
    @DisplayName("Kayıtsız hesap genel giriş hatasıyla reddedilmeli ve yapay özetle karşılaştırılmalıdır")
    void kayitsizKullaniciGenelHataIleReddedilmeli() {
        // Arrange: Kullanıcı servisi aranan hesabın bulunamadığını bildirsin.
        when(kullaniciServisi.girisIcinBul(EPOSTA)).thenThrow(new KayitBulunamadiException("Kayıt yok"));

        // Act ve Assert: Hesap ayrıntısı sızdırılmadan girişin reddedildiğini doğrula.
        var hata = assertThrows(BadCredentialsException.class, () -> servis.girisYap(istek));
        assertEquals(GIRIS_HATASI, hata.getMessage());
        verify(parolaKodlayici).matches(PAROLA, KARSILASTIRMA_OZETI);
        verifyNoInteractions(jwtKodlayici);
    }

    @Test
    @DisplayName("Girişe uygun olmayan hesap genel giriş hatasıyla reddedilmelidir")
    void uygunOlmayanHesapGenelHataIleReddedilmeli() {
        // Arrange: Hesap veya şirket kuralının kullanıcı servisinde reddedilmesini simüle et.
        when(kullaniciServisi.girisIcinBul(EPOSTA)).thenThrow(new IsKuraliException("Hesap uygun değil"));

        // Act ve Assert: Kural ayrıntısının gizlendiğini ve JWT oluşturulmadığını doğrula.
        var hata = assertThrows(BadCredentialsException.class, () -> servis.girisYap(istek));
        assertEquals(GIRIS_HATASI, hata.getMessage());
        verify(parolaKodlayici).matches(PAROLA, KARSILASTIRMA_OZETI);
        verifyNoInteractions(jwtKodlayici);
    }

    @Test
    @DisplayName("UTF-8 olarak 72 baytı aşan parola hesap aramasından önce reddedilmelidir")
    void uzunParolaHesapSorgulanmadanReddedilmeli() {
        // Arrange: 37 karakterden oluşan parola UTF-8'de 74 bayt tutar.
        GirisIstegi uzunParolaliIstek = new GirisIstegi(EPOSTA, "ş".repeat(37));

        // Act ve Assert: Girdi reddini ve hesap arama, karşılaştırma ve imzalamanın yapılmadığını doğrula.
        assertThrows(BadCredentialsException.class, () -> servis.girisYap(uzunParolaliIstek));
        verifyNoInteractions(kullaniciServisi, jwtKodlayici);
        verify(parolaKodlayici, never()).matches(any(), anyString());
    }

    @Test
    @DisplayName("Desteklenen rolü olmayan kullanıcı için JWT üretilmemelidir")
    void desteklenenRoluOlmayanKullaniciReddedilmeli() {
        // Arrange: Parolası doğru olan kullanıcı yalnızca desteklenmeyen bir role sahip olsun.
        kullanici.setRoller(Set.of(new Rol("TANIMSIZ")));
        when(kullaniciServisi.girisIcinBul(EPOSTA)).thenReturn(kullanici);
        when(parolaKodlayici.matches(PAROLA, PAROLA_OZETI)).thenReturn(true);

        // Act ve Assert: Rol reddini ve JWT oluşturulmadığını doğrula.
        assertThrows(BadCredentialsException.class, () -> servis.girisYap(istek));
        verifyNoInteractions(jwtKodlayici);
    }

    @Test
    @DisplayName("Oturum doğrulanırken güncel kullanıcı rolleri kimlikle yüklenmelidir")
    void oturumGuncelRollerdenOlusturulmali() {
        // Arrange: Kimlik sorgusu güncel rolü olan kullanıcı kaydını döndürsün.
        ReflectionTestUtils.setField(kullanici, "id", KULLANICI_ID);
        kullanici.setRoller(Set.of(new Rol("DENETCI")));
        when(kullaniciServisi.girisIcinIdIleBul(KULLANICI_ID)).thenReturn(kullanici);

        // Act: JWT konusu olarak kullanıcı kimliğini ver.
        OturumBilgisi oturum = servis.oturumuDogrula("7");

        // Assert: Kimlik ve yetkilerin güncel kayıttan alındığını doğrula.
        assertEquals(KULLANICI_ID, oturum.kullaniciId().longValue());
        assertEquals(List.of("DENETCI"), oturum.roller());
        verifyNoInteractions(jwtKodlayici);
    }

    @Test
    @DisplayName("Sayısal olmayan JWT konusu kullanıcı sorgusu yapılmadan reddedilmelidir")
    void gecersizOturumKimligiSorgulanmamali() {
        // Arrange: Sayısal kullanıcı kimliğine çevrilemeyen bir JWT konusu hazırla.
        String konu = "gecersiz-kimlik";

        // Act ve Assert: Oturum hatasını ve kullanıcının sorgulanmadığını doğrula.
        var hata = assertThrows(BadCredentialsException.class, () -> servis.oturumuDogrula(konu));
        assertEquals("Oturum geçersiz.", hata.getMessage());
        verifyNoInteractions(kullaniciServisi, jwtKodlayici);
    }
}
