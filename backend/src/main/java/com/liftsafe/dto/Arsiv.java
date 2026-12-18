package com.liftsafe.dto;

import com.liftsafe.entity.Asansor.Neden;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class Arsiv {
    private Arsiv() {}

    public record Istek(@NotNull Long surum, @NotNull Neden neden, @Size(max = 1000) String aciklama) {}
    public record GeriYukleme(@NotNull Long surum) {}
    public record Silme(@NotNull Long surum, @NotBlank @Size(max = 60) String kod,
                        @NotBlank @Size(max = 500) String neden, @AssertTrue boolean onay) {}
    public record Uygunluk(boolean uygun, String engel) {}
    public record Bilgi(OffsetDateTime tarih, String neden, String aciklama, String kullanici,
                        OffsetDateTime silmeTarihi, boolean doldu, Uygunluk silme) {}
    public record Sorgu(@Size(max = 160) String arama, LocalDate tarih, Neden neden, Boolean doldu,
                        @Pattern(regexp = "kod|arsivTarihi|silmeTarihi|ad") String sirala,
                        @Pattern(regexp = "asc|desc") String yon,
                        @Min(0) @Max(20000000) Integer sayfa, @Min(1) @Max(100) Integer boyut) {}
    public record Liste(List<AsansorListeSatiri> kayitlar, long toplam, int sayfaSayisi,
                        long arsivlenen, long dolmus) {}
}
