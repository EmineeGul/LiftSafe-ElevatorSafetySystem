package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.BakimBulgu;
import com.liftsafe.entity.BakimTaslak;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.*;
import com.liftsafe.service.*;
import com.liftsafe.service.BakimTamamlamaServisi.Onay;
import com.liftsafe.service.BakimTaslakServisi.Alanlar;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.*;
import java.util.*;

import static com.liftsafe.dto.Bakim.Durum.*;
import static com.liftsafe.dto.Bakim.Sonuc.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

class BakimGerceklestirmeTest {
    private final OffsetDateTime an = OffsetDateTime.parse("2026-12-20T22:15:00Z");
    private final Clock saat = Clock.fixed(an.toInstant(), ZoneOffset.UTC);
    private final OturumBilgisi teknisyen = kisi(1, 2, "TEKNISYEN");
    private final BakimRepository repo = mock(BakimRepository.class);
    private final BakimBulguRepository bulgular = mock(BakimBulguRepository.class);
    private final BakimTaslakRepository taslaklar = mock(BakimTaslakRepository.class);
    private final JdbcTemplate db = mock(JdbcTemplate.class);
    private final BakimServisi bakim = new BakimServisi(repo, saat);
    private final BakimBulguServisi bulgu = new BakimBulguServisi(bakim, repo, bulgular, saat, new ObjectMapper());
    private final BakimKanitServisi kanit = new BakimKanitServisi(db, bakim, repo, saat);
    private final BakimTaslakServisi taslak = new BakimTaslakServisi(bakim, repo, taslaklar, bulgular, new ObjectMapper(), saat);
    private final BakimTamamlamaServisi bitir = new BakimTamamlamaServisi(bakim, taslak, repo, bulgular, db, saat);

    private static OturumBilgisi kisi(long sirket, long id, String rol) {
        return new OturumBilgisi(id, "Ali", "Can", "a@example.invalid", List.of(rol),
                new OturumBilgisi.SirketBilgisi(sirket, "Firma"));
    }

    private void gorev(Durum durum) {
        when(repo.gorevDurumu(eq(1L), eq(2L), eq(3L), anyBoolean())).thenReturn(Optional.of(durum));
    }

    private void reddet(HttpStatus beklenen, Executable islem) {
        assertEquals(beklenen, assertThrows(AsansorApiException.class, islem).getDurum());
    }

    private KontrolMaddesi madde(String sonuc, String metin, boolean izin, String kanitTuru) {
        return new KontrolMaddesi(4, 1, 1, "Kabin", "Kapı", izin, sonuc, metin, 5, an, "Ali Can",
                !kanitTuru.isEmpty(), kanitTuru.equals("foto"), kanitTuru.equals("pdf"), 0, 0);
    }

    private void kontrol(String sonuc) {
        gorev(DEVAM_EDIYOR);
        when(repo.maddeler(1, 3, 4L)).thenReturn(List.of(madde(sonuc, "Kilit bozuk", false, "")));
    }

    @Test
    void atananTeknisyenBirKezBaslatir() {
        gorev(PLANLANDI);
        var detay = mock(Detay.class);
        when(repo.detay(1, an.toLocalDate(), 3)).thenReturn(Optional.of(detay));
        doAnswer(i -> {
            when(detay.baslamaIslemi()).thenReturn(i.getArgument(3, OffsetDateTime.class));
            gorev(DEVAM_EDIYOR);
            return null;
        }).when(repo).baslat(eq(1L), eq(2L), eq(3L), any());
        assertEquals(an, bakim.baslat(teknisyen, 3).baslamaIslemi());
        var sonra = new BakimServisi(repo, Clock.offset(saat, Duration.ofMinutes(10)));
        assertEquals(an, sonra.baslat(teknisyen, 3).baslamaIslemi());
        verify(repo).baslat(anyLong(), anyLong(), anyLong(), any());
    }

    @Test
    void rolAtamaVeSirketSiniriniKorur() {
        gorev(PLANLANDI);
        reddet(FORBIDDEN, () -> bakim.baslat(kisi(1, 2, "SIRKET_ADMIN"), 3));
        reddet(NOT_FOUND, () -> bakim.baslat(kisi(1, 9, "TEKNISYEN"), 3));
        var yabanci = kisi(9, 2, "TEKNISYEN");
        reddet(NOT_FOUND, () -> bakim.baslat(yabanci, 3));
        reddet(NOT_FOUND, () -> kanit.icerik(yabanci, 3, 7));
        verifyNoInteractions(db);
        verify(repo, never()).baslat(anyLong(), anyLong(), anyLong(), any());
    }

