package com.liftsafe.unit.service;

import com.liftsafe.entity.Kullanici;
import com.liftsafe.entity.Rol;
import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.IsKuraliException;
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
        assertTrue(kullanici == sonuc);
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
