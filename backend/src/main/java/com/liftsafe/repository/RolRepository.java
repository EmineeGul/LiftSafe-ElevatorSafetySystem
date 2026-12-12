package com.liftsafe.repository;

import com.liftsafe.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {

    // Rol adina gore rolu bulur.
    Optional<Rol> findByAd(String ad);

    // Rol adinin kayitli olup olmadigini kontrol eder.
    boolean existsByAd(String ad);
}
