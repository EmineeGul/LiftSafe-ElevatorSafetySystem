package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.TEST_SIRKETI;
import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.TEST_VERGI_NO;
import static java.math.BigDecimal.ZERO;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
public class FinansServisi {
    private final JdbcTemplate db;
    private final AbonelikServisi abonelik;

    public FinansServisi(JdbcTemplate db,AbonelikServisi abonelik) {
        this.db=db;
        this.abonelik=abonelik;
    }

    private static final String KAPSAM="""
        with kapsam as (
            select s.id,s.ad from sirketler s join platform_sirket_profili p on p.sirket_id=s.id
            where not p.teknik_kayit and not (s.ad=? and s.vergi_no=?)
              and s.id=coalesce(?::bigint,s.id)
        )
        """;

    // Fatura bakiyesi kesim günündeki doğrulanmış brüt ödemelerden hesaplanır.
    private static final String FATURA=KAPSAM+"""
        , alinan as (
            select o.sirket_id,o.fatura_no,sum(o.tutar) tutar
            from sirket_tahsilat o join kapsam k on k.id=o.sirket_id
            where o.durum='DOGRULANDI' and o.dogrulama<=current_timestamp
              and o.dogrulama<((?::date+1)::timestamp at time zone 'Europe/Istanbul')
            group by o.sirket_id,o.fatura_no
        )
        select 'LS-'||k.id kod,k.ad,'FTR-'||f.fatura_id belge,f.numara,f.donem,f.tarih,f.vade,
            f.tutar,f.vergi,f.vergi_orani,f.iptal,f.yerine,coalesce(a.tutar,0) alinan
        from kapsam k join %s f on f.sirket_id=k.id
        left join alinan a on a.sirket_id=f.sirket_id and a.fatura_no=f.numara
        where f.tarih<=? and (f.tarih>=? or f.tutar>coalesce(a.tutar,0))
        order by f.tarih desc,f.fatura_id desc
        """;

    private static final String ODEME=KAPSAM+"""
        , hareket as (
            select o.sirket_id,o.fatura_no,'ODM-'||o.odeme_id belge,o.tutar-o.iade_toplam musait,o.yontem,o.tutar,
                   o.durum,coalesce(o.dogrulama,o.zaman) an
            from sirket_tahsilat o join kapsam k on k.id=o.sirket_id
            union all
            select i.sirket_id,o.fatura_no,'IAD-'||i.id,null,o.yontem,i.tutar,'IADE',i.zaman
            from sirket_iade i join kapsam k on k.id=i.sirket_id
            join sirket_tahsilat o on o.sirket_id=i.sirket_id and o.referans=i.odeme_ref
            where o.durum='DOGRULANDI' and o.dogrulama<=i.zaman
        )
        select 'LS-'||k.id kod,k.ad,h.fatura_no numara,h.belge,'••••' referans,
            case when h.durum='DOGRULANDI' then h.musait end musait,
            case when lower(h.yontem) in ('havale','eft','fast','nakit','kredi kartı','banka kartı',
                'banka havalesi','havale/eft','kart','manuel','pos','banka','transfer') then h.yontem
                else 'Diğer' end yontem,h.tutar,h.durum,
               (h.an at time zone 'Europe/Istanbul')::date tarih
        from hareket h join kapsam k on k.id=h.sirket_id
        where h.an<=current_timestamp and h.an>=(?::date::timestamp at time zone 'Europe/Istanbul')
            and h.an<((?::date+1)::timestamp at time zone 'Europe/Istanbul')
        order by h.an desc,h.belge
        """;

    private static class Tutarlar {
        BigDecimal fatura=ZERO,tahsilat=ZERO,bekleyen=ZERO,geciken=ZERO,basarisiz=ZERO,iade=ZERO;
        void ekle(Tutarlar a) {
            fatura=fatura.add(a.fatura);
            tahsilat=tahsilat.add(a.tahsilat);
            bekleyen=bekleyen.add(a.bekleyen);
            geciken=geciken.add(a.geciken);
            basarisiz=basarisiz.add(a.basarisiz);
            iade=iade.add(a.iade);
        }
        Map<String,Object> veri() {
            return new LinkedHashMap<>(Map.of("fatura",fatura,"tahsilat",tahsilat,"bekleyen",bekleyen,
                "geciken",geciken,"basarisiz",basarisiz,"iade",iade,"net",tahsilat.subtract(iade)));
        }
    }

