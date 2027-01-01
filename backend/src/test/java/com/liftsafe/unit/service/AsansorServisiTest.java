package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.liftsafe.dto.AsansorGuncellemeIstegi;
import com.liftsafe.dto.AsansorListeSorgusu;
import com.liftsafe.dto.AsansorOlusturmaIstegi;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.Asansor;
import com.liftsafe.entity.AsansorIslemi;
import com.liftsafe.entity.Kullanici;
import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorRepository;
import com.liftsafe.service.AsansorServisi;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsansorServisiTest {

    private static final long SIRKET_ID = 10L;
    private static final long DIGER_SIRKET_ID = 20L;
    private static final long KULLANICI_ID = 7L;
    private static final long ASANSOR_ID = 30L;
    private static final String KOD = "AS-001";
    private static final Clock SAAT = Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate BUGUN = LocalDate.now(SAAT);

    @Mock
    private AsansorRepository repository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private Kullanici kullanici;

    @Captor
    private ArgumentCaptor<Specification<Asansor>> filtreYakalayici;

    private AsansorServisi servis;
    private Sirket sirket;
    private OturumBilgisi oturum;

    @BeforeEach
    void servisiHazirla() {
        // Sabit saatle tarih kuralları her çalıştırmada aynı sonucu verir.
        servis = new AsansorServisi(repository, entityManager, SAAT);
        sirket = new Sirket("Test Şirketi", "1234567890");
        oturum = oturumOlustur(KULLANICI_ID, SIRKET_ID);
    }

    @Test
    @DisplayName("Geçerli bilgilerle asansör kaydedilir ve kod normalize edilir")
    void gecerliBilgilerleAsansorOlusturulmali() {
        // Arrange
        var istek = istekOlustur("  as-001  ", BUGUN.getYear(), 1);
        olusturmaBagimliliklariniHazirla(oturum, sirket);
        kaydetmeyiHazirla();
        when(kullanici.getId()).thenReturn(KULLANICI_ID);

        // Act
        var sonuc = servis.olustur(oturum, istek);

        // Assert
        var kayitYakalayici = ArgumentCaptor.forClass(Asansor.class);
        verify(repository).saveAndFlush(kayitYakalayici.capture());
        // Yeni kaydın ilk uygunluk durumu yanıta da yansımalı.
        var kayit = kayitYakalayici.getValue();
        assertEquals(KOD, kayit.bilgileri().kod());
        assertEquals(Asansor.Uygunluk.DEGERLENDIRILMEDI, kayit.getUygunluk());
        assertEquals("degerlendirilmedi", sonuc.asansor().uygunluk());
        assertEquals(istek.istekId(), sonuc.bilgiler().istekId());
        assertEquals(istek.ad(), sonuc.asansor().ad());
        assertEquals(istek.kapasite(), sonuc.asansor().kapasite());
        assertEquals(KULLANICI_ID, sonuc.olusturanId());
    }

    @Test
    @DisplayName("Aynı şirket içinde aynı asansör kodu tekrar kullanılamaz")
    void ayniSirketteTekrarEdenKodReddedilmeli() {
        // Arrange
        var istek = istekOlustur("  as-001  ", BUGUN.getYear(), 1);
        olusturmaBagimliliklariniHazirla(oturum, sirket);
        when(repository.kodVar(SIRKET_ID, KOD)).thenReturn(true);

        // Act
        var hata = assertThrows(AsansorApiException.class, () -> servis.olustur(oturum, istek));

        // Assert
        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertEquals(Set.of("kod"), hata.getAlanlar().keySet());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Farklı şirketler aynı asansör kodunu kullanabilir")
    void farkliSirketlerdeAyniKodKullanilabilmeli() {
        // Arrange
        var digerSirket = new Sirket("Diğer Şirket", "1234567891");
        var digerOturum = oturumOlustur(8L, DIGER_SIRKET_ID);
        var ilkIstek = istekOlustur(KOD, BUGUN.getYear(), 1);
        var ikinciIstek = istekOlustur(KOD, BUGUN.getYear(), 1);
        olusturmaBagimliliklariniHazirla(oturum, sirket);
        olusturmaBagimliliklariniHazirla(digerOturum, digerSirket);
        kaydetmeyiHazirla();

        // Act
        var ilkKayit = servis.olustur(oturum, ilkIstek);
        var ikinciKayit = servis.olustur(digerOturum, ikinciIstek);

        // Assert
        // Aynı kodun iki ayrı şirket kapsamında sorgulandığını doğrula.
        verify(repository).kodVar(SIRKET_ID, KOD);
        verify(repository).kodVar(DIGER_SIRKET_ID, KOD);
        verify(repository, times(2)).saveAndFlush(any(Asansor.class));
        assertEquals(KOD, ilkKayit.asansor().kod());
        assertEquals(KOD, ikinciKayit.asansor().kod());
    }

    @Test
    @DisplayName("Başka şirkete ait asansörün detayına erişilemez")
    void baskaSirketinAsansoruneErisilememeli() {
        // Arrange
        var digerSirket = new Sirket("Diğer Şirket", "1234567891");
        var digerOturum = oturumOlustur(8L, DIGER_SIRKET_ID);
        var kayit = new Asansor(digerSirket, kullanici, istekOlustur(KOD, BUGUN.getYear(), 1));
        when(repository.findByIdAndSirket_Id(ASANSOR_ID, DIGER_SIRKET_ID)).thenReturn(Optional.of(kayit));
        when(repository.findByIdAndSirket_Id(ASANSOR_ID, SIRKET_ID)).thenReturn(Optional.empty());

        // Act
        var sahipSonucu = servis.detay(digerOturum, ASANSOR_ID);
        var hata = assertThrows(AsansorApiException.class, () -> servis.detay(oturum, ASANSOR_ID));

        // Assert
        assertEquals(KOD, sahipSonucu.asansor().kod());
        // Yabancı kayıt ile olmayan kayıt aynı mesajı vermeli.
        assertEquals("İstenen kayıt bulunamadı.", hata.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, hata.getDurum());
        verify(repository).findByIdAndSirket_Id(ASANSOR_ID, SIRKET_ID);
    }

    @Test
    @DisplayName("Asansör listesi oturumdaki şirkete göre filtrelenir ve sayfalanır")
    void sirketeAitAsansorlerListelenmeli() {
        // Arrange
        var sorgu = new AsansorListeSorgusu(null, null, null, null, null, null,
                null, null, 0, 1, null, null);
        var sayfalama = PageRequest.of(0, 1, Sort.by("kod", "id"));
        var kayit = new Asansor(sirket, kullanici, istekOlustur(KOD, BUGUN.getYear(), 1));
        when(repository.findAll(ArgumentMatchers.<Specification<Asansor>>any(), eq(sayfalama)))
                .thenReturn(new PageImpl<>(List.of(kayit), sayfalama, 2));

        // Act
        var sonuc = servis.listele(oturum, sorgu);

        // Assert
        assertEquals(1, sonuc.kayitlar().size());
        assertEquals(KOD, sonuc.kayitlar().get(0).kod());
        assertEquals(2L, sonuc.toplam());
        assertEquals(2, sonuc.sayfaSayisi());
        verify(repository).findAll(filtreYakalayici.capture(), eq(sayfalama));

        // Servisin ilettiği filtredeki şirket koşulunu Criteria mock'larıyla incele.
        Root<Asansor> kok = mock();
        Path<Sirket> sirketYolu = mock();
        Path<Long> kimlikYolu = mock();
        CriteriaBuilder kosulOlusturucu = mock();
        when(kok.<Sirket>get("sirket")).thenReturn(sirketYolu);
        when(sirketYolu.<Long>get("id")).thenReturn(kimlikYolu);

        filtreYakalayici.getValue().toPredicate(kok, null, kosulOlusturucu);

        verify(kosulOlusturucu).equal(kimlikYolu, SIRKET_ID);
    }

    @Test
    @DisplayName("Kendi koduyla güncelleme aynı kaydı değiştirir ve yalnızca düzenlenebilir alanları aktarır")
    void guncellemeKayitButunlugunuKorumali() {
        var kayit = mevcutKayit();
        var eski = kayit.bilgileri();
        var olusturma = kayit.getOlusturmaTarihi();
        ReflectionTestUtils.setField(kayit, "uygunluk", Asansor.Uygunluk.KOSULLU);
        guncelleyeniHazirla();
        var istek = guncellemeIstegi(kayit, veri -> {
            veri.put("ad", "  Servis Asansörü  ");
            // İstek modeline ait olmayan alanlar güncellemeye taşınmamalı.
            veri.put("id", 999).put("sirketId", DIGER_SIRKET_ID).put("olusturanId", 99);
            veri.put("uygunluk", "UYGUN").put("kayitDurumu", "PASIF").put("guvenlikDenetimi", "Başarılı");
            veri.put("sonBakim", BUGUN.toString()).put("sonDenetim", BUGUN.toString());
            veri.put("olusturmaTarihi", "2025-12-01T00:00:00Z");
        });

        var yanit = servis.guncelle(oturum, ASANSOR_ID, istek);

        var bilgi = yanit.bilgiler();
        assertEquals(kayit.bilgileri(), bilgi);
        assertEquals(ASANSOR_ID, yanit.asansor().id());
        assertTrue(sirket == ReflectionTestUtils.getField(kayit, "sirket"));
        assertEquals(eski.istekId(), bilgi.istekId());
        assertEquals(12L, yanit.olusturanId());
        assertEquals("İlk Yönetici", yanit.olusturanAdi());
        assertEquals(olusturma, yanit.olusturmaTarihi());
        assertEquals("Yeni Yönetici", yanit.guncelleyenAdi());
        assertEquals("kosullu", yanit.asansor().uygunluk());
        assertEquals("Aktif", yanit.asansor().kayitDurumu());
        assertEquals("Henüz Denetlenmedi", yanit.guvenlikDenetimi());
        assertEquals(eski.sonBakim(), bilgi.sonBakim());
        assertEquals(eski.sonDenetim(), bilgi.sonDenetim());
        assertEquals(eski.montajTarihi(), bilgi.montajTarihi());
        assertEquals("Servis Asansörü", yanit.asansor().ad());
        verify(repository).baskaKayittaKodVar(SIRKET_ID, ASANSOR_ID, KOD);
        verify(repository, never()).save(any());
        verify(repository, never()).saveAndFlush(any());
        verify(entityManager, never()).persist(any(Asansor.class));
        verify(repository).flush();
        verify(entityManager).persist(any(AsansorIslemi.class));
    }

    @Test
    @DisplayName("Bulunmayan ve şirket dışında kalan asansörler güncellemede aynı 404 yanıtını üretir")
    void kapsamDisiKayitGuncellenememeli() {
        var kayit = new Asansor(sirket, kullanici, istekOlustur(KOD, BUGUN.getYear(), 1));
        var istek = guncellemeIstegi(kayit, veri -> veri.put("ad", "Yeni ad"));
        var yabanci = oturumOlustur(88L, DIGER_SIRKET_ID);

        var erisim = assertThrows(AsansorApiException.class, () -> servis.guncelle(yabanci, ASANSOR_ID, istek));
        var eksik = assertThrows(AsansorApiException.class, () -> servis.guncelle(oturum, 99L, istek));

        assertEquals(HttpStatus.NOT_FOUND, erisim.getDurum());
        assertEquals(HttpStatus.NOT_FOUND, eksik.getDurum());
        assertEquals(eksik.getMessage(), erisim.getMessage());
        verify(repository).findByIdAndSirket_Id(ASANSOR_ID, DIGER_SIRKET_ID);
        verify(repository).findByIdAndSirket_Id(99L, SIRKET_ID);
        verify(repository, never()).baskaKayittaKodVar(any(), any(), any());
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Yönetici olmayan kullanıcı güncelleme, geçmiş ve teknisyen sorgusu yapamaz")
    void yetkisizIslemlerDepoyaUlasmamali() {
        var denetci = new OturumBilgisi(90L, "Ada", "Test", "ada@example.invalid", List.of("DENETCI"), oturum.sirket());
        var kayit = new Asansor(sirket, kullanici, istekOlustur(KOD, BUGUN.getYear(), 1));
        var istek = guncellemeIstegi(kayit, veri -> veri.put("ad", "Yeni ad"));
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(AsansorApiException.class,
                () -> servis.guncelle(denetci, ASANSOR_ID, istek)).getDurum());
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(AsansorApiException.class,
                () -> servis.gecmis(denetci, ASANSOR_ID, "", BUGUN, BUGUN, 0)).getDurum());
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(AsansorApiException.class,
                () -> servis.teknisyenler(denetci)).getDurum());
        verifyNoInteractions(entityManager, repository);
    }

    @Test
    @DisplayName("Form sürümü eski ise veri değişmeden 409 döner")
    void eskiSurumReddedilmeli() {
        var kayit = mevcutKayit();
        var eski = kayit.bilgileri();
        var istek = guncellemeIstegi(kayit, veri -> veri.put("ad", "Eski form"));
        ReflectionTestUtils.setField(kayit, "surum", kayit.getSurum() + 1);

        var hata = assertThrows(AsansorApiException.class, () -> servis.guncelle(oturum, ASANSOR_ID, istek));

        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertEquals(eski, kayit.bilgileri());
        verify(repository, never()).flush();
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Yazma sırasında sürüm çakışması olursa başarılı güncelleme geçmişi oluşturulmaz")
    void yazmaCakismasindaGecmisYazilmamali() {
        var kayit = mevcutKayit();
        var istek = guncellemeIstegi(kayit, veri -> veri.put("ad", "Yeni ad"));
        doThrow(new OptimisticLockingFailureException("Sürüm çakışması")).when(repository).flush();

        assertThrows(OptimisticLockingFailureException.class, () -> servis.guncelle(oturum, ASANSOR_ID, istek));

        verify(entityManager, never()).persist(any());
    }

    @Test
    void uygunlukIcinTeknikKararGerekir() {
        var kaynak = mock(AsansorRepository.Kanit.class);
        mevcutKayit();
        when(repository.uygunlukKaniti(SIRKET_ID, ASANSOR_ID)).thenReturn(kaynak);
        when(kaynak.getSonuc()).thenReturn("SORUN_TESPIT_EDILMEDI");
        assertEquals(Asansor.Uygunluk.DEGERLENDIRILMEDI, servis.degerlendir(oturum, ASANSOR_ID).karar());
        when(kaynak.getTeknik()).thenReturn("UYGUN");
        assertEquals(Asansor.Uygunluk.UYGUN, servis.degerlendir(oturum, ASANSOR_ID).karar());
        when(kaynak.getSonuc()).thenReturn("DUZELTICI_ISLEM_GEREKLI");
        assertEquals(Asansor.Uygunluk.KOSULLU, servis.degerlendir(oturum, ASANSOR_ID).karar());
        when(kaynak.getKritik()).thenReturn(1L);
        assertEquals(Asansor.Uygunluk.UYGUNSUZ, servis.degerlendir(oturum, ASANSOR_ID).karar());
    }

    @Test
    void degisenKanitiReddederVeGuncelKarariGecmiseYazar() {
        var a = mevcutKayit();
        var kaynak = mock(AsansorRepository.Kanit.class);
        when(repository.uygunlukKaniti(SIRKET_ID, ASANSOR_ID)).thenReturn(kaynak);
        when(repository.yuklemeIcinKilitle(ASANSOR_ID, SIRKET_ID)).thenReturn(Optional.of(a));
        when(kaynak.getTeknik()).thenReturn("UYGUN");
        var eski = servis.degerlendir(oturum, ASANSOR_ID);
        when(kaynak.getSonuc()).thenReturn("KRITIK_BULGU_TESPIT_EDILDI");
        assertThrows(AsansorApiException.class, () -> servis.uygunluguOnayla(oturum, ASANSOR_ID, eski));
        verifyNoInteractions(entityManager);
        servis.uygunluguOnayla(oturum, ASANSOR_ID, servis.degerlendir(oturum, ASANSOR_ID));
        assertEquals(Asansor.Uygunluk.UYGUNSUZ, a.getUygunluk());
        verify(entityManager).persist(any(AsansorIslemi.class));
    }

    @Test
    void eksikDenetimEskiKarariSilmez() {
        var a = mevcutKayit();
        ReflectionTestUtils.setField(a, "uygunluk", Asansor.Uygunluk.UYGUNSUZ);
        when(repository.uygunlukKaniti(SIRKET_ID, ASANSOR_ID)).thenReturn(mock(AsansorRepository.Kanit.class));
        when(repository.yuklemeIcinKilitle(ASANSOR_ID, SIRKET_ID)).thenReturn(Optional.of(a));
        var onay = servis.degerlendir(oturum, ASANSOR_ID);
        assertThrows(AsansorApiException.class, () -> servis.uygunluguOnayla(oturum, ASANSOR_ID, onay));
        assertEquals(Asansor.Uygunluk.UYGUNSUZ, a.getUygunluk());
        verifyNoInteractions(entityManager);
    }

    @Test
    void yabanciAsansorunKanitiOkunmaz() {
        assertThrows(AsansorApiException.class, () -> servis.degerlendir(oturum, ASANSOR_ID));
        verify(repository).findByIdAndSirket_Id(ASANSOR_ID, SIRKET_ID);
        verifyNoMoreInteractions(repository);
    }

    private Asansor mevcutKayit() {
        var olusturan = new Kullanici("İlk", "Yönetici", "ilk@example.invalid", "test");
        ReflectionTestUtils.setField(olusturan, "id", 12L);
        var kayit = new Asansor(sirket, olusturan, istekOlustur(KOD, BUGUN.getYear(), 1));
        // JPA olmadan kalıcı kayıt kimliği, zaman ve sürümünü hazırla.
        ReflectionTestUtils.setField(kayit, "id", ASANSOR_ID);
        ReflectionTestUtils.setField(kayit, "surum", 3L);
        ReflectionTestUtils.setField(kayit, "olusturmaTarihi", SAAT.instant().minusSeconds(86400).atOffset(ZoneOffset.UTC));
        when(repository.findByIdAndSirket_Id(ASANSOR_ID, SIRKET_ID)).thenReturn(Optional.of(kayit));
        return kayit;
    }

    private void guncelleyeniHazirla() {
        when(entityManager.getReference(Kullanici.class, KULLANICI_ID)).thenReturn(kullanici);
        when(kullanici.getAd()).thenReturn("Yeni");
        when(kullanici.getSoyad()).thenReturn("Yönetici");
    }

    // Tam güncelleme gövdesini mevcut kayıttan türet, yalnızca senaryonun alanlarını değiştir.
    private static AsansorGuncellemeIstegi guncellemeIstegi(Asansor kayit, Consumer<ObjectNode> degistir) {
        var donusturucu = new ObjectMapper().registerModule(new JavaTimeModule())
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        ObjectNode veri = donusturucu.valueToTree(kayit.bilgileri());
        veri.put("surum", kayit.getSurum());
        degistir.accept(veri);
        return donusturucu.convertValue(veri, AsansorGuncellemeIstegi.class);
    }

    private void olusturmaBagimliliklariniHazirla(OturumBilgisi oturum, Sirket sirket) {
        when(entityManager.find(Sirket.class, oturum.sirket().id(), LockModeType.PESSIMISTIC_WRITE))
                .thenReturn(sirket);
        when(entityManager.getReference(Kullanici.class, oturum.kullaniciId())).thenReturn(kullanici);
    }

    private void kaydetmeyiHazirla() {
        // Repository, servisin oluşturduğu kaydı yanıta dönüştürülmek üzere geri verir.
        when(repository.saveAndFlush(any(Asansor.class))).thenAnswer(cagri -> cagri.getArgument(0));
    }

    private static OturumBilgisi oturumOlustur(long kullaniciId, long sirketId) {
        return new OturumBilgisi(kullaniciId, "Test", "Yönetici", "test@example.invalid",
                List.of("SIRKET_ADMIN"), new OturumBilgisi.SirketBilgisi(sirketId, "Test Şirketi"));
    }

    private static AsansorOlusturmaIstegi istekOlustur(String kod, int uretimYili, int tarihFarki) {
        LocalDate montaj = BUGUN.minusDays(90);
        LocalDate sonBakim = BUGUN.minusDays(30);
        LocalDate sonDenetim = BUGUN.minusDays(60);
        return new AsansorOlusturmaIstegi(UUID.randomUUID(), kod, "Ana Asansör", "Test Marka", "Model A",
                null, uretimYili, montaj, montaj.plusDays(tarihFarki), "Test Binası", "Konut",
                "Ankara", "Çankaya", null, null, "Test Caddesi No 1", null, "Elektrikli",
                "Yolcu Asansörü", 630, 8, 5, null, null, null, null, null,
                sonBakim, null, sonBakim.plusDays(tarihFarki),
                sonDenetim, sonDenetim.plusDays(tarihFarki), null, null);
    }
}
