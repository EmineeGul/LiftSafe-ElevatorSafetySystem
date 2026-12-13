package com.liftsafe.repository;

import com.liftsafe.dto.AsansorIstatistikYaniti;
import com.liftsafe.entity.Asansor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AsansorRepository extends JpaRepository<Asansor, Long>, JpaSpecificationExecutor<Asansor> {
    // Kimlik tek basina bir kayda erisim vermemelidir.
    Optional<Asansor> findByIdAndSirket_Id(Long id, Long sirketId);
    Optional<Asansor> findBySirket_IdAndIstekId(Long sirketId, UUID istekId);

    @Query(value = "select exists (select 1 from asansorler where sirket_id = :sirketId and lower(kod) = lower(:kod))", nativeQuery = true)
    boolean kodVar(Long sirketId, String kod);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Asansor a where a.id = :id and a.sirket.id = :sirketId")
    Optional<Asansor> yuklemeIcinKilitle(Long id, Long sirketId);

    @Query("""
            select distinct new com.liftsafe.dto.AsansorIstatistikYaniti$Konum(a.il, a.ilce)
            from Asansor a where a.sirket.id = :sirketId and a.il is not null
            order by a.il, a.ilce
            """)
    List<AsansorIstatistikYaniti.Konum> konumlar(Long sirketId);

    @Query(value = """
            select count(*) toplam,
                count(*) filter (where uygunluk = 'UYGUN') uygun,
                count(*) filter (where uygunluk = 'KOSULLU') kosullu,
                count(*) filter (where uygunluk = 'UYGUNSUZ') uygunsuz,
                count(*) filter (where uygunluk = 'DEGERLENDIRILMEDI') degerlendirilmedi,
                count(*) filter (where sonraki_bakim < :bugun) geciken,
                count(*) filter (where sonraki_bakim between :bugun and :sinir) yaklasan
            from asansorler where sirket_id = :sirketId
            """, nativeQuery = true)
    Sayaclar sayaclar(Long sirketId, LocalDate bugun, LocalDate sinir);

    interface Sayaclar {
        long getToplam();
        long getUygun();
        long getKosullu();
        long getUygunsuz();
        long getDegerlendirilmedi();
        long getGeciken();
        long getYaklasan();
    }
}
