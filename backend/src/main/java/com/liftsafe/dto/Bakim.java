package com.liftsafe.dto;

import com.fasterxml.jackson.annotation.JsonRawValue;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public final class Bakim {
    private Bakim() {}
    public enum KontrolSonucu { DEGERLENDIRILMEDI, UYGUN, UYGUN_DEGIL, UYGULANAMAZ }
    public record Degerlendirme(String sonuc, String aciklama, Long version) {}
    public record KontrolMaddesi(long id, int kategoriNo, int maddeNo, String kategori,
                                 String madde, boolean uygulanamazIzni, String sonuc,
                                 String aciklama, long version, OffsetDateTime kayitTarihi,
                                 String degerlendiren, boolean kanitZorunlu, boolean fotografZorunlu,
                                 boolean belgeZorunlu, long fotograf, long belge) {}
    public enum Tur { PERIYODIK, ONLEYICI, DUZELTICI, ARIZA_SONRASI }
    public enum Durum { PLANLANDI, DEVAM_EDIYOR, TAMAMLANDI, GECIKTI, IPTAL_EDILDI }
    public enum Oncelik { DUSUK, NORMAL, YUKSEK, KRITIK }
    public enum Sonuc { SORUN_TESPIT_EDILMEDI, DUZELTICI_ISLEM_GEREKLI, KRITIK_BULGU_TESPIT_EDILDI }
    public enum Sira { numara, tarih, oncelik, durum }
    public enum Yon { ASC, DESC }
    public record Sorgu(String arama, Long asansor, Tur tur, Durum durum, Long personel, Oncelik oncelik,
                        LocalDate baslangic, LocalDate bitis, Integer sayfa, Integer boyut, Sira sira, Yon yon) {}
    public record Satir(long id, String numara, String kod, String bina, boolean arsiv, String personel,
                        Tur tur, Durum durum, Oncelik oncelik, Sonuc sonuc, LocalDate tarih,
                        LocalDate gerceklesme, int gun) {}
    public record GecmisSorgu(LocalDate baslangic, LocalDate bitis, Long kullanici, String tur,
                             Integer sayfa, Integer boyut) {}
    public record Islem(long id, OffsetDateTime tarih, String kullanici, String tur,
                        String aciklama, String onceki, String yeni) {}
    public record Gecmis(List<Islem> kayitlar, List<Secenek> kullanicilar, List<String> turler,
                         long toplam, long sayfaSayisi, int sayfa, int sayfaBoyutu) {}
    public record Liste(List<Satir> kayitlar, long toplam, long sayfaSayisi, int sayfa, int sayfaBoyutu) {}
    public record Ay(LocalDate ay, long planlanan, long tamamlanan, long geciken) {}
    public record Secenek(long id, String ad) {}
    public record Secenekler(List<Secenek> asansor, List<Secenek> personel, LocalDate bugun) {}
    public record Ozet(Map<String,Long> sayilar, long gecikenAsansor) {}
    public record Gorev(long id, String numara, String baslik, LocalDate tarih) {}
    public record Kapsam(Tur tur, Long sablon, boolean sablonOnayi, List<Long> kaldir,
                         List<BakimPlani.Kategori> kategoriler) {}
    public record Guncelleme(String baslik, String oncelik, String talimat, long version,
            LocalDate tarih, LocalTime baslangic, LocalTime bitis, Long personel, String gerekce) {}
    public record Detay(long id, Long sorumluPersonelId, String numara, String baslik, Tur tur, Oncelik oncelik, Durum durum,
                        Sonuc sonuc, LocalDate tarih, LocalTime baslangic, LocalTime bitis, Integer dakika,
                        LocalDate baslama, LocalDate tamamlanma, long asansorId, String kod, Long fotograf,
                        String bina, String il, String ilce, String personel, int gecikmeGun,
                        LocalDate iptalTarihi, String iptalNedeni, OffsetDateTime planIslemi,
                        OffsetDateTime baslamaIslemi, OffsetDateTime bitisIslemi,
                        String marka, String model, String asansorTuru, Integer kapasite, String talimat,
                        long belgeSayisi, Long sablonId, boolean sablonDegisebilir, String sablonAdi, Integer sablonSurumu, @JsonRawValue String kategoriler,
                        @JsonRawValue String referansBelgeleri, String planlayan, OffsetDateTime olusturmaTarihi,
                        long version, String guncelleyen, OffsetDateTime guncellemeTarihi) {}
}
