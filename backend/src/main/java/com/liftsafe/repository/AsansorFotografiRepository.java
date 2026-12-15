package com.liftsafe.repository;

import com.liftsafe.dto.AsansorDosyaYaniti;
import com.liftsafe.entity.AsansorFotografi;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AsansorFotografiRepository extends JpaRepository<AsansorFotografi, Long> {
    Optional<AsansorFotografi> findFirstByAsansor_IdAndAsansor_Sirket_IdOrderByIdAsc(Long asansorId, Long sirketId);

    long countByAsansor_IdAndAsansor_Sirket_Id(Long asansorId, Long sirketId);

    Optional<AsansorFotografi> findByIdAndAsansor_IdAndAsansor_Sirket_Id(Long id, Long asansorId, Long sirketId);

    Optional<AsansorFotografi> findByYuklemeIdAndAsansor_IdAndAsansor_Sirket_Id(UUID yuklemeId, Long asansorId, Long sirketId);

    @Modifying
    @Query("update AsansorFotografi f set f.ana = false where f.asansor.id = :asansorId and f.asansor.sirket.id = :sirketId and f.ana = true")
    void anaFotografiTemizle(Long asansorId, Long sirketId);

    @Query("""
            select new com.liftsafe.dto.AsansorDosyaYaniti(f.id, f.dosyaAdi, f.icerikTuru,
                f.boyut, f.yuklemeTarihi, f.ana, null)
            from AsansorFotografi f where f.asansor.id = :asansorId and f.asansor.sirket.id = :sirketId
            order by f.ana desc, f.id
            """)
    List<AsansorDosyaYaniti> listele(Long asansorId, Long sirketId);
}
