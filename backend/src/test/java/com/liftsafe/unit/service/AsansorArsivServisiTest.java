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
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.function.Executable;
import org.springframework.dao.DataAccessResourceFailureException;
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

    @ParameterizedTest
    @EnumSource(value = KayitDurumu.class, names = {"AKTIF", "PASIF"})
    @DisplayName("Yönetici kaydı önceki durum, gerekçe, ekler ve teknik bilgiler korunarak arşivler")
    void arsivlemeBilgileriKorur(KayitDurumu durum) {
        setField(kayit, "kayitDurumu", durum);
        var once = kayit.bilgileri();
        yazmaHazirla();

        servis.arsivle(oturum, ID, ISTEK);

        assertEquals(KayitDurumu.ARSIVLENMIS, kayit.getKayitDurumu());
        assertThat(kayit).extracting("oncekiDurum", "arsivleyen", "guncelleyen").containsExactly(durum, kim, kim);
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
        assertThat(hata.getMessage()).contains("bakımı");
        assertEquals(once, kayit.getKayitDurumu());
        assertNull(kayit.getArsivTarihi());
        assertNull(kayit.getSilmeTarihi());
        verify(repo).acikBakimVar(SIRKET, ID);
        verify(em, never()).persist(any());
    }

    @ParameterizedTest
    @CsvSource({"AKTIF,0", "PASIF,0", "AKTIF,366", "PASIF,366"})
    @DisplayName("Süre öncesi ve sonrası dönüş eski durumu getirir ve arşiv alanlarını temizler")
    void geriYuklemeKimligiVeDurumuKorur(KayitDurumu durum, int gun) {
        setField(kayit, "kayitDurumu", durum);
        var once = kayit.bilgileri();
        arsivHazirla(365);
        yazmaHazirla();
        var sonra = new AsansorServisi(repo, em, Clock.offset(SAAT, Duration.ofDays(gun)));

        sonra.geriYukle(oturum, ID, DONUS);

        assertEquals(durum, kayit.getKayitDurumu());
        assertThat(kayit).extracting("oncekiDurum", "arsivleyen", "arsivTarihi", "arsivNedeni",
                "arsivAciklamasi", "silmeTarihi").containsOnlyNulls();
        korunanAlanlar(once);
        tekGecmis("Asansör geri yüklendi", "Önceki durum geri getirildi: " + durum);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    @DisplayName("Diğer nedeni anlamlı açıklama olmadan kaydedilemez")
    void digerAciklamaGerektirir(String metin) {
        kilitHazirla();
        reddet(HttpStatus.BAD_REQUEST, () -> servis.arsivle(oturum, ID, new Arsiv.Istek(3L, Neden.DIGER, metin)));
        assertFalse(kayit.arsivde());
    }

    @Test
    @DisplayName("İkinci arşivleme mevcut tarihi ve açıklamayı değiştiremez")
    void tekrarArsivlenemez() {
        kayit.arsivle(kim, AN.minusDays(4), 7, Neden.DIGER, "Eski");
        kilitHazirla();
        reddet(HttpStatus.CONFLICT, () -> servis.arsivle(oturum, ID, ISTEK));
        assertEquals(AN.minusDays(4), kayit.getArsivTarihi());
        assertEquals("Eski", kayit.getArsivAciklamasi());
    }

    @ParameterizedTest
    @EnumSource(value = KayitDurumu.class, names = {"AKTIF", "PASIF"})
    @DisplayName("Arşiv dışındaki kayıt geri yüklenemez")
    void arsivDisindanDonulemez(KayitDurumu durum) {
        setField(kayit, "kayitDurumu", durum);
        kilitHazirla();
        reddet(HttpStatus.CONFLICT, () -> servis.geriYukle(oturum, ID, DONUS));
        assertEquals(durum, kayit.getKayitDurumu());
    }

    @Test
    @DisplayName("Arşiv kaydında güncelleme kontrolü form işlenmeden önce devreye girer")
    void arsivdeDuzenlemeEngellenir() {
        arsivHazirla(1);
        when(repo.findByIdAndSirket_Id(ID, SIRKET)).thenReturn(Optional.of(kayit));
        var form = mock(AsansorGuncellemeIstegi.class);
        var hata = assertThrows(AsansorApiException.class, () -> servis.guncelle(oturum, ID, form));
        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertThat(hata).hasMessageContaining("salt okunur");
        verifyNoInteractions(form, em);
        verify(repo).findByIdAndSirket_Id(ID, SIRKET);
        verifyNoMoreInteractions(repo);
    }

    enum Islem { ARSIVLE, DON, SIL, DETAY, UYGUNLUK, LISTE }

    void uygula(Islem islem, OturumBilgisi o) {
        switch (islem) {
            case ARSIVLE -> servis.arsivle(o, ID, ISTEK);
            case DON -> servis.geriYukle(o, ID, DONUS);
            case SIL -> servis.kaliciSil(o, ID, SIL);
            case DETAY -> servis.detay(o, ID);
            case UYGUNLUK -> servis.silmeUygunlugu(o, ID);
            case LISTE -> servis.arsiv(o, new Arsiv.Sorgu(null,null,null,null,null,null,null,null));
        }
    }

    @ParameterizedTest
    @EnumSource(value = Islem.class, names = {"ARSIVLE","DON","SIL"})
    @DisplayName("Sürüm çakışması değişiklik ve geçmiş yazımını engeller")
    void eskiSurumReddedilir(Islem islem) {
        if (islem != Islem.ARSIVLE) arsivHazirla(1);
        setField(kayit, "surum", 4L);
        kilitHazirla();
        var hata = reddet(HttpStatus.CONFLICT, () -> uygula(islem, oturum));
        assertThat(hata).hasMessageContaining("Kayıt değişti");
        assertEquals(islem != Islem.ARSIVLE, kayit.arsivde());
    }

    @ParameterizedTest
    @EnumSource(value = Islem.class, mode = EnumSource.Mode.EXCLUDE, names = "LISTE")
    @DisplayName("Başka şirketin oturumunda kapsam dışı kayıt bulunamadı olarak döner")
    void digerSirketKaydaErisemez(Islem islem) {
        // Kapsamlı arama boş döner. Kimlik tek başına sorgulanmamalı.
        var hata = assertThrows(AsansorApiException.class, () -> uygula(islem, yonetici(20L)));
        assertEquals(HttpStatus.NOT_FOUND, hata.getDurum());
        if (islem == Islem.DETAY || islem == Islem.UYGUNLUK) verify(repo).findByIdAndSirket_Id(ID, 20L);
        else verify(repo).yuklemeIcinKilitle(ID, 20L);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(em);
    }

    @ParameterizedTest
    @EnumSource(value = Islem.class, names = {"ARSIVLE","DON","SIL"})
    @DisplayName("Bulunmayan asansörde değişiklik yapılmaz")
    void olmayanKayitReddedilir(Islem islem) {
        reddet(HttpStatus.NOT_FOUND, () -> uygula(islem, oturum));
    }

    @ParameterizedTest
    @EnumSource(Islem.class)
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

    @Test
    @DisplayName("Kilit sorgusunun hatası yutulmaz ve başarılı işlem kaydı yazılmaz")
    void depoHatasiIletilir() {
        var hata = new DataAccessResourceFailureException("Kilit alınamadı");
        when(repo.yuklemeIcinKilitle(ID, SIRKET)).thenThrow(hata);
        assertSame(hata, assertThrows(DataAccessResourceFailureException.class, () -> servis.arsivle(oturum, ID, ISTEK)));
        verifyNoInteractions(em);
    }

    @ParameterizedTest
    @ValueSource(longs = {10, 20})
    @DisplayName("Arşiv kodu normalize edilerek kendi şirketinde korunur, diğer şirkette kullanılabilir")
    void kodSirketBazindaKorunur(long kapsam) {
        arsivHazirla(365);
        var o = yonetici(kapsam);
        var hedef = kapsam == SIRKET ? sirket : new Sirket("Diğer", "2222222222");
        when(em.find(Sirket.class, kapsam, LockModeType.PESSIMISTIC_WRITE)).thenReturn(hedef);
        when(em.getReference(Kullanici.class, KIM)).thenReturn(kim);
        when(repo.kodVar(kapsam, "AS-01")).thenReturn(kapsam == SIRKET);
        var yeni = istek("  as-01 ");
        if (kapsam == SIRKET) {
            var hata = assertThrows(AsansorApiException.class, () -> servis.olustur(o, yeni));
            assertEquals(HttpStatus.CONFLICT, hata.getDurum());
            assertThat(hata.getAlanlar()).containsKey("kod");
            verify(repo, never()).saveAndFlush(any());
        } else {
            when(repo.saveAndFlush(any(Asansor.class))).thenAnswer(c -> c.getArgument(0));
            assertEquals("AS-01", servis.olustur(o, yeni).asansor().kod());
        }
        verify(repo).kodVar(kapsam, kayit.bilgileri().kod());
    }

    private AsansorApiException reddet(HttpStatus durum, Executable islem) {
        var hata = assertThrows(AsansorApiException.class, islem);
        assertEquals(durum, hata.getDurum());
        verify(repo).yuklemeIcinKilitle(ID, SIRKET);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(em);
        return hata;
    }
}
