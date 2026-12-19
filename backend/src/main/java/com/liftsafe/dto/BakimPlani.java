package com.liftsafe.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.liftsafe.dto.Bakim.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public final class BakimPlani {
    private BakimPlani() {}
    public enum Kategori { OncekiRapor, TeknikTalimat, ArizaFotografi, GuvenlikBulgusu, Diger }
    public record Istek(@NotNull UUID istekId, @NotNull @Positive Long asansor, @NotBlank @Size(max=160) String baslik,
            @NotNull Tur tur, @NotNull Oncelik oncelik, @NotNull LocalDate tarih, @NotNull LocalTime baslangic,
            @NotNull LocalTime bitis, @NotNull @Positive Long personel, @NotNull @Positive Long sablon,
            @Size(max=1000) String talimat, @NotNull @Size(max=5) List<@NotNull Kategori> kategoriler) {}
    public record Yanit(long id, String numara, String baslik, LocalDate tarih, Durum durum) {}
    public record Asansor(long id, String kod, String ad, String bina, String marka, String model,
            String il, String ilce, String tur, Integer kapasite, LocalDate son, LocalDate periyot,
            LocalDate gorev, String uygunluk, Long fotograf) {}
    public record Personel(long id, String ad, long acik) {}
    public record Sablon(long id, String ad, int surum, JsonNode kategoriler) {}
    public record Aralik(@NotNull @Positive Long asansor, @NotNull LocalDate tarih,
            @NotNull LocalTime baslangic, @NotNull LocalTime bitis, @Positive Long personel) {}
    public record Gorev(long asansor, Long personel, LocalTime baslangic, LocalTime bitis) {
        public boolean cakisir(Aralik a) {
            // V6 açık işlerinde saat bilinmediğinden aynı günü müsait sayma.
            return baslangic == null || baslangic.isBefore(a.bitis()) && bitis.isAfter(a.baslangic());
        }
    }
    public record Musaitlik(boolean asansorDolu, Set<Long> doluPersonel, List<Gorev> gorevler) {}
}
