package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.TEST_SIRKETI;
import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.TEST_VERGI_NO;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
public class AbonelikServisi {
    private final JdbcTemplate db;
    private final PlatformSirketServisi platform;
    private static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");

    public AbonelikServisi(JdbcTemplate db, PlatformSirketServisi platform) {
        this.db=db;
        this.platform=platform;
    }

    private void kontrol(OturumBilgisi o) {
        PlatformSirketServisi.yetki(o);
        if (!Boolean.TRUE.equals(db.queryForObject("select to_regclass('abonelik_kaynagi') is not null",Boolean.class)))
            throw new AsansorApiException(SERVICE_UNAVAILABLE,"Abonelik altyapısı için V32 gerekli.");
    }

    private static final String PAKET = """
        select p.id,p.xmin::text rev,p.ad,p.aktif,p.aylik,p.yillik,p.kdv,p.surum,p.kullanici,p.asansor,
               p.depolama_gb depolama,p.deneme_gun deneme,p.moduller,
               g.olusturma,g.fiyat_tarihi
        from platform_paket p left join lateral (
            select min(gun) filter(where surum=1 and not ilk_gozlem) olusturma,
                   max(gun) filter(where surum>1 and degisti) fiyat_tarihi
            from (select surum,ilk_gozlem,(zaman at time zone 'Europe/Istanbul')::date gun,
                  array[aylik,yillik,kdv] is distinct from lag(array[aylik,yillik,kdv]) over(order by surum) degisti
                  from paket_fiyat_gecmisi where paket_id=p.id) v
        ) g on true
        """;

    private List<Map<String,Object>> paketler(Long id) {
        return db.query(PAKET+(id==null?" order by p.id":" where p.id=?"), (r,i)->{
            Map<String,Object> p=new LinkedHashMap<>();
            for (String k:List.of("id","ad","aktif","aylik","yillik","kdv","surum","kullanici","asansor","depolama","deneme"))
                p.put(k,r.getObject(k));
            var moduller=new TreeSet<>(SirketAyarServisi.SABIT);
            moduller.addAll(Arrays.asList((String[])r.getArray("moduller").getArray()));
            p.put("moduller",moduller);
            p.put("rev",r.getString("rev"));
            p.put("olusturma",r.getObject("olusturma",LocalDate.class));
            p.put("fiyatTarihi",r.getObject("fiyat_tarihi",LocalDate.class));
            return p;
        },id==null?new Object[0]:new Object[]{id});
    }

    public Object paket(OturumBilgisi o,Long id) {
        kontrol(o);
        if (id==null) return paketler(null);
        var p=tek(paketler(id));
        p.put("fiyatGecmisi",db.queryForList("""
            select surum,aylik,yillik,kdv,zaman,ilk_gozlem from paket_fiyat_gecmisi
            where paket_id=? order by surum desc
            """,id));
        return p;
    }

    private static Map<String,Object> tek(List<Map<String,Object>> a) {
        if (a.isEmpty()) throw new AsansorApiException(NOT_FOUND,"Kayıt bulunamadı.");
        return a.get(0);
    }

