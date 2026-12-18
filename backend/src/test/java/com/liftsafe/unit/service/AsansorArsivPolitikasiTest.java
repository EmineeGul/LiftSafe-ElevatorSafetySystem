package com.liftsafe.unit.service;

import com.liftsafe.dto.*;
import com.liftsafe.entity.*;
import com.liftsafe.entity.Asansor.KayitDurumu;
import com.liftsafe.entity.Asansor.Neden;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.ReflectionTestUtils.setField;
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

    @ParameterizedTest
    @ValueSource(ints = {-1, 3650001})
    @DisplayName("Yapılandırma alt ve üst sınırı dışında servis kurulamaz")
    void gecersizSureReddedilir(int gun) {
        assertThrows(IllegalArgumentException.class, () -> new AsansorServisi(repo, em, SAAT, gun));
    }

    @ParameterizedTest
    @CsvSource({"0,2024-12-31", "1,2025-01-01", "90,2025-03-31"})
    @DisplayName("Arşiv süresi İstanbul saatini koruyarak yıl sınırından geçer")
    void yapilandirilanGunEklenir(int gun, LocalDate beklenen) {
        var saat = Clock.fixed(Instant.parse("2024-12-30T22:15:00Z"), SAAT.getZone());
        when(repo.yuklemeIcinKilitle(ID, SIRKET)).thenReturn(Optional.of(kayit));
        when(em.getReference(Kullanici.class, KIM)).thenReturn(kim);

        new AsansorServisi(repo, em, saat, gun).arsivle(oturum, ID, new Arsiv.Istek(3L, Neden.SOZLESME, null));

        assertEquals(beklenen.atTime(1, 15).atOffset(ZoneOffset.ofHours(3)), kayit.getSilmeTarihi());
        assertEquals("", kayit.getArsivAciklamasi());
    }

    @ParameterizedTest
    @CsvSource({"-1,false","0,true","1,true"})
    @DisplayName("Sınırın bir nanosaniye öncesi, tam anı ve sonrası saklanan tarihe göre değerlendirilir")
    void saklananTarihYeniAyaraUstundur(long fark, boolean doldu) {
        arsivHazirla(365);
        var sinir = Instant.parse("2025-02-27T22:15:00Z");
        var saat = Clock.fixed(sinir.plusNanos(fark), SAAT.getZone());
        // Yeni politika eski kaydın süresini öne çekemez veya uzatamaz.
        var yeni = new AsansorServisi(repo, em, saat, doldu ? 500 : 0);
        when(repo.findByIdAndSirket_Id(ID, SIRKET)).thenReturn(Optional.of(kayit));

        var bilgi = yeni.detay(oturum, ID).asansor().arsiv();
        var karar = yeni.silmeUygunlugu(oturum, ID);

        assertEquals(sinir, bilgi.silmeTarihi().toInstant());
        assertEquals(doldu, bilgi.doldu());
        assertEquals(karar, bilgi.silme());
        assertFalse(karar.uygun());
        assertThat(karar.engel()).contains(doldu ? "doğrulanamıyor" : "devam ediyor");
    }

    @ParameterizedTest
    @EnumSource(value = KayitDurumu.class, names = {"AKTIF", "PASIF"})
    @DisplayName("Aktif ve pasif asansör doğrudan silinemez")
    void arsivDisiSilinemez(KayitDurumu durum) {
        setField(kayit, "kayitDurumu", durum);
        silmeReddedilir(SIL, HttpStatus.CONFLICT, "Yalnızca arşivdeki");
        assertEquals(durum, kayit.getKayitDurumu());
    }

    @Test
    @DisplayName("Süre dolmadan ilişkili kayıtlara bakılmadan silme engellenir")
    void sureDolmadanSilinemez() {
        arsivHazirla(1);
        silmeReddedilir(SIL, HttpStatus.CONFLICT, "devam ediyor");
        verify(repo, never()).korunanKayitVar(anyLong(), anyLong());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Süre dolsa bile yükümlülük doğrulanamaz, ilişkili kayıt varsa ayrıca bildirilir")
    void sureSonundaSilinemez(boolean iliski) {
        kayit.arsivle(kim, AN.minusDays(2), 1, Neden.DEVIR, "");
        when(repo.korunanKayitVar(ID, SIRKET)).thenReturn(iliski);
        var hata = silmeReddedilir(SIL, HttpStatus.CONFLICT, "doğrulanamıyor");
        verify(repo).korunanKayitVar(ID, SIRKET);
        assertEquals(iliski, hata.getMessage().contains("İlişkili"));
    }

    @ParameterizedTest
    @CsvSource({"YANLIS,neden,true", "AS-01,'  ',true", "AS-01,neden,false"})
    @DisplayName("Kod, neden ve açık onay ayrı ayrı zorunludur")
    void silmeDogrulamasi(String kod, String neden, boolean onay) {
        arsivHazirla(0);
        silmeReddedilir(new Arsiv.Silme(3L, kod, neden, onay), HttpStatus.BAD_REQUEST, "açık onay");
        verify(repo, never()).korunanKayitVar(anyLong(), anyLong());
    }

    private AsansorApiException silmeReddedilir(Arsiv.Silme istek, HttpStatus durum, String mesaj) {
        when(repo.yuklemeIcinKilitle(ID, SIRKET)).thenReturn(Optional.of(kayit));
        var once = kayit.getKayitDurumu();
        var hata = assertThrows(AsansorApiException.class, () -> servis.kaliciSil(oturum, ID, istek));
        assertEquals(durum, hata.getDurum());
        assertThat(hata).hasMessageContaining(mesaj);
        assertEquals(once, kayit.getKayitDurumu());
        ekleriDogrula();
        // Reddedilen istekte fiziksel silme veya başarılı işlem kaydı yok.
        verify(repo, never()).delete(any(Asansor.class));
        verify(repo, never()).deleteById(anyLong());
        verify(repo, never()).save(any());
        verifyNoInteractions(em);
        return hata;
    }
}
