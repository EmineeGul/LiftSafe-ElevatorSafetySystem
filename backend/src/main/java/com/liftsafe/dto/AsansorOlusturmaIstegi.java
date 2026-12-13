package com.liftsafe.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

// API yalnizca kullanici tarafindan girilebilen alanlari kabul eder.
public record AsansorOlusturmaIstegi(
        @NotNull UUID istekId,
        @NotBlank @Size(max = 60) String kod,
        @NotBlank @Size(max = 160) String ad,
        @NotBlank @Size(max = 120) String marka,
        @NotBlank @Size(max = 120) String model,
        @Size(max = 120) String seriNumarasi,
        @Positive Integer uretimYili,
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
        @Positive Integer kapasite,
        @Positive Integer kisiSayisi,
        @Positive Integer durakSayisi,
        @PositiveOrZero @Digits(integer = 10, fraction = 6) BigDecimal seyirMesafesi,
        @PositiveOrZero @Digits(integer = 10, fraction = 6) BigDecimal nominalHiz,
        @Size(max = 30) @Pattern(regexp = "Makine Daireli|Makine Dairesiz") String makineDairesi,
        @Size(max = 30) @Pattern(regexp = "Otomatik|Yarı Otomatik|Manuel") String kapiTuru,
        @Size(max = 200) String kontrolSistemi,
        @PastOrPresent LocalDate sonBakim,
        @Size(max = 30) @Pattern(regexp = "Aylık|İki Aylık|Üç Aylık|Altı Aylık|Yıllık") String bakimPeriyodu,
        LocalDate sonrakiBakim,
        @PastOrPresent LocalDate sonDenetim,
        LocalDate sonrakiDenetim,
        @Size(max = 200) String teknikPersonel,
        @Size(max = 1000) String teknikNotlar
) {}