    private static final String KAYIT = """
        ), boyut as (
            select sirket_id,sum(bayt) bayt from (
              select sirket_id,octet_length(icerik) bayt from sirket_kayit_dosyasi
              union all select sirket_id,octet_length(profil_fotografi) from kullanicilar
              union all select sirket_id,octet_length(icerik) from teknik_yeterlilik_belgeleri
              union all select sirket_id,octet_length(icerik) from bakim_belgeleri
              union all select sirket_id,octet_length(icerik) from bakim_kanitlari
              union all select sirket_id,octet_length(icerik) from denetim_belgeleri
              union all select sirket_id,boyut_bayt from ariza_bildirim_dosyalari
              union all select a.sirket_id,f.boyut from asansor_fotograflari f join asansorler a on a.id=f.asansor_id
              union all select a.sirket_id,b.boyut from asansor_belgeleri b join asansorler a on a.id=b.asansor_id
            ) x group by sirket_id
        )
        select t.id,'LS-'||t.id kod,t.ad,t.durum,t.kisi,t.adet,t.kullanici_limiti,t.asansor_limiti,
               y.xmin::text||'-'||pr.xmin::text rev,a.abonelik_no no,
               (y.hesap->>'fiyat')::numeric "sozlesmeFiyati",(y.ayarlar->>'ozel')::boolean ozel,
               'ABN-'||a.abonelik_no "abonelikNo",p.ad paket,p.id "paketId",a.paket_surumu "paketSurumu",
               a.baslangic baslama,a.bitis,a.deneme,a.donem,a.yenile,a.bedel,y.odeme_durumu odeme,
               y.depolama_gb depolama,coalesce(b.bayt,0) depolanan,
               abonelik_durumu(a.durum,a.baslangic,a.bitis,a.deneme,?::date) abonelik,
               abonelik_aylik(a.bedel,a.donem) aylik
        from secilen t join abonelik_kaynagi a on a.sirket_id=t.id
        join sirket_yapilandirma y on y.sirket_id=t.id join platform_paket p on p.id=a.paket_id
        join platform_sirket_profili pr on pr.sirket_id=t.id
        left join boyut b on b.sirket_id=t.id
        """;

    private List<Map<String,Object>> liste(LocalDate gun,Long no) {
        String sql="with secilen as ("+platform.sorgu(true)+KAYIT+
            (no==null?" order by t.ad,t.id":" where a.abonelik_no=?");
        var args=new ArrayList<Object>(List.of(TEST_SIRKETI,TEST_VERGI_NO,gun));
        if (no!=null) args.add(no);
        var rows=db.queryForList(sql,args.toArray());
        for (var s:rows) {
            s.put("bugun",gun);
            s.put("kullanici",new PlatformSirketServisi.Kota(((Number)s.remove("kisi")).longValue(),(Integer)s.remove("kullanici_limiti")));
            s.put("asansor",new PlatformSirketServisi.Kota(((Number)s.remove("adet")).longValue(),(Integer)s.remove("asansor_limiti")));
            for (String k:List.of("baslama","bitis")) s.put(k,((java.sql.Date)s.get(k)).toLocalDate());
        }
        return rows;
    }

    public Object abonelik(OturumBilgisi o,Long no) {
        kontrol(o);
        var rows=liste(LocalDate.now(BOLGE),no);
        if (no==null) return rows;
        var s=tek(rows);
        s.put("gecmis",db.queryForList("""
            select zaman,olay,paket_id,paket_surumu,donem,bedel,baslangic,bitis,deneme,yenile,durum
            from abonelik_gecmisi where sirket_id=? and abonelik_no=? order by id desc
            """,s.get("id"),no));
        s.put("hareketler",db.queryForList("""
            select zaman,islem from sirket_yonetim_audit
            where sirket_id=? and sonraki is not null and sonraki->>'paket' is not null order by id desc
            """,s.get("id")));
        return s;
    }

    private static class Toplam {
        int aktif, ucretli, deneme, askida, yakin;
        boolean eksik;
        BigDecimal mrr=BigDecimal.ZERO;

        void ekle(Map<String,Object> s,LocalDate gun) {
            if (Boolean.TRUE.equals(s.get("yaklasan"))) yakin++;
            if (s.get("abonelik")==null) eksik=true;
            if ("Deneme".equals(s.get("abonelik"))) deneme++;
            if ("Askıya alındı".equals(s.get("abonelik"))) askida++;
            if (!"Aktif".equals(s.get("abonelik"))) return;
            aktif++;
            var tutar=(BigDecimal)s.get("aylik");
            if (tutar==null) eksik=true;
            else if (tutar.signum()>0) {
                ucretli++;
                mrr=mrr.add(tutar);
            }
        }

