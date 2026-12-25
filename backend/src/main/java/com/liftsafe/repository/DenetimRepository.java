package com.liftsafe.repository;

import com.liftsafe.dto.DenetimYaniti.*;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class DenetimRepository {
    private final NamedParameterJdbcTemplate db;
    private static final DataClassRowMapper<Satir> ESLE = new DataClassRowMapper<>(Satir.class);

    public DenetimRepository(NamedParameterJdbcTemplate db) { this.db = db; }

    // Bulguları önce denetim bazında say, satırları çoğaltma.
    private static final String KAYIT = """
        select d.id,d.asansor_id,d.numara,a.kod,a.bina,d.tur,k.ad || ' ' || k.soyad personel,
               d.planlanan,d.gerceklesen,d.durum,d.teknik_sonuc,d.yeniden_bekliyor,
               b.bulgu,case when d.durum='IPTAL_EDILDI' then 0 else b.acik end acik,
               case when d.durum='IPTAL_EDILDI' then 0 else b.kritik end kritik,
               (d.durum in ('PLANLANDI','DEVAM_EDIYOR') and d.planlanan is not null
                and d.planlanan < :bugun) geciken
        from guvenlik_denetimleri d
        join asansorler a on a.sirket_id=d.sirket_id and a.id=d.asansor_id
        left join kullanicilar k on k.sirket_id=d.sirket_id and k.id=d.personel_id
        cross join lateral (
            select count(*) bulgu, count(*) filter(where kapanis_tarihi is null) acik,
                   count(*) filter(where kritik and kapanis_tarihi is null) kritik
            from denetim_bulgulari f where f.sirket_id=d.sirket_id and f.denetim_id=d.id
        ) b
        where d.sirket_id=:sirket and a.arsiv_tarihi is null
        """;

    private static final String TARIHLER = """
        select id,id asansor_id,null::text numara,kod,bina,null::text tur,null::text personel,
               sonraki_denetim planlanan,son_denetim gerceklesen,null::text durum,
               null::text teknik_sonuc,false yeniden_bekliyor,0 bulgu,0 acik,0 kritik,false geciken
        from asansorler where sirket_id=:sirket and arsiv_tarihi is null
          and (son_denetim is not null or sonraki_denetim is not null)
        """;

    public List<Satir> kayitlar(long sirket, LocalDate bugun) {
        return db.query(KAYIT, Map.of("sirket",sirket,"bugun",bugun), ESLE);
    }

    public List<String> tarihKodlari(long sirket) {
        return db.queryForList("select kod from (" + TARIHLER + ") t", Map.of("sirket",sirket), String.class);
    }

    public Liste liste(long sirket, LocalDate bugun, Sorgu q, int sayfa, int boyut, boolean tumu) {
        var p = new HashMap<String,Object>();
        p.put("sirket",sirket);
        p.put("bugun",bugun);
        boolean eski = "TARIHLER".equals(q.durum());
        String sql = " from (" + (eski ? TARIHLER : KAYIT) + ") t where true";
        if ("GECIKEN".equals(q.durum())) sql += " and geciken";
        else if ("UYARI".equals(q.durum())) sql += " and durum<>'IPTAL_EDILDI' and (kritik>0 or geciken)";
        else if (!eski && dolu(q.durum())) {
            sql += " and durum=:durum";
            p.put("durum",q.durum());
        }
        if (dolu(q.arama())) {
            sql += " and strpos(lower(concat_ws(' ',numara,kod,bina)),lower(:arama))>0";
            p.put("arama",q.arama().trim());
        }
        if (dolu(q.kod())) { sql += " and kod=:kod"; p.put("kod",q.kod()); }
        if (dolu(q.tur())) { sql += " and tur=:tur"; p.put("tur",q.tur()); }
        if (dolu(q.personel())) { sql += " and personel=:personel"; p.put("personel",q.personel()); }
        if (dolu(q.sonuc())) { sql += " and teknik_sonuc=:sonuc"; p.put("sonuc",q.sonuc()); }
        String tarih = "gerceklesen".equals(q.tarih()) ? "gerceklesen" : "planlanan";
        if (q.baslangic()!=null) { sql += " and "+tarih+">=:bas"; p.put("bas",q.baslangic()); }
        if (q.bitis()!=null) { sql += " and "+tarih+"<=:son"; p.put("son",q.bitis()); }
        long toplam = db.queryForObject("select count(*)"+sql,p,Long.class);
        long sayfaSayisi = (toplam+boyut-1)/boyut;
        int aktif = (int)Math.min(sayfa,Math.max(1,sayfaSayisi));
        p.put("boyut",boyut);
        p.put("baslangic",(aktif-1L)*boyut);
        var satirlar = db.query("select *"+sql+" order by "+tarih+" desc nulls last,id desc"
                + (tumu ? "" : " limit :boyut offset :baslangic"),p,ESLE);
        return new Liste(satirlar,toplam,aktif,boyut,sayfaSayisi);
    }

    private static boolean dolu(String s) { return s != null && !s.isBlank(); }
}
