package com.liftsafe.unit.service;

import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import com.liftsafe.service.KullaniciEklemeServisi;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KullaniciEklemeServisiTest {
    private final KullaniciYonetimiRepository repo = mock(KullaniciYonetimiRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final KullaniciEklemeServisi servis = new KullaniciEklemeServisi(repo,encoder);
    private final OturumBilgisi yonetici = new OturumBilgisi(7L,"A","B","a@example.org",
            List.of("SIRKET_ADMIN"),new OturumBilgisi.SirketBilgisi(3L,"Yazılım"));
    private final String parola = UUID.randomUUID().toString();

    private Bilgiler bilgi(Teknik teknik) {
        return new Bilgiler("Emine","Gül",null,null,null,null,null,null,Set.of("DENETCI"),teknik,null);
    }

    private Yeni istek(String tekrar) {
        return new Yeni(UUID.randomUUID(),bilgi(null),null,List.of(),parola,tekrar,true,true);
    }

    private void izin(String sirket, boolean kilit) {
        when(repo.yoneticiSirketi(3,7,kilit)).thenReturn(Optional.of(sirket));
        when(repo.roller(anySet())).thenReturn(List.of("DENETCI"));
    }

    @Test void rolKaybiKaydiEngeller() {
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.olustur(yonetici,istek(parola),null,List.of()));
        assertEquals(403,hata.getDurum().value());
        verifyNoInteractions(encoder);
    }

    @Test void parolaTekrariUyusmuyor() {
        assertThrows(AsansorApiException.class, () -> servis.olustur(yonetici,istek(""),null,List.of()));
        verifyNoInteractions(repo,encoder);
    }

    @Test void teknikAlanlarDenetciyeEklenemez() {
        izin("Yazılım",false);
        var teknik = new Teknik(Set.of("Elektrik"),2,null,null,null);
        assertThrows(AsansorApiException.class, () -> servis.onizleme(yonetici,bilgi(teknik)));
        verify(repo,never()).dolu(anyString());
    }

    @Test void uzunFirmaAdindaEkIcinYerKalir() {
        izin("Ç".repeat(100),false);
        String ilk = "eg."+"c".repeat(61)+"@gmail.com";
        when(repo.dolu(ilk)).thenReturn(true);
        assertEquals("eg."+"c".repeat(60)+"2@gmail.com",servis.onizleme(yonetici,bilgi(null)).eposta());
    }

    @Test void dosyaBoyutuOkumadanDogrulanir() throws Exception {
        izin("Yazılım",true);
        MultipartFile foto = mock(MultipartFile.class);
        when(foto.getSize()).thenReturn(5242881L);
        assertThrows(AsansorApiException.class, () -> servis.olustur(yonetici,istek(parola),foto,List.of()));
        verify(foto,never()).getBytes();
        verifyNoInteractions(encoder);
    }

    @Test void teknikBelgeMetaverisiZorunludur() {
        izin("Yazılım",true);
        assertThrows(AsansorApiException.class,
                () -> servis.olustur(yonetici,istek(parola),null,List.of(mock(MultipartFile.class))));
        verifyNoInteractions(encoder);
    }
}
