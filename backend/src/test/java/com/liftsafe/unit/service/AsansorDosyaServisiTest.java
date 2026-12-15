package com.liftsafe.unit.service;

import com.liftsafe.dto.AsansorDosyaYaniti;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorBelgesiRepository;
import com.liftsafe.repository.AsansorFotografiRepository;
import com.liftsafe.repository.AsansorRepository;
import com.liftsafe.service.AsansorDosyaServisi;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class AsansorDosyaServisiTest {
    private static final long SIRKET = 10L, ASANSOR = 30L, DOSYA = 50L;
    private static final int MIB = 1024 * 1024;
    private static final String TUR = "Bakım Raporu";
    private static final UUID YUKLEME = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final OturumBilgisi oturum = new OturumBilgisi(7L, "Ada", "Test", "ada@example.invalid",
            List.of("SIRKET_ADMIN"), new OturumBilgisi.SirketBilgisi(SIRKET, "Test"));
    @Mock AsansorRepository asansorler;
    @Mock AsansorFotografiRepository fotograflar;
    @Mock AsansorBelgesiRepository belgeler;
    @Mock EntityManager entityManager;
    @Mock Asansor asansor;
    @Mock Kullanici kullanici;
    @InjectMocks AsansorDosyaServisi servis;

    @ParameterizedTest
    @CsvSource({"0, false, true", "1, false, false", "4, true, true"})
    @DisplayName("İlk fotoğraf ana olur, sonraki yüklemede yalnızca açık seçim ana fotoğrafı değiştirir")
    void fotografYuklemeKurali(long adet, boolean anaIstegi, boolean beklenenAna) {
        yazmaIzni();
        gecmisKullanicisi();
        when(fotograflar.countByAsansor_IdAndAsansor_Sirket_Id(ASANSOR, SIRKET)).thenReturn(adet);
        when(fotograflar.save(any())).thenAnswer(returnsFirstArg());
        var veri = resim("png");
        var dosya = new MockMultipartFile("dosya", "../kat\\kabin.PNG", "text/plain", veri);

        var sonuc = servis.fotografYukle(oturum, ASANSOR, YUKLEME, anaIstegi, dosya);

        assertEquals(beklenenAna, sonuc.ana());
        assertEquals("kabin.PNG", sonuc.dosyaAdi());
        assertEquals("image/png", sonuc.icerikTuru());
        assertEquals(veri.length, sonuc.boyut());
        assertNotNull(sonuc.yuklemeTarihi());
        assertNull(sonuc.belgeTuru());
        var kayit = ArgumentCaptor.forClass(AsansorFotografi.class);
        var sira = inOrder(fotograflar);
        if (anaIstegi) sira.verify(fotograflar).anaFotografiTemizle(ASANSOR, SIRKET);
        else verify(fotograflar, never()).anaFotografiTemizle(anyLong(), anyLong());
        sira.verify(fotograflar).save(kayit.capture());
        assertArrayEquals(veri, kayit.getValue().getIcerik());
        if (anaIstegi) gecmis("kabin.PNG", "Fotoğraf eklendi", "Ana fotoğraf değiştirildi");
        else gecmis("kabin.PNG", "Fotoğraf eklendi");
    }

    @Test
    @DisplayName("Beşinci fotoğraf tam 5 MiB olduğunda kabul edilir")
    void fotografSiniriDahilOlmali() {
        yazmaIzni();
        when(fotograflar.countByAsansor_IdAndAsansor_Sirket_Id(ASANSOR, SIRKET)).thenReturn(4L);
        when(fotograflar.save(any())).thenAnswer(returnsFirstArg());
        // JPEG bitiş işaretinin önüne dolgu baytları ekle.
        byte[] jpeg = resim("jpg");
        byte[] veri = Arrays.copyOf(jpeg, 5 * MIB);
        Arrays.fill(veri, jpeg.length - 2, veri.length - 1, (byte) 0xff);
        veri[veri.length - 1] = (byte) 0xd9;
        var sonuc = servis.fotografYukle(oturum, ASANSOR, YUKLEME, false,
                new MockMultipartFile("dosya", "kabin.jpg", "image/jpeg", veri));
        assertEquals(5 * MIB, sonuc.boyut());
        assertFalse(sonuc.ana());
    }

    @ParameterizedTest
    @CsvSource({"pdf, application/pdf", "png, image/png", "jpg, image/jpeg", "jpeg, image/jpeg"})
    @DisplayName("Teknik belge içeriği, türü ve dosya bilgileri korunur")
    void belgeYuklenmeli(String uzanti, String mime) {
        yazmaIzni();
        gecmisKullanicisi();
        when(belgeler.save(any())).thenAnswer(returnsFirstArg());
        when(belgeler.countByAsansor_IdAndAsansor_Sirket_Id(ASANSOR, SIRKET)).thenReturn(24L);
        byte[] veri = uzanti.equals("pdf") ? pdf() : resim(uzanti);
        String ad = "bakım." + uzanti;

        var sonuc = servis.belgeYukle(oturum, ASANSOR, YUKLEME, TUR,
                new MockMultipartFile("dosya", ad, "application/octet-stream", veri));

        assertEquals(TUR, sonuc.belgeTuru());
        assertEquals(ad, sonuc.dosyaAdi());
        assertEquals(mime, sonuc.icerikTuru());
        assertEquals(veri.length, sonuc.boyut());
        assertNotNull(sonuc.yuklemeTarihi());
        assertNull(sonuc.ana());
        var kayit = ArgumentCaptor.forClass(AsansorBelgesi.class);
        verify(belgeler).save(kayit.capture());
        assertArrayEquals(veri, kayit.getValue().getIcerik());
        gecmis(ad, "Belge eklendi");
    }

    @Test
    @DisplayName("Aynı adlı belgeler ayrı yükleme kimlikleriyle ayrı nesneler olarak kaydedilir")
    void ayniAdEskiIcerigiDegistirmemeli() {
        yazmaIzni();
        when(belgeler.save(any())).thenAnswer(returnsFirstArg());
        var ilk = pdf();
        var ikinci = Arrays.copyOf(ilk, ilk.length + 1);
        ikinci[ilk.length] = '\n';
        for (byte[] veri : List.of(ilk, ikinci)) {
            servis.belgeYukle(oturum, ASANSOR, UUID.randomUUID(), TUR,
                    new MockMultipartFile("dosya", "rapor.pdf", "application/pdf", veri));
        }
        var kayit = ArgumentCaptor.forClass(AsansorBelgesi.class);
        verify(belgeler, times(2)).save(kayit.capture());
        var liste = kayit.getAllValues();
        assertNotSame(liste.get(0), liste.get(1));
        assertArrayEquals(ilk, liste.get(0).getIcerik());
        assertArrayEquals(ikinci, liste.get(1).getIcerik());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Aynı yükleme kimliğinin tekrarı dosyayı ve geçmişi çoğaltmaz")
    void tekrarYuklemedeMevcutKayitDonmeli(boolean fotograf) {
        yazmaIzni();
        var dosya = mock(MultipartFile.class);
        if (fotograf) {
            var kayit = fotograf(false);
            when(fotograflar.findByYuklemeIdAndAsansor_IdAndAsansor_Sirket_Id(YUKLEME, ASANSOR, SIRKET))
                    .thenReturn(Optional.of(kayit));
            assertEquals(kayit.yanit(), servis.fotografYukle(oturum, ASANSOR, YUKLEME, true, dosya));
        } else {
            var kayit = belge();
            when(belgeler.findByYuklemeIdAndAsansor_IdAndAsansor_Sirket_Id(YUKLEME, ASANSOR, SIRKET))
                    .thenReturn(Optional.of(kayit));
            assertEquals(kayit.yanit(), servis.belgeYukle(oturum, ASANSOR, YUKLEME, TUR, dosya));
        }
        verifyNoMoreInteractions(fotograflar, belgeler);
        verifyNoInteractions(dosya, entityManager);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Adet sınırı dolduğunda dosya okunmadan yükleme reddedilir")
    void adetSiniriAsilmamali(boolean fotograf) {
        yazmaIzni();
        var dosya = mock(MultipartFile.class);
        if (fotograf) when(fotograflar.countByAsansor_IdAndAsansor_Sirket_Id(ASANSOR, SIRKET)).thenReturn(5L);
        else when(belgeler.countByAsansor_IdAndAsansor_Sirket_Id(ASANSOR, SIRKET)).thenReturn(25L);
        yuklemeReddedilmeli(fotograf, dosya, CONFLICT);
        verifyNoInteractions(dosya);
    }

    @Test
    @DisplayName("Tanımsız belge türü kaydedilmez")
    void belgeTuruDogrulanmali() {
        yazmaIzni();
        hata(BAD_REQUEST, () -> servis.belgeYukle(oturum, ASANSOR, YUKLEME, "Tanımsız", mock(MultipartFile.class)));
        verify(belgeler, never()).save(any());
        verifyNoInteractions(entityManager);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Boş dosya ve geçersiz içeriğe sahip güvenilir görünen MIME reddedilir")
    void bosVeyaSahteIcerikReddedilmeli(boolean fotograf) {
        yazmaIzni();
        String ad = fotograf ? "kabin.jpg" : "rapor.pdf";
        String mime = fotograf ? "image/jpeg" : "application/pdf";
        yuklemeReddedilmeli(fotograf, new MockMultipartFile("dosya", ad, mime, new byte[0]), BAD_REQUEST);
        yuklemeReddedilmeli(fotograf, new MockMultipartFile("dosya", ad, mime, new byte[]{1, 2, 3}), UNSUPPORTED_MEDIA_TYPE);
        yuklemeReddedilmeli(fotograf, new MockMultipartFile("dosya", "dosya.exe", mime,
                fotograf ? resim("jpg") : pdf()), UNSUPPORTED_MEDIA_TYPE);
    }

    @ParameterizedTest
    @CsvSource({"true, 5", "false, 10"})
    @DisplayName("Boyut sınırını bir bayt aşan dosyanın içeriği belleğe alınmaz")
    void boyutAsimindaIcerikOkunmamali(boolean fotograf, int sinir) throws IOException {
        yazmaIzni();
        var dosya = mock(MultipartFile.class);
        when(dosya.getSize()).thenReturn((long) sinir * MIB + 1);
        yuklemeReddedilmeli(fotograf, dosya, PAYLOAD_TOO_LARGE);
        verify(dosya, never()).getBytes();
    }

    @Test
    @DisplayName("Multipart okuma hatası 400 döndürür ve mevcut ana fotoğrafı değiştirmez")
    void okumaHatasiYonetilmeli() throws IOException {
        yazmaIzni();
        when(fotograflar.countByAsansor_IdAndAsansor_Sirket_Id(ASANSOR, SIRKET)).thenReturn(1L);
        var dosya = mock(MultipartFile.class);
        when(dosya.getBytes()).thenThrow(new IOException("Okunamadı"));
        yuklemeReddedilmeli(true, dosya, BAD_REQUEST);
    }

    @Test
    @DisplayName("Depolama hatası çağırana iletilir ve yükleme geçmişi yazılmaz")
    void kayitHatasindaGecmisOlusmamali() {
        yazmaIzni();
        var sorun = new DataAccessResourceFailureException("Kayıt başarısız");
        when(belgeler.save(any())).thenThrow(sorun);
        var dosya = new MockMultipartFile("dosya", "rapor.pdf", "application/pdf", pdf());
        assertSame(sorun, assertThrows(DataAccessResourceFailureException.class,
                () -> servis.belgeYukle(oturum, ASANSOR, YUKLEME, TUR, dosya)));
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Ana seçiminde önce aynı şirket ve asansördeki eski seçim temizlenir")
    void anaFotografDegistirilmeli() {
        yazmaIzni();
        gecmisKullanicisi();
        var secilen = fotograf(false);
        fotografBul(secilen);
        doAnswer(cagri -> {
            assertFalse(secilen.isAna());
            return null;
        }).when(fotograflar).anaFotografiTemizle(ASANSOR, SIRKET);

        servis.anaYap(oturum, ASANSOR, DOSYA);

        verify(fotograflar).anaFotografiTemizle(ASANSOR, SIRKET);
        assertTrue(secilen.isAna());
        gecmis("kabin.png", "Ana fotoğraf değiştirildi");
    }

    @Test
    @DisplayName("Zaten ana olan fotoğrafı tekrar seçmek geçmiş oluşturmaz")
    void anaSecimiTekrarlanabilmeli() {
        yazmaIzni();
        fotografBul(fotograf(true));
        servis.anaYap(oturum, ASANSOR, DOSYA);
        verify(fotograflar, never()).anaFotografiTemizle(anyLong(), anyLong());
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Ana fotoğraf silinince silme uygulanır ve en eski kalan fotoğraf ana yapılır")
    void silinenAnaFotografinYerineIlkKalanSecilmeli() {
        yazmaIzni();
        gecmisKullanicisi();
        var eski = fotograf(true);
        fotografBul(eski);
        var kalan = new AsansorFotografi(asansor, UUID.randomUUID(), "kat.png", "image/png", resim("png"), false);
        when(fotograflar.findFirstByAsansor_IdAndAsansor_Sirket_IdOrderByIdAsc(ASANSOR, SIRKET))
                .thenReturn(Optional.of(kalan));

        servis.sil(oturum, ASANSOR, DOSYA, true);

        var sira = inOrder(fotograflar);
        sira.verify(fotograflar).delete(eski);
        sira.verify(fotograflar).flush();
        sira.verify(fotograflar).findFirstByAsansor_IdAndAsansor_Sirket_IdOrderByIdAsc(ASANSOR, SIRKET);
        assertTrue(kalan.isAna());
        var islemler = islemleriYakala(2);
        assertThat(islemler).extracting("islemTuru").containsExactly("Fotoğraf silindi", "Ana fotoğraf değiştirildi");
        assertThat(islemler).extracting("aciklama").containsExactly("kabin.png", "kat.png");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Son fotoğraf veya ikincil fotoğraf silinince yeni ana seçim kaydı yazılmaz")
    void yeniAnaGerekmeyenSilme(boolean ana) {
        yazmaIzni();
        gecmisKullanicisi();
        var kayit = fotograf(ana);
        fotografBul(kayit);

        servis.sil(oturum, ASANSOR, DOSYA, true);

        verify(fotograflar).delete(kayit);
        verify(fotograflar, times(ana ? 1 : 0))
                .findFirstByAsansor_IdAndAsansor_Sirket_IdOrderByIdAsc(ASANSOR, SIRKET);
        gecmis("kabin.png", "Fotoğraf silindi");
    }

    @Test
    @DisplayName("Belge silme yalnızca bulunan belgeyi ve ilgili geçmişi etkiler")
    void belgeSilinmeli() {
        yazmaIzni();
        gecmisKullanicisi();
        var kayit = belge();
        belgeBul(kayit);
        servis.sil(oturum, ASANSOR, DOSYA, false);
        verify(belgeler).delete(kayit);
        verifyNoInteractions(fotograflar);
        gecmis("rapor.pdf", "Belge silindi");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Repository silme hatası verirse başarılı işlem kaydı yazılmaz")
    void silmeHatasindaGecmisYazilmamali(boolean fotograf) {
        yazmaIzni();
        var hata = new DataAccessResourceFailureException("Silinemedi");
        if (fotograf) {
            var kayit = fotograf(true);
            fotografBul(kayit);
            doThrow(hata).when(fotograflar).delete(kayit);
        } else {
            var kayit = belge();
            belgeBul(kayit);
            doThrow(hata).when(belgeler).delete(kayit);
        }
        assertSame(hata, assertThrows(DataAccessResourceFailureException.class,
                () -> servis.sil(oturum, ASANSOR, DOSYA, fotograf)));
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Dosya listeleri şirket kontrolünden sonra metadata döndürür ve boş olabilir")
    void dosyaListeleriKapsamliOlmali() {
        when(asansorler.findByIdAndSirket_Id(ASANSOR, SIRKET)).thenReturn(Optional.of(asansor));
        AsansorDosyaYaniti resim = fotograf(true).yanit();
        AsansorDosyaYaniti rapor = belge().yanit();
        when(fotograflar.listele(ASANSOR, SIRKET)).thenReturn(List.of(resim)).thenReturn(List.of());
        when(belgeler.listele(ASANSOR, SIRKET)).thenReturn(List.of(rapor)).thenReturn(List.of());

        assertEquals(List.of(resim), servis.listele(oturum, ASANSOR, true));
        assertEquals(List.of(rapor), servis.listele(oturum, ASANSOR, false));
        assertTrue(servis.listele(oturum, ASANSOR, true).isEmpty());
        assertTrue(servis.listele(oturum, ASANSOR, false).isEmpty());
        verify(asansorler, times(4)).findByIdAndSirket_Id(ASANSOR, SIRKET);
    }

    @Test
    @DisplayName("Fotoğraf ve belge içerikleri kendi dosya adları ve MIME bilgileriyle döner")
    void iceriklerEksiksizDonmeli() {
        var resim = fotograf(true);
        var rapor = belge();
        fotografBul(resim);
        belgeBul(rapor);

        var goruntu = servis.icerik(oturum, ASANSOR, DOSYA, true);
        var indirme = servis.icerik(oturum, ASANSOR, DOSYA, false);

        assertEquals("kabin.png", goruntu.ad());
        assertEquals("image/png", goruntu.tur());
        assertArrayEquals(resim.getIcerik(), goruntu.baytlar());
        assertEquals("rapor.pdf", indirme.ad());
        assertEquals("application/pdf", indirme.tur());
        assertArrayEquals(rapor.getIcerik(), indirme.baytlar());
    }

    @Test
    @DisplayName("Şirket kapsamındaki asansör bulunamazsa metadata ve yazma işlemleri dosya deposuna ulaşmaz")
    void baskaSirketinDosyalariDegistirilememeli() {
        var dosya = mock(MultipartFile.class);
        for (boolean fotograf : List.of(true, false)) {
            hata(NOT_FOUND, () -> servis.listele(oturum, ASANSOR, fotograf));
            hata(NOT_FOUND, () -> servis.sil(oturum, ASANSOR, DOSYA, fotograf));
        }
        hata(NOT_FOUND, () -> servis.anaYap(oturum, ASANSOR, DOSYA));
        hata(NOT_FOUND, () -> servis.fotografYukle(oturum, ASANSOR, YUKLEME, false, dosya));
        hata(NOT_FOUND, () -> servis.belgeYukle(oturum, ASANSOR, YUKLEME, TUR, dosya));
        verify(asansorler, times(2)).findByIdAndSirket_Id(ASANSOR, SIRKET);
        verify(asansorler, times(5)).yuklemeIcinKilitle(ASANSOR, SIRKET);
        verifyNoInteractions(fotograflar, belgeler, entityManager, dosya);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("İçerik okurken dosya, asansör ve oturum şirketi birlikte eşleşmelidir")
    void yabanciIcerikOkunamamali(boolean fotograf) {
        hata(NOT_FOUND, () -> servis.icerik(oturum, ASANSOR, DOSYA, fotograf));
        if (fotograf) verify(fotograflar).findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET);
        else verify(belgeler).findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET);
        verifyNoMoreInteractions(fotograflar, belgeler);
    }

    @Test
    @DisplayName("Asansör erişilebilir olsa da başka asansörün veya eksik dosyanın kimliğiyle işlem yapılamaz")
    void eslesmeyenDosyaDegistirilememeli() {
        yazmaIzni();
        hata(NOT_FOUND, () -> servis.anaYap(oturum, ASANSOR, DOSYA));
        hata(NOT_FOUND, () -> servis.sil(oturum, ASANSOR, DOSYA, true));
        hata(NOT_FOUND, () -> servis.sil(oturum, ASANSOR, DOSYA, false));
        verify(fotograflar, times(2)).findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET);
        verify(belgeler).findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET);
        verifyNoMoreInteractions(fotograflar, belgeler);
        verifyNoInteractions(entityManager);
    }

    @Test
    @DisplayName("Şirket yöneticisi olmayan kullanıcı dosya sorgularına erişemez")
    void yetkisizRolReddedilmeli() {
        var teknisyen = new OturumBilgisi(8L, "Ali", "Test", "ali@example.invalid",
                List.of("TEKNISYEN"), oturum.sirket());
        hata(FORBIDDEN, () -> servis.icerik(teknisyen, ASANSOR, DOSYA, false));
        hata(FORBIDDEN, () -> servis.sil(teknisyen, ASANSOR, DOSYA, true));
        hata(FORBIDDEN, () -> servis.anaYap(teknisyen, ASANSOR, DOSYA));
        verifyNoInteractions(asansorler, fotograflar, belgeler, entityManager);
    }

    private void yazmaIzni() {
        when(asansorler.yuklemeIcinKilitle(ASANSOR, SIRKET)).thenReturn(Optional.of(asansor));
    }

    private void gecmisKullanicisi() {
        when(entityManager.getReference(Kullanici.class, oturum.kullaniciId())).thenReturn(kullanici);
    }

    private List<AsansorIslemi> islemleriYakala(int adet) {
        var yakalayici = ArgumentCaptor.forClass(AsansorIslemi.class);
        verify(entityManager, times(adet)).persist(yakalayici.capture());
        var islemler = yakalayici.getAllValues();
        assertThat(islemler).extracting("asansor").containsOnly(asansor);
        assertThat(islemler).extracting("kullanici").containsOnly(kullanici);
        return islemler;
    }

    private void gecmis(String ad, String... turler) {
        var islemler = islemleriYakala(turler.length);
        assertThat(islemler).extracting("islemTuru").containsExactly((Object[]) turler);
        assertThat(islemler).extracting("aciklama").containsOnly(ad);
    }

    private void fotografBul(AsansorFotografi kayit) {
        when(fotograflar.findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET))
                .thenReturn(Optional.of(kayit));
    }

    private void belgeBul(AsansorBelgesi kayit) {
        when(belgeler.findByIdAndAsansor_IdAndAsansor_Sirket_Id(DOSYA, ASANSOR, SIRKET))
                .thenReturn(Optional.of(kayit));
    }

    private AsansorFotografi fotograf(boolean ana) {
        return new AsansorFotografi(asansor, YUKLEME, "kabin.png", "image/png", resim("png"), ana);
    }

    private AsansorBelgesi belge() {
        return new AsansorBelgesi(asansor, YUKLEME, "rapor.pdf", "application/pdf", pdf(), TUR);
    }

    private void yuklemeReddedilmeli(boolean fotograf, MultipartFile dosya, HttpStatus durum) {
        if (fotograf) hata(durum, () -> servis.fotografYukle(oturum, ASANSOR, YUKLEME, true, dosya));
        else hata(durum, () -> servis.belgeYukle(oturum, ASANSOR, YUKLEME, TUR, dosya));
        verify(fotograflar, never()).save(any());
        verify(fotograflar, never()).anaFotografiTemizle(anyLong(), anyLong());
        verify(belgeler, never()).save(any());
        verifyNoInteractions(entityManager);
    }

    private static void hata(HttpStatus durum, Executable islem) {
        assertEquals(durum, assertThrows(AsansorApiException.class, islem).getDurum());
    }

    private static byte[] resim(String bicim) {
        try (var tampon = new ByteArrayOutputStream(); var cikti = new MemoryCacheImageOutputStream(tampon)) {
            assertTrue(ImageIO.write(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB), bicim, cikti));
            cikti.flush();
            return tampon.toByteArray();
        } catch (IOException hata) {
            throw new AssertionError(hata);
        }
    }

    private static byte[] pdf() {
        // Tek boş sayfa, başvuru tablosu ve kapanış imzası içeren yapay PDF.
        String belge = "%PDF-1.4\n"
                + "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n"
                + "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n"
                + "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 1 1] /Resources << >> >>\nendobj\n";
        StringBuilder tablo = new StringBuilder("xref\n0 4\n0000000000 65535 f \n");
        for (int i = 1; i <= 3; i++) {
            tablo.append(String.format(java.util.Locale.ROOT, "%010d 00000 n \n", belge.indexOf(i + " 0 obj")));
        }
        return (belge + tablo + "trailer\n<< /Size 4 /Root 1 0 R >>\nstartxref\n" + belge.length() + "\n%%EOF\n")
                .getBytes(StandardCharsets.US_ASCII);
    }
}
