package com.liftsafe.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class KullaniciYonetimi {
    private KullaniciYonetimi() {}

    public record Teknik(@NotNull Set<@NotBlank String> uzmanliklar, @PositiveOrZero Integer deneyim,
                         @Size(max=160) String yeterlilik, @Size(max=100) String sertifikaNo,
                         LocalDate gecerlilik) {}

    public record Bilgiler(@NotBlank @Size(max=100) String ad, @NotBlank @Size(max=100) String soyad,
                           @Size(max=32) String telefon, @PastOrPresent LocalDate dogum,
                           @Size(max=100) String departman, @Size(max=100) String unvan,
                           @Size(max=100) String bolge, LocalDate baslangic,
                           @NotNull @Size(max=3) Set<@NotBlank String> roller, @Valid Teknik teknik,
                           @Size(max=500) String aciklama) {}

    public record Belge(@NotBlank @Pattern(regexp="YETERLILIK|SERTIFIKA|DIPLOMA") String tur,
                        LocalDate gecerlilik) {}
    public record Bildirim(boolean yaklasanBakim, boolean gecikenBakim, boolean yeniAriza,
                           boolean denetim, boolean uygunluk, boolean sistem) {}
    public record Yeni(@NotNull java.util.UUID istekId, @NotNull @Valid Bilgiler bilgiler,
                       Bildirim bildirim, @Size(max=5) List<@NotNull @Valid Belge> belgeler,
                       @JsonProperty(access=JsonProperty.Access.WRITE_ONLY) String parola,
                       @JsonProperty(access=JsonProperty.Access.WRITE_ONLY) String parolaTekrari,
                       Boolean parolaDegistirilmeli, Boolean aktif) {
        @Override public String toString() { return "Yeni"; }
    }

    public record YetkiSatiri(String modul, List<String> okuma, List<String> ekleme,
                              List<String> duzenleme, List<String> aktarim) {}
    public record Form(List<String> roller, Secenekler secenekler, List<String> uzmanliklar,
                       List<YetkiSatiri> yetkiler,int minimum,boolean ilkGiris,String varsayilanRol,boolean tekRol,Set<String> kapaliBildirimler) {
        public Form(List<String> roller,Secenekler secenekler,List<String> uzmanliklar,List<YetkiSatiri> yetkiler) {
            this(roller,secenekler,uzmanliklar,yetkiler,12,false,"SECIM",false,Set.of());
        }
    }
    public record Onizleme(String eposta, String departman, Teknik teknik) {}
    public record Olusturulan(long kullaniciNo, String eposta) {}


    public enum Hesap { AKTIF, PASIF }
    public enum Gorev { GOREVSIZ, PLANLI, BAKIM, ARIZA, DENETIM, BIRDEN_FAZLA }
    public enum DevamEden { HERHANGI, BAKIM, ARIZA, DENETIM }

    public record Sorgu(@Size(max=200) String arama, @Size(max=50) String rol,
                        @Size(max=100) String departman, @Size(max=100) String unvan,
                        Hesap hesap, Boolean degisimGerekli, Boolean girisKaydiYok,
                        LocalDate sonGirisBaslangic, LocalDate sonGirisBitis,
                        Gorev gorev, DevamEden devamEden, Boolean otuzGundurGirmeyen,
                        @Positive Integer sayfa, Integer boyut) {}

    public record Guvenlik(boolean degisimGerekli, OffsetDateTime sonGiris) {}
    public record GorevBilgisi(Gorev durum, long acik, long devamEdenBakim,
                               long devamEdenAriza, long devamEdenDenetim) {}
    public record Satir(long kullaniciId, String ad, String soyad, String eposta, String telefon,
                        String departman, String unvan, List<String> roller, Hesap hesap,
                        Guvenlik guvenlik, GorevBilgisi gorev) {}
    public record Liste(List<Satir> kayitlar, long toplam, int sayfa, int sayfaBoyutu, long sayfaSayisi) {}
    public record Istatistik(long toplam, long aktif, long pasif, long teknisyen, long yonetici,
                            long denetci, long girisKaydiYok, long degisimGerekli,
                            long otuzGundurGirmeyen, long aktifYonetici) {}
    public record Secenekler(List<String> departmanlar, List<String> unvanlar) {}
    public record GorevOzeti(long aktifTeknisyen, long gorevsiz, long yalnizPlanli,
                             long aktifGorevde, long bakimda, long arizada, long denetimde) {}

    public record Profil(long id, String ad, String soyad, String eposta, String telefon,
            String departman, String unvan, boolean aktif, OffsetDateTime giris, String roller,
            LocalDate dogum, String bolge, LocalDate baslangic, String aciklama, String fotograf,
            String uzmanliklar, Integer deneyim, String yeterlilik, String sertifika, LocalDate gecerlilik) {}
    public record Is(long id, String tur, String numara, String baslik, String kod, String bina,
            LocalDate plan, LocalDate bitis, String durum, boolean devam, Boolean zamaninda, long asansorId, String denetimTuru, String teknikSonuc) {}
    public record BelgeOzeti(long id, String ad, String tur, LocalDate gecerlilik, OffsetDateTime dogrulamaZamani) {}
    public record Detay(Profil kisi, String sirket, LocalDate bugun, List<Is> gorevler, List<BelgeOzeti> belgeler,
            HesapBilgisi guvenlik, List<Hareket> hareketler, List<YoneticiNotu> notlar) {}

    public record HesapBilgisi(OffsetDateTime ilkGiris, OffsetDateTime sonHata, OffsetDateTime degisim,
            boolean degisimGerekli) {}
    public record Hareket(String tur, String islem, OffsetDateTime zaman) {}
    public record YoneticiNotu(long id, String yazar, String metin, OffsetDateTime zaman) {}
    public record YeniNot(@NotBlank @Size(max=1000) String metin) {}
}
