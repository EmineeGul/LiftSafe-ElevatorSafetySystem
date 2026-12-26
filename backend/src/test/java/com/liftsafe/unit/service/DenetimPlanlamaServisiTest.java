package com.liftsafe.unit.service;

import com.liftsafe.dto.Bakim.Oncelik;
import com.liftsafe.dto.BakimPlani.Aralik;
import com.liftsafe.dto.DenetimPlani.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaKayitRepository;
import com.liftsafe.repository.DenetimRepository;
import com.liftsafe.service.BakimPlanlamaServisi;
import com.liftsafe.service.DenetimPlanlamaServisi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

class DenetimPlanlamaServisiTest {
    private final DenetimRepository repo = mock(DenetimRepository.class);
    private final BakimPlanlamaServisi takvim = mock(BakimPlanlamaServisi.class);
    private final ArizaKayitRepository gorevler = mock(ArizaKayitRepository.class);
    private final DenetimPlanlamaServisi servis = new DenetimPlanlamaServisi(repo, takvim, gorevler);
    private final OturumBilgisi admin = new OturumBilgisi(7L, "A", "B", null,
            List.of("SIRKET_ADMIN"), new OturumBilgisi.SirketBilgisi(9L, "Şirket"));
    private final Kategori fren = new Kategori("F", "Fren", true, List.of("Duruş"));
    private final Kategori kapi = new Kategori("K", "Kapı", false, List.of("Kilit"));
    private final Sablon sablon = new Sablon(3, "Kontrol", 2, List.of(fren, kapi));

    private Istek plan(String... kodlar) {
        return new Istek(11L, "Yıllık", "Denetim", Oncelik.NORMAL, null, null, 5L, 6L,
                LocalDate.of(2030, 1, 1), LocalTime.NOON, LocalTime.of(13, 0), 4L,
                null, null, null, 3L, 2, List.of(kodlar));
    }

    private void iliskiler() {
        when(repo.arizaVar(9, 11, 5)).thenReturn(true);
        when(repo.bakimVar(9, 11, 6)).thenReturn(true);
    }

    @Test
    void teknisyenPlanlamaKilidiBileAlamaz() {
        var teknisyen = new OturumBilgisi(4L, "T", "B", null, List.of("TEKNISYEN"), admin.sirket());
        assertEquals(FORBIDDEN, assertThrows(AsansorApiException.class,
                () -> servis.planla(teknisyen, plan("F"))).getDurum());
        verifyNoInteractions(repo, takvim);
    }

    @Test
    void baskaSirketinAsansoruIcinBelgeOkunmaz() {
        var dosya = mock(MultipartFile.class);
        assertEquals(NOT_FOUND, assertThrows(AsansorApiException.class,
                () -> servis.dogrula(admin, 12, List.of(dosya))).getDurum());
        verify(repo).aktifAsansor(9, 12);
        verifyNoInteractions(dosya);
    }

    @Test
    void takvimPersoneliReddederseGorevleriSorgulanmaz() {
        var p = plan("F");
        var aralik = new Aralik(11L, p.tarih(), p.baslangic(), p.bitis(), 4L);
        when(takvim.musaitlik(admin, aralik)).thenThrow(new AsansorApiException(NOT_FOUND, "Personel"));
        assertThrows(AsansorApiException.class, () -> servis.program(admin, aralik));
        verifyNoInteractions(gorevler);
    }

    @ParameterizedTest
    @ValueSource(strings = {"arizaId", "bakimId"})
    void asansoreAitOlmayanBaglantiKaydiEngeller(String alan) {
        when(repo.arizaVar(9, 11, 5)).thenReturn(alan.equals("bakimId"));
        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(admin, plan("F")));
        assertTrue(hata.getAlanlar().containsKey(alan));
        verify(repo, never()).planla(anyLong(), anyLong(), any(), any());
    }

    @Test
    void bozukSablonlarSecimeSunulmaz() {
        var bos = new Kategori("B", "Boş", false, List.of(" "));
        when(repo.sablonlar(9, 11, "Yıllık", null)).thenReturn(List.of(sablon,
                new Sablon(4, "Tekrar", 1, List.of(fren, fren)),
                new Sablon(5, "Eksik", 1, List.of(bos))));
        assertEquals(List.of(sablon), servis.sablonlar(admin, 11, "Yıllık"));
    }

    @Test
    void degisenSablonSurumuIlePlanYazilmaz() {
        iliskiler();
        when(repo.sablonlar(9, 11, "Yıllık", 3L)).thenReturn(List.of(new Sablon(3, "Kontrol", 3, List.of(fren))));
        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(admin, plan("F")));
        assertTrue(hata.getAlanlar().containsKey("sablonId"));
        verify(repo, never()).planla(anyLong(), anyLong(), any(), any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"K", "F,F", "F,X"})
    void zorunluEksikTekrarliVeyaYabanciKategoriReddedilir(String kodlar) {
        iliskiler();
        when(repo.sablonlar(9, 11, "Yıllık", 3L)).thenReturn(List.of(sablon));
        var hata = assertThrows(AsansorApiException.class, () -> servis.planla(admin, plan(kodlar.split(","))));
        assertTrue(hata.getAlanlar().containsKey("kategoriKodlari"));
        verify(repo, never()).planla(anyLong(), anyLong(), any(), any());
    }

    @Test
    void kilitSonrasiYalnizSecilenKapsamVeTemizBelgeAdiYazilir() throws Exception {
        iliskiler();
        var p = plan("F");
        var kapsam = new Sablon(3, "Kontrol", 2, List.of(fren));
        var yanit = new Yanit(81, "D-81", p.tarih(), p.baslangic(), p.bitis(), "PLANLANDI");
        when(repo.sablonlar(9, 11, "Yıllık", 3L)).thenReturn(List.of(sablon));
        when(repo.planla(9, 7, p, kapsam)).thenReturn(yanit);
        var resim = new java.awt.image.BufferedImage(2, 2, java.awt.image.BufferedImage.TYPE_INT_RGB);
        var cikti = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(resim, "jpg", cikti);
        byte[] veri = cikti.toByteArray();
        var dosya = new MockMultipartFile("ek", "../fren.jpg", "image/jpeg", veri);
        assertEquals(yanit, servis.belgeliPlanla(admin, p, List.of(dosya)));
        var sira = inOrder(takvim, repo);
        sira.verify(takvim).araligiDogrulaVeKilitle(9,
                new Aralik(11L, p.tarih(), p.baslangic(), p.bitis(), 4L), null);
        sira.verify(repo).planla(9, 7, p, kapsam);
        sira.verify(repo).belge(9, 81, "fren.jpg", "image/jpeg", veri);
    }

    @Test
    void toplamBoyutSiniriAsilincaDosyalarOkunmadanDurulur() {
        var ek = mock(MultipartFile.class);
        when(ek.getSize()).thenReturn(2L * 1024 * 1024 + 1);
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.belgeliPlanla(admin, plan("F"), Collections.nCopies(5, ek)));
        assertTrue(hata.getAlanlar().containsKey("belgeler"));
        verifyNoInteractions(takvim, repo);
    }
}
