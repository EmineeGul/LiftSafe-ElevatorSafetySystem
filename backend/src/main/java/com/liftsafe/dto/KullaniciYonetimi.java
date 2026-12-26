package com.liftsafe.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class KullaniciYonetimi {
    private KullaniciYonetimi() {}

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
}
