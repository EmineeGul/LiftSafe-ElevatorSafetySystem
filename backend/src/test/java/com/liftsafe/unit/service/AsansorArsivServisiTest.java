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
import org.junit.jupiter.api.function.Executable;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class AsansorArsivServisiTest extends ArsivTestVerisi {
    @Mock AsansorRepository repo;
    @Mock EntityManager em;
    AsansorServisi servis;

    @BeforeEach
    void hazirla() {
        servis = new AsansorServisi(repo, em, SAAT);
    }

    @Captor ArgumentCaptor<AsansorIslemi> gecmis;

    private void durumHazirla(KayitDurumu durum) {
        // Yeni kayıt aktiftir. Pasif kayıt için açık bir ayarlayıcı yok.
        if (durum == KayitDurumu.PASIF) {
            setField(kayit, "kayitDurumu", durum);
        }
    }

    void kilitHazirla() {
        when(repo.yuklemeIcinKilitle(ID, SIRKET)).thenReturn(Optional.of(kayit));
    }

    void yazmaHazirla() {
        kilitHazirla();
        when(em.getReference(Kullanici.class, KIM)).thenReturn(kim);
    }

    void korunanAlanlar(AsansorOlusturmaIstegi once) {
        assertEquals(ID, kayit.getId());
        assertThat(kayit).extracting("sirket").isSameAs(sirket);
        assertEquals(SIRKET, sirket.getId());
        // Teknik alanlar, kod, bakım ve denetim tarihleri birlikte karşılaştırılır.
        assertEquals(once, kayit.bilgileri());
        assertEquals(Asansor.Uygunluk.UYGUNSUZ, kayit.getUygunluk());
        ekleriDogrula();
    }

    void tekGecmis(String tur, String aciklama) {
        // Tek kalıcılaştırma geçmişe ait olmalı, yeni asansör oluşturulmamalı.
        verify(em).persist(gecmis.capture());
        assertThat(gecmis.getValue()).extracting("asansor", "kullanici", "islemTuru", "aciklama")
                .containsExactly(kayit, kim, tur, aciklama);
        verify(em).getReference(Kullanici.class, KIM);
        verifyNoMoreInteractions(em);
        verify(repo).yuklemeIcinKilitle(ID, SIRKET);
        verifyNoMoreInteractions(repo);
    }

    @Test
    void arsivlemeBilgileriKorur() {
        var once = kayit.bilgileri();
        yazmaHazirla();

        servis.arsivle(oturum, ID, ISTEK);

        assertEquals(KayitDurumu.ARSIVLENMIS, kayit.getKayitDurumu());
        assertThat(kayit).extracting("oncekiDurum", "arsivleyen", "guncelleyen").containsExactly(KayitDurumu.AKTIF, kim, kim);
        assertEquals(AN, kayit.getArsivTarihi());
        assertEquals(OffsetDateTime.parse("2025-02-28T01:15:00+03:00"), kayit.getSilmeTarihi());
        assertEquals(Neden.DEVIR, kayit.getArsivNedeni());
        assertEquals("Firma değişti", kayit.getArsivAciklamasi());
        korunanAlanlar(once);
        verify(repo).acikBakimVar(oturum.sirket().id(), ID);
        tekGecmis("Asansör arşivlendi", "Bakım hizmeti başka firmaya geçti — Firma değişti");
    }

    @Test
    @DisplayName("Açık bakım varsa asansör değişmeden kalır ve arşiv geçmişi yazılmaz")
    void acikBakimArsiviEngeller() {
        yazmaHazirla();
        var once = kayit.getKayitDurumu();
        // Geciken planlar da sorgudan aynı açık bakım işaretiyle gelir.
        when(repo.acikBakimVar(SIRKET, ID)).thenReturn(true);

        var hata = assertThrows(AsansorApiException.class, () -> servis.arsivle(oturum, ID, ISTEK));

        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertTrue(hata.getMessage().contains("bakımı"));
        assertEquals(once, kayit.getKayitDurumu());
        assertNull(kayit.getArsivTarihi());
        assertNull(kayit.getSilmeTarihi());
        verify(repo).acikBakimVar(SIRKET, ID);
        verify(em, never()).persist(any());
    }

    @Test
    void geriYuklemeKimligiVeDurumuKorur() {
        var durum = KayitDurumu.PASIF;
        setField(kayit, "kayitDurumu", durum);
        var once = kayit.bilgileri();
        arsivHazirla(365);
        yazmaHazirla();
        var sonra = new AsansorServisi(repo, em, Clock.offset(SAAT, Duration.ofDays(366)));

        sonra.geriYukle(oturum, ID, DONUS);

        assertEquals(durum, kayit.getKayitDurumu());
        assertThat(kayit).extracting("oncekiDurum", "arsivleyen", "arsivTarihi", "arsivNedeni",
                "arsivAciklamasi", "silmeTarihi").containsOnlyNulls();
        korunanAlanlar(once);
        tekGecmis("Asansör geri yüklendi", "Önceki durum geri getirildi: " + durum);
    }

    @Test
    @DisplayName("Arşiv kaydında güncelleme kontrolü form işlenmeden önce devreye girer")
    void arsivdeDuzenlemeEngellenir() {
        arsivHazirla(1);
        when(repo.findByIdAndSirket_Id(ID, SIRKET)).thenReturn(Optional.of(kayit));
        var form = mock(AsansorGuncellemeIstegi.class);
        var hata = assertThrows(AsansorApiException.class, () -> servis.guncelle(oturum, ID, form));
        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertTrue(hata.getMessage().contains("salt okunur"));
        verifyNoInteractions(form, em);
        verify(repo).findByIdAndSirket_Id(ID, SIRKET);
        verifyNoMoreInteractions(repo);
    }

    enum Islem { ARSIVLE, DON, SIL }

    void uygula(Islem islem, OturumBilgisi o) {
        switch (islem) {
            case ARSIVLE -> servis.arsivle(o, ID, ISTEK);
            case DON -> servis.geriYukle(o, ID, DONUS);
            case SIL -> servis.kaliciSil(o, ID, SIL);
        }
    }

    @Test
    void eskiSurumReddedilir() {
        arsivHazirla(1);
        setField(kayit, "surum", 4L);
        kilitHazirla();
        var hata = reddet(HttpStatus.CONFLICT, () -> servis.kaliciSil(oturum, ID, SIL));
        assertTrue(hata.getMessage().contains("Kayıt değişti"));
        assertTrue(kayit.arsivde());
    }

    @ParameterizedTest
    @CsvSource({"ARSIVLE", "DON", "SIL"})
    @DisplayName("Başka şirketin oturumunda kapsam dışı kayıt bulunamadı olarak döner")
    void digerSirketKaydaErisemez(Islem islem) {
        // Kapsamlı arama boş döner. Kimlik tek başına sorgulanmamalı.
        var hata = assertThrows(AsansorApiException.class, () -> uygula(islem, yonetici(20L)));
        assertEquals(HttpStatus.NOT_FOUND, hata.getDurum());
        verify(repo).yuklemeIcinKilitle(ID, 20L);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(em);
    }

    @ParameterizedTest
    @CsvSource({"ARSIVLE", "DON", "SIL"})
    @DisplayName("Teknisyen ve şirketi olmayan yönetici veri katmanına ulaşamaz")
    void yetkisizIslemReddedilir(Islem islem) {
        var teknisyen = new OturumBilgisi(KIM, "Ada", "Test", "", List.of("TEKNISYEN"), oturum.sirket());
        var sirketsiz = new OturumBilgisi(KIM, "Ada", "Test", "", oturum.roller(), null);
        for (var o : List.of(teknisyen, sirketsiz)) {
            var hata = assertThrows(AsansorApiException.class, () -> uygula(islem, o));
            assertEquals(HttpStatus.FORBIDDEN, hata.getDurum());
        }
        verifyNoInteractions(repo, em);
    }

    private AsansorApiException reddet(HttpStatus durum, Executable islem) {
        var hata = assertThrows(AsansorApiException.class, islem);
        assertEquals(durum, hata.getDurum());
        verify(repo).yuklemeIcinKilitle(ID, SIRKET);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(em);
        return hata;
    }

    @ParameterizedTest
    @CsvSource({"AS-01,'   ',true", "AS-02,Taşınma,true", "AS-01,Taşınma,false"})
    void eksikSilmeOnayiArsiviKorur(String kod, String neden, boolean onay) {
        arsivHazirla(1);
        kilitHazirla();
        var istek = new Arsiv.Silme(3L, kod, neden, onay);

        reddet(HttpStatus.BAD_REQUEST, () -> servis.kaliciSil(oturum, ID, istek));

        assertTrue(kayit.arsivde());
    }
}
