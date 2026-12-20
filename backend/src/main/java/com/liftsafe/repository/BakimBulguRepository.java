package com.liftsafe.repository;

import com.liftsafe.entity.BakimBulgu;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface BakimBulguRepository extends Repository<BakimBulgu, Long> {
    BakimBulgu save(BakimBulgu bulgu);
    List<BakimBulgu> findBySirketIdAndBakimId(long sirketId, long bakimId);
}
