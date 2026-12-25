package com.liftsafe.dto;

import com.liftsafe.entity.*;
import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ArizaKaydi {
    private ArizaKaydi() {}

    public record Istek(
            @NotNull UUID istekId, @NotNull @Positive Long asansorId,
            @NotBlank @Size(max=255) String baslik, @NotBlank @Size(max=2000) String aciklama,
            @NotNull ArizaTuru arizaTuru, @NotNull ArizaOnceligi oncelik,
            @NotBlank @Size(max=80) String bildirimKaynagi, @NotNull OffsetDateTime tespitZamani,
            String teknikGozlemler, String belirtiler, @Size(max=100) String hataKodu,
            String oncelikGerekcesi, BildirilenCalismaDurumu bildirilenCalismaDurumu,
            BildirilenGuvenlikRiski bildirilenGuvenlikRiski, Boolean kabindeMahsurKalanVar,
            Boolean yaralanmaBildirildi, Boolean asansorDevreDisiBirakildi, Boolean guvenlikOnlemleriAlindi,
            String ekGuvenlikBildirimi, @Size(max=160) String bildirenAdSoyad,
            @Size(max=40) String bildirenTelefon, @Email @Size(max=254) String bildirenEposta,
            @Size(max=80) String bildirimKanali, @Positive Long sorumluPersonelId,
            OffsetDateTime planlananMudahaleZamani, @Positive Integer tahminiSureDakika,
            @Size(max=1000) String ekTeknikTalimatlar, @Positive Long bakimId) {}

    public record Guncelleme(@NotNull @PositiveOrZero Long surum, @NotNull @jakarta.validation.Valid Istek bilgiler,
                             @NotBlank @Size(max=1000) String gerekce,
                             @Size(max=1000) String personelGerekcesi) {}

    public record BelgeEki(@NotNull @PositiveOrZero Long surum,
                           @NotNull @Size(min=1, max=5) List<@NotNull @Size(max=1000) String> aciklamalar) {}
    public record BelgeSonucu(long surum, OffsetDateTime guncellemeTarihi) {}

    public record Ozet(BakimPlani.Asansor asansor, List<ArizaYaniti.Satir> sonArizalar) {}
    public record Aralik(@NotNull @Positive Long personelId, @NotNull OffsetDateTime planlananMudahaleZamani,
                         @NotNull @Positive Integer tahminiSureDakika) {}
    public record Gorev(String tur, long id, String numara, String durum,
                        OffsetDateTime baslangic, OffsetDateTime bitis) {}
    public record Musaitlik(boolean musait, List<Gorev> aktifGorevler, List<Gorev> cakisanlar) {}
    public record Yanit(long id, String numara, ArizaDurumu durum, OffsetDateTime kayitZamani) {}
}
