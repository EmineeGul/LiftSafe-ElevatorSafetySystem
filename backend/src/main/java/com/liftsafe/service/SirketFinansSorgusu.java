package com.liftsafe.service;

/** Faturalar düzenleme ayına, tahsilatlar ödeme ayına, bakiyeler bugünkü vadeye göre. */
final class SirketFinansSorgusu {
    private SirketFinansSorgusu() {}

    static String ozet(boolean duzeltme) {
        return OZET.formatted(duzeltme?"(select * from finans_fatura_gecmisi where iptal is null)":"sirket_fatura");
    }

    private static final String OZET = """
        (with sinir as (
            select (date_trunc('month',z.bugun::timestamp) - interval '5 months')::date ilk
        ), odemeler as (
            select fatura_no, an zaman, (an at time zone 'Europe/Istanbul')::date tarih,
                   referans, tutar, case when lower(yontem) in ('havale','eft','fast','nakit','kredi kartı',
                       'banka kartı','banka havalesi','havale/eft','kart','manuel','pos','banka','transfer') then yontem else 'Diğer' end yontem
            from sirket_tahsilat o
            cross join lateral (select coalesce((to_jsonb(o)->>'dogrulama')::timestamptz,o.zaman) an) d
            where sirket_id=t.id and an<=current_timestamp
              and coalesce(to_jsonb(o)->>'durum','DOGRULANDI')='DOGRULANDI'
        ), faturalar as (
            select f.numara,f.donem,f.tarih,f.vade,f.tutar,
                   coalesce(o.alinan,0) alinan, greatest(f.tutar-coalesce(o.alinan,0),0) kalan
            from %s f left join (
                select fatura_no,sum(tutar) alinan from odemeler group by fatura_no
            ) o on o.fatura_no=f.numara
            where f.sirket_id=t.id and f.tarih<=z.bugun
        ), takvim as (
            select generate_series(ilk::timestamp,z.bugun::timestamp,interval '1 month') ay from sinir
        ), hareket as (
            select tarih, tutar fatura, 0 tahsilat,
                   case when vade>=z.bugun then kalan else 0 end bekleyen,
                   case when vade<z.bugun then kalan else 0 end geciken from faturalar
            union all select tarih,0,tutar,0,0 from odemeler
        ), aylik as (
            select date_trunc('month',tarih::timestamp) ay,sum(fatura) fatura,sum(tahsilat) tahsilat,
                   sum(bekleyen) bekleyen,sum(geciken) geciken
            from hareket where tarih>=(select ilk from sinir) group by 1
        )
        select jsonb_build_object(
            'aylar',(select jsonb_agg(jsonb_build_object('ay',to_char(m.ay,'YYYY-MM'),
                'fatura',coalesce(a.fatura,0),'tahsilat',coalesce(a.tahsilat,0),
                'bekleyen',coalesce(a.bekleyen,0),'geciken',coalesce(a.geciken,0)) order by m.ay)
                from takvim m left join aylik a using(ay)
                where exists(select 1 from aylik) and m.ay>=date_trunc('month',t.kayit::timestamp)),
            'bekleyen',(select coalesce(sum(kalan),0) from faturalar where vade>=z.bugun),
            'geciken',(select coalesce(sum(kalan),0) from faturalar where vade<z.bugun),
            'sonraki',(select min(vade) from faturalar where kalan>0 and vade>=z.bugun),
            'faturalar',(select jsonb_agg(row_to_json(f) order by tarih desc,numara)
                from (select * from faturalar order by tarih desc,numara limit 10) f),
            'tahsilatlar',(select jsonb_agg(jsonb_build_object('numara',fatura_no,'tarih',tarih,
                'tutar',tutar,'yontem',yontem) order by zaman desc,referans)
                from (select * from odemeler order by zaman desc,referans limit 10) o)
        ) where exists(select 1 from faturalar))
        """;
}
