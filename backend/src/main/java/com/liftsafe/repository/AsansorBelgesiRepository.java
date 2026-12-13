package com.liftsafe.repository;

import com.liftsafe.dto.AsansorDosyaYaniti;
import com.liftsafe.entity.AsansorBelgesi;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AsansorBelgesiRepository extends JpaRepository<AsansorBelgesi, Long> {
    long countByAsansor_IdAndAsansor_Sirket_Id(Long asansorId, Long sirketId);

    Optional<AsansorBelgesi> findByIdAndAsansor_IdAndAsansor_Sirket_Id(Long id, Long asansorId, Long sirketId);

    Optional<AsansorBelgesi> findByYuklemeIdAndAsansor_IdAndAsansor_Sirket_Id(UUID yuklemeId, Long asansorId, Long sirketId);

    @Query("""
            select new com.liftsafe.dto.AsansorDosyaYaniti(b.id, b.dosyaAdi, b.icerikTuru,
                b.boyut, b.yuklemeTarihi, null, b.belgeTuru)
            from AsansorBelgesi b where b.asansor.id = :asansorId and b.asansor.sirket.id = :sirketId order by b.id
            """)
    List<AsansorDosyaYaniti> listele(Long asansorId, Long sirketId);
}
