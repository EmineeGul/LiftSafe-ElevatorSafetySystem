package com.liftsafe.repository;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.service.AsansorDosyaServisi.DosyaIcerigi;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public class BakimRepository {
    private final NamedParameterJdbcTemplate db;

    public BakimRepository(NamedParameterJdbcTemplate db) { this.db = db; }

    public void bulguGecmisi(long sirket, long id, long kim, java.time.OffsetDateTime an, String aciklama) {
        db.getJdbcTemplate().update("""
            insert into bakim_islem_gecmisi(sirket_id,bakim_id,kullanici_id,islem_turu,islem_tarihi,aciklama)
            values (?,?,?,'TEKNIK_BULGU_OLUSTURULDU',?,?)
            """, sirket, id, kim, an, aciklama);
    }

    public List<KontrolMaddesi> maddeler(long sirket, long id, Long maddeId) {
        String sql = """
            select d.id,d.kategori_no,d.madde_no,k.kategori->>'ad' kategori,
                   coalesce(m.madde->>'ad',m.madde #>> '{}') madde,
                   coalesce(m.madde->'zorunlu' = 'false'::jsonb, false) uygulanamaz_izni,
                   d.sonuc,d.aciklama,d.version,case when d.version>0 then d.islem_tarihi end kayit_tarihi,
                   case when d.version>0 then u.ad || ' ' || u.soyad end degerlendiren,
                   coalesce(m.madde->'kanitZorunlu'='true'::jsonb,false) kanit_zorunlu,
                   coalesce(m.madde->'fotografZorunlu'='true'::jsonb,false) fotograf_zorunlu,
                   coalesce(m.madde->'belgeZorunlu'='true'::jsonb,false) belge_zorunlu,
                   kanit.fotograf,kanit.belge
            from bakim_degerlendirmeleri d
            join kullanicilar u on u.sirket_id=d.sirket_id and u.id=d.kullanici_id
            cross join lateral (
                select count(*) filter(where mime like 'image/%') fotograf,
                       count(*) filter(where mime='application/pdf') belge
                from bakim_kanitlari k where k.sirket_id=d.sirket_id and k.bakim_id=d.bakim_id and k.madde_id=d.id
            ) kanit
            join bakimlar b on b.sirket_id=d.sirket_id and b.id=d.bakim_id
            cross join lateral (select b.sablon_kopyasi->'kategoriler'->(d.kategori_no-1) kategori) k
            cross join lateral (select k.kategori->'maddeler'->(d.madde_no-1) madde) m
            where d.sirket_id=:sirket and d.bakim_id=:id and jsonb_typeof(m.madde) in ('string','object')
            """;
        var p = new HashMap<String,Object>();
        p.put("sirket", sirket);
        p.put("id", id);
        if (maddeId != null) {
            sql += " and d.id=:madde";
            p.put("madde", maddeId);
        }
        return db.query(sql + " order by d.kategori_no,d.madde_no", p, new DataClassRowMapper<>(KontrolMaddesi.class));
    }

    public boolean degerlendir(long sirket, long id, long maddeId, long kim, java.time.OffsetDateTime an,
                               KontrolSonucu sonuc, String aciklama, long version) {
        return db.getJdbcTemplate().update("""
            update bakim_degerlendirmeleri
            set sonuc=?, aciklama=?, kullanici_id=?, islem_tarihi=?, version=version+1
            where sirket_id=? and bakim_id=? and id=? and version=?
            """, sonuc.name(), aciklama, kim, an, sirket, id, maddeId, version) == 1;
    }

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

    private static final String ATAMA = """
        from bakimlar b
        join asansorler a on a.id=b.asansor_id and a.sirket_id=b.sirket_id
        join kullanicilar k on k.id=b.sorumlu_personel_id and k.sirket_id=b.sirket_id
        join sirketler s on s.id=k.sirket_id
        join kullanici_rolleri kr on kr.kullanici_id=k.id
        join roller r on r.id=kr.rol_id
        where b.sirket_id=:sirket and k.id=:kim and k.aktif and s.aktif and r.ad='TEKNISYEN'
          and a.arsiv_tarihi is null
        """;

    public List<Gorev> gorevlerim(long sirket, long kim) {
        return db.query("select b.id,b.bakim_numarasi numara,b.bakim_basligi baslik,b.planlanan_tarih tarih " + ATAMA
                + " and b.bakim_durumu in ('PLANLANDI','DEVAM_EDIYOR') order by tarih,b.id",
                Map.of("sirket",sirket,"kim",kim), new DataClassRowMapper<>(Gorev.class));
    }

    public Optional<Durum> gorevDurumu(long sirket, long kim, long id, boolean kilitle) {
        String sql = "select b.bakim_durumu " + ATAMA + " and b.id=:id"
                + (kilitle ? " for update of b,a for share of k,s,kr,r" : "");
        return db.queryForList(sql, Map.of("sirket",sirket,"kim",kim,"id",id), String.class)
                .stream().findFirst().map(Durum::valueOf);
    }

    public void baslat(long sirket, long kim, long id, java.time.OffsetDateTime an) {
        var p = Map.of("sirket",sirket,"kim",kim,"id",id,"an",an,"gun",an.toLocalDate());
        int adet = db.update("""
            with baslayan as (
                update bakimlar set bakim_durumu='DEVAM_EDIYOR', baslama_tarihi=:gun,
                    guncelleyen_kullanici_id=:kim,guncelleme_tarihi=:an,version=version+1
                where sirket_id=:sirket and id=:id and sorumlu_personel_id=:kim and bakim_durumu='PLANLANDI'
                returning sirket_id,id
            )
            insert into bakim_islem_gecmisi(sirket_id,bakim_id,kullanici_id,islem_turu,onceki_durum,yeni_durum,islem_tarihi)
            select sirket_id,id,:kim,'BAKIM_BASLATILDI','PLANLANDI','DEVAM_EDIYOR',:an from baslayan
            """,p);
        if (adet != 1) throw new IllegalStateException("Bakım başlatılamadı.");
    }

    public boolean guncelle(long sirket, long id, long kim, java.time.OffsetDateTime an,
                            Guncelleme veri, Integer dakika) {
        var param = new org.springframework.jdbc.core.namedparam.MapSqlParameterSource()
                .addValue("baslik", veri.baslik()).addValue("oncelik", veri.oncelik())
                .addValue("talimat", veri.talimat()).addValue("kim", kim).addValue("an", an)
                .addValue("sirket", sirket).addValue("id", id).addValue("version", veri.version());
        String plan = "";
        if (dakika != null) {
            plan = """
                planlanan_tarih=:tarih, planlanan_baslangic_saati=:baslangic, tahmini_bitis_saati=:bitis,
                tahmini_sure_dakika=:dakika, sorumlu_personel_id=:personel,
                """;
            param.addValue("tarih", veri.tarih()).addValue("baslangic", veri.baslangic())
                    .addValue("bitis", veri.bitis()).addValue("dakika", dakika).addValue("personel", veri.personel());
        }
        int sayi = db.update("""
            update bakimlar set bakim_basligi=:baslik, oncelik=:oncelik, ozel_talimatlar=:talimat,
                %s
                guncelleyen_kullanici_id=:kim, guncelleme_tarihi=:an, version=version+1
            where sirket_id=:sirket and id=:id and version=:version and bakim_durumu='PLANLANDI'
                and baslama_tarihi is null and istek_id is not null
            """.formatted(plan), param);
        return sayi == 1;
    }

    public void guncellemeGecmisi(long sirket, long id, long kim, java.time.OffsetDateTime an, String degisiklikler) {
        db.getJdbcTemplate().update("""
            insert into bakim_islem_gecmisi(sirket_id,bakim_id,kullanici_id,islem_turu,islem_tarihi,aciklama)
            values (?,?,?,'BAKIM_GUNCELLENDI',?,?)
            """, sirket, id, kim, an, degisiklikler);
    }

    public Optional<Detay> detay(long sirket, LocalDate bugun, long id) {
        var p = kapsam(sirket, bugun);
        p.put("id", id);
        return db.query(KAYNAK + """
            select x.id, x.sorumlu_personel_id, x.numara, b.bakim_basligi baslik, x.tur, x.oncelik, x.durum, x.sonuc, x.tarih,
                b.planlanan_baslangic_saati baslangic, b.tahmini_bitis_saati bitis, b.tahmini_sure_dakika dakika,
                b.baslama_tarihi baslama, x.gerceklesme tamamlanma, x.asansor_id, x.kod,
                (select f.id from asansor_fotograflari f where f.asansor_id=x.asansor_id and f.ana) fotograf,
                x.bina, a.il, a.ilce, x.personel,
                case when x.durum in ('GECIKTI','DEVAM_EDIYOR') then greatest(0,-x.gun) else 0 end gecikme_gun,
                b.iptal_tarihi, b.iptal_nedeni, g.*, a.marka, a.model, a.tur asansor_turu, a.kapasite,
                b.ozel_talimatlar talimat,
                belgeler.*, u.ad || ' ' || u.soyad planlayan, b.olusturma_tarihi,
                b.version, son.ad || ' ' || son.soyad guncelleyen, b.guncelleme_tarihi,
                b.sablon_id,
                (b.bakim_durumu='PLANLANDI' and b.baslama_tarihi is null and g.baslama_islemi is null
                 and not exists (select 1 from bakim_degerlendirmeleri d where d.sirket_id=b.sirket_id and d.bakim_id=b.id
                    and (d.sonuc<>'DEGERLENDIRILMEDI' or d.version<>0 or d.aciklama is not null
                        or d.kullanici_id<>b.olusturan_kullanici_id or d.islem_tarihi<>b.olusturma_tarihi))
                 and not exists (select 1 from bakim_kanitlari k where k.sirket_id=b.sirket_id and k.bakim_id=b.id)
                 and not exists (select 1 from bakim_bulgulari f where f.sirket_id=b.sirket_id and f.bakim_id=b.id)
                 and not exists (select 1 from bakim_taslaklari t where t.sirket_id=b.sirket_id and t.bakim_id=b.id)
                ) sablon_degisebilir,
                b.sablon_kopyasi->>'ad' sablon_adi, cast(b.sablon_kopyasi->>'surum' as integer) sablon_surumu,
                cast(b.sablon_kopyasi->'kategoriler' as text) kategoriler
            from kaynak x
            join bakimlar b on b.id=x.id and b.sirket_id=:sirket
            left join kullanicilar son on son.id=b.guncelleyen_kullanici_id and son.sirket_id=b.sirket_id
            left join kullanicilar u on u.id=b.olusturan_kullanici_id and u.sirket_id=b.sirket_id
            cross join lateral (
                select count(*) belge_sayisi, cast(coalesce(jsonb_agg(jsonb_build_object(
                    'id',d.id,'dosyaAdi',d.ad,'kategori',d.kategori,'icerikTuru',d.mime,
                    'boyut',octet_length(d.icerik)) order by d.id), '[]'::jsonb) as text) referans_belgeleri
                from bakim_belgeleri d where d.sirket_id=b.sirket_id and d.bakim_id=b.id
            ) belgeler
            join asansorler a on a.id=x.asansor_id and a.sirket_id=:sirket
            cross join lateral (
                select max(islem_tarihi) filter (where islem_turu='BAKIM_PLANLANDI') plan_islemi,
                    min(islem_tarihi) filter (where yeni_durum='DEVAM_EDIYOR' or islem_turu='BAKIM_BASLATILDI') baslama_islemi,
                    max(islem_tarihi) filter (where yeni_durum='TAMAMLANDI') bitis_islemi
                from bakim_islem_gecmisi where sirket_id=:sirket and bakim_id=x.id
            ) g
            where x.id=:id
            """, p, new DataClassRowMapper<>(Detay.class)).stream().findFirst();
    }

    public Optional<Gecmis> gecmis(long sirket, long id, GecmisSorgu q, int sayfa, int boyut) {
        var p = new HashMap<String,Object>();
        p.put("sirket", sirket);
        p.put("id", id);
        if (!Boolean.TRUE.equals(db.queryForObject(
                "select exists(select 1 from bakimlar where sirket_id=:sirket and id=:id)", p, Boolean.class)))
            return Optional.empty();
        String kaynak = """
             from bakim_islem_gecmisi g join kullanicilar k on k.id=g.kullanici_id and k.sirket_id=g.sirket_id
             where g.sirket_id=:sirket and g.bakim_id=:id
            """;
        var kisiler = db.query("select distinct k.id,k.ad || ' ' || k.soyad ad " + kaynak + " order by 2,1",
                p, new DataClassRowMapper<>(Secenek.class));
        var turler = db.queryForList("select distinct g.islem_turu " + kaynak + " order by 1", p, String.class);
        var bolge = java.time.ZoneId.of("Europe/Istanbul");
        if (q.baslangic()!=null) {
            kaynak += " and g.islem_tarihi>=:ilk";
            p.put("ilk", q.baslangic().atStartOfDay(bolge).toOffsetDateTime());
        }
        if (q.bitis()!=null) {
            kaynak += " and g.islem_tarihi<:son";
            p.put("son", q.bitis().plusDays(1).atStartOfDay(bolge).toOffsetDateTime());
        }
        if (q.kullanici()!=null) {
            kaynak += " and g.kullanici_id=:kisi";
            p.put("kisi", q.kullanici());
        }
        if (q.tur()!=null && !q.tur().isBlank()) {
            kaynak += " and g.islem_turu=:tur";
            p.put("tur", q.tur());
        }
        long toplam = db.queryForObject("select count(*) " + kaynak, p, Long.class);
        long adet = (toplam + boyut - 1) / boyut;
        sayfa = (int)Math.min(sayfa, Math.max(1, adet));
        p.put("boyut", boyut);
        p.put("ofset", (sayfa - 1L) * boyut);
        var satirlar = db.query("""
            select g.id,g.islem_tarihi tarih,k.ad || ' ' || k.soyad kullanici,g.islem_turu tur,
                   g.aciklama,g.onceki_durum onceki,g.yeni_durum yeni
            """ + kaynak + " order by g.islem_tarihi desc,g.id desc limit :boyut offset :ofset",
            p, new DataClassRowMapper<>(Islem.class));
        return Optional.of(new Gecmis(satirlar, kisiler, turler, toplam, adet, sayfa, boyut));
    }

    public Optional<DosyaIcerigi> belge(long sirket, long id, long belgeId) {
        return db.query("""
            select d.ad,d.mime,d.icerik from bakim_belgeleri d
            join bakimlar b on b.id=d.bakim_id and b.sirket_id=d.sirket_id
            where b.sirket_id=:sirket and b.id=:id and d.id=:belge
            """, Map.of("sirket",sirket,"id",id,"belge",belgeId),
            (r,n) -> new DosyaIcerigi(r.getString("ad"),r.getString("mime"),r.getBytes("icerik")))
            .stream().findFirst();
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
