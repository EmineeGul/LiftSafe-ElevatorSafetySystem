package com.liftsafe.unit.service;

import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.liftsafe.repository.AsansorBelgesiRepository;
import com.liftsafe.repository.AsansorFotografiRepository;
import com.liftsafe.service.AsansorDosyaServisi;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class AsansorArsivDosyaTest extends ArsivTestVerisi {
    @Mock AsansorRepository repo;
    @Mock AsansorFotografiRepository fotograflar;
    @Mock AsansorBelgesiRepository belgeler;
    @Mock EntityManager em;
    @InjectMocks AsansorDosyaServisi servis;

    @BeforeEach
    void hazirla() {
        arsivHazirla(365);
    }

    @Test
    void arsivdeYazmaEngellenir() {
        when(repo.yuklemeIcinKilitle(ID, SIRKET)).thenReturn(Optional.of(kayit));

        var hata = assertThrows(AsansorApiException.class, () -> servis.sil(oturum, ID, 2L, false));

        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertTrue(hata.getMessage().contains("salt okunur"));
        // Kilit sonrası dosya işlemleri ve geçmiş yazımı başlamamalı.
        verify(repo).yuklemeIcinKilitle(ID, SIRKET);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(fotograflar, belgeler, em);
        ekleriDogrula();
    }
}
