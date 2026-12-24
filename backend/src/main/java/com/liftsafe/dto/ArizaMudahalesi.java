package com.liftsafe.dto;

import com.liftsafe.entity.ArizaDurumu;
import com.liftsafe.entity.ArizaOnceligi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.List;

public final class ArizaMudahalesi {
    private ArizaMudahalesi() {}

    public enum Sonuc { TASLAK, BASARISIZ, COZULDU }

    public record Bulgu(@NotBlank @Size(max=4000) String aciklama, @NotNull ArizaOnceligi oncelik) {}
    public record Kontrol(@NotBlank @Size(max=300) String madde, Boolean uygun, @Size(max=2000) String aciklama) {}

    public record Istek(@PositiveOrZero long surum, @NotNull Sonuc sonuc,
                        @Size(max=4000) String teknikInceleme, @Size(max=4000) String teshis,
                        @Size(max=4000) String yapilanIslem, @Size(max=4000) String sonucNotu,
                        @NotNull @Size(max=100) List<@NotNull @Valid Bulgu> bulgular,
                        @NotNull @Size(max=100) List<@NotNull @Valid Kontrol> kontroller) {}

    public record Inceleme(@NotBlank @Size(max=4000) String teknikInceleme,
                           @Size(max=4000) String teshis, @Size(max=4000) String olasiNeden,
                           @Size(max=4000) String dogrulananNeden) {}
    public record Islem(@Positive Long id, @NotNull OffsetDateTime islemZamani,
                        @NotBlank @Size(max=4000) String aciklama, @NotBlank @Size(max=4000) String sonucNotu) {}
    public record Tespit(@Positive Long id, @NotNull OffsetDateTime tespitZamani,
                         @NotNull @Valid Bulgu bulgu) {}
    public enum Kategori { ONCESI, MUDAHALE, SONRASI, TEST, DIGER }
    public record Kanit(@NotNull @PositiveOrZero Long surum, @NotNull Kategori kategori,
                        @Positive Long islemId, @Positive Long bulguId, @NotNull @Size(max=1000) String aciklama) {}
    public enum TeknikSonuc { COZUMLENDI, EK_MUDAHALE_GEREKLI, COZUMLENEMEDI }
    public record Cozum(@NotNull TeknikSonuc teknikSonuc, @Size(max=4000) String cozumAciklamasi,
                        @Size(max=4000) String gerekce) {}
    public record TeknikKayit(@NotNull @PositiveOrZero Long surum, @Valid Inceleme inceleme,
                              @Valid Islem islem, @Valid Tespit tespit, @Valid Cozum cozum,
                              @Size(min=1,max=100) List<@NotNull @Valid Kontrol> kontroller) {}
    public record IslemSatiri(long id, long mudahaleId, OffsetDateTime islemZamani,
                              String aciklama, String sonucNotu) {}

    public record Kayit(long id, long kullaniciId, OffsetDateTime kayitZamani, Sonuc sonuc,
                        String teknikInceleme, String teshis, String olasiNeden, String dogrulananNeden,
                        String yapilanIslem, String sonucNotu, TeknikSonuc teknikSonuc,
                        String cozumAciklamasi, String gerekce) {}
    public record BulguSatiri(long id, long mudahaleId, String aciklama, ArizaOnceligi oncelik,
                              OffsetDateTime tespitZamani, OffsetDateTime kapanisZamani) {}
    public record KontrolSatiri(long mudahaleId, String madde, Boolean uygun, String aciklama) {}
    public record Yanit(long surum, ArizaDurumu durum, List<Kayit> kayitlar, List<IslemSatiri> islemler,
                        List<BulguSatiri> bulgular, List<KontrolSatiri> kontroller) {}
}
