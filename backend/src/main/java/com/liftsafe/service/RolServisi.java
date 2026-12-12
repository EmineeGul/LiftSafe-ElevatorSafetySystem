package com.liftsafe.service;

import com.liftsafe.entity.Rol;
import com.liftsafe.exception.KayitBulunamadiException;
import com.liftsafe.repository.RolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RolServisi {

    private final RolRepository rolRepository;

    public RolServisi(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    // Rolu veritabanindaki tam adiyla bulur.
    public Rol adIleBul(String rolAdi) {
        return rolRepository.findByAd(rolAdi)
                .orElseThrow(() -> new KayitBulunamadiException("Rol bulunamadi."));
    }

    // Rol adinin kayitli olup olmadigini kontrol eder.
    public boolean rolMevcutMu(String rolAdi) {
        return rolRepository.existsByAd(rolAdi);
    }
}
