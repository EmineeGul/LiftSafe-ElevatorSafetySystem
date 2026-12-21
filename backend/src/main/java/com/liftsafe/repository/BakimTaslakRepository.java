package com.liftsafe.repository;

import com.liftsafe.entity.BakimTaslak;
import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface BakimTaslakRepository extends Repository<BakimTaslak, Long> {
    BakimTaslak saveAndFlush(BakimTaslak taslak);
    Optional<BakimTaslak> findBySirketIdAndBakimId(long sirketId, long bakimId);
}
