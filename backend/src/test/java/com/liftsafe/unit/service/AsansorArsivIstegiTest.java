package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.liftsafe.dto.Arsiv;
import com.liftsafe.entity.Asansor.Neden;
import jakarta.validation.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class AsansorArsivIstegiTest {
    private static final ValidatorFactory FABRIKA = Validation.buildDefaultValidatorFactory();
    private static final Validator DOGRULAYICI = FABRIKA.getValidator();

    @AfterAll
    static void kapat() {
        FABRIKA.close();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1000, 1001})
    @DisplayName("Arşiv açıklaması en çok bin karakter olabilir")
    void aciklamaSiniri(int boyut) {
        var istek = new Arsiv.Istek(2L, Neden.DEVIR, "a".repeat(boyut));
        if (boyut <= 1000) assertThat(DOGRULAYICI.validate(istek)).isEmpty();
        else alanHatasi(istek, "aciklama");
    }

    @Test
    @DisplayName("Tanınmayan arşiv nedeni JSON dönüşümünde reddedilir")
    void bilinmeyenNedenReddedilir() {
        var json = """
                {"surum":3,"neden":"BILINMEYEN"}
                """;
        var hata = assertThrows(InvalidFormatException.class, () -> new ObjectMapper().readValue(json, Arsiv.Istek.class));
        assertThat(hata.getTargetType()).isEqualTo(Neden.class);
    }

    static Stream<Arguments> gecersizIstekler() {
        return Stream.of(
                arguments(new Arsiv.Istek(3L, null, "a"), "neden"),
                arguments(new Arsiv.Istek(null, Neden.DEVIR, null), "surum"),
                arguments(new Arsiv.GeriYukleme(null), "surum"),
                arguments(new Arsiv.Silme(null, "A", "B", true), "surum"),
                arguments(new Arsiv.Silme(1L, " ", "B", true), "kod"),
                arguments(new Arsiv.Silme(1L, "A".repeat(61), "B", true), "kod"),
                arguments(new Arsiv.Silme(1L, "A", null, true), "neden"),
                arguments(new Arsiv.Silme(1L, "A", "B".repeat(501), true), "neden"),
                arguments(new Arsiv.Silme(1L, "A", "B", false), "onay"),
                arguments(new Arsiv.Sorgu("x".repeat(161), null, null, null, null, null, null, null), "arama"),
                arguments(new Arsiv.Sorgu(null, null, null, null, "sirket", null, null, null), "sirala"),
                arguments(new Arsiv.Sorgu(null, null, null, null, null, "ters", null, null), "yon"),
                arguments(new Arsiv.Sorgu(null, null, null, null, null, null, -1, null), "sayfa"),
                arguments(new Arsiv.Sorgu(null, null, null, null, null, null, 20000001, null), "sayfa"),
                arguments(new Arsiv.Sorgu(null, null, null, null, null, null, null, 0), "boyut"),
                arguments(new Arsiv.Sorgu(null, null, null, null, null, null, null, 101), "boyut"));
    }

    @ParameterizedTest(name = "{index} · {1}")
    @MethodSource("gecersizIstekler")
    @DisplayName("Zorunlu alan ve filtre ihlalleri doğru alanda bildirilir")
    void alanHatasi(Object istek, String alan) {
        assertThat(DOGRULAYICI.validate(istek)).extracting(h -> h.getPropertyPath().toString()).containsExactly(alan);
    }

    @Test
    @DisplayName("Silme alanlarının üst sınırları geçerli bir istek oluşturur")
    void silmeSinirlariGecerli() {
        assertThat(DOGRULAYICI.validate(new Arsiv.Silme(1L, "A".repeat(60), "B".repeat(500), true))).isEmpty();
    }
}
