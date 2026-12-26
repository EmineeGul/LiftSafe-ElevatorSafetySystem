package com.liftsafe.repository;

import com.liftsafe.dto.DenetimYaniti.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.liftsafe.dto.DenetimPlani;
import com.liftsafe.dto.DenetimPlani.*;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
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

    private final ObjectMapper json;

    public DenetimRepository(NamedParameterJdbcTemplate db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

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

    public boolean arizaVar(long sirket, long asansor, long id) {
        return !db.queryForList("""
            select id from arizalar where sirket_id=:s and asansor_id=:a and id=:id for key share
            """, Map.of("s",sirket,"a",asansor,"id",id), Long.class).isEmpty();
    }

    public boolean bakimVar(long sirket, long asansor, long id) {
        return !db.queryForList("""
            select id from bakimlar where sirket_id=:s and asansor_id=:a and id=:id for key share
            """, Map.of("s",sirket,"a",asansor,"id",id), Long.class).isEmpty();
    }

    public DenetimPlani.Yanit planla(long sirket, long kim, DenetimPlani.Istek p, Sablon kapsam) {
        var alanlar = new MapSqlParameterSource()
                .addValue("sirket",sirket).addValue("kim",kim).addValue("asansor",p.asansor())
                .addValue("tur",p.tur().strip()).addValue("baslik",p.baslik().strip())
                .addValue("oncelik",p.oncelik().name()).addValue("kapsam",p.kapsam())
                .addValue("gerekce",p.gerekce()).addValue("ariza",p.arizaId()).addValue("bakim",p.bakimId())
                .addValue("tarih",p.tarih()).addValue("bas",p.baslangic()).addValue("son",p.bitis())
                .addValue("personel",p.personel()).addValue("talimat",p.talimat())
                .addValue("sablon",kapsam.id()).addValue("kopya",json.valueToTree(kapsam).toString())
                .addValue("onlemler",p.onlemler()).addValue("notlar",p.notlar());
        // Eski numaralarla çakışırsa sıradaki değeri kullan.
        while (true) {
            var sonuc = db.query("""
                insert into guvenlik_denetimleri(sirket_id,planlayan_id,asansor_id,numara,tur,baslik,oncelik,
                    kapsam,gerekce,ariza_id,bakim_id,planlanan,planlanan_baslangic,planlanan_bitis,
                    personel_id,talimat,onlemler,notlar,sablon_id,sablon_kopyasi,durum)
                values (:sirket,:kim,:asansor,'DNT-' || nextval('denetim_numara_sirasi'),:tur,:baslik,:oncelik,
                    :kapsam,:gerekce,:ariza,:bakim,:tarih,:bas,:son,:personel,:talimat,:onlemler,:notlar,:sablon,cast(:kopya as jsonb),'PLANLANDI')
                on conflict (sirket_id,numara) do nothing
                returning id,numara,planlanan,planlanan_baslangic as baslangic,planlanan_bitis as bitis,durum
                """, alanlar, new DataClassRowMapper<>(DenetimPlani.Yanit.class));
            if (!sonuc.isEmpty()) return sonuc.get(0);
        }
    }

    public java.util.Optional<Detay> planDetayi(long sirket, long asansor, boolean ariza, boolean bakim) {
        var p = Map.of("s", sirket, "a", asansor);
        var guvenlik = db.query("""
            select son_denetim,sonraki_denetim,uygunluk from asansorler
            where sirket_id=:s and id=:a and kayit_durumu='AKTIF'
            """, p, new DataClassRowMapper<>(Guvenlik.class));
        if (guvenlik.isEmpty()) return java.util.Optional.empty();

        // Önceki denetimi gerçekleşme tarihine göre seç, plan tarihini kullanma.
        var onceki = db.query("""
            select numara,tur,gerceklesen,teknik_sonuc,yeniden_bekliyor from guvenlik_denetimleri
            where sirket_id=:s and asansor_id=:a and durum='TAMAMLANDI'
            order by gerceklesen desc,id desc limit 1
            """, p, new DataClassRowMapper<>(Onceki.class));
        var bulgular = db.query("""
            select b.id,d.numara,b.aciklama,b.kritik,d.gerceklesen
            from denetim_bulgulari b join guvenlik_denetimleri d
              on d.sirket_id=b.sirket_id and d.id=b.denetim_id
            where d.sirket_id=:s and d.asansor_id=:a and d.durum<>'IPTAL_EDILDI'
              and b.kapanis_tarihi is null
            order by b.kritik desc,d.gerceklesen desc nulls last,b.id desc
            """, p, new DataClassRowMapper<>(Bulgu.class));
        var esle = new DataClassRowMapper<>(Iliski.class);
        List<Iliski> arizalar = ariza ? db.query("""
            select id,ariza_numarasi as numara,baslik from arizalar
            where sirket_id=:s and asansor_id=:a and durum<>'IPTAL_EDILDI' order by id desc
            """, p, esle) : null;
        List<Iliski> bakimlar = bakim ? db.query("""
            select id,bakim_numarasi as numara,bakim_basligi as baslik from bakimlar
            where sirket_id=:s and asansor_id=:a and bakim_durumu<>'IPTAL_EDILDI' order by id desc
            """, p, esle) : null;
        return java.util.Optional.of(new Detay(guvenlik.get(0),onceki.stream().findFirst().orElse(null),
                bulgular,arizalar,bakimlar));
    }

    public List<Sablon> sablonlar(long sirket, long asansor, String tur, Long kilitlenecek) {
        var alanlar = new MapSqlParameterSource("sirket",sirket).addValue("asansor",asansor)
                .addValue("tur",tur.strip()).addValue("id",kilitlenecek);
        String son = kilitlenecek == null ? " order by s.ad,s.surum desc" : " and s.id=:id for share of s";
        return db.query("""
            select s.id,s.ad,s.surum,s.kategoriler from denetim_sablonlari s
            join asansorler a on a.sirket_id=s.sirket_id and a.id=:asansor and a.kayit_durumu='AKTIF'
            where s.sirket_id=:sirket and s.aktif and s.denetim_turu=:tur
              and (s.asansor_turu is null or s.asansor_turu=a.tur)
            """ + son, alanlar, (rs,n) -> {
            try {
                Kategori[] kategoriler = json.readerFor(Kategori[].class)
                        .with(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                        .with(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                        .readValue(rs.getString("kategoriler"));
                return new Sablon(rs.getLong("id"),rs.getString("ad"),rs.getInt("surum"),List.of(kategoriler));
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Denetim şablonu okunamadı.",e);
            }
        });
    }

    public boolean aktifAsansor(long sirket, long id) {
        return Boolean.TRUE.equals(db.queryForObject("""
            select exists(select 1 from asansorler where sirket_id=:s and id=:a
                and kayit_durumu='AKTIF' and arsiv_tarihi is null)
            """, java.util.Map.of("s",sirket,"a",id), Boolean.class));
    }

    public void belge(long sirket, long id, String ad, String mime, byte[] veri) {
        db.getJdbcTemplate().update("insert into denetim_belgeleri(sirket_id,denetim_id,ad,mime,icerik) values (?,?,?,?,?)",
                sirket,id,ad,mime,veri);
    }
}
