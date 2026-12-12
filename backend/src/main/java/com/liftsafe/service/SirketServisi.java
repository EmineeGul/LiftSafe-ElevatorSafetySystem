package com.liftsafe.service;

import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.KayitBulunamadiException;
import com.liftsafe.repository.SirketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SirketServisi {

    private final SirketRepository sirketRepository;

    public SirketServisi(SirketRepository sirketRepository) {
        this.sirketRepository = sirketRepository;
    }

    // Sirketi kimligine gore bulur.
    public Sirket idIleBul(Long sirketId) {
        return sirketRepository.findById(sirketId)
                .orElseThrow(() -> new KayitBulunamadiException("Sirket bulunamadi."));
    }

    // Sirketi vergi numarasina gore bulur.
    public Sirket vergiNoIleBul(String vergiNo) {
        return sirketRepository.findByVergiNo(vergiNo)
                .orElseThrow(() -> new KayitBulunamadiException("Sirket bulunamadi."));
    }

    // Vergi numarasinin kayitli olup olmadigini kontrol eder.
    public boolean vergiNoKayitliMi(String vergiNo) {
        return sirketRepository.existsByVergiNo(vergiNo);
    }

    // Aktif sirketleri listeler.
    public List<Sirket> aktifSirketleriListele() {
        return sirketRepository.findAllByAktifTrue();
    }

    // Pasif sirketleri listeler.
    public List<Sirket> pasifSirketleriListele() {
        return sirketRepository.findAllByAktifFalse();
    }

    // Kayitli sirketin aktiflik durumunu kontrol eder.
    public boolean aktifMi(Long sirketId) {
        return idIleBul(sirketId).isAktif();
    }
}
