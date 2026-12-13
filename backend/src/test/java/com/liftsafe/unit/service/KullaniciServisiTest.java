package com.liftsafe.unit.service;

import com.liftsafe.entity.Kullanici;
import com.liftsafe.entity.Rol;
import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.IsKuraliException;
import com.liftsafe.exception.KayitBulunamadiException;
import com.liftsafe.repository.KullaniciRepository;
import com.liftsafe.service.KullaniciServisi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

// Kullanıcı servisinin giriş uygunluğu, rol ve şirket üyeliği kurallarını birim düzeyinde sınar.
@ExtendWith(MockitoExtension.class)
class KullaniciServisiTest {

    private static final String EPOSTA = "kullanici@example.invalid";
    private static final long KULLANICI_ID = 7L;

    // Kullanıcı sorgularını gerçek veritabanına bağlanmadan simüle eder.
    @Mock
    private KullaniciRepository repository;

    @InjectMocks
    private KullaniciServisi servis;

    private Kullanici kullanici;

    @BeforeEach
    void kullaniciyiHazirla() {
        kullanici = new Kullanici("Test", "Kullanıcı", EPOSTA, "sahte-parola-ozeti");
        kullanici.setRoller(Set.of(new Rol("SIRKET_ADMIN")));
    }

    @Test
    @DisplayName("Aktif şirkete bağlı aktif kullanıcı giriş için bulunabilmelidir")
    void aktifSirketKullanicisiEpostaIleBulunmali() {
        // Arrange: Giriş sorgusu aktif şirket üyesini döndürsün.
        kullanici.setSirket(new Sirket("Test Asansör Şirketi", "0000000000"));
        girisSorgusunuHazirla();

        // Act: Kullanıcıyı e-posta ile giriş için yükle.
        Kullanici sonuc = servis.girisIcinBul(EPOSTA);

        // Assert: Repository kaydının uygunluk kontrolünden geçtiğini doğrula.
        assertSame(kullanici, sonuc);
    }

    @Test
    @DisplayName("Kayıtlı olmayan e-posta için kayıt bulunamamalıdır")
    void kayitsizEpostaBulunamamali() {
        // Arrange: Giriş sorgusunu boş sonuçla hazırla.
        when(repository.findGirisIcinByEpostaIgnoreCase(EPOSTA)).thenReturn(Optional.empty());

        // Act ve Assert: Kayıt bulunamadı istisnasının oluştuğunu doğrula.
        assertThrows(KayitBulunamadiException.class, () -> servis.girisIcinBul(EPOSTA));
    }

    @Test
    @DisplayName("Aktif hesap aktif olarak dönmelidir")
    void aktifHesapAktifOlarakDonmeli() {
        // Arrange: Kimlik sorgusu aktif hesabı döndürsün.
        when(repository.findById(KULLANICI_ID)).thenReturn(Optional.of(kullanici));

        // Act: Hesap durumunu sorgula.
        boolean sonuc = servis.aktifMi(KULLANICI_ID);

        // Assert: Aktiflik durumunun doğru olduğunu doğrula.
        assertTrue(sonuc);
    }

    @Test
    @DisplayName("Pasif kullanıcı korumalı istek için yeniden doğrulanamamalıdır")
    void pasifHesapGirisYapamamali() {
        // Arrange: Korumalı istek için kimlik sorgusu pasif hesabı döndürsün.
        kullanici.setAktif(false);
        when(repository.findById(KULLANICI_ID)).thenReturn(Optional.of(kullanici));

        // Act ve Assert: Hesap durumuna özgü giriş engelini doğrula.
        var hata = assertThrows(IsKuraliException.class, () -> servis.girisIcinIdIleBul(KULLANICI_ID));
        assertEquals("Kullanici hesabi aktif degil.", hata.getMessage());
    }

    @Test
    @DisplayName("Atanmış rol tam adıyla bulunmalıdır")
    void atanmisRolBulunmali() {
        // Arrange: Kullanıcının mevcut rolü SIRKET_ADMIN olsun.
        when(repository.findById(KULLANICI_ID)).thenReturn(Optional.of(kullanici));

        // Act: Atanmış rolü sorgula.
        boolean sonuc = servis.roleSahipMi(KULLANICI_ID, "SIRKET_ADMIN");

        // Assert: Rolün kullanıcıya ait olduğunu doğrula.
        assertTrue(sonuc);
    }

