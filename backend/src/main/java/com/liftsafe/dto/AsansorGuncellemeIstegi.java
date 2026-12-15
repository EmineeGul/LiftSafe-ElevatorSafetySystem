package com.liftsafe.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// Geçmiş tarihler ve kayıt kimliği yalnızca mevcut kayıttan alınır.
public record AsansorGuncellemeIstegi(
        @NotNull @PositiveOrZero Long surum,
        @Positive Long teknisyenId,
        boolean personeliKaldir,
        @NotBlank @Size(max = 60) String kod,
        @NotBlank @Size(max = 160) String ad,
        @NotBlank @Size(max = 120) String marka,
        @NotBlank @Size(max = 120) String model,
        @Size(max = 120) String seriNumarasi,
        @Positive @Max(2147483647) @Digits(integer = 10, fraction = 0) BigDecimal uretimYili,
        LocalDate montajTarihi,
        LocalDate hizmeteBaslama,
        @NotBlank @Size(max = 200) String bina,
        @Size(max = 50) @Pattern(regexp = "Konut|İş Merkezi|Alışveriş Merkezi|Hastane|Otel|Kamu Binası|Eğitim Kurumu|Diğer") String binaTuru,
        @Size(max = 100) String il,
        @Size(max = 100) String ilce,
        @Size(max = 120) String mahalle,
        @Size(max = 80) String blokNumarasi,
        @NotBlank @Size(max = 1000) String adres,
        @Size(max = 250) String binaIciKonum,
        @Size(max = 30) @Pattern(regexp = "Elektrikli|Hidrolik|Diğer") String tur,
        @Size(max = 50) @Pattern(regexp = "Yolcu Asansörü|Yük Asansörü|Yolcu ve Yük Asansörü|Sedye Asansörü|Servis Asansörü|Diğer") String kullanimTuru,
        @Positive @Max(2147483647) @Digits(integer = 10, fraction = 0) BigDecimal kapasite,
        @Positive @Max(2147483647) @Digits(integer = 10, fraction = 0) BigDecimal kisiSayisi,
        @Positive @Max(2147483647) @Digits(integer = 10, fraction = 0) BigDecimal durakSayisi,
        @PositiveOrZero @Digits(integer = 10, fraction = 6) BigDecimal seyirMesafesi,
        @PositiveOrZero @Digits(integer = 10, fraction = 6) BigDecimal nominalHiz,
        @Size(max = 30) @Pattern(regexp = "Makine Daireli|Makine Dairesiz") String makineDairesi,
        @Size(max = 30) @Pattern(regexp = "Otomatik|Yarı Otomatik|Manuel") String kapiTuru,
        @Size(max = 200) String kontrolSistemi,
        @Size(max = 30) @Pattern(regexp = "Aylık|İki Aylık|Üç Aylık|Altı Aylık|Yıllık") String bakimPeriyodu,
        LocalDate sonrakiBakim,
        LocalDate sonrakiDenetim,
        @Size(max = 1000) String teknikNotlar
) {
    public AsansorOlusturmaIstegi birlestir(AsansorOlusturmaIstegi eski, String personel) {
        return new AsansorOlusturmaIstegi(eski.istekId(),
                kod, ad, marka, model, seriNumarasi,
                tamSayi(uretimYili), montajTarihi, hizmeteBaslama, bina, binaTuru,
                il, ilce, mahalle, blokNumarasi, adres,
                binaIciKonum, tur, kullanimTuru, tamSayi(kapasite), tamSayi(kisiSayisi),
                tamSayi(durakSayisi), seyirMesafesi, nominalHiz, makineDairesi, kapiTuru,
                kontrolSistemi, eski.sonBakim(), bakimPeriyodu, sonrakiBakim, eski.sonDenetim(),
                sonrakiDenetim, personel, teknikNotlar);
    }

    private static Integer tamSayi(BigDecimal deger) {
        return deger == null ? null : deger.intValueExact();
    }
}
