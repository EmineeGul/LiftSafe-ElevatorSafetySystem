package com.liftsafe.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;

class KayitAlanlariTest {
    private static final ValidatorFactory fabrika = Validation.buildDefaultValidatorFactory();
    private final Validator kontrol = fabrika.getValidator();

    @AfterAll
    static void kapat() {
        fabrika.close();
    }

    private void uzunluguDogrula(Class<?> tip, String alan, int sinir) {
        String metin = "ş".repeat(sinir);

        var tam = kontrol.validateValue(tip, alan, metin);
        var uzun = kontrol.validateValue(tip, alan, metin + "a");

        assertTrue(tam.isEmpty());
        assertFalse(uzun.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"istekId", "kod", "ad", "marka", "model", "bina", "adres"})
    void asansorKaydindaZorunluAlanEksikOlamaz(String alan) {
        var hatalar = kontrol.validateValue(AsansorOlusturmaIstegi.class, alan, null);

        assertFalse(hatalar.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"kod,60", "ad,160", "marka,120", "model,120",
                "seriNumarasi,120", "bina,200", "il,100", "ilce,100",
                "mahalle,120", "blokNumarasi,80", "adres,1000", "binaIciKonum,250",
                "kontrolSistemi,200", "teknikPersonel,200", "teknikNotlar,1000"})
    void asansorMetniSiniriAsamaz(String alan, int sinir) {
        uzunluguDogrula(AsansorOlusturmaIstegi.class, alan, sinir);
    }

    @ParameterizedTest
    @ValueSource(strings = {"istekId", "asansorId", "baslik", "aciklama", "arizaTuru", "oncelik", "bildirimKaynagi", "tespitZamani"})
    void arizaKaydindaZorunluAlanEksikOlamaz(String alan) {
        var hatalar = kontrol.validateValue(ArizaKaydi.Istek.class, alan, null);

        assertFalse(hatalar.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"baslik,255", "aciklama,2000", "bildirimKaynagi,80", "hataKodu,100",
                "bildirenAdSoyad,160", "bildirenTelefon,40", "bildirimKanali,80", "ekTeknikTalimatlar,1000"})
    void arizaMetniSiniriAsamaz(String alan, int sinir) {
        uzunluguDogrula(ArizaKaydi.Istek.class, alan, sinir);
    }

    @ParameterizedTest
    @ValueSource(strings = {"istekId", "asansor", "baslik", "tur", "oncelik", "tarih", "baslangic", "bitis", "personel", "sablon", "kategoriler"})
    void bakimKaydindaZorunluAlanEksikOlamaz(String alan) {
        var hatalar = kontrol.validateValue(BakimPlani.Istek.class, alan, null);

        assertFalse(hatalar.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"baslik,160", "talimat,1000"})
    void bakimMetniSiniriAsamaz(String alan, int sinir) {
        uzunluguDogrula(BakimPlani.Istek.class, alan, sinir);
    }

    @ParameterizedTest
    @ValueSource(strings = {"asansor", "tur", "baslik", "oncelik", "tarih", "baslangic", "bitis", "personel", "sablonId", "sablonSurumu", "kategoriKodlari"})
    void denetimKaydindaZorunluAlanEksikOlamaz(String alan) {
        var hatalar = kontrol.validateValue(DenetimPlani.Istek.class, alan, null);

        assertFalse(hatalar.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"tur,100", "baslik,160", "kapsam,2000", "gerekce,2000",
                "talimat,2000", "onlemler,2000", "notlar,2000"})
    void denetimMetniSiniriAsamaz(String alan, int sinir) {
        uzunluguDogrula(DenetimPlani.Istek.class, alan, sinir);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ad", "soyad", "roller"})
    void kullaniciKaydindaZorunluAlanEksikOlamaz(String alan) {
        var hatalar = kontrol.validateValue(KullaniciYonetimi.Bilgiler.class, alan, null);

        assertFalse(hatalar.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"ad,100", "soyad,100", "telefon,32", "departman,100",
                "unvan,100", "bolge,100", "aciklama,500"})
    void kullaniciMetniSiniriAsamaz(String alan, int sinir) {
        uzunluguDogrula(KullaniciYonetimi.Bilgiler.class, alan, sinir);
    }

    @ParameterizedTest
    @CsvSource({"tur,Hidrolik", "binaTuru,İş Merkezi", "kullanimTuru,Yük Asansörü",
                "makineDairesi,Makine Dairesiz", "kapiTuru,Yarı Otomatik", "bakimPeriyodu,Üç Aylık"})
    void asansorSecenekleriTanimliOlmali(String alan, String secim) {
        var tip = AsansorOlusturmaIstegi.class;

        assertTrue(kontrol.validateValue(tip, alan, secim).isEmpty());
        assertFalse(kontrol.validateValue(tip, alan, "Bilinmiyor").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"uretimYili", "kapasite", "kisiSayisi", "durakSayisi"})
    void teknikDegerPozitifOlmali(String alan) {
        var tip = AsansorOlusturmaIstegi.class;

        assertFalse(kontrol.validateValue(tip, alan, 0).isEmpty());
        assertTrue(kontrol.validateValue(tip, alan, 1).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"0,true", "-0.1,false", "9999999999.999999,true", "10000000000,false", "0.0000001,false"})
    void seyirMesafesiHassasiyetiKorunur(BigDecimal deger, boolean gecerli) {
        var hatalar = kontrol.validateValue(AsansorOlusturmaIstegi.class, "seyirMesafesi", deger);

        assertEquals(gecerli, hatalar.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"sonBakim", "sonDenetim"})
    void tamamlananIslemGelecekteOlamaz(String alan) {
        var bugun = LocalDate.now();
        var tip = AsansorOlusturmaIstegi.class;

        assertTrue(kontrol.validateValue(tip, alan, bugun).isEmpty());
        assertFalse(kontrol.validateValue(tip, alan, bugun.plusDays(1)).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"bildiren@example.org,true", "eksik@,false", "iki adres@example.org,false"})
    void arizaBildireninEpostasiDogrulanir(String adres, boolean gecerli) {
        var hatalar = kontrol.validateValue(ArizaKaydi.Istek.class, "bildirenEposta", adres);

        assertEquals(gecerli, hatalar.isEmpty());
    }
}
