package com.liftsafe.repository;

import com.liftsafe.entity.BakimKanit;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface BakimKanitRepository extends Repository<BakimKanit, Long> {
    List<BakimKanit> findBySirketIdAndBakimId(long sirketId, long bakimId);
}
