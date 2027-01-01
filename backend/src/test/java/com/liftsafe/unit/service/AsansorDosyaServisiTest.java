package com.liftsafe.unit.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorBelgesiRepository;
import com.liftsafe.repository.AsansorFotografiRepository;
import com.liftsafe.repository.AsansorRepository;
import com.liftsafe.service.AsansorDosyaServisi;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class AsansorDosyaServisiTest {
    private static final long SIRKET = 10L, ASANSOR = 30L, DOSYA = 50L;

    private static final String TUR = "Bakım Raporu";
    private static final UUID YUKLEME = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final OturumBilgisi oturum = new OturumBilgisi(7L, "Ada", "Test", "ada@example.invalid",
            List.of("SIRKET_ADMIN"), new OturumBilgisi.SirketBilgisi(SIRKET, "Test"));
    @Mock AsansorRepository asansorler;
    @Mock AsansorFotografiRepository fotograflar;
    @Mock AsansorBelgesiRepository belgeler;
    @Mock EntityManager entityManager;
    @Mock Asansor asansor;
    @Mock Kullanici kullanici;
    @InjectMocks AsansorDosyaServisi servis;

    @Test
    void belgeYuklenmeli() {
        yazmaIzni();
        gecmisKullanicisi();
        when(belgeler.save(any())).thenAnswer(returnsFirstArg());
        when(belgeler.countByAsansor_IdAndAsansor_Sirket_Id(ASANSOR, SIRKET)).thenReturn(24L);
        byte[] veri = pdf();
        String ad = "bakım.pdf";

        var sonuc = servis.belgeYukle(oturum, ASANSOR, YUKLEME, TUR,
                new MockMultipartFile("dosya", ad, "application/octet-stream", veri));

        assertEquals(TUR, sonuc.belgeTuru());
        assertEquals(ad, sonuc.dosyaAdi());
        assertEquals("application/pdf", sonuc.icerikTuru());
        assertEquals(veri.length, sonuc.boyut());
        assertNotNull(sonuc.yuklemeTarihi());
        assertNull(sonuc.ana());
        var kayit = ArgumentCaptor.forClass(AsansorBelgesi.class);
        verify(belgeler).save(kayit.capture());
        assertArrayEquals(veri, kayit.getValue().getIcerik());
        gecmis(ad, "Belge eklendi");
    }

    @Test
    void sahtePdfReddedilmeli() {
        yazmaIzni();
        var dosya = new MockMultipartFile("dosya", "rapor.pdf", "application/pdf", new byte[]{1, 2, 3});

        // Adı PDF olsa da sahte içerik kaydedilmemeli.
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.belgeYukle(oturum, ASANSOR, YUKLEME, TUR, dosya));

        assertEquals(UNSUPPORTED_MEDIA_TYPE, hata.getDurum());
        verify(belgeler, never()).save(any());
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Belge silme yalnızca bulunan belgeyi ve ilgili geçmişi etkiler")
    void belgeSilinmeli() {
        yazmaIzni();
        gecmisKullanicisi();
        var kayit = belge();
        belgeBul(kayit);
        servis.sil(oturum, ASANSOR, DOSYA, false);
        verify(belgeler).delete(kayit);
        verifyNoInteractions(fotograflar);
        gecmis("rapor.pdf", "Belge silindi");
    }

    @Test
    @DisplayName("Şirket kapsamındaki asansör bulunamazsa metadata ve yazma işlemleri dosya deposuna ulaşmaz")
    void baskaSirketinDosyalariDegistirilememeli() {
        var dosya = mock(MultipartFile.class);
        for (boolean fotograf : List.of(true, false)) {
            hata(NOT_FOUND, () -> servis.listele(oturum, ASANSOR, fotograf));
            hata(NOT_FOUND, () -> servis.sil(oturum, ASANSOR, DOSYA, fotograf));
        }
        hata(NOT_FOUND, () -> servis.anaYap(oturum, ASANSOR, DOSYA));
        hata(NOT_FOUND, () -> servis.fotografYukle(oturum, ASANSOR, YUKLEME, false, dosya));
        hata(NOT_FOUND, () -> servis.belgeYukle(oturum, ASANSOR, YUKLEME, TUR, dosya));
        verify(asansorler, times(2)).findByIdAndSirket_Id(ASANSOR, SIRKET);
        verify(asansorler, times(5)).yuklemeIcinKilitle(ASANSOR, SIRKET);
        verifyNoInteractions(fotograflar, belgeler, entityManager, dosya);
    }

    @ParameterizedTest
    @CsvSource({"true", "false"})
    @DisplayName("İçerik okurken dosya, asansör ve oturum şirketi birlikte eşleşmelidir")
    void yabanciIcerikOkunamamali(boolean fotograf) {
        hata(NOT_FOUND, () -> servis.icerik(oturum, ASANSOR, DOSYA, fotograf));
        if (fotograf) verify(fotograflar).findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET);
        else verify(belgeler).findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET);
        verifyNoMoreInteractions(fotograflar, belgeler);
    }

    @Test
    @DisplayName("Şirket yöneticisi olmayan kullanıcı dosya sorgularına erişemez")
    void yetkisizRolReddedilmeli() {
        var teknisyen = new OturumBilgisi(8L, "Ali", "Test", "ali@example.invalid",
                List.of("TEKNISYEN"), oturum.sirket());
        hata(FORBIDDEN, () -> servis.icerik(teknisyen, ASANSOR, DOSYA, false));
        hata(FORBIDDEN, () -> servis.sil(teknisyen, ASANSOR, DOSYA, true));
        hata(FORBIDDEN, () -> servis.anaYap(teknisyen, ASANSOR, DOSYA));
        verifyNoInteractions(asansorler, fotograflar, belgeler, entityManager);
    }

    private void yazmaIzni() {
        when(asansorler.yuklemeIcinKilitle(ASANSOR, SIRKET)).thenReturn(Optional.of(asansor));
    }

    private void gecmisKullanicisi() {
        when(entityManager.getReference(Kullanici.class, oturum.kullaniciId())).thenReturn(kullanici);
    }

    private List<AsansorIslemi> islemleriYakala(int adet) {
        var yakalayici = ArgumentCaptor.forClass(AsansorIslemi.class);
        verify(entityManager, times(adet)).persist(yakalayici.capture());
        var islemler = yakalayici.getAllValues();
        assertThat(islemler).extracting("asansor").containsOnly(asansor);
        assertThat(islemler).extracting("kullanici").containsOnly(kullanici);
        return islemler;
    }

    private void gecmis(String ad, String... turler) {
        var islemler = islemleriYakala(turler.length);
        assertThat(islemler).extracting("islemTuru").containsExactly((Object[]) turler);
        assertThat(islemler).extracting("aciklama").containsOnly(ad);
    }

    private void belgeBul(AsansorBelgesi kayit) {
        when(belgeler.findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET))
                .thenReturn(Optional.of(kayit));
    }

    private AsansorBelgesi belge() {
        return new AsansorBelgesi(asansor, YUKLEME, "rapor.pdf", "application/pdf", pdf(), TUR);
    }

    private static void hata(HttpStatus durum, Executable islem) {
        assertEquals(durum, assertThrows(AsansorApiException.class, islem).getDurum());
    }

    private static byte[] pdf() {
        // Tek boş sayfa, başvuru tablosu ve kapanış imzası içeren yapay PDF.
        String belge = "%PDF-1.4\n"
                + "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n"
                + "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n"
                + "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 1 1] /Resources << >> >>\nendobj\n";
        StringBuilder tablo = new StringBuilder("xref\n0 4\n0000000000 65535 f \n");
        for (int i = 1; i <= 3; i++) {
            tablo.append(String.format(java.util.Locale.ROOT, "%010d 00000 n \n", belge.indexOf(i + " 0 obj")));
        }
        return (belge + tablo + "trailer\n<< /Size 4 /Root 1 0 R >>\nstartxref\n" + belge.length() + "\n%%EOF\n")
                .getBytes(StandardCharsets.US_ASCII);
    }
}
