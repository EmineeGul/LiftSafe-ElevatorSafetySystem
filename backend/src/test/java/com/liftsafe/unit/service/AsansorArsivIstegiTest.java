package com.liftsafe.unit.service;

import com.liftsafe.dto.Arsiv;
import jakarta.validation.*;
import org.junit.jupiter.api.*;

import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AsansorArsivIstegiTest {
    private static final ValidatorFactory FABRIKA = Validation.buildDefaultValidatorFactory();
    private static final Validator DOGRULAYICI = FABRIKA.getValidator();

    @AfterAll
    static void kapat() {
        FABRIKA.close();
    }

    @Test
    void alanHatasi() {
        var istek = new Arsiv.Silme(null, " ", null, false);
        var beklenenAlanlar = Set.of("surum", "kod", "neden", "onay");

        // Kullanıcı formdaki bütün hataları tek gönderimde görmeli.
        var hatalar = DOGRULAYICI.validate(istek);

        var alanlar = new HashSet<String>();
        for (var hata : hatalar) {
            alanlar.add(hata.getPropertyPath().toString());
        }
        assertEquals(beklenenAlanlar, alanlar);
        assertEquals(beklenenAlanlar.size(), hatalar.size());
    }
}