        void yaz(Map<String,Object> sonuc) {
            sonuc.put("aktifAbone",aktif);
            sonuc.put("ucretli",eksik?null:ucretli);
            sonuc.put("mrr",eksik?null:mrr.setScale(2,RoundingMode.HALF_UP));
            sonuc.put("arr",eksik?null:mrr.multiply(BigDecimal.valueOf(12)).setScale(2,RoundingMode.HALF_UP));
            sonuc.put("ortalama",eksik||ucretli==0?null:mrr.divide(BigDecimal.valueOf(ucretli),2,RoundingMode.HALF_UP));
            sonuc.put("denemeSayisi",deneme);
            sonuc.put("askida",askida);
            sonuc.put("yakin",yakin);
        }
    }

    // Dönem öncesindeki son gün değişimin tabanıdır. Eksik gözlem ayı grafiğe girmez.
    private static final String TREND = """
        with aralik as (select ?::date ilk,?::date son),
        kapsam as (
            select s.id from sirketler s join platform_sirket_profili p on p.sirket_id=s.id
            where not p.teknik_kayit and not (s.ad=? and s.vergi_no=?) and s.id=coalesce(?::bigint,s.id)
        ), donem as (
            select greatest(ilk,m::date) bas,least(son,(m+interval '1 month')::date-1) gun
            from aralik cross join lateral generate_series(date_trunc('month',ilk::timestamp),
                son::timestamp,interval '1 month') m
            union all select ilk-1,ilk-1 from aralik
        ), izlenen as (
            select d.*,bas::timestamp at time zone 'Europe/Istanbul' t1,
                   (gun+1)::timestamp at time zone 'Europe/Istanbul' t2
            from donem d cross join abonelik_izleme i
            where i.baslangic <= (bas::timestamp at time zone 'Europe/Istanbul')
        ), anlik as (
            select d.gun,g.paket_id,g.olay,
                   abonelik_durumu(g.durum,g.baslangic,g.bitis,g.deneme,d.gun) durum,
                   abonelik_aylik(g.bedel,g.donem) aylik
            from izlenen d cross join kapsam s cross join lateral (
                select * from abonelik_gecmisi h where h.sirket_id=s.id and h.zaman<d.t2
                order by h.zaman desc,h.id desc limit 1
            ) g
        ), gelir as (
            select gun,case when bool_or(durum is null or (durum='Aktif' and aylik is null))
                then null else sum(case when durum='Aktif' then aylik else 0 end) end tutar
            from anlik where olay<>'SILINDI' group by gun
        ), hareket as (
            select d.gun,count(*) filter(where h.olay='YENI') yeni,
                count(*) filter(where h.olay='YENILEME') yenilenen,
                count(*) filter(where h.olay='IPTAL') iptal
            from izlenen d left join (abonelik_gecmisi h join kapsam k on k.id=h.sirket_id)
                on h.zaman>=d.t1 and h.zaman<d.t2 group by d.gun
        ), seri as (
            select h.*,g.tutar,lag(g.tutar) over(order by h.gun) onceki
            from hareket h left join gelir g using(gun)
        )
        select to_char(gun,'YYYY-MM') ay,yeni,yenilenen,iptal,round(tutar,2) mrr,
               round(tutar-onceki,2) degisim,round(tutar*12,2) arr
        from seri,aralik where gun>=ilk and (tutar is not null or yeni+yenilenen+iptal>0)
        order by gun
        """;

    private static final String KAPSAM = """
        with kapsam as (
            select s.id,s.ad from sirketler s join platform_sirket_profili p on p.sirket_id=s.id
            where not p.teknik_kayit and not (s.ad=? and s.vergi_no=?)
        )
        """;

    List<Map<String,Object>> gelirSerisi(LocalDate ilk,LocalDate son,Long sirket) {
        return db.queryForList(TREND,ilk,son,TEST_SIRKETI,TEST_VERGI_NO,sirket);
    }

