package com.liftsafe.unit.service;

import com.liftsafe.dto.AsansorGuncellemeIstegi;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// MVC başlatmadan doğrudan DTO üzerindeki Bean Validation kurallarını çalıştır.
class AsansorGuncellemeIstegiTest {
    private static final ValidatorFactory FABRIKA = Validation.buildDefaultValidatorFactory();
    private static final Validator DOGRULAYICI = FABRIKA.getValidator();

    @AfterAll
    static void kapat() {
        FABRIKA.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"kod", "ad", "marka", "model", "bina", "adres"})
    @DisplayName("Zorunlu alan null, boş veya yalnızca boşluk olamaz")
    void zorunluAlanDoluOlmali(String alan) {
        assertFalse(gecerli(alan, null));
        assertFalse(gecerli(alan, ""));
        assertFalse(gecerli(alan, "   "));
        assertTrue(gecerli(alan, "A"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"kapasite", "kisiSayisi", "durakSayisi", "uretimYili"})
    @DisplayName("Tam sayılı değerler pozitif olmalı ve Integer sınırını aşmamalı")
    void pozitifTamSayiGerekli(String alan) {
        for (String sayi : List.of("-1", "0", "1.5", "2147483648")) {
            assertFalse(gecerli(alan, new BigDecimal(sayi)), sayi);
        }
        assertTrue(gecerli(alan, BigDecimal.ONE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"nominalHiz", "seyirMesafesi"})
    @DisplayName("Ondalık teknik alanlarda sıfır geçerli, negatif ve aşırı hassas değerler geçersizdir")
    void ondalikSiniriKorunmali(String alan) {
        assertTrue(gecerli(alan, BigDecimal.ZERO));
        assertTrue(gecerli(alan, new BigDecimal("9999999999.999999")));
        assertFalse(gecerli(alan, new BigDecimal("-0.1")));
        assertFalse(gecerli(alan, new BigDecimal("0.0000001")));
    }

    @Test
    @DisplayName("Teknik notlar en fazla 1000 karakter olabilir")
    void teknikNotSiniriKorunmali() {
        assertTrue(gecerli("teknikNotlar", "a".repeat(1000)));
        assertFalse(gecerli("teknikNotlar", "a".repeat(1001)));
    }

    @Test
    @DisplayName("Sürüm zorunludur ve ilk sürüm sıfır olabilir")
    void surumEksikVeyaNegatifOlamaz() {
        assertFalse(gecerli("surum", null));
        assertFalse(gecerli("surum", -1L));
        assertTrue(gecerli("surum", 0L));
    }

    private static boolean gecerli(String alan, Object deger) {
        return DOGRULAYICI.validateValue(AsansorGuncellemeIstegi.class, alan, deger).isEmpty();
    }
}
