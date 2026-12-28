package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import jakarta.validation.constraints.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class TahsilatServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platform;
    private IslemPolitikasi kurallar() {
        return platform==null ? IslemPolitikasi.TEMEL : platform.politika().ek();
    }

    public enum Tur { FATURA, ODEME, DEKONT, DOGRULA, REDDET, IPTAL, DUZELT,
        IADE_TALEP, IADE_ONAY, IADE_RET, IADE_ISLEM, IADE_TAMAM }
    public record Istek(@NotNull UUID istek,@NotNull Tur tur,@NotBlank @Size(max=500) String gerekce,
        @Size(max=80) String numara,@Size(max=80) String donem,LocalDate tarih,LocalDate vade,
        @Positive @Digits(integer=14,fraction=2) BigDecimal tutar,
        @DecimalMin("0") @DecimalMax("100") @Digits(integer=3,fraction=4) BigDecimal oran,
        @Size(max=120) String referans,@Size(max=60) String yontem,Long fatura,Long odeme,Boolean dekontVar,
        Long talep,@Size(max=12) String asama,Boolean teyit) {}
    public record Belge(String ad,String mime,byte[] veri) {}
    private final JdbcTemplate db;
    private final FaturaPdf pdf;
    public TahsilatServisi(JdbcTemplate db,FaturaPdf pdf) { this.db=db; this.pdf=pdf; }

    private static void gerekli(boolean uygun,String mesaj) {
        if (!uygun) throw new AsansorApiException(BAD_REQUEST,mesaj);
    }

    private String sirket(OturumBilgisi o,long id,boolean yaz) {
        PlatformSirketServisi.yetki(o);
        if (yaz && o.sirket()!=null && Objects.equals(o.sirket().id(),id)) {
            com.liftsafe.izleme.TeknikKayitlar.izolasyonEngeli();
            throw new AsansorApiException(FORBIDDEN,"Kendi şirketinizde finans işlemi yapamazsınız.");
        }
        if (!Boolean.TRUE.equals(db.queryForObject("select to_regclass('finans_dekont') is not null",Boolean.class)))
            throw new AsansorApiException(SERVICE_UNAVAILABLE,"Tahsilat yönetimi için V36 gerekli.");
        return db.queryForList("""
            select s.ad from sirketler s join platform_sirket_profili p on p.sirket_id=s.id
            where s.id=? and not p.teknik_kayit and not (s.ad=? and s.vergi_no=?)
            """+(yaz?" for update of s,p":""),String.class,id,TEST_SIRKETI,TEST_VERGI_NO)
            .stream().findFirst().orElseThrow(TahsilatServisi::yok);
    }

    private static AsansorApiException yok() {
        return new AsansorApiException(NOT_FOUND,"Finans kaydı bulunamadı.");
    }

    private static String metin(String deger) {
        gerekli(deger!=null && !deger.isBlank() && deger.codePoints().noneMatch(Character::isISOControl),
            "Zorunlu alanları kontrol edin.");
        return deger.strip();
    }

    private Map<String,Object> tek(String sql,Object... args) {
        return db.queryForList(sql,args).stream().findFirst().orElseThrow(TahsilatServisi::yok);
    }

    private long fatura(long id,Istek q) {
        gerekli(q.tutar()!=null && q.tarih()!=null && q.vade()!=null &&
            !q.tarih().isAfter(LocalDate.now(ZoneId.of("Europe/Istanbul"))) && !q.vade().isBefore(q.tarih()),
            "Tutar, fatura tarihi veya vade geçersiz.");
        var k=kurallar();
        gerekli(k.vade()<0 || !q.vade().isAfter(q.tarih().plusDays(k.vade())),"Vade platform sınırını aşıyor.");
        String numara=metin(q.numara());
        gerekli(numara.startsWith(k.onEk()),"Fatura numarası gerekli ön ekle başlamalı: "+k.onEk());
        BigDecimal oran=k.kdv()<0 ? q.oran() : BigDecimal.valueOf(k.kdv());
        gerekli(q.oran()==null || oran.compareTo(q.oran())==0,"KDV platform oranıyla eşleşmelidir.");
        // V30 tutarı vergi dahildir. Oran girilmediyse vergi bilinmiyor.
        var vergi=oran==null?null:q.tutar().multiply(oran)
            .divide(BigDecimal.valueOf(100).add(oran),2,java.math.RoundingMode.HALF_UP);
        return db.queryForObject("""
            insert into sirket_fatura(sirket_id,numara,donem,tarih,vade,tutar,vergi,vergi_orani)
            values(?,?,?,?,?,?,?,?) returning fatura_id
            """,Long.class,id,numara,metin(q.donem()),q.tarih(),q.vade(),q.tutar(),vergi,oran);
    }

    private void bakiye(long id,String no,BigDecimal tutar,boolean rezerv) {
        if (v37() && Boolean.TRUE.equals(db.queryForObject("""
            select exists(select 1 from finans_fatura_gecmisi where sirket_id=? and numara=? and iptal is not null)
            """,Boolean.class,id,no))) throw new AsansorApiException(CONFLICT,"Fatura iptal edilmiş.");
        var bedel=tek("""
            select tutar from sirket_fatura where sirket_id=? and numara=?
            and tarih<=(current_timestamp at time zone 'Europe/Istanbul')::date for update
            """,id,no);
        var alinan=db.queryForObject("""
            select coalesce(sum(tutar),0) from sirket_tahsilat where sirket_id=? and fatura_no=?
              and (durum='DOGRULANDI' or (? and durum='BEKLIYOR'))
            """,BigDecimal.class,id,no,rezerv);
        int fark=tutar.compareTo(((BigDecimal)bedel.get("tutar")).subtract(alinan));
        gerekli(!rezerv || fark>=0 || kurallar().kismiOdeme(),"Kısmi ödeme kapalı. Kalan tutarı girin.");
        if (fark>0)
            throw new AsansorApiException(CONFLICT,"Kullanılabilir bakiye aşılıyor. Bekleyen ödemeleri ve kalan borcu kontrol edin.");
    }

    private void dekont(long id,long no,MultipartFile dosya) {
        gerekli(dosya!=null && !dosya.isEmpty() && dosya.getSize()<=10485760,"En fazla 10 MB dekont seçin.");
        String ad=DosyaBicimi.temizAd(dosya.getOriginalFilename());
        byte[] veri;
        try { veri=dosya.getBytes(); }
        catch (IOException e) { throw new AsansorApiException(BAD_REQUEST,"Dekont okunamadı."); }
        String mime=DosyaBicimi.dogrula(ad,veri,false);
        db.update("insert into finans_dekont(sirket_id,odeme_id,ad,mime,icerik) values(?,?,?,?,?)",
            id,no,ad,mime,veri);
    }

    private String anlik(long id,long no,boolean fatura) {
        String sql=fatura?"select to_jsonb(f)::text from sirket_fatura f where sirket_id=? and fatura_id=?":"""
            select ((to_jsonb(o)-'referans'-'yontem')||jsonb_build_object('dekont',exists(
                select 1 from finans_dekont d where d.sirket_id=o.sirket_id and d.odeme_id=o.odeme_id)))::text
            from sirket_tahsilat o where sirket_id=? and odeme_id=?
            """;
        return db.queryForObject(sql,String.class,id,no);
    }

    private boolean v37() {
        return Boolean.TRUE.equals(db.queryForObject("select to_regclass('finans_iade_talebi') is not null",Boolean.class));
    }

    private void kayit(OturumBilgisi o,long id,Istek q,String mesaj,String once,String sonra) {
        db.update("""
            insert into sirket_yonetim_audit(sirket_id,islem_sahibi,istek,islem,gerekce,onceki,sonraki)
            values(?,?,?,?,?,?::jsonb,?::jsonb)
            """,id,o.kullaniciId(),q.istek(),mesaj,q.gerekce().strip(),once,sonra);
    }

    private String duzelt(OturumBilgisi o,long id,Istek q) {
        gerekli(q.fatura()!=null,"Fatura seçin.");
        var f=tek("select numara from sirket_fatura where sirket_id=? and fatura_id=? for update",id,q.fatura());
        if (Boolean.TRUE.equals(db.queryForObject("""
            select exists(select 1 from finans_fatura_iptal where sirket_id=? and fatura_id=?)
                or exists(select 1 from sirket_tahsilat where sirket_id=? and fatura_no=?
                          and durum in ('DOGRULANDI','BEKLIYOR'))
            """,Boolean.class,id,q.fatura(),id,f.get("numara"))))
            throw new AsansorApiException(CONFLICT,"Fatura iptal edilmiş veya bekleyen ya da doğrulanmış ödemesi var.");
        String once=anlik(id,q.fatura(),true);
        if (q.tur()==Tur.DUZELT)
            gerekli(LocalDate.now(ZoneId.of("Europe/Istanbul")).equals(q.tarih()),"Düzeltme faturası bugünün tarihiyle düzenlenmelidir.");
        Long yeni=q.tur()==Tur.DUZELT?fatura(id,q):null;
        db.update("insert into finans_fatura_iptal(sirket_id,fatura_id,yerine) values(?,?,?)",id,q.fatura(),yeni);
        String mesaj=yeni==null?"Fatura iptal edildi · FTR-"+q.fatura():
            "Fatura düzeltildi · FTR-"+q.fatura()+" / FTR-"+yeni;
        String sonra=db.queryForObject("""
            select to_jsonb(f)::text from finans_fatura_gecmisi f where sirket_id=? and fatura_id=?
            """,String.class,id,q.fatura());
        if (yeni!=null) sonra=db.queryForObject("select (?::jsonb || jsonb_build_object('eski',?::jsonb))::text",
            String.class,anlik(id,yeni,true),sonra);
        kayit(o,id,q,mesaj,once,sonra);
        return mesaj;
    }

    private String talep(long id,long no) {
        return db.queryForObject("select (to_jsonb(t)-'iade_ref')::text from finans_iade_talebi t where sirket_id=? and id=?",
            String.class,id,no);
    }

    private String iade(OturumBilgisi o,long id,Istek q) {
        gerekli(q.odeme()!=null,"Ödeme gerekli.");
        var odeme=tek("""
            select referans,tutar-iade_toplam kalan from sirket_tahsilat
            where sirket_id=? and odeme_id=? and durum='DOGRULANDI' and dogrulama<=clock_timestamp() for update
            """,id,q.odeme());
        var kalan=(BigDecimal)odeme.get("kalan");
        long no;
        String once=null;
        String mesaj;
        if (q.tur()==Tur.IADE_TALEP) {
            var k=kurallar();
            gerekli(k.iade(),"Yeni iade talepleri kapalı.");
            gerekli(k.kismiIade() || (q.tutar()!=null && q.tutar().compareTo(kalan)==0),"Kısmi iade kapalı.");
            gerekli(q.tutar()!=null && q.tutar().compareTo(kalan)<=0,"İade edilebilir tutarı kontrol edin.");
            no=db.queryForObject("""
                insert into finans_iade_talebi(sirket_id,odeme_id,tutar) values(?,?,?) returning id
                """,Long.class,id,q.odeme(),q.tutar());
            mesaj="İade talebi oluşturuldu";
        } else {
            gerekli(q.talep()!=null,"İade talebi gerekli.");
            no=q.talep();
            var t=tek("select durum,tutar from finans_iade_talebi where sirket_id=? and id=? and odeme_id=? for update",
                id,no,q.odeme());
            String durum=(String)t.get("durum");
            String hedef=switch(q.tur()) {
                case IADE_ONAY -> "ONAY";
                case IADE_RET -> "RET";
                case IADE_ISLEM -> "ISLEM";
                case IADE_TAMAM -> "TAMAM";
                default -> throw new AsansorApiException(BAD_REQUEST,"Geçersiz iade işlemi.");
            };
            boolean uygun=switch(durum) {
                case "TALEP" -> Set.of("ONAY","RET").contains(hedef);
                case "ONAY" -> Set.of("ISLEM","RET").contains(hedef);
                case "ISLEM" -> Set.of("TAMAM","RET").contains(hedef);
                default -> false;
            };
            if (!uygun || !durum.equals(q.asama())) throw new AsansorApiException(CONFLICT,"İade aşaması değişmiş. Listeyi yenileyin.");
            once=talep(id,no);
            String ref=null;
            if ("TAMAM".equals(hedef)) {
                ref=metin(q.referans());
                gerekli(Boolean.TRUE.equals(q.teyit()),"Harici iadenin gerçekleştiğini doğrulayın.");
                gerekli(((BigDecimal)t.get("tutar")).compareTo(kalan)<=0,"İade bakiyesi yetersiz.");
                db.update("""
                    insert into sirket_iade(sirket_id,referans,odeme_ref,zaman,tutar)
                    values(?,?,?,clock_timestamp(),?)
                    """,id,ref,odeme.get("referans"),t.get("tutar"));
            }
            db.update("update finans_iade_talebi set durum=?,iade_ref=?,guncelleme=clock_timestamp() where sirket_id=? and id=?",
                hedef,ref,id,no);
            mesaj=switch(hedef) {
                case "ONAY" -> "İade onaylandı";
                case "ISLEM" -> "İade işleme alındı";
                case "RET" -> "İade reddedildi";
                default -> "Gerçekleşmiş harici iade kaydedildi";
            };
        }
        mesaj+=" · TLP-"+no;
        kayit(o,id,q,mesaj,once,talep(id,no));
        return mesaj;
    }

    @Transactional
    public String uygula(OturumBilgisi o,long id,Istek q,MultipartFile dosya) {
        sirket(o,id,true);
        boolean ek=dosya!=null && !dosya.isEmpty();
        gerekli(!ek || q.tur()==Tur.ODEME || q.tur()==Tur.DEKONT,"Bu işlemde dosya kabul edilmez.");
        if (q.tur()==Tur.IPTAL || q.tur()==Tur.DUZELT || q.tur().name().startsWith("IADE_")) {
            if (!v37()) throw new AsansorApiException(SERVICE_UNAVAILABLE,"İade ve düzeltme için V37 gerekli.");
            return q.tur().name().startsWith("IADE_")?iade(o,id,q):duzelt(o,id,q);
        }
        String once=null;
        long no;
        String islem;
        if (q.tur()==Tur.FATURA) {
            no=fatura(id,q);
            islem="Fatura oluşturuldu";
        } else if (q.tur()==Tur.ODEME) {
            gerekli(q.tutar()!=null && q.fatura()!=null,"Fatura ve ödeme tutarı gerekli.");
            String numara=(String)tek("select numara from sirket_fatura where sirket_id=? and fatura_id=?",id,q.fatura()).get("numara");
            bakiye(id,numara,q.tutar(),true);
            no=db.queryForObject("""
                insert into sirket_tahsilat(sirket_id,referans,fatura_no,zaman,tutar,yontem,istek,durum)
                values(?,?,?,clock_timestamp(),?,?,?,'BEKLIYOR') returning odeme_id
                """,Long.class,id,metin(q.referans()),numara,q.tutar(),metin(q.yontem()),q.istek());
            if (ek) dekont(id,no,dosya);
            islem="Manuel ödeme kaydedildi · Doğrulama bekliyor";
        } else {
            gerekli(q.odeme()!=null,"Ödeme seçin.");
            no=q.odeme();
            var x=tek("""
                select fatura_no,tutar,durum,exists(select 1 from finans_dekont d
                    where d.sirket_id=o.sirket_id and d.odeme_id=o.odeme_id) dekont
                from sirket_tahsilat o where sirket_id=? and odeme_id=? and zaman<=clock_timestamp() for update
                """,id,no);
            if (!"BEKLIYOR".equals(x.get("durum")) || !Objects.equals(q.dekontVar(),x.get("dekont")))
                throw new AsansorApiException(CONFLICT,"Ödeme veya dekont değişmiş. Listeyi yenileyin.");
            once=anlik(id,no,false);
            if (q.tur()==Tur.DEKONT) {
                dekont(id,no,dosya);
                islem="Dekont eklendi · Doğrulama bekliyor";
            } else {
                boolean onay=q.tur()==Tur.DOGRULA;
                gerekli(onay || q.tur()==Tur.REDDET,"Geçersiz karar.");
                gerekli(!onay || !kurallar().dekontZorunlu() || Boolean.TRUE.equals(x.get("dekont")),"Doğrulama için dekont gerekli.");
                if (onay) bakiye(id,(String)x.get("fatura_no"),(BigDecimal)x.get("tutar"),false);
                int adet=db.update("""
                    update sirket_tahsilat set durum=?,dogrulama=case when ? then clock_timestamp() end
                    where sirket_id=? and odeme_id=? and durum='BEKLIYOR'
                    """,onay?"DOGRULANDI":"REDDEDILDI",onay,id,no);
                if (adet!=1) throw new AsansorApiException(CONFLICT,"Ödeme durumu değişti.");
                islem=onay?"Manuel ödeme doğrulandı":"Manuel ödeme reddedildi";
            }
        }
        boolean belge=q.tur()==Tur.FATURA;
        String mesaj=islem+" · "+(belge?"FTR-":"ODM-")+no;
        kayit(o,id,q,mesaj,once,anlik(id,no,belge));
        return mesaj;
    }

    @Transactional(readOnly=true)
    public Belge belge(OturumBilgisi o,long id,String tur,long no) {
        String ad=sirket(o,id,false);
        if ("dekont".equals(tur)) {
            var d=tek("select ad,mime,icerik from finans_dekont where sirket_id=? and odeme_id=?",id,no);
            return new Belge("ODM-"+no+"."+switch((String)d.get("mime")) { case "application/pdf" -> "pdf"; case "image/png" -> "png"; default -> "jpg"; },(String)d.get("mime"),(byte[])d.get("icerik"));
        }
        if (!"fatura".equals(tur)) throw yok();
        String kaynak=v37()?"finans_fatura_gecmisi":"sirket_fatura";
        var f=tek("select * from "+kaynak+" where sirket_id=? and fatura_id=?",id,no);
        return new Belge("FTR-"+no+".pdf","application/pdf",pdf.uret(ad,f));
    }
}