    private Map<String,Object> donem(OturumBilgisi o,Long id,LocalDate ilk,LocalDate son,boolean ayrinti,boolean sadeceFatura) {
        Map<String,Object> sonuc=sadeceFatura?new LinkedHashMap<>():abonelik.finansGeliri(o,id,son);
        var aylar=new TreeMap<YearMonth,Tutarlar>();
        for (var ay=YearMonth.from(ilk);!ay.isAfter(YearMonth.from(son));ay=ay.plusMonths(1))
            aylar.put(ay,new Tutarlar());
        String kaynak=v37()?"finans_fatura_gecmisi":
            "(select *,null::date iptal,null::bigint yerine from sirket_fatura)";
        var faturalar=db.queryForList(FATURA.formatted(kaynak),TEST_SIRKETI,TEST_VERGI_NO,id,son,son,ilk);
        var toplam=new Tutarlar();
        var yontemler=new TreeMap<String,BigDecimal>();
        LocalDate sonraki=null;
        int gecikmis=0,dogrulanmamis=0,basarisiz=0;
        for (var f:faturalar) {
            var tarih=gun(f,"tarih");
            var vade=gun(f,"vade");
            var tutar=(BigDecimal)f.get("tutar");
            var alinan=(BigDecimal)f.get("alinan");
            if (f.get("iptal")!=null) {
                if (!gun(f,"iptal").isAfter(son)) {
                    f.put("durum",f.get("yerine")==null?"İptal":"Düzeltildi");
                    f.put("vadeDurumu","Kapalı");
                    f.put("kalan",ZERO);
                    continue;
                }
                f.remove("iptal");
                f.remove("yerine");
            }
            var kalan=tutar.subtract(alinan).max(ZERO);
            boolean gecikti=vade.isBefore(son);
            f.put("kalan",kalan);
            f.put("durum",kalan.signum()==0?"Ödendi":alinan.signum()>0?"Kısmi ödeme":"Ödenmedi");
            f.put("vadeDurumu",kalan.signum()==0?"Kapalı":gecikti?"Gecikti":"Bekliyor");
            // Eski açık faturalar bakiyeye girer, dönem cirosuna girmez.
            var ay=tarih.isBefore(ilk)?toplam:aylar.get(YearMonth.from(tarih));
            if (!tarih.isBefore(ilk)) ay.fatura=ay.fatura.add(tutar);
            if (kalan.signum()==0) continue;
            if (gecikti) {
                gecikmis++;
                ay.geciken=ay.geciken.add(kalan);
            } else {
                ay.bekleyen=ay.bekleyen.add(kalan);
                if (sonraki==null || vade.isBefore(sonraki)) sonraki=vade;
            }
        }
        sonuc.put("faturalar",faturalar);
        if (sadeceFatura) return sonuc;
        var odemeler=db.queryForList(ODEME,TEST_SIRKETI,TEST_VERGI_NO,id,ilk,son);
        for (var x:odemeler) {
            var ay=aylar.get(YearMonth.from(gun(x,"tarih")));
            var tutar=(BigDecimal)x.get("tutar");
            switch ((String)x.get("durum")) {
                case "DOGRULANDI" -> {
                    ay.tahsilat=ay.tahsilat.add(tutar);
                    yontemler.merge((String)x.get("yontem"),tutar,BigDecimal::add);
                }
                case "IADE" -> ay.iade=ay.iade.add(tutar);
                case "BASARISIZ" -> { basarisiz++; ay.basarisiz=ay.basarisiz.add(tutar); }
                case "BEKLIYOR" -> dogrulanmamis++;
            }
        }
        aylar.values().forEach(toplam::ekle);
        sonuc.putAll(toplam.veri());
        sonuc.put("baslangic",ilk);
        sonuc.put("bitis",son);
        if (!ayrinti) {
            sonuc.remove("faturalar");
            sonuc.remove("paketler");
            return sonuc;
        }
        sonuc.put("sonraki",sonraki);
        sonuc.put("uyarilar",Map.of("geciken",gecikmis,"bekleyen",dogrulanmamis,"basarisiz",basarisiz));
        sonuc.put("yontemler",yontemler);
        sonuc.put("odemeler",odemeler);
        sonuc.put("aylar",aylar.entrySet().stream().map(e->{
            var satir=e.getValue().veri();
            satir.put("ay",e.getKey().toString());
            return satir;
        }).toList());
        sonuc.put("abonelikAylar",abonelik.gelirSerisi(ilk,son,id));
        return sonuc;
    }

