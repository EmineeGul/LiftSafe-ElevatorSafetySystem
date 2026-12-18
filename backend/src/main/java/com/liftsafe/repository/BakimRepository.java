package com.liftsafe.repository;

import com.liftsafe.dto.Bakim.*;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public class BakimRepository {
    private final NamedParameterJdbcTemplate db;

    public BakimRepository(NamedParameterJdbcTemplate db) { this.db = db; }

    // Liste, sayaçlar ve yaklaşan işler aynı gün sınırını kullanır.
    private static final String KAYNAK = """
        with kaynak as (
            select b.id, b.asansor_id, b.sorumlu_personel_id, b.bakim_numarasi numara, a.kod, a.bina,
                a.arsiv_tarihi is not null arsiv, k.ad || ' ' || k.soyad personel,
                b.bakim_turu tur, b.oncelik, b.bakim_sonucu sonuc, b.planlanan_tarih tarih,
                b.tamamlanma_tarihi gerceklesme, b.planlanan_tarih - :bugun gun,
                case when b.bakim_durumu='PLANLANDI' and b.planlanan_tarih < :bugun
                     then 'GECIKTI' else b.bakim_durumu end durum
            from bakimlar b join asansorler a on a.id=b.asansor_id and a.sirket_id=b.sirket_id
            left join kullanicilar k on k.id=b.sorumlu_personel_id and k.sirket_id=b.sirket_id
            where b.sirket_id=:sirket
        )
        """;

    private Map<String,Object> kapsam(long sirket, LocalDate bugun) {
        var p = new HashMap<String,Object>();
        p.put("sirket", sirket);
        p.put("bugun", bugun);
        return p;
    }

    public Liste liste(long sirket, LocalDate bugun, Sorgu q, int sayfa, int boyut) {
        var p = kapsam(sirket, bugun);
        var kosul = new StringBuilder(" from kaynak where true");
        if (q.arama()!=null && !q.arama().isBlank()) {
            p.put("ara", q.arama().strip());
            kosul.append(" and (strpos(lower(numara),lower(:ara))>0 or strpos(lower(kod),lower(:ara))>0 or strpos(lower(bina),lower(:ara))>0)");
        }
        filtre(kosul,p,"asansor_id =",q.asansor());
        filtre(kosul,p,"sorumlu_personel_id =",q.personel());
        filtre(kosul,p,"tur =",q.tur());
        filtre(kosul,p,"durum =",q.durum());
        filtre(kosul,p,"oncelik =",q.oncelik());
        filtre(kosul,p,"tarih >=",q.baslangic());
        filtre(kosul,p,"tarih <=",q.bitis());

        String alan = switch (Objects.requireNonNullElse(q.sira(), Sira.numara)) {
            case numara -> "numara";
            case tarih -> "tarih";
            case durum -> "durum";
            case oncelik -> "case oncelik when 'KRITIK' then 4 when 'YUKSEK' then 3 when 'NORMAL' then 2 else 1 end";
        };
        long toplam = db.queryForObject(KAYNAK+"select count(*)"+kosul,p,Long.class);
        p.put("limit",boyut);
        p.put("ofset",(sayfa-1L)*boyut);
        String sql = KAYNAK+"select *"+kosul+" order by "+alan+(q.yon()==Yon.ASC?" asc":" desc")
                +", id desc limit :limit offset :ofset";
        return new Liste(db.query(sql,p,new DataClassRowMapper<>(Satir.class)),toplam,
                (toplam+boyut-1)/boyut,sayfa,boyut);
    }

    private void filtre(StringBuilder sql, Map<String,Object> p, String alan, Object deger) {
        if (deger==null) return;
        String ad = "f"+p.size();
        sql.append(" and ").append(alan).append(" :").append(ad);
        p.put(ad,deger instanceof Enum<?> e ? e.name() : deger);
    }

    public Ozet ozet(long sirket, LocalDate bugun) {
        var sayilar = new LinkedHashMap<String,Long>();
        for (Durum d : Durum.values()) sayilar.put(d.name(),0L);
        long farkli = 0;
        var satirlar = db.queryForList(KAYNAK+"""
            select durum,count(*) adet,count(distinct asansor_id) farkli from kaynak
            where not arsiv or durum in ('TAMAMLANDI','IPTAL_EDILDI') group by durum
            """,kapsam(sirket,bugun));
        for (var s : satirlar) {
            sayilar.put((String)s.get("durum"),(Long)s.get("adet"));
            if ("GECIKTI".equals(s.get("durum"))) farkli = (Long)s.get("farkli");
        }
        sayilar.put("toplam",sayilar.values().stream().mapToLong(Long::longValue).sum());
        return new Ozet(sayilar,farkli);
    }

    public List<Satir> yaklasan(long sirket, LocalDate bugun) {
        return db.query(KAYNAK+"""
            select * from kaynak where not arsiv and durum='PLANLANDI' and gun between 0 and 6
            order by tarih,id
            """,kapsam(sirket,bugun),new DataClassRowMapper<>(Satir.class));
    }

    public List<Ay> performans(long sirket, LocalDate bugun) {
        // Gecikme, plan gününün sonunda henüz başlamamış ve iptal edilmemiş işlerdir.
        var p = kapsam(sirket,bugun);
        p.put("ilk",bugun.withDayOfMonth(1).minusMonths(5));
        return db.query("""
            with aylar as (select cast(:ilk + i * interval '1 month' as date) ay from generate_series(0,5) i),
            plan as (
                select date_trunc('month',planlanan_tarih) ay, count(*) adet,
                    count(*) filter(where planlanan_tarih < :bugun
                        and (baslama_tarihi is null or baslama_tarihi > planlanan_tarih)
                        and (iptal_tarihi is null or iptal_tarihi > planlanan_tarih)) gec
                from bakimlar where sirket_id=:sirket and planlanan_tarih >= :ilk group by 1
            ), biten as (
                select date_trunc('month',tamamlanma_tarihi) ay,count(*) adet
                from bakimlar where sirket_id=:sirket and tamamlanma_tarihi between :ilk and :bugun group by 1
            )
            select a.ay,coalesce(p.adet,0) planlanan,coalesce(b.adet,0) tamamlanan,coalesce(p.gec,0) geciken
            from aylar a left join plan p on p.ay=a.ay left join biten b on b.ay=a.ay order by a.ay
            """,p,new DataClassRowMapper<>(Ay.class));
    }

    public Secenekler secenekler(long sirket, LocalDate bugun) {
        var p = kapsam(sirket,bugun);
        var mapper = new DataClassRowMapper<>(Secenek.class);
        return new Secenekler(db.query("""
            select a.id,a.kod || ' · ' || a.bina || case when a.arsiv_tarihi is null then '' else ' (Arşiv)' end ad
            from asansorler a where a.sirket_id=:sirket order by a.kod
            """,p,mapper), db.query("""
            select k.id,k.ad || ' ' || k.soyad || case when k.aktif then '' else ' (Pasif)' end ad
            from kullanicilar k where k.sirket_id=:sirket and exists
            (select 1 from bakimlar b where b.sirket_id=:sirket and b.sorumlu_personel_id=k.id) order by 2,k.id
            """,p,mapper),bugun);
    }
}
