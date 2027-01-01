package com.liftsafe.unit.service;

import com.liftsafe.dto.AsansorGuncellemeIstegi;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// MVC başlatmadan doğrudan DTO üzerindeki Bean Validation kurallarını çalıştır.
class AsansorGuncellemeIstegiTest {
    private static final ValidatorFactory FABRIKA = Validation.buildDefaultValidatorFactory();
    private static final Validator DOGRULAYICI = FABRIKA.getValidator();

    @AfterAll
    static void kapat() {
        FABRIKA.close();
    }

    @Test
    void zorunluAlanDoluOlmali() {
        assertFalse(gecerli("kod", null));
        assertFalse(gecerli("kod", ""));
        assertFalse(gecerli("kod", "   "));
        assertTrue(gecerli("kod", "A"));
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