    private static LocalDate gun(Map<String,Object> row,String alan) {
        return ((java.sql.Date)row.get(alan)).toLocalDate();
    }

    private boolean v37() {
        return Boolean.TRUE.equals(db.queryForObject("select to_regclass('finans_iade_talebi') is not null",Boolean.class));
    }

    private void yonetim(Map<String,Object> sonuc,Long id,LocalDate ilk,LocalDate son) {
        boolean iade=v37();
        boolean dekont=Boolean.TRUE.equals(db.queryForObject("select to_regclass('finans_dekont') is not null",Boolean.class));
        sonuc.put("ayar",Map.of("para","TRY","bolge","Europe/Istanbul","dekont",dekont,"iade",iade,
            "saglayici",false,"hatirlatma",false,"eFatura",false));
        if (iade) sonuc.put("talepler",db.queryForList(KAPSAM+"""
            select 'LS-'||k.id kod,k.ad,t.id,'ODM-'||t.odeme_id belge,o.fatura_no numara,t.tutar,
                t.durum,(t.guncelleme at time zone 'Europe/Istanbul')::date tarih
            from finans_iade_talebi t join kapsam k on k.id=t.sirket_id
            join sirket_tahsilat o on o.sirket_id=k.id and o.odeme_id=t.odeme_id
            where t.durum not in ('RET','TAMAM') or
                (t.guncelleme at time zone 'Europe/Istanbul')::date between ? and ?
            order by t.guncelleme desc,t.id desc
            """,TEST_SIRKETI,TEST_VERGI_NO,id,ilk,son));
        sonuc.put("finansHareketleri",db.queryForList(KAPSAM+"""
            select 'LS-'||k.id kod,h.islem,h.zaman,(h.sonraki->>'tutar')::numeric tutar
            from sirket_yonetim_audit h join kapsam k on k.id=h.sirket_id
            where (h.zaman at time zone 'Europe/Istanbul')::date between ? and ?
              and h.islem ~ ' · (FTR|ODM|TLP)-[0-9]+'
              and (jsonb_exists(h.sonraki,'odeme_id') or jsonb_exists(h.sonraki,'fatura_id'))
            order by h.zaman desc,h.id desc limit 8
            """,TEST_SIRKETI,TEST_VERGI_NO,id,ilk,son));
    }

    public Object oku(OturumBilgisi o,Long id,LocalDate baslangic,LocalDate bitis,int ay,String kaynak) {
        PlatformSirketServisi.yetki(o);
        var bugun=LocalDate.now(ZoneId.of("Europe/Istanbul"));
        var son=bitis==null?bugun:bitis;
        if (ay<1 || ay>6 || son.isAfter(bugun) || son.getYear()<2)
            throw new AsansorApiException(BAD_REQUEST,"Geçersiz dönem.");
        var ilk=baslangic==null?son.withDayOfMonth(1).minusMonths(ay-1):baslangic;
        if (ilk.isAfter(son) || ilk.isBefore(son.withDayOfMonth(1).minusMonths(5)))
            throw new AsansorApiException(BAD_REQUEST,"En fazla altı takvim ayı seçin.");
        if (!Boolean.TRUE.equals(db.queryForObject("select to_regclass('sirket_iade') is not null",Boolean.class)))
            throw new AsansorApiException(SERVICE_UNAVAILABLE,"Finans analitiği için V35 gerekli.");
        if (id!=null && !Boolean.TRUE.equals(db.queryForObject(KAPSAM+"select exists(select 1 from kapsam)",
                Boolean.class,TEST_SIRKETI,TEST_VERGI_NO,id)))
            throw new AsansorApiException(NOT_FOUND,"Şirket bulunamadı.");
        if ("odemeler".equals(kaynak)) return db.queryForList(ODEME,TEST_SIRKETI,TEST_VERGI_NO,id,ilk,son);
        var sonuc=donem(o,id,ilk,son,true,"faturalar".equals(kaynak));
        if ("faturalar".equals(kaynak)) return sonuc.get("faturalar");
        yonetim(sonuc,id,ilk,son);
        var onceki=ilk.minusDays(ChronoUnit.DAYS.between(ilk,son)+1);
        sonuc.put("onceki",donem(o,id,onceki,ilk.minusDays(1),false,false));
        return sonuc;
    }
}