    Map<String,Object> finansGeliri(OturumBilgisi o,Long sirket,LocalDate gun) {
        kontrol(o);
        Map<String,Object> sonuc=new LinkedHashMap<>();
        boolean bugun=gun.equals(LocalDate.now(BOLGE));
        if (!bugun && !Boolean.TRUE.equals(db.queryForObject("""
                select exists(select 1 from abonelik_izleme
                where baslangic < ((?::date+1)::timestamp at time zone 'Europe/Istanbul'))
                """,Boolean.class,gun))) return sonuc;
        String kaynak=bugun ? " join abonelik_kaynagi a on a.sirket_id=s.id " : """
                join lateral (select * from abonelik_gecmisi g where g.sirket_id=s.id
                    and g.zaman<((d.gun+1)::timestamp at time zone 'Europe/Istanbul')
                    order by g.zaman desc,g.id desc limit 1) a on a.olay<>'SILINDI'
                """;
        var satirlar=db.queryForList(KAPSAM+"""
                select a.paket_id,p.ad,abonelik_aylik(a.bedel,a.donem) aylik,
                    abonelik_durumu(a.durum,a.baslangic,a.bitis,a.deneme,d.gun) abonelik
                from kapsam s cross join (select ?::date gun) d
                """+kaynak+"""
                join platform_paket p on p.id=a.paket_id
                where s.id=coalesce(?::bigint,s.id) order by p.id
                """,TEST_SIRKETI,TEST_VERGI_NO,gun,sirket);
        if (!bugun && satirlar.isEmpty()) return sonuc;
        var toplam=new Toplam();
        Map<String,Toplam> paketler=new LinkedHashMap<>();
        for (var satir:satirlar) {
            toplam.ekle(satir,gun);
            paketler.computeIfAbsent((String)satir.get("ad"),k->new Toplam()).ekle(satir,gun);
        }
        toplam.yaz(sonuc);
        sonuc.put("paketler",paketler.entrySet().stream().map(e->{
            Map<String,Object> p=new LinkedHashMap<>();
            p.put("ad",e.getKey());
            e.getValue().yaz(p);
            return p;
        }).toList());
        return sonuc;
    }

    private static final String TALEPLER = KAPSAM + """
        select 'TLP-'||t.id kod,s.ad,m.ad mevcut,h.ad hedef,t.id,t.xmin::text rev,t.abonelik_no no,
            t.hedef_paket "hedefId",t.tur tip,to_jsonb(t)->>'kullanici' kullanici,
            to_jsonb(t)->>'asansor' asansor,to_jsonb(t)->>'depolama' depolama,to_jsonb(t)->>'bitis' bitis,
            case t.tur when 'YUKSELTME' then 'Paket yükseltme' when 'DUSURME' then 'Paket düşürme'
                when 'KOTA' then 'Özel kota' when 'UZATMA' then 'Süre uzatma' end tur,
            case t.durum when 'ONAYLANDI' then 'Onaylandı' when 'UYGULANDI' then 'Uygulandı'
                when 'REDDEDILDI' then 'Reddedildi' else 'Bekliyor' end durum,
            to_char(t.talep at time zone 'Europe/Istanbul','DD.MM.YYYY HH24:MI') talep,
            to_char(t.onay at time zone 'Europe/Istanbul','DD.MM.YYYY HH24:MI') onay,
            to_char(t.uygulama at time zone 'Europe/Istanbul','DD.MM.YYYY HH24:MI') uygulama
        from abonelik_degisiklik_talebi t join kapsam s on s.id=t.sirket_id
        join platform_paket m on m.id=t.mevcut_paket left join platform_paket h on h.id=t.hedef_paket
        order by t.talep desc,t.id desc
        """;

