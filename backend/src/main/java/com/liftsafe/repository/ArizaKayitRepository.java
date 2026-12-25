package com.liftsafe.repository;

import com.liftsafe.dto.ArizaKaydi.*;
import com.liftsafe.entity.Ariza;
import jakarta.persistence.EntityManager;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ArizaKayitRepository {
    private final JdbcTemplate db;
    private final EntityManager em;

    public ArizaKayitRepository(JdbcTemplate db, EntityManager em) {
        this.db = db;
        this.em = em;
    }

    public Optional<Yanit> onceki(long sirket, long kullanici, String numara) {
        // Aynı istek farklı kaynaklarla gelse bile ilk işlem tamamlanana kadar bekle.
        db.query("select pg_advisory_xact_lock(hashtextextended(?,0))", rs -> {}, numara);
        return db.query("""
            select id, ariza_numarasi numara, durum, olusturma_tarihi kayit_zamani from arizalar
            where sirket_id=? and olusturan_kullanici_id=? and ariza_numarasi=?
            """, new DataClassRowMapper<>(Yanit.class), sirket, kullanici, numara).stream().findFirst();
    }

    public boolean bakimVar(long sirket, long asansor, long bakim) {
        return bakimVar(sirket, asansor, bakim, true);
    }

    public boolean bakimVar(long sirket, long asansor, long bakim, boolean kilitle) {
        return !db.queryForList("select id from bakimlar where sirket_id=? and asansor_id=? and id=?"
                + (kilitle ? " for key share" : ""), Long.class, sirket, asansor, bakim).isEmpty();
    }

    public List<Gorev> aktifGorevler(long sirket, long personel) {
        // V6 saat içermeyen bakımları planlanan günün tamamında dolu kabul eder.
        return db.query("""
            select 'BAKIM' tur, id, bakim_numarasi numara, bakim_durumu durum,
              (planlanan_tarih + coalesce(planlanan_baslangic_saati,time '00:00')) at time zone 'Europe/Istanbul' baslangic,
              coalesce(planlanan_tarih + tahmini_bitis_saati, planlanan_tarih + interval '1 day')
                at time zone 'Europe/Istanbul' bitis
            from bakimlar where sirket_id=? and sorumlu_personel_id=? and bakim_durumu in ('PLANLANDI','DEVAM_EDIYOR')
            union all
            select 'ARIZA', id, ariza_numarasi, durum, planlanan_mudahale_zamani,
              planlanan_mudahale_zamani + tahmini_sure_dakika * interval '1 minute'
            from arizalar where sirket_id=? and sorumlu_personel_id=? and durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')
            union all
            select 'DENETIM', id, numara, durum,
              (planlanan + coalesce(planlanan_baslangic,time '00:00')) at time zone 'Europe/Istanbul',
              coalesce(planlanan + planlanan_bitis,planlanan + interval '1 day') at time zone 'Europe/Istanbul'
            from guvenlik_denetimleri where sirket_id=? and personel_id=? and durum in ('PLANLANDI','DEVAM_EDIYOR')
            order by baslangic, tur, id
            """, new DataClassRowMapper<>(Gorev.class), sirket, personel, sirket, personel, sirket, personel);
    }

    public boolean islemVar(long sirket, long id) {
        return Boolean.TRUE.equals(db.queryForObject("""
            select exists(select 1 from ariza_mudahaleleri m join ariza_teknik_islemleri i
                on i.sirket_id=m.sirket_id and i.mudahale_id=m.id
                where m.sirket_id=? and m.ariza_id=?)
            """, Boolean.class, sirket, id));
    }

    public BelgeSonucu belgeSurumunuYaz(Ariza a) {
        em.flush();
        return new BelgeSonucu(a.getVersion(), a.getGuncellemeTarihi());
    }

    public void guncelle(Ariza a, Guncelleme istek) {
        // Gerekçeler sadece bu işlemdeki geçmiş tetikleyicisine aktarılır.
        db.queryForObject("""
            select set_config('liftsafe.ariza_duzenleme', jsonb_build_object(
                'id', cast(? as bigint), 'istek', cast(? as uuid), 'gerekce', cast(? as text),
                'personel', cast(? as text))::text, true)
            """, String.class, a.getId(), istek.bilgiler().istekId(), istek.gerekce().strip(), istek.personelGerekcesi());
        em.flush();
        db.queryForObject("select set_config('liftsafe.ariza_duzenleme', '', true)", String.class);
    }

    public Yanit kaydet(Ariza a) {
        em.persist(a);
        em.flush();
        return new Yanit(a.getId(), a.getArizaNumarasi(), a.getDurum(), a.getOlusturmaTarihi());
    }
}
