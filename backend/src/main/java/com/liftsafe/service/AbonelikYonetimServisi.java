package com.liftsafe.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.SirketAyarlari;
import com.liftsafe.exception.AsansorApiException;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class AbonelikYonetimServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi ayarKaynak;
    private IslemPolitikasi kurallar() {
        return ayarKaynak==null ? IslemPolitikasi.TEMEL : ayarKaynak.politika().ek();
    }

    public enum Tur {
        AKTIFLESTIR, PASIFLESTIR, FIYAT, YUKSELTME, DUSURME, YENILE, UZATMA, KOTA,
        OTOMATIK, ASKI, AC, IPTAL, ONAY, RET, UYGULA
    }
    public record Istek(@NotNull Tur tur,@NotNull UUID istek,@NotBlank @Size(max=500) String gerekce,
        @NotBlank String rev,Long hedef,String hedefRev,Long talep,String talepRev,
        @Positive Integer kullanici,@Positive Integer asansor,@Positive Integer depolama,
        LocalDate bitis,Boolean yenile,Boolean talepOlustur,
        @PositiveOrZero @Digits(integer=12,fraction=2) BigDecimal aylik,
        @PositiveOrZero @Digits(integer=12,fraction=2) BigDecimal yillik) {}
    private final JdbcTemplate db;
    private final PlatformSirketServisi platform;
    private final SirketIslemServisi islemler;
    private final SirketAyarServisi ayar;
    private final ObjectMapper json;

    public AbonelikYonetimServisi(JdbcTemplate db,PlatformSirketServisi platform,
        SirketIslemServisi islemler,SirketAyarServisi ayar,ObjectMapper json) {
        this.db=db; this.platform=platform; this.islemler=islemler; this.ayar=ayar; this.json=json;
    }

    private static void gerekli(boolean uygun,String mesaj) {
        if (!uygun) throw new AsansorApiException(BAD_REQUEST,mesaj);
    }

    private static void surum(String eski,String simdi) {
        if (eski==null || !eski.equals(simdi))
            throw new AsansorApiException(CONFLICT,"Kayıt değişti. Verileri yenileyin ve işlemi tekrar değerlendirin.");
    }

    private void kontrol(OturumBilgisi o) {
        PlatformSirketServisi.yetki(o);
        if (!Boolean.TRUE.equals(db.queryForObject("select to_regclass('paket_yonetim_audit') is not null",Boolean.class)))
            throw new AsansorApiException(SERVICE_UNAVAILABLE,"Yönetim için V34 gerekli.");
    }

    private ObjectNode oku(String veri) {
        try { return (ObjectNode)json.readTree(veri); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Kayıt okunamadı.",e); }
    }

    private ObjectNode paket(Long id) {
        return oku(db.queryForList("""
            select (to_jsonb(p)||jsonb_build_object('rev',p.xmin::text))::text
            from platform_paket p where id=? for update
            """,String.class,id).stream().findFirst().orElseThrow(()->new AsansorApiException(NOT_FOUND,"Paket bulunamadı.")));
    }

    @Transactional
    public String paketIslemi(OturumBilgisi o,long id,Istek q) {
        kontrol(o);
        var once=paket(id);
        surum(q.rev(),once.path("rev").asText());
        String mesaj;
        switch(q.tur()) {
            case FIYAT -> {
                gerekli(kurallar().fiyatDegisimi(),"Platform paket fiyatı değişikliğine kapalı.");
                gerekli(q.aylik()!=null || q.yillik()!=null,"En az bir dönem fiyatı gerekli.");
                db.update("update platform_paket set aylik=?,yillik=? where id=?",q.aylik(),q.yillik(),id);
                mesaj="Paket fiyatı güncellendi";
            }
            case AKTIFLESTIR,PASIFLESTIR -> {
                boolean aktif=q.tur()==Tur.AKTIFLESTIR;
                db.update("update platform_paket set aktif=? where id=?",aktif,id);
                mesaj=aktif?"Paket aktifleştirildi":"Paket pasifleştirildi";
            }
            default -> throw new AsansorApiException(BAD_REQUEST,"Geçersiz paket işlemi.");
        }
        var sonra=paket(id);
        once.remove("rev"); sonra.remove("rev");
        gerekli(!once.equals(sonra),"Değişiklik bulunamadı.");
        db.update("""
            insert into paket_yonetim_audit(paket_id,islem_sahibi,istek,islem,gerekce,onceki,sonraki)
            values(?,?,?,?,?,?::jsonb,?::jsonb)
            """,id,o.kullaniciId(),q.istek(),mesaj,q.gerekce().strip(),once.toString(),sonra.toString());
        return mesaj;
    }

    private ObjectNode talep(long id,long no,Long kod) {
        return oku(db.queryForList("""
            select (to_jsonb(t)||jsonb_build_object('rev',t.xmin::text))::text
            from abonelik_degisiklik_talebi t where sirket_id=? and abonelik_no=? and id=? for update
            """,String.class,id,no,kod).stream().findFirst().orElseThrow(()->new AsansorApiException(NOT_FOUND,"Talep bulunamadı.")));
    }

    @Transactional(isolation=Isolation.SERIALIZABLE)
    public String uygula(OturumBilgisi o,long no,Istek q) {
        kontrol(o);
        long id=db.queryForList("""
            select s.id from sirketler s join sirket_yapilandirma y on y.sirket_id=s.id
            where y.abonelik_no=? for update of s
            """,Long.class,no).stream().findFirst().orElseThrow(()->new AsansorApiException(NOT_FOUND,"Abonelik bulunamadı."));
        if (o.sirket()!=null && Objects.equals(o.sirket().id(),id)) {
            com.liftsafe.izleme.TeknikKayitlar.izolasyonEngeli();
            throw new AsansorApiException(FORBIDDEN,"Kendi şirketiniz için işlem yapılamaz.");
        }
        var detay=oku(platform.detay(o,id,null,null));
        var once=oku(islemler.anlik(id));
        String rev=db.queryForObject("""
            select y.xmin::text||'-'||p.xmin::text from sirket_yapilandirma y
            join platform_sirket_profili p using(sirket_id) where y.sirket_id=? and y.abonelik_no=?
            """,String.class,id,no);
        surum(q.rev(),rev);
        long mevcut=once.path("paket").asLong();
        Tur tur=q.tur();
        Long hedef=q.hedef(),kod=null;
        Integer kisi=q.kullanici(),lift=q.asansor(),gb=q.depolama();
        LocalDate bitis=q.bitis();
        boolean onay=tur==Tur.ONAY,ret=tur==Tur.RET,uygula=tur==Tur.UYGULA;
        boolean olustur=Boolean.TRUE.equals(q.talepOlustur());
        ObjectNode t=null;
        if (onay||ret||uygula) {
            gerekli(!olustur,"İşlemleri ayırın.");
            kod=q.talep();
            t=talep(id,no,kod);
            surum(q.talepRev(),t.path("rev").asText());
            once.set("talep",t);
            String durum=t.path("durum").asText();
            gerekli((uygula?"ONAYLANDI":"BEKLIYOR").equals(durum) || ret && "ONAYLANDI".equals(durum),"Talep bu aşamada değil.");
            if (!ret) {
                gerekli(mevcut==t.path("mevcut_paket").asLong(),"Talebin kaynak paketi değişti.");
                if (uygula) surum(t.path("onay_sozlesme").asText(null),rev);
                tur=Tur.valueOf(t.path("tur").asText());
                hedef=t.path("hedef_paket").isNumber()?t.get("hedef_paket").asLong():null;
                kisi=t.path("kullanici").asInt(); lift=t.path("asansor").asInt(); gb=t.path("depolama").asInt();
                bitis=t.path("bitis").isTextual()?LocalDate.parse(t.get("bitis").asText()):null;
            }
        }
        var bugun=LocalDate.now(ZoneId.of("Europe/Istanbul"));
        var son=LocalDate.parse(once.path("bitis").asText());
        String durum=once.path("durum").asText();
        boolean paketDegis=tur==Tur.YUKSELTME || tur==Tur.DUSURME;
        var k=kurallar();
        gerekli(!paketDegis || k.paketDegisimi(),"Paket değişikliği kapalı.");
        gerekli(tur!=Tur.KOTA || k.ozelKota(),"Özel kota değişikliği kapalı.");
        gerekli(tur!=Tur.YENILE || k.yenileme(),"Abonelik yenileme kapalı.");
        gerekli(tur!=Tur.UZATMA || k.ekGun()<0 || (bitis!=null && !bitis.isAfter(son.plusDays(k.ekGun()))),
            "Ek süre platform sınırını aşıyor.");
        boolean kaydet=!olustur && !onay;
        gerekli(!olustur || paketDegis || tur==Tur.KOTA || tur==Tur.UZATMA,"Bu işlem için talep açılamaz.");
        gerekli(ret || !"IPTAL".equals(durum),"İptal edilen abonelik değiştirilemez.");
        String hedefRev=null;
        String mesaj;
        switch(tur) {
            case RET -> {
                db.update("update abonelik_degisiklik_talebi set durum='REDDEDILDI',onay=null where id=?",kod);
                mesaj="Talep reddedildi";
            }
            case YUKSELTME,DUSURME -> {
                gerekli(hedef!=null && hedef!=mevcut && !son.isBefore(bugun) &&
                    Set.of("AKTIF","PLANLANDI","DENEME").contains(durum),"Geçerli abonelik ve farklı bir paket seçin.");
                var p=paket(hedef);
                hedefRev=p.get("rev").asText();
                surum(q.hedefRev(),hedefRev);
                if (uygula) surum(t.path("onay_paket").asText(null),hedefRev);
                gerekli(p.path("aktif").asBoolean(),"Hedef paket etkin değil.");
                var fiyat=p.get("Aylık".equals(once.path("donem").asText())?"aylik":"yillik");
                var eski=once.at("/hesap/fiyat");
                gerekli(fiyat.isNumber() && eski.isNumber(),"Dönem fiyatı eksik.");
                int fark=fiyat.decimalValue().compareTo(eski.decimalValue());
                gerekli(tur==Tur.YUKSELTME?fark>0:fark<0,"Hedef fiyat seçilen değişiklik yönüne uymuyor.");
                kapasite(detay,p.get("kullanici").asInt(),p.get("asansor").asInt(),p.get("depolama_gb").asInt());
                degistir(o,id,p,son,kaydet);
                mesaj=tur==Tur.YUKSELTME?"Paket yükseltildi":"Paket düşürüldü";
            }
            case KOTA -> {
                kapasite(detay,kisi,lift,gb);
                if (kaydet) {
                    db.update("""
                        update sirket_yapilandirma set depolama_gb=?,ayarlar=ayarlar||
                        jsonb_build_object('ozel',true,'kullanici',?::int,'asansor',?::int,'depolama',?::int,'gerekce',?::text)
                        where sirket_id=?
                        """,gb,kisi,lift,gb,q.gerekce(),id);
                    db.update("update platform_sirket_profili set kullanici_limiti=?,asansor_limiti=? where sirket_id=?",kisi,lift,id);
                }
                mesaj="Özel kota tanımlandı";
            }
            case UZATMA,YENILE -> {
                boolean yenile=tur==Tur.YENILE;
                boolean yeni=yenile && son.isBefore(bugun);
                if (yenile) {
                    gerekli(!Set.of("ASKIDA","PASIF").contains(durum) && (yeni || (Set.of("AKTIF","DENEME","PLANLANDI").contains(durum)
                        && !bugun.isBefore(LocalDate.parse(once.path("baslangic").asText()).plusDays(once.path("deneme").asInt())))),
                        "Yalnız aktif veya süresi dolmuş sözleşme yenilenebilir.");
                    String donem=once.path("donem").asText();
                    gerekli(Set.of("Aylık","Yıllık").contains(donem),"Dönem bilinmiyor.");
                    bitis=(yeni?bugun:son.plusDays(1)).plusMonths("Aylık".equals(donem)?1:12).minusDays(1);
                    gerekli(bitis.getYear()<=9999,"Bitiş tarihi geçersiz.");
                } else gerekli(!son.isBefore(bugun) && bitis!=null && bitis.isAfter(son) && bitis.getYear()<=9999,
                    "Geçerli sözleşme için daha ileri bitiş tarihi seçin.");
                if (kaydet) {
                    db.update("""
                        update sirket_yapilandirma set bitis=?,baslangic=case when ? then ? else baslangic end,
                          ayarlar=ayarlar||jsonb_build_object('bitis',?::date)||
                          case when ? then jsonb_build_object('basla',?::date,'deneme',0) else '{}'::jsonb end
                        where sirket_id=?
                        """,bitis,yeni,bugun,bitis,yeni,bugun,id);
                    db.update("""
                        update platform_sirket_profili set abonelik_bitisi=?,
                        abonelik_durumu=case when ? then 'AKTIF' else abonelik_durumu end where sirket_id=?
                        """,bitis,yeni,id);
                    if (yenile && !yeni) db.update("""
                        insert into abonelik_gecmisi(sirket_id,abonelik_no,paket_id,paket_surumu,baslangic,bitis,
                            deneme,donem,yenile,durum,bedel,olay)
                        select a.*,'YENILEME' from abonelik_kaynagi a where sirket_id=?
                        """,id);
                }
                mesaj=yenile?"Abonelik yenilendi":"Abonelik süresi uzatıldı";
            }
            case OTOMATIK -> {
                gerekli(!Boolean.TRUE.equals(q.yenile()) || k.otomatikTercih(),"Otomatik yenileme tercihi kapalı.");
                gerekli(q.yenile()!=null,"Yenileme tercihi gerekli.");
                db.update("update sirket_yapilandirma set ayarlar=ayarlar||jsonb_build_object('yenile',?::boolean) where sirket_id=?",q.yenile(),id);
                mesaj="Otomatik yenileme tercihi değişti";
            }
            case ASKI,AC,IPTAL -> {
                if (tur==Tur.ASKI) gerekli(!son.isBefore(bugun) && Set.of("AKTIF","DENEME","PLANLANDI").contains(durum),"Askıya alınamaz.");
                if (tur==Tur.AC) gerekli(!son.isBefore(bugun) && Set.of("ASKIDA","PASIF").contains(durum),"Etkinleştirilemez.");
                String yeni=tur==Tur.ASKI?"ASKIDA":tur==Tur.AC?"AKTIF":"IPTAL";
                db.update("update platform_sirket_profili set abonelik_durumu=? where sirket_id=?",yeni,id);
                if (tur==Tur.IPTAL) db.update("update sirket_yapilandirma set ayarlar=ayarlar||'{\"yenile\":false}'::jsonb where sirket_id=?",id);
                mesaj=tur==Tur.ASKI?"Abonelik askıya alındı":tur==Tur.AC?"Abonelik etkinleştirildi":"Abonelik iptal edildi";
            }
            default -> throw new AsansorApiException(BAD_REQUEST,"Geçersiz işlem.");
        }
        if (olustur) {
            kod=db.queryForObject("""
                insert into abonelik_degisiklik_talebi(sirket_id,abonelik_no,mevcut_paket,hedef_paket,tur,kullanici,asansor,depolama,bitis)
                values(?,?,?,?,?,?,?,?,?) returning id
                """,Long.class,id,no,mevcut,paketDegis?hedef:null,tur.name(),tur==Tur.KOTA?kisi:null,
                tur==Tur.KOTA?lift:null,tur==Tur.KOTA?gb:null,tur==Tur.UZATMA?bitis:null);
            mesaj="Değişiklik talebi oluşturuldu";
        } else if (onay) {
            db.update("""
                update abonelik_degisiklik_talebi set durum='ONAYLANDI',onay=clock_timestamp(),onay_sozlesme=?,onay_paket=? where id=?
                """,rev,hedefRev,kod);
            mesaj="Talep onaylandı";
        } else if (uygula) {
            db.update("update abonelik_degisiklik_talebi set durum='UYGULANDI',uygulama=clock_timestamp() where id=?",kod);
            mesaj="Talep uygulandı · "+mesaj;
        }
        var sonra=oku(islemler.anlik(id));
        if (kod!=null) sonra.set("talep",talep(id,no,kod));
        gerekli(!once.equals(sonra),"Değişiklik bulunamadı.");
        db.update("""
            insert into sirket_yonetim_audit(sirket_id,islem_sahibi,istek,islem,gerekce,onceki,sonraki)
            values(?,?,?,?,?,?::jsonb,?::jsonb)
            """,id,o.kullaniciId(),q.istek(),mesaj,q.gerekce().strip(),once.toString(),sonra.toString());
        return mesaj;
    }

    private static void kapasite(ObjectNode s,Integer k,Integer a,Integer gb) {
        gerekli(k!=null && a!=null && gb!=null && k>0 && a>0 && gb>0,"Pozitif kota değerleri gerekli.");
        gerekli(k>=s.at("/kullanici/kullanim").asLong(Long.MAX_VALUE) &&
            a>=s.at("/asansor/kullanim").asLong(Long.MAX_VALUE) && gb*1_000_000_000L>=s.path("depolanan").asLong(Long.MAX_VALUE),
            "Mevcut kullanımın altına inilemez.");
    }

    private void degistir(OturumBilgisi o,long id,ObjectNode p,LocalDate bitis,boolean kaydet) {
        var a=oku(db.queryForObject("select ayarlar::text from sirket_yapilandirma where sirket_id=?",String.class,id));
        a.put("paket",p.get("id").asLong()).put("ozel",false).put("bitis",bitis.toString());
        var moduller=a.putArray("moduller");
        SirketAyarServisi.SABIT.forEach(moduller::add);
        p.withArray("moduller").forEach(moduller::add);
        try {
            var form=json.treeToValue(a,SirketAyarlari.class);
            var sonuc=ayar.onizleme(o,form);
            gerekli(sonuc.hatalar().isEmpty(),String.join(" ",sonuc.hatalar().values()));
            if (!kaydet) return;
            db.update("""
                update sirket_yapilandirma set paket_id=?,depolama_gb=?,ayarlar=?::jsonb,hesap=?::jsonb where sirket_id=?
                """,form.paket(),sonuc.depolama(),a.toString(),json.writeValueAsString(sonuc.hesap()),id);
            ayar.profilYaz(id,form,sonuc);
        } catch (JsonProcessingException e) { throw new IllegalStateException("Sözleşme okunamadı.",e); }
    }
}
