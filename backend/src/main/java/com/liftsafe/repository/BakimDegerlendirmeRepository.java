package com.liftsafe.repository;

import com.liftsafe.entity.BakimDegerlendirme;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface BakimDegerlendirmeRepository extends Repository<BakimDegerlendirme, Long> {
    List<BakimDegerlendirme> findBySirketIdAndBakimIdOrderByKategoriNoAscMaddeNoAsc(long sirketId, long bakimId);
}
