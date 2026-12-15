package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.liftsafe.dto.AsansorGecmisYaniti;
import com.liftsafe.dto.AsansorGuncellemeIstegi;
import com.liftsafe.dto.AsansorListeSorgusu;
import com.liftsafe.dto.AsansorOlusturmaIstegi;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.TeknisyenSecenegi;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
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
        assertAll(
                () -> assertEquals(KOD, kayitYakalayici.getValue().bilgileri().kod()),
                () -> assertEquals(istek.istekId(), sonuc.bilgiler().istekId()),
                () -> assertEquals(istek.ad(), sonuc.asansor().ad()),
                () -> assertEquals(istek.kapasite(), sonuc.asansor().kapasite()),
                () -> assertEquals(KULLANICI_ID, sonuc.olusturanId()));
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
    @DisplayName("Gelecekteki üretim yılı servis tarafından reddedilir")
    void gelecektekiUretimYiliReddedilmeli() {
        // Arrange
        var istek = istekOlustur(KOD, BUGUN.getYear() + 1, 1);

        // Act
        var hata = assertThrows(AsansorApiException.class, () -> servis.olustur(oturum, istek));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        assertEquals(Set.of("uretimYili"), hata.getAlanlar().keySet());
        verifyNoInteractions(entityManager, repository);
    }

    @Test
    @DisplayName("Geçersiz montaj, bakım ve denetim sıraları birlikte bildirilir")
    void gecersizTarihIliskileriReddedilmeli() {
        // Arrange: İlişkili üç tarih de kendisinden önce gelmesi gereken tarihten erkendir.
        var istek = istekOlustur(KOD, BUGUN.getYear(), -1);

        // Act
        var hata = assertThrows(AsansorApiException.class, () -> servis.olustur(oturum, istek));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        assertEquals(Set.of("hizmeteBaslama", "sonrakiBakim", "sonrakiDenetim"), hata.getAlanlar().keySet());
        verifyNoInteractions(entityManager, repository);
    }

    @Test
    @DisplayName("Yeni asansörün uygunluk durumu değerlendirilmedi olarak kaydedilir")
    void yeniAsansorunUygunluguDegerlendirilmediOlmali() {
        // Arrange
        var istek = istekOlustur(KOD, BUGUN.getYear(), 1);
        olusturmaBagimliliklariniHazirla(oturum, sirket);
        kaydetmeyiHazirla();

        // Act
        var sonuc = servis.olustur(oturum, istek);

        // Assert
        var kayitYakalayici = ArgumentCaptor.forClass(Asansor.class);
        verify(repository).saveAndFlush(kayitYakalayici.capture());
        assertEquals(Asansor.Uygunluk.DEGERLENDIRILMEDI, kayitYakalayici.getValue().getUygunluk());
        assertEquals("degerlendirilmedi", sonuc.asansor().uygunluk());
    }

    @Test
    @DisplayName("Bulunmayan asansör için 404 hatası üretilir")
    void bulunmayanAsansorHataUretmeli() {
        // Arrange
        when(repository.findByIdAndSirket_Id(ASANSOR_ID, SIRKET_ID)).thenReturn(Optional.empty());

        // Act
        var hata = assertThrows(AsansorApiException.class, () -> servis.detay(oturum, ASANSOR_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, hata.getDurum());
        assertEquals("İstenen kayıt bulunamadı.", hata.getMessage());
    }

    @Test
    @DisplayName("Detay, ekler ve isteğe bağlı bilgiler olmadan da genel, konum ve teknik bilgileri döndürür")
    void detayKayitBilgileriniKorumali() {
        var kayit = mevcutKayit();
        var beklenen = kayit.bilgileri();

        var yanit = servis.detay(oturum, ASANSOR_ID);

        assertAll(
                () -> assertEquals(ASANSOR_ID, yanit.asansor().id()),
                () -> assertEquals("Ana Asansör", yanit.asansor().ad()),
                () -> assertEquals("Test Marka", yanit.asansor().marka()),
                () -> assertEquals("Test Binası", yanit.asansor().bina()),
                () -> assertEquals("Çankaya", yanit.asansor().ilce()),
                () -> assertEquals("Test Caddesi No 1", yanit.bilgiler().adres()),
                () -> assertEquals("Elektrikli", yanit.asansor().tur()),
                () -> assertEquals(630, yanit.asansor().kapasite()),
                () -> assertEquals(5, yanit.bilgiler().durakSayisi()),
                () -> assertEquals(beklenen, yanit.bilgiler()),
                () -> assertNull(yanit.bilgiler().seriNumarasi()),
                () -> assertNull(yanit.bilgiler().teknikNotlar()),
                () -> assertNull(yanit.guncelleyenAdi()),
                () -> assertEquals("degerlendirilmedi", yanit.asansor().uygunluk()),
                () -> assertEquals("Henüz Denetlenmedi", yanit.guvenlikDenetimi()),
                () -> assertEquals("Gecikmiş", yanit.asansor().bakimDurumu()));
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Geçmiş filtresi İstanbul saatinde bitiş gününü içerir ve ikinci sayfayı aktarır")
    void gecmisFiltreleriVeSayfalamaAktarilmali() {
        mevcutKayit();
        var istanbul = ZoneId.of("Europe/Istanbul");
        servis = new AsansorServisi(repository, entityManager, SAAT.withZone(istanbul));
        var ilk = OffsetDateTime.parse("2026-06-01T00:00:00+03:00");
        var son = OffsetDateTime.parse("2026-06-16T00:00:00+03:00");
        var sayfa = PageRequest.of(1, 10);
        var satir = new AsansorGecmisYaniti.Satir(91L, son.minusSeconds(1), "Belge eklendi", "Ada Test", "plan.pdf");
        when(repository.gecmis(ASANSOR_ID, SIRKET_ID, satir.tur(), ilk, son, sayfa))
                .thenReturn(new PageImpl<>(List.of(satir), sayfa, 11));

        var sonuc = servis.gecmis(oturum, ASANSOR_ID, satir.tur(), ilk.toLocalDate(), BUGUN, 1);

        assertEquals(List.of(satir), sonuc.kayitlar());
        assertEquals(2, sonuc.toplamSayfa());
        assertEquals(11, sonuc.toplam());
    }

    @Test
    @DisplayName("Şirket kapsamı doğrulanamazsa işlem geçmişine ulaşılmaz")
    void yabanciGecmisOkunamamali() {
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.gecmis(oturum, ASANSOR_ID, "", BUGUN, BUGUN, 0));
        assertEquals(HttpStatus.NOT_FOUND, hata.getDurum());
        verify(repository).findByIdAndSirket_Id(ASANSOR_ID, SIRKET_ID);
        verifyNoMoreInteractions(repository);
    }

    @ParameterizedTest
    @CsvSource({"1, 0", "0, -1", "0, 214748365"})
    @DisplayName("Ters tarih aralığı ve geçersiz sayfa geçmiş sorgusundan önce reddedilir")
    void gecersizGecmisFiltresiReddedilmeli(int gunFarki, int sayfa) {
        mevcutKayit();
        var hata = assertThrows(AsansorApiException.class,
                () -> servis.gecmis(oturum, ASANSOR_ID, "", BUGUN.plusDays(gunFarki), BUGUN, sayfa));
        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        verify(repository, never()).gecmis(any(), any(), any(), any(), any(), any());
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
            veri.put("ad", "  Servis Asansörü  ").put("marka", "Yeni Marka").put("model", "B");
            veri.put("bina", "Yeni Bina").put("il", "Malatya").put("ilce", "Yeşilyurt").put("adres", "Test Sokak");
            veri.put("tur", "Hidrolik").put("kapasite", 800).put("kisiSayisi", 10).put("durakSayisi", 9);
            veri.put("seyirMesafesi", 25.5).put("nominalHiz", 1.25).put("teknikNotlar", "  Yeni not  ");
            veri.put("bakimPeriyodu", "Aylık").put("sonrakiBakim", BUGUN.plusDays(4).toString());
            veri.put("sonrakiDenetim", BUGUN.plusDays(15).toString());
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
        assertSame(sirket, ReflectionTestUtils.getField(kayit, "sirket"));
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
        assertEquals("Yeni Marka", bilgi.marka());
        assertEquals("B", bilgi.model());
        assertEquals("Yeni Bina", bilgi.bina());
        assertEquals("Malatya", bilgi.il());
        assertEquals("Yeşilyurt", bilgi.ilce());
        assertEquals("Test Sokak", bilgi.adres());
        assertEquals("Hidrolik", bilgi.tur());
        assertEquals(800, bilgi.kapasite());
        assertEquals(10, bilgi.kisiSayisi());
        assertEquals(9, bilgi.durakSayisi());
        assertEquals(new BigDecimal("25.5"), bilgi.seyirMesafesi());
        assertEquals(new BigDecimal("1.25"), bilgi.nominalHiz());
        assertEquals("Yeni not", bilgi.teknikNotlar());
        assertEquals("Aylık", bilgi.bakimPeriyodu());
        assertEquals(BUGUN.plusDays(4), bilgi.sonrakiBakim());
        assertEquals(BUGUN.plusDays(15), bilgi.sonrakiDenetim());
        assertEquals("Yaklaşan", yanit.asansor().bakimDurumu());
        verify(repository).baskaKayittaKodVar(SIRKET_ID, ASANSOR_ID, KOD);
        verify(repository, never()).save(any());
        verify(repository, never()).saveAndFlush(any());
        verify(entityManager, never()).persist(any(Asansor.class));
        var islem = ArgumentCaptor.forClass(AsansorIslemi.class);
        var sira = inOrder(repository, entityManager);
        sira.verify(repository).flush();
        sira.verify(entityManager).persist(islem.capture());
        assertThat(islem.getValue()).extracting("asansor", "kullanici", "islemTuru")
                .containsExactly(kayit, kullanici, "Asansör güncellendi");
        String aciklama = (String) ReflectionTestUtils.getField(islem.getValue(), "aciklama");
        assertThat(aciklama).contains("Asansör adı: Ana Asansör → Servis Asansörü", "Taşıma kapasitesi: 630 → 800",
                        "İlçe: Çankaya → Yeşilyurt", "Teknik notlar: — → Yeni not")
                .doesNotContain("Asansör kodu:", "Montaj tarihi:", "sirketId", eski.istekId().toString(), oturum.eposta());
    }

    @Test
    @DisplayName("Kod karşılaştırması mevcut kimliği dışlar ve yalnızca oturum şirketindeki çakışmayı reddeder")
    void normalizeKodSirketKapsamindaDenetlenmeli() {
        var kayit = mevcutKayit();
        var istek = guncellemeIstegi(kayit, veri -> veri.put("kod", "  aS-002  "));
        when(repository.baskaKayittaKodVar(SIRKET_ID, ASANSOR_ID, "AS-002")).thenReturn(true);
        var hata = assertThrows(AsansorApiException.class, () -> servis.guncelle(oturum, ASANSOR_ID, istek));
        assertEquals(HttpStatus.CONFLICT, hata.getDurum());
        assertEquals(Set.of("kod"), hata.getAlanlar().keySet());
        assertEquals(KOD, kayit.bilgileri().kod());
        verifyNoInteractions(entityManager);
        verify(repository, never()).flush();
    }

    @Test
    @DisplayName("Başka şirkette kullanılan kod oturum şirketinde boşsa normalize edilerek kaydedilir")
    void baskaSirkettekiKodKabulEdilmeli() {
        var kayit = mevcutKayit();
        var istek = guncellemeIstegi(kayit, veri -> veri.put("kod", " as-002 "));
        when(repository.baskaKayittaKodVar(anyLong(), eq(ASANSOR_ID), eq("AS-002")))
                .thenAnswer(cagri -> Long.valueOf(DIGER_SIRKET_ID).equals(cagri.getArgument(0)));
        var sonuc = servis.guncelle(oturum, ASANSOR_ID, istek);
        assertEquals("AS-002", sonuc.asansor().kod());
        verify(repository).baskaKayittaKodVar(SIRKET_ID, ASANSOR_ID, "AS-002");
        verify(entityManager).persist(any(AsansorIslemi.class));
    }

    @Test
    @DisplayName("Değişmeyen normalize değerler son güncelleyeni ve geçmişi değiştirmez")
    void degisiklikYoksaIslemYazilmamali() {
        var kayit = mevcutKayit();
        var eski = kayit.bilgileri();
        when(entityManager.getReference(Kullanici.class, KULLANICI_ID)).thenReturn(kullanici);
        var istek = guncellemeIstegi(kayit, veri -> veri.put("kod", " as-001 ").put("teknikNotlar", "   "));

        var sonuc = servis.guncelle(oturum, ASANSOR_ID, istek);

        assertEquals(eski, sonuc.bilgiler());
        assertNull(ReflectionTestUtils.getField(kayit, "guncelleyen"));
        verify(repository, never()).flush();
        verify(entityManager, never()).persist(any());
    }

    @Test
    @DisplayName("Boşluk ve null ile isteğe bağlı alanlar ve açık istekle teknisyen ataması temizlenir")
    void opsiyonelBilgilerTemizlenebilmeli() {
        var kayit = mevcutKayit();
        ReflectionTestUtils.setField(kayit, "teknisyenId", 42L);
        ReflectionTestUtils.setField(kayit, "teknikPersonel", "Ali Usta");
        ReflectionTestUtils.setField(kayit, "teknikNotlar", "Eski not");
        var istek = guncellemeIstegi(kayit, veri -> veri.put("personeliKaldir", true)
                .put("teknikNotlar", "   ").putNull("binaTuru").putNull("sonrakiBakim"));

        var sonuc = servis.guncelle(oturum, ASANSOR_ID, istek);

        assertNull(sonuc.bilgiler().teknikNotlar());
        assertNull(sonuc.bilgiler().binaTuru());
        assertNull(sonuc.bilgiler().teknikPersonel());
        assertNull(sonuc.teknisyenId());
        assertNull(sonuc.bilgiler().sonrakiBakim());
        assertEquals("Bakım Planı Oluşturulmadı", sonuc.asansor().bakimDurumu());
        verify(entityManager).persist(any(AsansorIslemi.class));
    }

    @Test
    @DisplayName("Yeni seçim yoksa eski serbest metin personel adı korunur")
    void eskiPersonelAdiKorunmali() {
        var kayit = mevcutKayit();
        ReflectionTestUtils.setField(kayit, "teknikPersonel", "Önceki Usta");
        var istek = guncellemeIstegi(kayit, veri -> veri.put("ad", "Yeni ad").put("teknikPersonel", "Başka Ad"));
        var sonuc = servis.guncelle(oturum, ASANSOR_ID, istek);
        assertEquals("Önceki Usta", sonuc.bilgiler().teknikPersonel());
        assertNull(sonuc.teknisyenId());
        verify(repository, never()).teknisyenler(anyLong());
    }

    @Test
    @DisplayName("Teknisyen adı oturum şirketinin uygun personel listesinden alınır")
    void teknisyenSecimiKimlikleYapilmali() {
        var kayit = mevcutKayit();
        var adaylar = List.of(new TeknisyenSecenegi(41L, "Can Usta"), new TeknisyenSecenegi(42L, "Ada Usta"));
        when(repository.teknisyenler(SIRKET_ID)).thenReturn(adaylar);
        var istek = guncellemeIstegi(kayit, veri -> veri.put("teknisyenId", 42).put("teknikPersonel", "Başka Ad"));

        var yanit = servis.guncelle(oturum, ASANSOR_ID, istek);

        assertEquals(42L, yanit.teknisyenId());
        assertEquals("Ada Usta", yanit.bilgiler().teknikPersonel());
        verify(repository).teknisyenler(SIRKET_ID);
    }

    @Test
    @DisplayName("Şirketin aktif teknisyen listesinde bulunmayan kimlik atanamaz")
    void uygunOlmayanPersonelReddedilmeli() {
        var kayit = mevcutKayit();
        // Aktiflik, rol ve şirket filtreleri repository sorgusundadır. Servis sadece sonucunu görür.
        when(repository.teknisyenler(SIRKET_ID)).thenReturn(List.of(new TeknisyenSecenegi(41L, "Ada Usta")));
        var istek = guncellemeIstegi(kayit, veri -> veri.put("teknisyenId", 42));
        var hata = assertThrows(AsansorApiException.class, () -> servis.guncelle(oturum, ASANSOR_ID, istek));
        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        assertEquals(Set.of("teknikPersonel"), hata.getAlanlar().keySet());
        assertNull(kayit.getTeknisyenId());
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Planlar veritabanındaki gerçekleşmiş tarihlerle karşılaştırılır ve alan hataları birlikte döner")
    void guncellemedeGerceklesmisTarihlerEsasAlinmali() {
        var kayit = mevcutKayit();
        var eski = kayit.bilgileri();
        var istek = guncellemeIstegi(kayit, veri -> veri
                .put("uretimYili", BUGUN.getYear() + 1)
                .put("hizmeteBaslama", eski.montajTarihi().minusDays(1).toString())
                .put("sonBakim", BUGUN.minusYears(1).toString())
                .put("sonDenetim", BUGUN.minusYears(1).toString())
                .put("sonrakiBakim", eski.sonBakim().minusDays(1).toString())
                .put("sonrakiDenetim", eski.sonDenetim().minusDays(1).toString())
                .putNull("il"));

        var hata = assertThrows(AsansorApiException.class, () -> servis.guncelle(oturum, ASANSOR_ID, istek));

        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        assertEquals(Set.of("uretimYili", "hizmeteBaslama", "sonrakiBakim", "sonrakiDenetim", "il"),
                hata.getAlanlar().keySet());
        assertEquals(eski, kayit.bilgileri());
        verifyNoInteractions(entityManager);
        verify(repository, never()).flush();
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
    @DisplayName("Yanıt, yazma sonrası kayıt zamanını ve yeni sürümü içerir")
    void yazmaSonrasiBilgilerDonmeli() {
        var kayit = mevcutKayit();
        var istek = guncellemeIstegi(kayit, veri -> veri.put("ad", "Yeni ad"));
        var zaman = OffsetDateTime.now(SAAT);
        // Burada JPA yerine kontrollü sonuç vererek yanıtın flush sonrasında oluşturulduğunu sınarız.
        doAnswer(cagri -> {
            ReflectionTestUtils.setField(kayit, "guncellemeTarihi", zaman);
            ReflectionTestUtils.setField(kayit, "surum", 4L);
            return null;
        }).when(repository).flush();

        var yanit = servis.guncelle(oturum, ASANSOR_ID, istek);

        assertEquals(zaman, yanit.guncellemeTarihi());
        assertEquals(4L, yanit.surum());
    }

    @Test
    @DisplayName("Aynı isimli farklı teknisyene geçiş de kişisel kimlik yazmadan geçmişe girer")
    void ayniAdliTeknisyenDegisikligiKaydedilmeli() {
        var kayit = mevcutKayit();
        ReflectionTestUtils.setField(kayit, "teknisyenId", 41L);
        ReflectionTestUtils.setField(kayit, "teknikPersonel", "Ada Usta");
        when(repository.teknisyenler(SIRKET_ID)).thenReturn(List.of(
                new TeknisyenSecenegi(41L, "Ada Usta"), new TeknisyenSecenegi(42L, "Ada Usta")));
        var istek = guncellemeIstegi(kayit, veri -> veri.put("teknisyenId", 42));

        var yanit = servis.guncelle(oturum, ASANSOR_ID, istek);

        assertEquals(42L, yanit.teknisyenId());
        var islem = ArgumentCaptor.forClass(AsansorIslemi.class);
        verify(entityManager).persist(islem.capture());
        assertThat(islem.getValue()).extracting("aciklama")
                .isEqualTo("Teknisyen ataması değişti (aynı ad): Ada Usta");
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
