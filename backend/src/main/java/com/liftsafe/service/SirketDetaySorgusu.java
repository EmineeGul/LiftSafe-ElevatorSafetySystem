package com.liftsafe.service;

/** Tek anlık görüntü. Şirket listesi ile aynı kapsam ve durum kurallarını kullanır. */
final class SirketDetaySorgusu {
    private SirketDetaySorgusu() {}

    private static final String BELGE = """
        'tur',d.tur,'yukleme',(d.yukleme_zamani at time zone 'Europe/Istanbul')::date,
        'gecerlilik',d.gecerlilik,'dogrulama',d.dogrulama,
        """;

    private static final String SQL = """
        with parametre as (select ?::bigint id, ?::date ilk, ?::date son, ?::date bugun),
        """ + PlatformSirketServisi.detayKaynagi() + """
        , bakim as (
          select b.tamamlanma_tarihi tarih, b.bakim_durumu durum,b.planlanan_tarih plan,a.arsiv_tarihi arsiv
          from bakimlar b join asansorler a on a.sirket_id=b.sirket_id and a.id=b.asansor_id
          where b.sirket_id=(select id from secilen)
        ), ariza as (
          select (cozum_zamani at time zone 'Europe/Istanbul')::date tarih,durum,oncelik
          from arizalar where sirket_id=(select id from secilen)
        ), denetim as (
          select d.id,d.durum,d.gerceklesen tarih,d.yeniden_bekliyor
          from guvenlik_denetimleri d join envanter a on a.sirket_id=d.sirket_id and a.id=d.asansor_id
          where d.sirket_id=(select id from secilen)
        ), olay as (
          select (olusturma_tarihi at time zone 'Europe/Istanbul')::date tarih, 'uye' tur from uyeler
          union all select (olusturma_tarihi at time zone 'Europe/Istanbul')::date,'cihaz' from envanter
          union all select tarih,'bakim' from bakim where durum='TAMAMLANDI'
          union all select tarih,'ariza' from ariza where durum='COZUMLENDI'
          union all select tarih,'denetim' from denetim where durum='TAMAMLANDI'
        ), gecmis as (
          select min(tarih) filter(where tur in ('uye','cihaz')) buyume,
                 min(tarih) filter(where tur in ('bakim','ariza','denetim')) operasyon
          from olay where tarih<=(select son from parametre)
        ), aylik as (
          select date_trunc('month',o.tarih::timestamp)::date ay,
            count(*) filter(where tur='uye') kullanici, count(*) filter(where tur='cihaz') asansor,
            count(*) filter(where tur='bakim') bakim, count(*) filter(where tur='ariza') ariza,
            count(*) filter(where tur='denetim') denetim
          from olay o cross join parametre z cross join secilen t
          where o.tarih between greatest(z.ilk,t.kayit) and z.son group by 1
        ), takvim as (
          select seri::date ay from parametre z cross join secilen t
          cross join lateral generate_series(date_trunc('month',greatest(z.ilk,t.kayit)::timestamp),
              date_trunc('month',z.son::timestamp),interval '1 month') seri
          where t.kayit<=z.son
        ), donem as (
          select to_char(m.ay,'YYYY-MM') ay,
                 case when g.buyume is not null then coalesce(kullanici,0) end kullanici,
                 case when g.buyume is not null then coalesce(asansor,0) end asansor,
                 case when g.operasyon is not null then coalesce(bakim,0) end bakim,
                 case when g.operasyon is not null then coalesce(ariza,0) end ariza,
                 case when g.operasyon is not null then coalesce(denetim,0) end denetim
          from takvim m left join aylik using(ay) cross join gecmis g
        ), roller_adet as (
          select rol,count(*) adet from uyeler cross join lateral unnest(roller) rol
          where rol is not null group by rol
        ), uygunluk_adet as (
          select uygunluk,count(*) adet from envanter group by uygunluk
        ), yoneticiler as (
          select u.id, u.ad||' '||u.soyad ad, u.roller, u.aktif, h.eposta,
                 h.son_basarili_giris giris,
                 case when h.ilk_basarili_giris is not null or h.son_basarili_giris is not null then 'Tamamlandı'
                      when h.parola_degistirilmeli then 'Bekliyor' end aktivasyon
          from uyeler u join kullanicilar h on h.id=u.id and h.sirket_id=u.sirket_id
          where u.yonetici
        ), dosya_boyutlari as (
          select sum(octet_length(icerik)) bayt from sirket_kayit_dosyasi where sirket_id=(select id from secilen)
          union all select sum(octet_length(profil_fotografi)) from kullanicilar where sirket_id=(select id from secilen)
          union all select sum(octet_length(icerik)) from teknik_yeterlilik_belgeleri where sirket_id=(select id from secilen)
          union all select sum(octet_length(icerik)) from bakim_belgeleri where sirket_id=(select id from secilen)
          union all select sum(octet_length(icerik)) from bakim_kanitlari where sirket_id=(select id from secilen)
          union all select sum(octet_length(icerik)) from denetim_belgeleri where sirket_id=(select id from secilen)
          union all select sum(boyut_bayt) from ariza_bildirim_dosyalari where sirket_id=(select id from secilen)
          union all select sum(f.boyut) from asansor_fotograflari f join asansorler a on a.id=f.asansor_id
              where a.sirket_id=(select id from secilen)
          union all select sum(b.boyut) from asansor_belgeleri b join asansorler a on a.id=b.asansor_id
              where a.sirket_id=(select id from secilen)
        )
        select jsonb_build_object(
          'kod','LS-'||t.id,'ad',t.ad,'sehir',t.il,'yonetici',t.yonetim,'kayit',t.kayit,'durum',t.durum,
          'kullanici',jsonb_build_object('kullanim',t.kisi,'limit',t.kullanici_limiti),
          'asansor',jsonb_build_object('kullanim',t.adet,'limit',t.asansor_limiti),
          'teknisyen',t.teknisyen,'paket',t.paket,'abonelik',t.abonelik,'bitis',t.abonelik_bitisi,
          'odeme',case y.odeme_durumu when 'DOGRULANMADI' then 'Doğrulanmadı' when 'ODENDI' then 'Ödendi'
                    when 'BEKLIYOR' then 'Bekliyor' when 'GECIKTI' then 'Gecikti' when 'IPTAL' then 'İptal' end,
          'kurum',jsonb_build_object('vergi',s.vergi_no,'eposta',s.eposta,'telefon',s.telefon,'adres',s.adres,
             'kisa',p.kisa_ad,'tur',p.sirket_turu,'daire',p.vergi_dairesi,'sicil',p.ticaret_sicil,'mersis',p.mersis,
             'kurulus',p.kurulus,'web',p.web,'ilce',p.ilce,'mahalle',p.mahalle,'posta',p.posta_kodu,
             'kep',p.kep,'sektor',p.sektor,'bolge',p.hizmet_bolgesi,'olusturan',k.ad||' '||k.soyad,
             'degisim',(select (h.zaman at time zone 'Europe/Istanbul')::date from sirket_durum_audit h
                 where h.sirket_id=t.id order by h.id desc limit 1)),
          'donem',y.ayarlar->>'donem','baslama',y.baslangic,'yenile',y.ayarlar->'yenile','depolama',y.depolama_gb,
          'aylik',case when y.ayarlar->>'donem'='Aylık' then y.hesap->'fiyat' end,
          'aktif',(select count(*) from uyeler where aktif),
          'bakim',(select count(*) from bakim where durum='TAMAMLANDI'
                   and tarih between date_trunc('month',z.bugun)::date and z.bugun),
          'acik',(select count(*) from ariza where durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')),
          'tamamlanan',(select count(*) from denetim where durum='TAMAMLANDI'),
          'geciken',(select count(*) from bakim where arsiv is null and durum='PLANLANDI' and plan<z.bugun),
          'kritikAriza',(select count(*) from ariza where durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR') and oncelik='KRITIK'),
          'bekleyen',(select count(*) from denetim where durum in ('PLANLANDI','DEVAM_EDIYOR')
                        or (durum='TAMAMLANDI' and yeniden_bekliyor)),
          'kritikBulgu',(select count(*) from denetim_bulgulari b join denetim d on d.id=b.denetim_id
                        where b.sirket_id=t.id and d.durum<>'IPTAL_EDILDI' and b.kritik and b.kapanis_tarihi is null)
                       +(select count(*) from ariza_teknik_bulgulari f where f.sirket_id=t.id
                         and f.oncelik='KRITIK' and f.kapanis_zamani is null),
          'roller',(select jsonb_object_agg(rol,adet) from roller_adet),
          'uygunluk',(select jsonb_object_agg(uygunluk,adet) from uygunluk_adet),
          'ilk',z.ilk,'son',z.son,'aylar',(select jsonb_agg(d order by d.ay) from donem d)
        )::jsonb || jsonb_build_object(
          'yoneticiler',(select jsonb_agg(row_to_json(h) order by h.id) from yoneticiler h),
          'ilkAktivasyon',(select aktivasyon from yoneticiler where id=c.yonetici_id),
          'depolanan',(select coalesce(sum(bayt),0) from dosya_boyutlari),
          'moduller',(select jsonb_agg(distinct m order by m)
              from jsonb_array_elements_text(y.ayarlar->'moduller') m
              where m in ('GUVENLIK','AUDIT') or m=any(pk.moduller)),
          'ozel',y.ayarlar->'ozel',
          'paketKotalari',case when pk.id is not null then jsonb_build_object(
              'kullanici',pk.kullanici,'asansor',pk.asansor,'gb',pk.depolama_gb) end,
          'belgeler',(select jsonb_agg(jsonb_build_object(%s
              'sira',d.sira,'ad',d.ad,'mime',d.mime) order by d.sira)
              from sirket_kayit_dosyasi d where d.sirket_id=t.id and d.sira>0),
          'finansHazir',%s,'finans',%s,'bugun',z.bugun,
          'surum',t.surum,'erisim',s.aktif,'paketId',y.paket_id,'deneme',y.ayarlar->'deneme',
          'sonEtkinlik',(select max(h.son_basarili_giris) from uyeler u join kullanicilar h on h.id=u.id),
          'girisHatasi',(select jsonb_build_object('son',max(l.zaman),'adet',
                    count(*) filter(where l.zaman>=current_timestamp-interval '24 hours'))
              from hesap_hareketleri l join uyeler u on u.id=l.kullanici_id
              where l.sirket_id=t.id and l.islem='Başarısız giriş'),
          'yonetimSurumu',%s,
          'hareketler',(select jsonb_agg(row_to_json(a) order by a.zaman desc) from (
              select zaman,islem,aktor.ad||' '||aktor.soyad yapan from (
                  select zaman,eski_durum||' → '||yeni_durum islem,islem_sahibi
                  from sirket_durum_audit where sirket_id=t.id
                  union all select zaman,'Şirket oluşturuldu',islem_sahibi from sirket_olusturma_audit where sirket_id=t.id
                  union all select l.zaman,l.islem,l.kullanici_id from hesap_hareketleri l join uyeler u on u.id=l.kullanici_id
                  where l.sirket_id=t.id and l.islem in ('Başarılı giriş','Parola değiştirildi')
                  %s
              ) g join kullanicilar aktor on aktor.id=g.islem_sahibi order by zaman desc limit 15
          ) a),
          'notlar',(select jsonb_agg(jsonb_build_object('metin',n.metin,'zaman',n.zaman,
                   'yapan',u.ad||' '||u.soyad) order by n.zaman desc nulls last)
              from (select y.ayarlar->>'notlar' metin,c.zaman,c.islem_sahibi
                    %s
              ) n left join kullanicilar u on u.id=n.islem_sahibi where btrim(n.metin)<>'')
        )
        from secilen t join sirketler s on s.id=t.id cross join parametre z
        left join platform_sirket_profili p on p.sirket_id=t.id
        left join sirket_yapilandirma y on y.sirket_id=t.id
        left join platform_paket pk on pk.id=y.paket_id
        left join sirket_olusturma_audit c on c.sirket_id=t.id
        left join kullanicilar k on k.id=c.islem_sahibi
        """;

    static String sql(boolean finans, boolean yonetim, boolean duzeltme) {
        return SQL.formatted(finans ? BELGE : "", finans, finans ? SirketFinansSorgusu.ozet(duzeltme) : "null",
            yonetim ? "(select coalesce(max(id),0) from sirket_yonetim_audit where sirket_id=t.id)" : "null",
            yonetim ? "union all select zaman,islem,islem_sahibi from sirket_yonetim_audit where sirket_id=t.id" : "",
            yonetim ? "union all select dahili_not,zaman,islem_sahibi from sirket_yonetim_audit where sirket_id=t.id and dahili_not is not null" : "");
    }
}
