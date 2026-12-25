package com.liftsafe.dto;

import com.liftsafe.dto.Bakim.Oncelik;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class DenetimPlani {
    private DenetimPlani() {}

    public record Istek(@NotNull @Positive Long asansor, @NotBlank @Size(max=100) String tur,
            @NotBlank @Size(max=160) String baslik, @NotNull Oncelik oncelik,
            @Size(max=2000) String kapsam, @Size(max=2000) String gerekce,
            @Positive Long arizaId, @Positive Long bakimId,
            @NotNull LocalDate tarih, @NotNull LocalTime baslangic, @NotNull LocalTime bitis,
            @NotNull @Positive Long personel, @Size(max=2000) String talimat,
            @Size(max=2000) String onlemler, @Size(max=2000) String notlar,
            @NotNull @Positive Long sablonId, @NotNull @Positive Integer sablonSurumu,
            @NotEmpty List<@NotBlank String> kategoriKodlari) {}

    public record Kategori(String kod, String ad, boolean zorunlu, List<String> maddeler) {}
    public record Sablon(long id, String ad, int surum, List<Kategori> kategoriler) {}

    public record Yanit(long id, String numara, LocalDate planlanan, LocalTime baslangic,
                        LocalTime bitis, String durum) {}

    public record Guvenlik(LocalDate sonDenetim, LocalDate sonrakiDenetim, String uygunluk) {}
    public record Onceki(String numara, String tur, LocalDate gerceklesen, String teknikSonuc,
                         boolean yenidenBekliyor) {}
    public record Bulgu(long id, String numara, String aciklama, boolean kritik, LocalDate gerceklesen) {}
    public record Iliski(long id, String numara, String baslik) {}
    public record Detay(Guvenlik guvenlik, Onceki onceki, java.util.List<Bulgu> bulgular,
                        java.util.List<Iliski> arizalar, java.util.List<Iliski> bakimlar) {}

    public record Program(BakimPlani.Musaitlik takvim, java.util.List<ArizaKaydi.Gorev> aktifGorevler) {}
}