    // Her sözleşmenin gün sonunda geçerli son kaydı. Gözlem öncesini ve bugünü dışarıda tut.
    private static final String PERFORMANS = KAPSAM + """
        , sinir as (
            select greatest((baslangic at time zone 'Europe/Istanbul')::date+1,
                      (g-interval '12 months')::date) ilk,g-1 son,
                   (talep_baslangici at time zone 'Europe/Istanbul')::date+1 talep_ilk
            from abonelik_izleme cross join (select ?::date g) b
        ), gunluk as (
            select distinct on (h.abonelik_no,g.gun) h.*,g.gun kayit
            from abonelik_gecmisi h join kapsam s on s.id=h.sirket_id
            cross join lateral (select (h.zaman at time zone 'Europe/Istanbul')::date gun) g
            cross join sinir d where g.gun<=d.son
            order by h.abonelik_no,g.gun,h.zaman desc,h.id desc
        ), aralik as (
            select g.*,lead(kayit,1,d.son+1) over(partition by abonelik_no order by kayit) sonraki,
                   d.ilk,d.son,g.baslangic+g.deneme gecis
            from gunluk g cross join sinir d
        ), ucretli as (
            select * from aralik where durum in ('AKTIF','DENEME','PLANLANDI')
                and bedel>0 and gecis<=bitis
        ), acilis as (
            select * from ucretli where ilk-1 between kayit and sonraki-1 and ilk-1 between gecis and bitis
        ), kapanis as (
            select * from ucretli where son between kayit and sonraki-1 and son between gecis and bitis
        ), denemeler as (
            select distinct abonelik_no,gecis from aralik
            where deneme>0 and gecis between ilk and son and gecis-1 between kayit and sonraki-1
              and durum in ('AKTIF','DENEME','PLANLANDI') and bedel is not null
        ), vadeler as (
            select distinct abonelik_no,bitis,son from ucretli
            where bitis between ilk and son and bitis between kayit and sonraki-1
            union
            select distinct a.abonelik_no,a.bitis,a.son from ucretli a join aralik b
              on b.abonelik_no=a.abonelik_no and b.kayit=a.sonraki
                and (b.baslangic>a.bitis or (b.olay='YENILEME' and b.bitis>a.bitis))
            where a.bitis between a.ilk and a.son and a.sonraki<=a.bitis
        ), talep_acilis as (
            select *,greatest(ilk,talep_ilk) bas from ucretli cross join (select talep_ilk from sinir) t
            where greatest(ilk,talep_ilk)-1 between kayit and sonraki-1
                and greatest(ilk,talep_ilk)-1 between gecis and bitis
        ), islemler as (
            select distinct t.abonelik_no,t.tur from abonelik_degisiklik_talebi t
            join talep_acilis a using (sirket_id,abonelik_no)
            where t.durum='UYGULANDI' and (t.uygulama at time zone 'Europe/Istanbul')::date between a.bas and a.son
        )
        select to_char(greatest(ilk,talep_ilk),'DD.MM.YYYY') talepbas,to_char(ilk,'DD.MM.YYYY') ilk,to_char(son,'DD.MM.YYYY') son,
          (select round(100.0*count(*) filter(where exists (
              select 1 from aralik b where b.abonelik_no=v.abonelik_no
                and (b.baslangic>v.bitis or (b.olay='YENILEME' and b.bitis>v.bitis))
                and b.kayit<=v.son and b.baslangic<=v.son+1 and b.olay<>'SILINDI' and b.bedel>0
                and b.durum in ('AKTIF','DENEME','PLANLANDI')
          ))/nullif(count(*),0),2) from vadeler v) yenileme,
          (select round(100.0*count(*) filter(where exists (
              select 1 from ucretli u where u.abonelik_no=t.abonelik_no and t.gecis between u.kayit and u.sonraki-1
                  and t.gecis between u.gecis and u.bitis
          ))/nullif(count(*),0),2) from denemeler t) donusum,
          (select round(100.0*count(*) filter(where k.abonelik_no is null)/nullif(count(*),0),2)
              from acilis a left join kapanis k using(abonelik_no)) kayip,
          case when talep_ilk<=son then round(100.0*(select count(*) from islemler where tur='YUKSELTME')
              /nullif((select count(*) from talep_acilis),0),2) end yukseltme,
          case when talep_ilk<=son then round(100.0*(select count(*) from islemler where tur='DUSURME')
              /nullif((select count(*) from talep_acilis),0),2) end dusurme,
          (select round(avg(son-gecis+1),1) from kapanis) sure
        from sinir where ilk<=son
        """;