    @ParameterizedTest
    @EnumSource(value = Durum.class, names = {"TAMAMLANDI", "IPTAL_EDILDI", "GECIKTI"})
    void kapaliVeyaGecikmisGoreviBaslatmaz(Durum durum) {
        gorev(durum);
        reddet(CONFLICT, () -> bakim.baslat(teknisyen, 3));
    }

    @ParameterizedTest
    @EnumSource(value = KontrolSonucu.class, names = {"UYGUN", "UYGUN_DEGIL", "UYGULANAMAZ"})
    void kontroluKaydederVeEskiSurumuReddeder(KontrolSonucu sonuc) {
        gorev(DEVAM_EDIYOR);
        String metin = sonuc == KontrolSonucu.UYGUN ? null : "🔧".repeat(1000);
        var istek = new Degerlendirme(sonuc.name(), metin, 4L);
        var kayit = madde(sonuc.name(), metin, true, "");
        when(repo.maddeler(1, 3, 4L)).thenReturn(List.of(kayit));
        when(repo.degerlendir(1, 3, 4, 2, an, sonuc, metin, 4L)).thenReturn(true, false);
        assertEquals(kayit, bakim.degerlendir(teknisyen, 3, 4, istek));
        reddet(CONFLICT, () -> bakim.degerlendir(teknisyen, 3, 4, istek));
    }

    @ParameterizedTest
    @CsvSource({"UYGUN_DEGIL,false,'  '", "UYGULANAMAZ,true,", "UYGULANAMAZ,false,Yok", "UYGUN,false,uzun"})
    void gecersizAciklamaVeyaIzniReddeder(String sonuc, boolean izin, String metin) {
        gorev(DEVAM_EDIYOR);
        when(repo.maddeler(1, 3, 4L)).thenReturn(List.of(madde("DEGERLENDIRILMEDI", null, izin, "")));
        var istek = new Degerlendirme(sonuc, "uzun".equals(metin) ? "a".repeat(1001) : metin, 5L);
        reddet(BAD_REQUEST, () -> bakim.degerlendir(teknisyen, 3, 4, istek));
    }

    @Test
    void tamamlanmisBakimdaKontrolVeKanitDegismez() {
        gorev(TAMAMLANDI);
        reddet(CONFLICT, () -> bakim.degerlendir(teknisyen, 3, 4, new Degerlendirme("UYGUN", null, 5L)));
        reddet(CONFLICT, () -> kanit.kaldir(teknisyen, 3, 7));
        reddet(CONFLICT, () -> kanit.yukle(teknisyen, 3, 4, new MockMultipartFile("dosya", new byte[0]), ""));
        verifyNoInteractions(db);
    }

    @ParameterizedTest
    @CsvSource({"false,Kilit,Bozuk,NORMAL", "true,' ',Bozuk,NORMAL", "true,Kilit,,NORMAL", "true,Kilit,Bozuk,", "true,Kilit,Bozuk,ACIL"})
    void eksikBulguBilgileriniReddeder(boolean kimlik, String baslik, String metin, String oncelik) {
        gorev(DEVAM_EDIYOR);
        var p = new BakimBulguServisi.Istek(kimlik ? UUID.randomUUID() : null, 4, baslik, metin, oncelik, null);
        reddet(BAD_REQUEST, () -> bulgu.olustur(teknisyen, 3, p));
        verifyNoInteractions(bulgular);
    }

    @Test
    void yalnizSorunluMaddeyeTekAcikBulguOlusturur() {
        var id = UUID.randomUUID();
        var p = new BakimBulguServisi.Istek(id, 4, " Kilit ", "Bozuk", "NORMAL", null);
        kontrol("UYGUN");
        reddet(CONFLICT, () -> bulgu.olustur(teknisyen, 3, p));
        kontrol("UYGUN_DEGIL");
        var liste = new ArrayList<BakimBulgu>();
        when(bulgular.findBySirketIdAndBakimId(1L, 3L)).thenReturn(liste);
        when(bulgular.save(any(BakimBulgu.class))).thenAnswer(i -> {
            BakimBulgu b = i.getArgument(0);
            ReflectionTestUtils.setField(b, "id", 8L);
            liste.add(b);
            return b;
        });
        var ilk = bulgu.olustur(teknisyen, 3, p);
        assertEquals("ACIK", ilk.durum());
        assertEquals("Kilit", ilk.baslik());
        assertEquals("BLG-8", ilk.numara());
        assertEquals(ilk, bulgu.olustur(teknisyen, 3, p));
        var farkli = new BakimBulguServisi.Istek(id, 4, "Kilit", "Bozuk", "KRITIK", null);
        reddet(CONFLICT, () -> bulgu.olustur(teknisyen, 3, farkli));
        assertEquals(1, liste.size());
        verify(repo, times(4)).gorevDurumu(1, 2, 3, true);
        verify(repo, times(4)).maddeler(1, 3, 4L);
        verify(repo).bulguGecmisi(eq(1L), eq(3L), eq(2L), eq(an), anyString());
        verifyNoMoreInteractions(repo);
    }

