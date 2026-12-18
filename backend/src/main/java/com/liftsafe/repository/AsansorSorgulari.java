package com.liftsafe.repository;

import com.liftsafe.dto.AsansorListeSorgusu;
import com.liftsafe.entity.Asansor;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AsansorSorgulari {
    private static final String TURKCE_HARFLER = "çğıöşüİ";
    private static final String ASCII_KARSILIKLARI = "cgiosui";
    private static final List<String> ARAMA_ALANLARI = List.of("kod", "ad", "bina", "adres", "il", "ilce");

    private AsansorSorgulari() {}

    public static Specification<Asansor> filtrele(Long sirketId, AsansorListeSorgusu filtre, LocalDate bugun) {
        return (kok, sorgu, cb) -> {
            var kosullar = new ArrayList<Predicate>();
            // Liste ve sayim ayni sirket kosulunu kullanir.
            kosullar.add(cb.equal(kok.get("sirket").get("id"), sirketId));
            kosullar.add(cb.isNull(kok.get("arsivTarihi")));
            ara(kok, cb, kosullar, filtre.arama());
            if (filtre.tur() != null) kosullar.add(cb.equal(kok.get("tur"), filtre.tur()));
            if (filtre.il() != null) kosullar.add(cb.equal(kok.get("il"), filtre.il()));
            if (filtre.ilce() != null) kosullar.add(cb.equal(kok.get("ilce"), filtre.ilce()));
            if (filtre.konum() != null) {
                var konum = filtre.konum().split(" / ", 2);
                kosullar.add(cb.equal(kok.get("il"), konum[0]));
                kosullar.add(konum.length == 2 ? cb.equal(kok.get("ilce"), konum[1]) : cb.isNull(kok.get("ilce")));
            }
            if (filtre.uygunluk() != null) {
                kosullar.add(cb.equal(kok.get("uygunluk"), Asansor.Uygunluk.valueOf(filtre.uygunluk().toUpperCase(Locale.ROOT))));
            }
            if (filtre.kayitDurumu() != null) {
                var durum = filtre.kayitDurumu().equals("Aktif") ? Asansor.KayitDurumu.AKTIF : Asansor.KayitDurumu.PASIF;
                kosullar.add(cb.equal(kok.get("kayitDurumu"), durum));
            }
            if (filtre.bakimDurumu() != null) {
                var tarih = kok.<LocalDate>get("sonrakiBakim");
                kosullar.add(switch (filtre.bakimDurumu()) {
                    case "Gecikmiş" -> cb.lessThan(tarih, bugun);
                    case "Yaklaşan" -> cb.between(tarih, bugun, bugun.plusDays(7));
                    case "Güncel" -> cb.greaterThan(tarih, bugun.plusDays(7));
                    default -> cb.isNull(tarih);
                });
            }
            return cb.and(kosullar.toArray(Predicate[]::new));
        };
    }

    public static Specification<Asansor> arsiv(Long sirketId, com.liftsafe.dto.Arsiv.Sorgu filtre,
                                               java.time.OffsetDateTime simdi, java.time.ZoneId bolge) {
        return (kok, sorgu, cb) -> {
            var kosullar = new ArrayList<Predicate>();
            kosullar.add(cb.equal(kok.get("sirket").get("id"), sirketId));
            kosullar.add(cb.isNotNull(kok.get("arsivTarihi")));
            ara(kok, cb, kosullar, filtre.arama());
            if (filtre.neden() != null) kosullar.add(cb.equal(kok.get("arsivNedeni"), filtre.neden()));
            if (filtre.tarih() != null) {
                var tarih = kok.<java.time.OffsetDateTime>get("arsivTarihi");
                kosullar.add(cb.greaterThanOrEqualTo(tarih, filtre.tarih().atStartOfDay(bolge).toOffsetDateTime()));
                kosullar.add(cb.lessThan(tarih, filtre.tarih().plusDays(1).atStartOfDay(bolge).toOffsetDateTime()));
            }
            if (filtre.doldu() != null) {
                var son = kok.<java.time.OffsetDateTime>get("silmeTarihi");
                kosullar.add(filtre.doldu() ? cb.lessThanOrEqualTo(son, simdi) : cb.greaterThan(son, simdi));
            }
            return cb.and(kosullar.toArray(Predicate[]::new));
        };
    }

    private static void ara(jakarta.persistence.criteria.Root<Asansor> kok,
                            jakarta.persistence.criteria.CriteriaBuilder cb, List<Predicate> kosullar, String arama) {
        if (arama != null && !arama.isBlank()) {
            for (String kelime : arama.strip().split("\\s+")) {
                String deger = "%" + aramaMetni(kelime) + "%";
                var eslesmeler = ARAMA_ALANLARI.stream().map(alan -> cb.like(
                        cb.function("translate", String.class, cb.lower(kok.get(alan)),
                                cb.literal(TURKCE_HARFLER), cb.literal(ASCII_KARSILIKLARI)), deger, '!'));
                kosullar.add(cb.or(eslesmeler.toArray(Predicate[]::new)));
            }
        }
    }

    private static String aramaMetni(String kelime) {
        String deger = kelime.toLowerCase(Locale.ROOT).replace("\u0307", "");
        for (int i = 0; i < TURKCE_HARFLER.length(); i++) {
            deger = deger.replace(TURKCE_HARFLER.charAt(i), ASCII_KARSILIKLARI.charAt(i));
        }
        return deger.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
