package com.liftsafe.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record SirketAyarlari(
        Long paket, String donem, LocalDate basla, LocalDate bitis, int deneme, boolean yenile,
        boolean ozel, Integer kullanici, Integer asansor, Integer depolama, @Size(max=500) String gerekce,
        Set<String> moduller, Set<String> roller, Set<Long> listeler,
        @NotBlank @Size(max=255) String fatura, @NotNull @Pattern(regexp="[0-9]{10,11}") String no,
        @NotBlank @Size(max=2000) String fadres, @NotBlank @Email @Size(max=254) String fm,
        @NotNull @Pattern(regexp="E-Fatura|E-Arşiv") String ft,
        @NotNull @Pattern(regexp="Havale / EFT|Kredi kartı") String yontem,
        @Min(0) @Max(365) int vade,
        @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer=3,fraction=2) BigDecimal indirim,
        boolean davet, boolean bildirim, @Size(max=2000) String notlar, boolean kontrol) {
    public record Paket(long id, String ad, BigDecimal aylik, BigDecimal yillik, BigDecimal kdv,
                        int kullanici, int asansor, int depolama, int deneme, List<String> moduller) {}
    public record Liste(long id, String ad) {}
    public record Katalog(boolean hazir, List<Paket> paketler, List<String> roller, List<Liste> listeler) {}
    public record Hesap(BigDecimal fiyat, BigDecimal indirim, BigDecimal matrah, BigDecimal kdv,
                        BigDecimal toplam, String odeme) {}
    public record Ozet(Map<String,String> hatalar, LocalDate bitis, String abonelik,
                       Integer kullanici, Integer asansor, Integer depolama, Hesap hesap) {}
}