    @Test
    @DisplayName("Atanmamış rol kabul edilmemelidir")
    void atanmamisRolBulunmamali() {
        // Arrange: Kullanıcıya yalnızca şirket yöneticisi rolü atansın.
        when(repository.findById(KULLANICI_ID)).thenReturn(Optional.of(kullanici));

        // Act: Atanmamış rolü sorgula.
        boolean sonuc = servis.roleSahipMi(KULLANICI_ID, "SUPER_ADMIN");

        // Assert: Farklı rolün kabul edilmediğini doğrula.
        assertFalse(sonuc);
    }

    @Test
    @DisplayName("Kullanıcının kendi şirketine üyeliği doğrulanmalıdır")
    void dogruSirketUyeligindeOlumluDonmeli() {
        // Arrange: Kullanıcı ve şirket kimliği birlikte eşleşsin.
        when(repository.findByIdAndSirket_Id(KULLANICI_ID, 8L)).thenReturn(Optional.of(kullanici));

        // Act: Bu şirket için üyeliği sorgula.
        boolean sonuc = servis.sirketeAitMi(KULLANICI_ID, 8L);

        // Assert: Eşleşmenin üyelik olarak döndüğünü doğrula.
        assertTrue(sonuc);
    }

    @Test
    @DisplayName("Farklı şirkete üyelik kabul edilmemelidir")
    void farkliSirketeUyelikReddedilmeli() {
        // Arrange: Farklı şirket kimliği için üyelik bulunmasın.
        when(repository.findByIdAndSirket_Id(KULLANICI_ID, 9L)).thenReturn(Optional.empty());

        // Act: Farklı şirket için üyeliği sorgula.
        boolean sonuc = servis.sirketeAitMi(KULLANICI_ID, 9L);

        // Assert: Üyelik kontrolünün olumsuz döndüğünü doğrula.
        assertFalse(sonuc);
    }

    @Test
    @DisplayName("Pasif şirkete bağlı kullanıcı giriş yapamamalıdır")
    void pasifSirketeBagliKullaniciGirisYapamamali() {
        // Arrange: Aktif hesabı pasif bir şirkete bağla.
        Sirket sirket = new Sirket("Test Asansör Şirketi", "0000000000");
        sirket.setAktif(false);
        kullanici.setSirket(sirket);
        girisSorgusunuHazirla();

        // Act ve Assert: Reddin şirketin aktiflik kuralından kaynaklandığını doğrula.
        var hata = assertThrows(IsKuraliException.class, () -> servis.girisIcinBul(EPOSTA));
        assertEquals("Kullanicinin sirketi aktif degil.", hata.getMessage());
    }

    @Test
    @DisplayName("Şirketsiz SUPER_ADMIN girişe uygun olmalıdır")
    void sirketsizSuperAdminGirisYapabilmeli() {
        // Arrange: Şirketsiz kullanıcıya SUPER_ADMIN rolü ata.
        kullanici.setRoller(Set.of(new Rol("SUPER_ADMIN")));
        girisSorgusunuHazirla();

        // Act: Şirketsiz yöneticiyi giriş için yükle.
        Kullanici sonuc = servis.girisIcinBul(EPOSTA);

        // Assert: Şirket üyeliği istisnasının uygulandığını doğrula.
        assertSame(kullanici, sonuc);
    }

    @Test
    @DisplayName("Şirketi olmayan şirket yöneticisi giriş yapamamalıdır")
    void sirketsizSirketAdminGirisYapamamali() {
        // Arrange: Şirket yöneticisinin şirketi bulunmasın.
        girisSorgusunuHazirla();

        // Act ve Assert: Zorunlu şirket üyeliği kuralının uygulandığını doğrula.
        var hata = assertThrows(IsKuraliException.class, () -> servis.girisIcinBul(EPOSTA));
        assertEquals("Kullanici bir sirkete bagli olmalidir.", hata.getMessage());
    }

    private void girisSorgusunuHazirla() {
        when(repository.findGirisIcinByEpostaIgnoreCase(EPOSTA)).thenReturn(Optional.of(kullanici));
    }
}
