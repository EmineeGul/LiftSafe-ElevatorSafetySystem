package com.liftsafe.unit.service;

import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.liftsafe.repository.AsansorBelgesiRepository;
import com.liftsafe.repository.AsansorFotografiRepository;
import com.liftsafe.service.AsansorDosyaServisi;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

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

    enum Islem { FOTOGRAF_YUKLE, BELGE_YUKLE, FOTOGRAF_SIL, BELGE_SIL, ANA_YAP }

    @ParameterizedTest
    @EnumSource(Islem.class)
    @DisplayName("Arşivde ekler değiştirilemez ve dosya depolarına yazılmaz")
    void arsivdeYazmaEngellenir(Islem islem) {
        when(repo.yuklemeIcinKilitle(ID, SIRKET)).thenReturn(Optional.of(kayit));
        var dosya = new MockMultipartFile("dosya", new byte[]{1});
        var hata = assertThrows(AsansorApiException.class, () -> {
            switch (islem) {
                case FOTOGRAF_YUKLE -> servis.fotografYukle(oturum, ID, UUID.randomUUID(), true, dosya);
                case BELGE_YUKLE -> servis.belgeYukle(oturum, ID, UUID.randomUUID(), "Bakım Raporu", dosya);
                case FOTOGRAF_SIL -> servis.sil(oturum, ID, 2L, true);
                case BELGE_SIL -> servis.sil(oturum, ID, 2L, false);
                case ANA_YAP -> servis.anaYap(oturum, ID, 2L);
            }
        });
        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertThat(hata).hasMessageContaining("salt okunur");
        // Kilit sonrası dosya işlemleri ve geçmiş yazımı başlamamalı.
        verify(repo).yuklemeIcinKilitle(ID, SIRKET);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(fotograflar, belgeler, em);
        ekleriDogrula();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Arşivdeki fotoğraf ve belgenin bilgileri ve içeriği şirket kapsamında okunur")
    void eklerOkunabilir(boolean fotograf) {
        when(repo.findByIdAndSirket_Id(ID, SIRKET)).thenReturn(Optional.of(kayit));
        var bilgi = fotograf ? resim.yanit() : belge.yanit();
        if (fotograf) {
            when(fotograflar.listele(ID, SIRKET)).thenReturn(List.of(bilgi));
            when(fotograflar.findByIdAndAsansor_IdAndAsansor_Sirket_Id(2L, ID, SIRKET)).thenReturn(Optional.of(resim));
        } else {
            when(belgeler.listele(ID, SIRKET)).thenReturn(List.of(bilgi));
            when(belgeler.findByIdAndAsansor_IdAndAsansor_Sirket_Id(2L, ID, SIRKET)).thenReturn(Optional.of(belge));
        }
        assertThat(servis.listele(oturum, ID, fotograf)).containsExactly(bilgi);
        var icerik = servis.icerik(oturum, ID, 2L, fotograf);
        assertEquals(bilgi.dosyaAdi(), icerik.ad());
        assertArrayEquals(fotograf ? new byte[]{1} : new byte[]{2}, icerik.baytlar());
        verifyNoInteractions(em);
    }
}
