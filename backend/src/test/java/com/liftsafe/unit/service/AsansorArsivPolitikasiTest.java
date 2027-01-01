package com.liftsafe.unit.service;

import com.liftsafe.dto.*;
import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorRepository;
import com.liftsafe.service.AsansorServisi;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class AsansorArsivPolitikasiTest extends ArsivTestVerisi {
    @Mock AsansorRepository repo;
    @Mock EntityManager em;
    AsansorServisi servis;

    @BeforeEach
    void hazirla() {
        servis = new AsansorServisi(repo, em, SAAT);
    }

    @Test
    @DisplayName("Süre dolmadan ilişkili kayıtlara bakılmadan silme engellenir")
    void sureDolmadanSilinemez() {
        arsivHazirla(1);
        silmeReddedilir(SIL, HttpStatus.CONFLICT, "devam ediyor");
        verify(repo, never()).korunanKayitVar(anyLong(), anyLong());
    }

    @ParameterizedTest
    @CsvSource({"YANLIS,neden,true", "AS-01,neden,false"})
    @DisplayName("Yanlış kod veya eksik onay silmeyi engeller")
    void silmeDogrulamasi(String kod, String neden, boolean onay) {
        arsivHazirla(0);
        silmeReddedilir(new Arsiv.Silme(3L, kod, neden, onay), HttpStatus.BAD_REQUEST, "açık onay");
        verify(repo, never()).korunanKayitVar(anyLong(), anyLong());
    }

    private void silmeReddedilir(Arsiv.Silme istek, HttpStatus durum, String mesaj) {
        when(repo.yuklemeIcinKilitle(ID, SIRKET)).thenReturn(Optional.of(kayit));
        var once = kayit.getKayitDurumu();
        var hata = assertThrows(AsansorApiException.class, () -> servis.kaliciSil(oturum, ID, istek));
        assertEquals(durum, hata.getDurum());
        assertTrue(hata.getMessage().contains(mesaj));
        assertEquals(once, kayit.getKayitDurumu());
        ekleriDogrula();
        // Reddedilen istekte fiziksel silme veya başarılı işlem kaydı yok.
        verify(repo, never()).delete(any(Asansor.class));
        verify(repo, never()).deleteById(anyLong());
        verify(repo, never()).save(any());
        verifyNoInteractions(em);
    }
}
