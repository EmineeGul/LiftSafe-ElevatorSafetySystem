package com.liftsafe.unit.service;

import com.liftsafe.dto.*;
import com.liftsafe.entity.*;
import com.liftsafe.entity.Asansor.Neden;

import java.time.*;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.util.ReflectionTestUtils.setField;

abstract class ArsivTestVerisi {
    static final long ID = 30L, SIRKET = 10L, KIM = 7L;
    static final Clock SAAT = Clock.fixed(Instant.parse("2024-02-28T22:15:00Z"), ZoneId.of("Europe/Istanbul"));
    static final OffsetDateTime AN = OffsetDateTime.parse("2024-02-29T01:15:00+03:00");
    static final LocalDate GUN = AN.toLocalDate();
    static final Arsiv.Istek ISTEK = new Arsiv.Istek(3L, Neden.DEVIR, "  Firma değişti  ");
    static final Arsiv.GeriYukleme DONUS = new Arsiv.GeriYukleme(3L);
    static final Arsiv.Silme SIL = new Arsiv.Silme(3L, "AS-01", "Sözleşme bitti", true);

    final OturumBilgisi oturum = yonetici(SIRKET);
    final Sirket sirket = new Sirket("Test", "1234567890");
    final Kullanici kim = new Kullanici("Ada", "Test", "ada@example.invalid", "test");
    final Asansor kayit = new Asansor(sirket, kim, istek("AS-01"));
    final AsansorFotografi resim = new AsansorFotografi(kayit, UUID.randomUUID(), "ana.png", "image/png", new byte[]{1}, true);
    final AsansorBelgesi belge = new AsansorBelgesi(kayit, UUID.randomUUID(), "rapor.pdf", "application/pdf", new byte[]{2}, "Bakım Raporu");

    ArsivTestVerisi() {
        // JPA olmadan yüklenmiş bir kaydın kimliğini, sürümünü ve eklerini hazırla.
        setField(sirket, "id", SIRKET);
        setField(kim, "id", KIM);
        setField(kayit, "id", ID);
        setField(kayit, "surum", 3L);
        setField(kayit, "uygunluk", Asansor.Uygunluk.UYGUNSUZ);
        setField(kayit, "fotograflar", new ArrayList<>(List.of(resim)));
        setField(kayit, "belgeler", new ArrayList<>(List.of(belge)));
    }

    static OturumBilgisi yonetici(long id) {
        return new OturumBilgisi(KIM, "Ada", "Test", "ada@example.invalid", List.of("SIRKET_ADMIN"),
                new OturumBilgisi.SirketBilgisi(id, "Test"));
    }

    static AsansorOlusturmaIstegi istek(String kod) {
        return new AsansorOlusturmaIstegi(UUID.randomUUID(), kod, "Ana", "Marka", "Model",
                null, 2020, GUN.minusYears(3), GUN.minusYears(2), "Bina", "Konut",
                "Ankara", "Çankaya", null, null, "Adres", null, "Elektrikli",
                "Yolcu Asansörü", 630, 8, 5, null, null, null, null, null,
                GUN.minusDays(60), null, GUN.minusDays(30), GUN.minusDays(90), GUN.plusDays(5), null, "Not");
    }

    void arsivHazirla(int gun) {
        kayit.arsivle(kim, AN, gun, Neden.DEVIR, "Firma değişti");
    }

    void ekleriDogrula() {
        assertThat(kayit).extracting("fotograflar", "belgeler").containsExactly(List.of(resim), List.of(belge));
        assertThat(resim.getIcerik()).containsExactly(1);
        assertThat(belge.getIcerik()).containsExactly(2);
        assertThat(resim.isAna()).isTrue();
    }
}
