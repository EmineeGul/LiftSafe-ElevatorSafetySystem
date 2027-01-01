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
    @Query(value = """
            select exists(select 1 from bakimlar where sirket_id=:sirket and asansor_id=:id
                and bakim_durumu in ('PLANLANDI','DEVAM_EDIYOR'))
            """, nativeQuery = true)
    boolean acikBakimVar(Long sirket, Long id);

    interface Kanit {
        String getDenetim();
        String getTeknik();
        boolean getYeniden();
        String getBakim();
        String getSonuc();
        long getAcik();
        long getKritik();
    }

    @Query(value = """
            with bulgular as (
                select count(*) acik, count(*) filter (where b.kritik) kritik
                from denetim_bulgulari b join guvenlik_denetimleri d
                  on b.sirket_id=d.sirket_id and b.denetim_id=d.id
                where d.sirket_id=:sirket and d.asansor_id=:id
                  and d.durum<>'IPTAL_EDILDI' and b.kapanis_tarihi is null
            )
            select d.numara denetim, d.teknik_sonuc teknik, coalesce(d.yeniden_bekliyor,false) yeniden,
                   b.bakim_numarasi bakim, b.bakim_sonucu sonuc, f.acik, f.kritik
            from bulgular f
            left join (select numara,teknik_sonuc,yeniden_bekliyor from guvenlik_denetimleri
                       where sirket_id=:sirket and asansor_id=:id and durum='TAMAMLANDI'
                       order by gerceklesen desc,id desc limit 1) d on true
            left join (select bakim_numarasi,bakim_sonucu from bakimlar
                       where sirket_id=:sirket and asansor_id=:id and bakim_durumu='TAMAMLANDI'
                       order by tamamlanma_tarihi desc,id desc limit 1) b on true
            """, nativeQuery = true)
    Kanit uygunlukKaniti(Long sirket, Long id);

    @Query("""
            select new com.liftsafe.dto.AsansorGecmisYaniti$Satir(i.id, i.islemTarihi, i.islemTuru,
                concat(i.kullanici.ad, ' ', i.kullanici.soyad), i.aciklama)
            from AsansorIslemi i where i.asansor.id = :id and i.asansor.sirket.id = :sirketId
                and (:tur = '' or i.islemTuru = :tur)
                and i.islemTarihi >= :ilk and i.islemTarihi < :son
            order by i.islemTarihi desc, i.id desc
            """)
    org.springframework.data.domain.Page<com.liftsafe.dto.AsansorGecmisYaniti.Satir> gecmis(
            Long id, Long sirketId, String tur, java.time.OffsetDateTime ilk, java.time.OffsetDateTime son,
            org.springframework.data.domain.Pageable sayfalama);

    @Query("""
            select new com.liftsafe.dto.TeknisyenSecenegi(k.id, concat(k.ad, ' ', k.soyad))
            from Kullanici k join k.roller r
            where k.sirket.id = :sirketId and k.aktif = true and r.ad = 'TEKNISYEN'
            order by k.ad, k.soyad, k.id
            """)
    List<com.liftsafe.dto.TeknisyenSecenegi> teknisyenler(Long sirketId);

    @Query(value = """
            select exists (select 1 from asansorler
                where sirket_id = :sirketId and id <> :id and lower(kod) = lower(:kod))
            """, nativeQuery = true)
    boolean baskaKayittaKodVar(Long sirketId, Long id, String kod);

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
            from Asansor a where a.sirket.id = :sirketId and a.arsivTarihi is null and a.il is not null
            order by a.il, a.ilce
            """)
    List<AsansorIstatistikYaniti.Konum> konumlar(Long sirketId);

    @Query(value = """
            select count(*) toplam,
                count(*) filter (where kayit_durumu = 'AKTIF') aktif,
                count(*) filter (where uygunluk = 'UYGUN') uygun,
                count(*) filter (where uygunluk = 'KOSULLU') kosullu,
                count(*) filter (where uygunluk = 'UYGUNSUZ') uygunsuz,
                count(*) filter (where uygunluk = 'DEGERLENDIRILMEDI') degerlendirilmedi,
                count(*) filter (where sonraki_bakim < :bugun) geciken,
                count(*) filter (where sonraki_bakim between :bugun and :sinir) yaklasan
            from asansorler where sirket_id = :sirketId and arsiv_tarihi is null
            """, nativeQuery = true)
    Sayaclar sayaclar(Long sirketId, LocalDate bugun, LocalDate sinir);

    @Query(value = """
            select exists (select 1 from asansorler a where a.id = :id and a.sirket_id = :sirketId and (
                exists (select 1 from asansor_islem_gecmisi g where g.asansor_id = a.id)
                or exists (select 1 from asansor_fotograflari f where f.asansor_id = a.id)
                or exists (select 1 from asansor_belgeleri b where b.asansor_id = a.id)))
            """, nativeQuery = true)
    boolean korunanKayitVar(Long id, Long sirketId);

    long countBySirket_IdAndArsivTarihiIsNotNull(Long sirketId);
    long countBySirket_IdAndSilmeTarihiLessThanEqual(Long sirketId, java.time.OffsetDateTime simdi);

    interface Sayaclar {
        long getAktif();
        long getToplam();
        long getUygun();
        long getKosullu();
        long getUygunsuz();
        long getDegerlendirilmedi();
        long getGeciken();
        long getYaklasan();
    }
}
