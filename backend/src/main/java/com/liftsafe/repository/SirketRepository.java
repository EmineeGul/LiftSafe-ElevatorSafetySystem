package com.liftsafe.repository;

import com.liftsafe.entity.Sirket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SirketRepository extends JpaRepository<Sirket, Long> {

    // Vergi numarasina gore sirketi bulur.
    Optional<Sirket> findByVergiNo(String vergiNo);

    // Vergi numarasinin kayitli olup olmadigini kontrol eder.
    boolean existsByVergiNo(String vergiNo);

    // Ayni ada sahip sirketleri listeler.
    List<Sirket> findAllByAd(String ad);

    // Aktif sirketleri listeler.
    List<Sirket> findAllByAktifTrue();

    // Pasif sirketleri listeler.
    List<Sirket> findAllByAktifFalse();
}
