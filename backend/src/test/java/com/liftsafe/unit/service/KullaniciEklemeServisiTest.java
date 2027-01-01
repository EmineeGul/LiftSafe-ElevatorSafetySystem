package com.liftsafe.unit.service;

import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import com.liftsafe.service.KullaniciEklemeServisi;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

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
}
