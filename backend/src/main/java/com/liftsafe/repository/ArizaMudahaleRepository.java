package com.liftsafe.repository;

import com.liftsafe.dto.ArizaMudahalesi.*;
import com.liftsafe.entity.Ariza;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class ArizaMudahaleRepository {
    private final EntityManager em;
    private final JdbcTemplate db;

    public ArizaMudahaleRepository(EntityManager em, JdbcTemplate db) {
        this.em = em;
        this.db = db;
    }

    public Optional<Ariza> getir(long sirket, long id, boolean kilitle) {
        var sorgu = em.createQuery("select a from Ariza a where a.sirketId=:sirket and a.id=:id", Ariza.class)
                .setParameter("sirket", sirket).setParameter("id", id);
        if (kilitle) sorgu.setLockMode(LockModeType.PESSIMISTIC_WRITE);
        return sorgu.getResultList().stream().findFirst();
    }

    public void kaydet(Ariza ariza, long kullanici, Istek istek) {
        long sirket = ariza.getSirketId();
        // Ana kayıt kilitliyken yalnızca henüz kesinleşmemiş taslak yenilenebilir.
        var taslak = db.queryForList("""
                select id from ariza_mudahaleleri where sirket_id=? and ariza_id=? and sonuc='TASLAK'
                """, Long.class, sirket, ariza.getId());
        long id;
        if (taslak.isEmpty()) {
            id = db.queryForObject("""
                    insert into ariza_mudahaleleri(sirket_id,ariza_id,kullanici_id,teknik_inceleme,teshis,
                        yapilan_islem,sonuc,sonuc_notu) values (?,?,?,?,?,?,?,?) returning id
                    """, Long.class, sirket, ariza.getId(), kullanici, istek.teknikInceleme(), istek.teshis(),
                    istek.yapilanIslem(), istek.sonuc().name(), istek.sonucNotu());
        } else {
            id = taslak.get(0);
            db.update("""
                    update ariza_mudahaleleri set kullanici_id=?, teknik_inceleme=?, teshis=?, yapilan_islem=?,
                        sonuc=?, sonuc_notu=?, kayit_zamani=clock_timestamp() where sirket_id=? and id=?
                    """, kullanici, istek.teknikInceleme(), istek.teshis(), istek.yapilanIslem(),
                    istek.sonuc().name(), istek.sonucNotu(), sirket, id);
            db.update("delete from ariza_teknik_bulgulari where sirket_id=? and mudahale_id=?", sirket, id);
            db.update("delete from ariza_mudahale_kontrolleri where sirket_id=? and mudahale_id=?", sirket, id);
        }
        for (var b : istek.bulgular()) {
            db.update("insert into ariza_teknik_bulgulari(sirket_id,mudahale_id,aciklama,oncelik) values (?,?,?,?)",
                    sirket, id, b.aciklama(), b.oncelik().name());
        }
        kontrolEkle(sirket, id, istek.kontroller());
        em.flush();
    }

    private void kontrolEkle(long sirket, long id, java.util.List<Kontrol> kontroller) {
        int sira = 0;
        for (var k : kontroller) {
            db.update("""
                    insert into ariza_mudahale_kontrolleri(sirket_id,mudahale_id,sira,madde,uygun,aciklama)
                    values (?,?,?,?,?,?)
                    """, sirket, id, ++sira, k.madde(), k.uygun(), k.aciklama());
        }
    }

    public boolean teknikKaydet(Ariza a, long kullanici, TeknikKayit kayit) {
        long sirket = a.getSirketId();
        long id = taslak(a, kullanici);
        if (kayit.kontroller() != null) {
            db.update("delete from ariza_mudahale_kontrolleri where sirket_id=? and mudahale_id=?", sirket, id);
            kontrolEkle(sirket, id, kayit.kontroller());
            em.flush();
            return true;
        }
        return bolumKaydet(sirket, id, kayit);
    }

    public long taslak(Ariza a, long kullanici) {
        long sirket = a.getSirketId();
        em.flush();
        return db.queryForObject("""
                insert into ariza_mudahaleleri(sirket_id,ariza_id,kullanici_id,sonuc)
                values (?,?,?,'TASLAK')
                on conflict (sirket_id,ariza_id) where sonuc='TASLAK'
                do update set kullanici_id=excluded.kullanici_id, kayit_zamani=clock_timestamp()
                returning id
                """, Long.class, sirket, a.getId(), kullanici);
    }

    private boolean bolumKaydet(long sirket, long id, TeknikKayit kayit) {
        var c = kayit.cozum();
        var i = kayit.inceleme();
        var m = kayit.islem();
        var t = kayit.tespit();
        int sayi;
        if (c != null) {
            sayi = db.update("""
                    update ariza_mudahaleleri set teknik_sonuc=?, cozum_aciklamasi=?, gerekce=?
                    where sirket_id=? and id=?
                    """, c.teknikSonuc().name(), c.cozumAciklamasi(), c.gerekce(), sirket, id);
        } else if (i != null) {
            sayi = db.update("""
                    update ariza_mudahaleleri set teknik_inceleme=?, teshis=?, olasi_neden=?, dogrulanan_neden=?
                    where sirket_id=? and id=?
                    """, i.teknikInceleme(), i.teshis(), i.olasiNeden(), i.dogrulananNeden(), sirket, id);
        } else if (m != null) {
            sayi = m.id() == null ? db.update("""
                    insert into ariza_teknik_islemleri(sirket_id,mudahale_id,islem_zamani,aciklama,sonuc_notu)
                    values (?,?,?,?,?)
                    """, sirket, id, m.islemZamani(), m.aciklama(), m.sonucNotu())
                    : db.update("""
                    update ariza_teknik_islemleri set islem_zamani=?, aciklama=?, sonuc_notu=?
                    where sirket_id=? and mudahale_id=? and id=?
                    """, m.islemZamani(), m.aciklama(), m.sonucNotu(), sirket, id, m.id());
        } else {
            var b = t.bulgu();
            sayi = t.id() == null ? db.update("""
                    insert into ariza_teknik_bulgulari(sirket_id,mudahale_id,tespit_zamani,aciklama,oncelik)
                    values (?,?,?,?,?)
                    """, sirket, id, t.tespitZamani(), b.aciklama(), b.oncelik().name())
                    : db.update("""
                    update ariza_teknik_bulgulari set tespit_zamani=?, aciklama=?, oncelik=?
                    where sirket_id=? and mudahale_id=? and id=? and kapanis_zamani is null
                    """, t.tespitZamani(), b.aciklama(), b.oncelik().name(), sirket, id, t.id());
        }
        em.flush();
        return sayi == 1;
    }

    public Yanit oku(Ariza a) {
        Object[] anahtar = {a.getSirketId(), a.getId()};
        var kayitlar = db.query("""
                select * from ariza_mudahaleleri where sirket_id=? and ariza_id=? order by id
                """, new DataClassRowMapper<>(Kayit.class), anahtar);
        var bulgular = db.query("""
                select b.* from ariza_teknik_bulgulari b join ariza_mudahaleleri m
                    on m.sirket_id=b.sirket_id and m.id=b.mudahale_id
                where m.sirket_id=? and m.ariza_id=? order by b.tespit_zamani,b.id
                """, new DataClassRowMapper<>(BulguSatiri.class), anahtar);
        var kontroller = db.query("""
                select k.* from ariza_mudahale_kontrolleri k join ariza_mudahaleleri m
                    on m.sirket_id=k.sirket_id and m.id=k.mudahale_id
                where m.sirket_id=? and m.ariza_id=? order by k.mudahale_id,k.sira
                """, new DataClassRowMapper<>(KontrolSatiri.class), anahtar);
        var islemler = db.query("""
                select i.* from ariza_teknik_islemleri i join ariza_mudahaleleri m
                    on m.sirket_id=i.sirket_id and m.id=i.mudahale_id
                where m.sirket_id=? and m.ariza_id=? order by i.islem_zamani,i.id
                """, new DataClassRowMapper<>(IslemSatiri.class), anahtar);
        return new Yanit(a.getVersion(), a.getDurum(), kayitlar, islemler, bulgular, kontroller);
    }
}