    @ParameterizedTest
    @CsvSource({"png,image/png", "jpg,image/jpeg", "pdf,application/pdf"})
    void kanitiMaddeyeBaglar(String uzanti, String mime) throws Exception {
        kontrol("UYGUN");
        var cikti = new ByteArrayOutputStream();
        if (uzanti.equals("pdf")) {
            String govde = "%PDF-1.4\n1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n";
            int ikinci = govde.length();
            govde += "2 0 obj\n<< /Type /Pages /Kids [] /Count 0 >>\nendobj\n";
            String tablo = "xref\n0 3\n0000000000 65535 f \n0000000009 00000 n \n"
                    + String.format(Locale.ROOT, "%010d 00000 n \n", ikinci);
            cikti.write((govde + tablo + "trailer\n<< /Size 3 /Root 1 0 R >>\nstartxref\n"
                    + govde.length() + "\n%%EOF").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        } else {
            ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), uzanti, cikti);
        }
        String ad = "Kabin." + uzanti;
        byte[] veri = cikti.toByteArray();
        when(db.queryForObject(contains("insert into bakim_kanitlari"), eq(Long.class),
                eq(1L), eq(3L), eq(4L), eq(2L), eq(ad), eq(mime), eq(veri), eq(an))).thenReturn(7L);
        var dosya = new MockMultipartFile("dosya", ad, mime, veri);
        assertEquals(new BakimKanitServisi.Islem(7, an), kanit.yukle(teknisyen, 3, 4, dosya, "Kapı"));
    }

    @Test
    void hataliPdfYapisiVeBoyutAsimindaKanitYazmaz() {
        kontrol("UYGUN");
        var bozuk = new MockMultipartFile("d", "a.pdf", "application/pdf",
                "%PDF-1.4\n1 0 obj endobj\nstartxref\n999\n%%EOF".getBytes());
        reddet(UNSUPPORTED_MEDIA_TYPE, () -> kanit.yukle(teknisyen, 3, 4, bozuk, ""));
        var buyuk = new MockMultipartFile("d", "a.pdf", "application/pdf", new byte[10 * 1024 * 1024 + 1]);
        reddet(PAYLOAD_TOO_LARGE, () -> kanit.yukle(teknisyen, 3, 4, buyuk, ""));
        verifyNoInteractions(db);
    }

    @Test
    void eksikTaslagiSaklarEskiSurumleEzmez() {
        gorev(DEVAM_EDIYOR);
        when(taslaklar.saveAndFlush(any())).thenAnswer(i -> {
            BakimTaslak t = i.getArgument(0);
            ReflectionTestUtils.setField(t, "id", 6L);
            when(taslaklar.findBySirketIdAndBakimId(1, 3)).thenReturn(Optional.of(t));
            return t;
        });
        var alan = new Alanlar("Yağlama", "", "Ses", "", "", "");
        var ilk = taslak.kaydet(teknisyen, 3, new BakimTaslakServisi.Istek(-1L, alan));
        assertEquals(List.of("Genel bakım açıklaması"), ilk.eksikler());
        var eski = new BakimTaslakServisi.Istek(-1L, new Alanlar("", "", "", "", "", ""));
        reddet(CONFLICT, () -> taslak.kaydet(teknisyen, 3, eski));
        assertEquals(alan, taslak.getir(teknisyen, 3).alanlar());
        verify(repo, times(2)).gorevDurumu(1, 2, 3, true);
        verify(repo).gorevDurumu(1, 2, 3, false);
        verifyNoMoreInteractions(repo);
    }

    private void liste(KontrolMaddesi madde, String oncelik) {
        gorev(DEVAM_EDIYOR);
        when(repo.maddeler(1, 3, null)).thenReturn(List.of(madde));
        if (oncelik != null) {
            var b = new BakimBulgu(1, 3, 4, 2, an, "Kilit", "Bozuk", oncelik);
            when(bulgular.findBySirketIdAndBakimId(1, 3)).thenReturn(List.of(b));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "UYGUN_DEGIL,KRITIK,KRITIK_BULGU_TESPIT_EDILDI,0",
            "UYGUN_DEGIL,,DUZELTICI_ISLEM_GEREKLI,0",
            "UYGUN,NORMAL,DUZELTICI_ISLEM_GEREKLI,0",
            "UYGUN,,SORUN_TESPIT_EDILMEDI,0",
            "DEGERLENDIRILMEDI,,,1"
    })
    void kontrolVeBulguyaGoreOnerir(String sonuc, String oncelik, Sonuc beklenen, long eksik) {
        liste(madde(sonuc, "Kontrol", false, ""), oncelik);
        var oneri = taslak.oneri(teknisyen, 3);
        assertEquals(beklenen, oneri.sonuc());
        assertEquals(eksik, oneri.zorunluEksik());
    }

    private BakimTamamlamaServisi.Ozet ozet(KontrolMaddesi m, String oncelik, String genel) {
        liste(m, oncelik);
        var t = new BakimTaslak(1, 3);
        ReflectionTestUtils.setField(t, "id", 6L);
        t.duzenle(2, an, "Yağlama", genel, "");
        when(taslaklar.findBySirketIdAndBakimId(1, 3)).thenReturn(Optional.of(t));
        var detay = mock(Detay.class);
        when(detay.asansorId()).thenReturn(8L);
        when(detay.baslama()).thenReturn(an.toLocalDate());
        when(detay.baslamaIslemi()).thenReturn(an.minusSeconds(3721));
        when(repo.detay(1, an.toLocalDate(), 3)).thenReturn(Optional.of(detay));
        when(db.queryForObject(anyString(), eq(String.class), eq(1L), eq(3L))).thenReturn("3:2:1");
        when(db.queryForObject(anyString(), eq(Integer.class), eq(1L), eq(3L))).thenReturn(1);
        return bitir.denetle(teknisyen, 3);
    }

    @ParameterizedTest
    @CsvSource({
            "DEGERLENDIRILMEDI,,,'',Tam,kontrol",
            "UYGUN_DEGIL,' ',NORMAL,'',Tam,kontrol",
            "UYGUN_DEGIL,Bozuk,,'',Tam,bulgu",
            "UYGUN,,,foto,Tam,kanit",
            "UYGUN,,,pdf,Tam,kanit",
            "UYGUN,,,herhangi,Tam,kanit",
            "UYGUN,,,'','',genel"
    })
    void eksigiBildirirVeTamamlamaz(String sonuc, String metin, String oncelik, String tur, String genel, String alan) {
        var o = ozet(madde(sonuc, metin, false, tur), oncelik, genel);
        assertTrue(o.eksikler().stream().anyMatch(e -> alan.equals(e.alan())
                && Objects.equals(e.maddeId(), alan.equals("genel") ? null : 4L)));
        var istek = new Onay(true, o.version(), o.oneri().sonuc());
        reddet(CONFLICT, () -> bitir.tamamla(teknisyen, 3, istek));
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void onayGuncelSurumVeOnerilenSonucGerekir() {
        var o = ozet(madde("UYGUN", null, false, ""), null, "Tam");
        assertTrue(o.eksikler().isEmpty());
        var sonuc = o.oneri().sonuc();
        reddet(BAD_REQUEST, () -> bitir.tamamla(teknisyen, 3, new Onay(false, o.version(), sonuc)));
        reddet(CONFLICT, () -> bitir.tamamla(teknisyen, 3, new Onay(true, "eski", sonuc)));
        reddet(CONFLICT, () -> bitir.tamamla(teknisyen, 3, new Onay(true, o.version(), DUZELTICI_ISLEM_GEREKLI)));
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void acikBulguylaBirKezTamamlarVeIstanbulTarihiniKullanir() {
        var o = ozet(madde("UYGUN_DEGIL", "Bozuk", false, ""), "NORMAL", "Parça gerekli");
        assertTrue(o.eksikler().isEmpty());
        var istek = new Onay(true, o.version(), DUZELTICI_ISLEM_GEREKLI);
        var bitis = OffsetDateTime.parse("2026-12-21T01:15:00+03:00");
        var gun = bitis.toLocalDate();
        when(db.update(contains("update bakimlar"), eq(gun), eq(istek.sonuc().name()), eq(bitis),
                eq(2L), eq(1L), eq(3L), eq(2L))).thenReturn(1);
        when(db.update(contains("update asansorler set son_bakim=?, sonraki_bakim="),
                eq(gun), eq(gun), eq(gun), eq(2L), eq(bitis), eq(1L), eq(8L))).thenReturn(1);
        var yanit = bitir.tamamla(teknisyen, 3, istek);
        assertEquals(new BakimTamamlamaServisi.Bitis(3, TAMAMLANDI, istek.sonuc(), bitis, 3721), yanit);
        gorev(TAMAMLANDI);
        reddet(CONFLICT, () -> bitir.tamamla(teknisyen, 3, istek));

        var yazilar = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(db, times(3)).update(yazilar.capture(), any(Object[].class));
        var komutlar = yazilar.getAllValues();
        assertTrue(komutlar.get(0).contains("bakim_durumu='TAMAMLANDI'"));
        assertTrue(komutlar.get(2).contains("BAKIM_TAMAMLANDI"));
        assertFalse(String.join(" ", komutlar).matches("(?is).*(ariza|bulgu|uygunluk|kullanim).*"));
        verify(bulgular, never()).save(any());
    }
}

