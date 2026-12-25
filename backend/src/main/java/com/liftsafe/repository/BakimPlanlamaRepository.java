package com.liftsafe.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.Bakim.Durum;
import com.liftsafe.dto.Bakim.Tur;
import com.liftsafe.dto.BakimPlani.*;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;

@Repository
public class BakimPlanlamaRepository {
    private final JdbcTemplate db;
    private final ObjectMapper json;

    public BakimPlanlamaRepository(JdbcTemplate db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    private static final String ACIK = " bakim_durumu in ('PLANLANDI','DEVAM_EDIYOR') ";
    private static final String TEKNISYEN = """
        from kullanicilar k join kullanici_rolleri kr on k.id=kr.kullanici_id
        join roller r on r.id=kr.rol_id join sirketler s on s.id=k.sirket_id
        where k.sirket_id=? and k.aktif and s.aktif and r.ad='TEKNISYEN'
        """;

    public List<Asansor> asansorler(long sirket) {
        return asansorler(sirket, "", null);
    }

    public List<Asansor> asansorler(long sirket, String arama, Long id) {
        return db.query("""
            select a.id,kod,ad,bina,marka,model,il,ilce,tur,kapasite,son_bakim as son,
                sonraki_bakim as periyot,uygunluk,
                (select id from asansor_fotograflari where asansor_id=a.id and ana) fotograf,
                (select min(planlanan_tarih) from bakimlar b where b.sirket_id=a.sirket_id
                    and b.asansor_id=a.id and bakim_durumu in ('PLANLANDI','DEVAM_EDIYOR')) gorev
            from asansorler a where sirket_id=? and kayit_durumu='AKTIF'
              and (cast(? as bigint) is null or a.id=?)
              and strpos(lower(concat_ws(' ',kod,ad,bina,seri_numarasi)),lower(?))>0 order by kod
            """, new DataClassRowMapper<>(Asansor.class), sirket, id, id, arama);
    }

    public List<Long> arizaIleMesgul(long sirket, OffsetDateTime baslangic, OffsetDateTime bitis) {
        return db.queryForList("""
            select distinct sorumlu_personel_id from arizalar
            where sirket_id=? and sorumlu_personel_id is not null
              and durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')
              and planlanan_mudahale_zamani < ?
              and (tahmini_sure_dakika is null or
                   planlanan_mudahale_zamani + tahmini_sure_dakika * interval '1 minute' > ?)
            """, Long.class, sirket, bitis, baslangic);
    }

    public LocalDate ilkGorev(long sirket, long id) {
        return db.queryForObject("select min(planlanan_tarih) from bakimlar where sirket_id=? and asansor_id=? and "
                + ACIK, LocalDate.class, sirket, id);
    }

    public List<Personel> personeller(long sirket) {
        return db.query("""
            select k.id,k.ad || ' ' || k.soyad ad,(select count(*) from bakimlar b
              where b.sirket_id=k.sirket_id and b.sorumlu_personel_id=k.id
              and bakim_durumu in ('PLANLANDI','DEVAM_EDIYOR'))
              + (select count(*) from guvenlik_denetimleri d
                 where d.sirket_id=k.sirket_id and d.personel_id=k.id and d.durum in ('PLANLANDI','DEVAM_EDIYOR'))
              + (select count(*) from arizalar r
                 where r.sirket_id=k.sirket_id and r.sorumlu_personel_id=k.id
                 and r.durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')) acik
            """ + TEKNISYEN + " order by ad,k.id", new DataClassRowMapper<>(Personel.class), sirket);
    }

    public boolean asansorVar(long sirket, long id, boolean kilitle) {
        return !db.queryForList("select id from asansorler where sirket_id=? and id=? and kayit_durumu='AKTIF'"
                + (kilitle ? " for update" : ""), Long.class, sirket, id).isEmpty();
    }

    public boolean teknisyenVar(long sirket, long id, boolean kilitle) {
        return !db.queryForList("select k.id " + TEKNISYEN + " and k.id=?"
                + (kilitle ? " for update of k for share of kr" : ""), Long.class, sirket, id).isEmpty();
    }

    public List<Gorev> gorevler(long sirket, LocalDate tarih) {
        return gorevler(sirket, tarih, null);
    }

    public List<Gorev> gorevler(long sirket, LocalDate tarih, Long haric) {
        return db.query("""
            select asansor_id as asansor,sorumlu_personel_id as personel,
              planlanan_baslangic_saati as baslangic,tahmini_bitis_saati as bitis
            from bakimlar where sirket_id=? and planlanan_tarih=? and id is distinct from cast(? as bigint) and
            """ + ACIK + """
            union all
            select asansor_id,personel_id,planlanan_baslangic,planlanan_bitis
            from guvenlik_denetimleri where sirket_id=? and planlanan=? and durum in ('PLANLANDI','DEVAM_EDIYOR')
            order by baslangic
            """, new DataClassRowMapper<>(Gorev.class), sirket, tarih, haric, sirket, tarih);
    }

    private static final String SABLON = """
        from bakim_sablonlari s join asansorler a on (s.asansor_turu is null or s.asansor_turu=a.tur)
        where s.ortak and a.sirket_id=? and a.id=? and a.kayit_durumu='AKTIF' and s.tur=?
        """;

    public List<Sablon> sablonlar(long sirket, long id, Tur tur) {
        return db.query("select s.id,s.ad,s.surum,s.kategoriler " + SABLON + " order by s.id", (satir, no) -> {
            try {
                return new Sablon(satir.getLong(1),satir.getString(2),satir.getInt(3),json.readTree(satir.getString(4)));
            } catch (JsonProcessingException hata) {
                throw new IllegalStateException("Şablon okunamadı.", hata);
            }
        }, sirket, id, tur.name());
    }

    public Optional<Yanit> onceki(long sirket, long kim, UUID istek) {
        return db.query("""
            select id,bakim_numarasi numara,bakim_basligi baslik,planlanan_tarih tarih,bakim_durumu durum
            from bakimlar where sirket_id=? and olusturan_kullanici_id=? and istek_id=?
            """, new DataClassRowMapper<>(Yanit.class), sirket, kim, istek).stream().findFirst();
    }

    public Optional<Yanit> kaydet(long sirket, long kim, Istek p, long dakika) {
        // V6 numaralarıyla örtüşen sıra değerlerini atla. Son güvence şirket bazlı UNIQUE.
        String numara;
        do {
            numara = String.format(Locale.ROOT, "BKM-%04d", db.queryForObject("select nextval('bakim_numara_sirasi')", Long.class));
        } while (Boolean.TRUE.equals(db.queryForObject(
                "select exists(select 1 from bakimlar where sirket_id=? and bakim_numarasi=?)", Boolean.class, sirket, numara)));
        String baslik = p.baslik().strip();
        var kimlikler = db.queryForList("""
            insert into bakimlar(sirket_id,asansor_id,bakim_numarasi,bakim_basligi,bakim_turu,bakim_durumu,
                oncelik,planlanan_tarih,planlanan_baslangic_saati,tahmini_bitis_saati,tahmini_sure_dakika,
                sorumlu_personel_id,ozel_talimatlar,olusturan_kullanici_id,istek_id,sablon_id,sablon_kopyasi)
            select ?,?,?,?,?,'PLANLANDI',?,?,?,?,?,?,?,?,?,s.id,to_jsonb(s)
            """ + SABLON + " and s.id=? returning id", Long.class, sirket,p.asansor(),numara,baslik,p.tur().name(),
                p.oncelik().name(),p.tarih(),p.baslangic(),p.bitis(),dakika,p.personel(),p.talimat(),kim,p.istekId(),
                sirket,p.asansor(),p.tur().name(),p.sablon());
        if (kimlikler.isEmpty()) return Optional.empty();
        return Optional.of(new Yanit(kimlikler.get(0),numara,baslik,p.tarih(),Durum.PLANLANDI));
    }

    public boolean sablonDegistir(long sirket, long id, long asansor, Tur tur, long sablon) {
        return db.update("""
            update bakimlar b set bakim_turu=s.tur, sablon_id=s.id, sablon_kopyasi=to_jsonb(s)
            """ + SABLON + """
            and s.id=? and b.sirket_id=a.sirket_id and b.asansor_id=a.id and b.id=?
            and b.bakim_durumu='PLANLANDI' and b.baslama_tarihi is null
            """, sirket, asansor, tur.name(), sablon, id) == 1;
    }

    public boolean belgeKaldir(long sirket, long id, long belge) {
        return db.update("delete from bakim_belgeleri where sirket_id=? and bakim_id=? and id=?",
                sirket,id,belge) == 1;
    }

    public void belge(long sirket, long id, Kategori kategori, String ad, String mime, byte[] veri) {
        db.update("insert into bakim_belgeleri(sirket_id,bakim_id,kategori,ad,mime,icerik) values (?,?,?,?,?,?)",
                sirket,id,kategori.name(),ad,mime,veri);
    }

    public void gecmis(long sirket, long id, long kim) {
        db.update("""
            insert into bakim_islem_gecmisi(sirket_id,bakim_id,kullanici_id,islem_turu,yeni_durum,aciklama)
            values (?,?,?,'BAKIM_PLANLANDI','PLANLANDI','Bakım planı oluşturuldu.')
            """, sirket,id,kim);
    }
}
