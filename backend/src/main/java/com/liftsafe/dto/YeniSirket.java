package com.liftsafe.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.Map;

public record YeniSirket(
        @NotBlank @Size(max=255) String unvan,
        @NotBlank @Size(max=100) String kisa,
        @NotBlank @Pattern(regexp="Limited|Anonim|Şahıs|Diğer") String tur,
        @Pattern(regexp="[0-9]{16}",message="16 rakam girin.") String mersis,
        @NotBlank @Size(max=120) String daire,
        @NotBlank @Pattern(regexp="[0-9]{10,11}",message="10 veya 11 rakam girin.") String vergi,
        @Size(max=80) String sicil, @PastOrPresent LocalDate kurulus,
        @NotBlank @Size(max=80) String il, @NotBlank @Size(max=80) String ilce,
        @Size(max=120) String mahalle, @Pattern(regexp="[0-9]{5}",message="5 rakam girin.") String kod,
        @NotBlank @Size(max=32) @Pattern(regexp=YeniSirket.TELEFON,message="Telefon numarasını kontrol edin.") String tel,
        @NotBlank @Email @Size(max=254) String mail,
        @Size(max=500) @Pattern(regexp="https?://[^\\s/]+.*",message="http veya https adresi girin.") String web,
        @Email @Size(max=254) String kep, @NotBlank @Size(max=2000) String adres,
        @NotBlank @Pattern(regexp="Bakım ve servis|Montaj|Üretim|Bakım ve montaj|Diğer") String sektor,
        @Size(max=255) String bolge, @Size(max=100) String tse, @Size(max=100) String yetki,
        @PositiveOrZero Integer personel, @PositiveOrZero Integer portfoy,
        @NotBlank @Size(max=100) String ad, @NotBlank @Size(max=100) String soyad,
        @Size(max=32) @Pattern(regexp=YeniSirket.TELEFON,message="Telefon numarasını kontrol edin.") String cep,
        @Size(max=100) String gorev, @Pattern(regexp="SIRKET_ADMIN",message="Rol değiştirilemez.") String rol) {
    private static final String TELEFON = "\\+?(?:[ ()-]*[0-9]){10,15}";

    public record Onizleme(String eposta, String rol, Map<String,String> hatalar) {}
    public record Sonuc(String kod, long yoneticiId, String eposta) {}
}