    public Map<String,Object> panel(OturumBilgisi o,LocalDate baslangic,LocalDate bitis,boolean sadeceTrend) {
        kontrol(o);
        var gun=LocalDate.now(BOLGE);
        var son=bitis==null?gun:bitis;
        var ilk=baslangic==null?son.withDayOfMonth(1).minusMonths(5):baslangic;
        if (son.isAfter(gun)||ilk.isAfter(son)||ilk.getYear()<1||YearMonth.from(ilk).plusMonths(5).isBefore(YearMonth.from(son)))
            throw new AsansorApiException(BAD_REQUEST,"Gelecek tarih seçmeyin. En fazla altı takvim ayı seçilebilir.");
        Map<String,Object> panel=new LinkedHashMap<>();
        panel.put("baslangic",ilk);
        panel.put("bitis",son);
        panel.put("abonelikAylar",gelirSerisi(ilk,son,null));
        if (sadeceTrend) return panel;
        var paketler=paketler(null);
        var liste=liste(gun,null);
        var tum=new Toplam();
        Map<Object,Toplam> dagilim=new HashMap<>();
        for (var s:liste) {
            var bitisGunu=(LocalDate)s.get("bitis");
            boolean izlenir="Aktif".equals(s.get("abonelik")) || "Deneme".equals(s.get("abonelik"))
                    || "Askıya alındı".equals(s.get("abonelik"));
            s.put("yaklasan",izlenir && !bitisGunu.isBefore(gun) && !bitisGunu.isAfter(gun.plusDays(30)));
            tum.ekle(s,gun);
            dagilim.computeIfAbsent(s.get("paketId"),k->new Toplam()).ekle(s,gun);
        }
        for (var p:paketler) dagilim.getOrDefault(p.get("id"),new Toplam()).yaz(p);
        if (Boolean.TRUE.equals(db.queryForObject("select to_regclass('abonelik_degisiklik_talebi') is not null",Boolean.class))) {
            panel.put("talepler",db.queryForList(TALEPLER,TEST_SIRKETI,TEST_VERGI_NO));
            panel.put("performans",db.queryForList(PERFORMANS,TEST_SIRKETI,TEST_VERGI_NO,gun)
                .stream().findFirst().orElse(null));
        }
        boolean yonetim=Boolean.TRUE.equals(db.queryForObject("select to_regclass('paket_yonetim_audit') is not null",Boolean.class));
        panel.put("yonetim",yonetim);
        if (yonetim) {
            panel.put("hareketler",db.queryForList(KAPSAM+"""
                , kayit as (
                    select a.zaman,a.islem,a.islem_sahibi,s.ad,a.gerekce,a.onceki::text eski,a.sonraki::text yeni
                    from sirket_yonetim_audit a join kapsam s on s.id=a.sirket_id
                    where a.sonraki->>'paket' is not null and a.dahili_not is null
                    union all
                    select a.zaman,a.islem,a.islem_sahibi,p.ad,a.gerekce,a.onceki::text,a.sonraki::text
                    from paket_yonetim_audit a join platform_paket p on p.id=a.paket_id
                )
                select k.*,u.ad||' '||u.soyad kullanici from kayit k join kullanicilar u on u.id=k.islem_sahibi
                order by k.zaman desc limit 15
                """,TEST_SIRKETI,TEST_VERGI_NO));
        }
        for (var s:liste) s.put("kendi",o.sirket()!=null && Objects.equals(o.sirket().id(),s.get("id")));
        tum.yaz(panel);
        panel.put("toplamPaket",paketler.size());
        panel.put("paketler",paketler);
        panel.put("sirketler",liste);
        panel.put("bugun",gun);
        return panel;
    }
}
