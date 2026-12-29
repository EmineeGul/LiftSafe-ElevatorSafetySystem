package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.TEST_SIRKETI;
import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.TEST_VERGI_NO;
import static com.liftsafe.service.PlatformSirketServisi.yetki;

@Service
@Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
public class PlatformKullaniciServisi {
    private final NamedParameterJdbcTemplate db;
    private final ArizaAktarimi aktarim;
    private static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");
    private static final Set<String> ROLLER = Set.of("SUPER_ADMIN","SIRKET_ADMIN","TEKNISYEN","DENETCI");
    private static final Map<String,String> SIRA = Map.of(
        "ad","ad","no","id","sirket","sirket","departman","departman",
        "giris","giris","kayit","kayit","eposta","eposta","durum","aktif");
    private static final Map<String,String> KATEGORI = Map.of(
        "aktif","aktif","pasif","not aktif","kilitli","kilitli","bekleyen","aktivasyon='Bekliyor'",
        "platform","'SUPER_ADMIN'=any(roller)","sirket","not ('SUPER_ADMIN'=any(roller)) and kod is not null",
        "giris","giris is not null");
    private static final String KAPSAM = """
        from kullanicilar k left join sirketler s on s.id=k.sirket_id
        left join platform_sirket_profili p on p.sirket_id=s.id
        where (k.sirket_id is null or (s.id is not null and not coalesce(p.teknik_kayit,false)
            and not (s.ad=:test and s.vergi_no=:vergi)))
        """;
    // Roller tek satırda toplanır. Çok rollü hesaplar toplamı çoğaltmaz.
    private static final String HESAPLAR = """
        with hesap as (
          select k.id,k.ad||' '||k.soyad ad,k.eposta,k.aktif,k.departman,
            k.olusturma_tarihi kayit,k.son_basarili_giris giris,
            k.profil_fotografi is not null foto,s.ad sirket,'LS-'||s.id kod,
            p.abonelik_durumu abonelik,p.paket,
            case when k.ilk_basarili_giris is not null or k.son_basarili_giris is not null then 'Tamamlandı'
                 when k.parola_degistirilmeli then 'Bekliyor' end aktivasyon,
            exists(select 1 from platform_giris_sayaci g where g.kullanici_id=k.id
                   and g.kapsam='GIRIS' and g.bitis>now()) kilitli,
            array(select r.ad from kullanici_rolleri kr join roller r on r.id=kr.rol_id
                where kr.kullanici_id=k.id and r.ad in ('SUPER_ADMIN','SIRKET_ADMIN','TEKNISYEN','DENETCI')
                order by r.ad) roller
        """ + KAPSAM + ") ";
    private static final String ALANLAR = """
        select id,ad,left(eposta,1)||'***@***' eposta,aktif,departman,kayit,giris,foto,
               sirket,kod,abonelik,paket,aktivasyon,kilitli,roller
        """;

    public PlatformKullaniciServisi(NamedParameterJdbcTemplate db, ArizaAktarimi aktarim) {
        this.db=db;
        this.aktarim=aktarim;
    }

    public record Filtre(String ara, Long no, String sirket, String kategori, String rol, String departman,
                         String durum, String abonelik, String aktivasyon, LocalDate ilk, LocalDate son,
                         LocalDate giris, String sira, String yon, Integer sayfa, Integer boyut) {}
    public record Satir(long id,String ad,String eposta,boolean aktif,String departman,OffsetDateTime kayit,
                        OffsetDateTime giris,boolean foto,String sirket,String kod,String abonelik,String paket,
                        String aktivasyon,boolean kilitli,String[] roller) {}
    public record Foto(String tur,byte[] icerik) {}
    private record Sorgu(String kosul,String siralama,Map<String,Object> args,int sayfa,int boyut) {}

    private static Map<String,Object> parametre() {
        var args=new HashMap<String,Object>();
        args.put("test",TEST_SIRKETI);
        args.put("vergi",TEST_VERGI_NO);
        return args;
    }

    private static boolean dolu(String s) { return s!=null && !s.isBlank(); }
    private static void kontrol(boolean uygun) {
        if (!uygun) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Geçersiz liste filtresi");
    }

    private Sorgu sorgu(Filtre f) {
        var args=parametre();
        StringBuilder sql=new StringBuilder(" from hesap where true ");
        int sayfa=Objects.requireNonNullElse(f.sayfa(),1), boyut=Objects.requireNonNullElse(f.boyut(),10);
        String alan=Objects.requireNonNullElse(f.sira(),"ad"), yon=Objects.requireNonNullElse(f.yon(),"asc");
        kontrol(sayfa>0 && Set.of(5,10,25,50,100).contains(boyut) && SIRA.containsKey(alan)
                && Set.of("asc","desc").contains(yon));
        if (f.no()!=null) {
            kontrol(f.no()>0);
            sql.append(" and id=:no");
            args.put("no",f.no());
        }
        if (dolu(f.ara())) {
            kontrol(f.ara().length()<=255);
            // strpos ile yüzde ve alt çizgi normal arama karakterleridir.
            sql.append("""
                 and strpos(lower(translate(concat_ws(' ',ad,eposta,'#'||id,sirket,kod),'Iİ','ıi')),
                     lower(translate(:ara,'Iİ','ıi')))>0
                """);
            args.put("ara",f.ara().strip());
        }
        if (dolu(f.kategori())) {
            kontrol(KATEGORI.containsKey(f.kategori()));
            sql.append(" and ").append(KATEGORI.get(f.kategori()));
        }
        if (dolu(f.durum())) {
            kontrol(Set.of("aktif","pasif","kilitli").contains(f.durum()));
            sql.append(" and ").append(KATEGORI.get(f.durum()));
        }
        if (dolu(f.sirket())) {
            kontrol(f.sirket().matches("LS-[0-9]{1,19}"));
            sql.append(" and kod=:sirket");
            args.put("sirket",f.sirket());
        }
        if (dolu(f.rol())) {
            kontrol(ROLLER.contains(f.rol()));
            sql.append(" and :rol=any(roller)");
            args.put("rol",f.rol());
        }
        if (dolu(f.departman())) {
            kontrol(f.departman().length()<=255);
            sql.append(" and departman=:departman");
            args.put("departman",f.departman());
        }
        if (dolu(f.abonelik())) {
            kontrol(f.abonelik().length()<=40);
            sql.append(" and abonelik=:abonelik");
            args.put("abonelik",f.abonelik());
        }
        if (dolu(f.aktivasyon())) {
            kontrol(Set.of("Tamamlandı","Bekliyor").contains(f.aktivasyon()));
            sql.append(" and aktivasyon=:aktivasyon");
            args.put("aktivasyon",f.aktivasyon());
        }
        kontrol(f.ilk()==null || f.son()==null || !f.son().isBefore(f.ilk()));
        if (f.ilk()!=null) {
            sql.append(" and kayit>=:ilk");
            args.put("ilk",f.ilk().atStartOfDay(BOLGE).toOffsetDateTime());
        }
        if (f.son()!=null) {
            kontrol(f.son().getYear()<=9999);
            sql.append(" and kayit<:son");
            args.put("son",f.son().plusDays(1).atStartOfDay(BOLGE).toOffsetDateTime());
        }
        if (f.giris()!=null) {
            sql.append(" and giris>=:giris");
            args.put("giris",f.giris().atStartOfDay(BOLGE).toOffsetDateTime());
        }
        return new Sorgu(sql.toString()," order by "+SIRA.get(alan)+" "+yon+" nulls last,id",args,sayfa,boyut);
    }

    private List<Satir> oku(Sorgu q,boolean dosya) {
        String sql=HESAPLAR+ALANLAR+q.kosul+q.siralama;
        if (!dosya) {
            q.args.put("limit",q.boyut);
            q.args.put("ofset",(q.sayfa-1L)*q.boyut);
            sql+=" limit :limit offset :ofset";
        }
        return db.query(sql,q.args,
            (r,i)->new Satir(r.getLong("id"),r.getString("ad"),r.getString("eposta"),r.getBoolean("aktif"),
                r.getString("departman"),r.getObject("kayit",OffsetDateTime.class),r.getObject("giris",OffsetDateTime.class),
                r.getBoolean("foto"),r.getString("sirket"),r.getString("kod"),r.getString("abonelik"),
                r.getString("paket"),r.getString("aktivasyon"),r.getBoolean("kilitli"),(String[])r.getArray("roller").getArray()));
    }

    public Map<String,Object> liste(OturumBilgisi o,Filtre f) {
        yetki(o);
        var q=sorgu(f);
        long toplam=db.queryForObject(HESAPLAR+"select count(*)"+q.kosul,q.args,Long.class);
        return Map.of("toplam",toplam,"sayfa",q.sayfa,"boyut",q.boyut,"kayitlar",oku(q,false));
    }

    Satir hesap(OturumBilgisi o,long id) {
        yetki(o);
        var args=parametre();
        args.put("id",id);
        return oku(new Sorgu(" from hesap where id=:id","",args,1,1),false)
            .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Foto foto(OturumBilgisi o,long id) {
        yetki(o);
        var args=parametre();
        args.put("id",id);
        return db.query("select k.profil_mime,k.profil_fotografi "+KAPSAM+
            " and k.id=:id and k.profil_mime in ('image/jpeg','image/png') and k.profil_fotografi is not null",
            args,(r,i)->new Foto(r.getString(1),r.getBytes(2))).stream().findFirst()
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Map<String,Object> istatistik(OturumBilgisi o,String sirket) {
        yetki(o);
        var args=parametre();
        var sonuc=new LinkedHashMap<String,Object>();
        sonuc.put("departmanlar",db.queryForList(HESAPLAR+
            "select distinct departman from hesap where trim(departman)<>'' order by departman",args,String.class));
        sonuc.put("abonelikler",db.queryForList(HESAPLAR+
            "select distinct abonelik from hesap where abonelik is not null order by abonelik",args,String.class));
        String kaynak=HESAPLAR+", secili as (select * from hesap";
        String denetim="""
            from merkezi_denetim d left join sirketler s on s.id=d.sirket
            left join platform_sirket_profili p on p.sirket_id=s.id
            where (d.sirket is null or (s.id is not null and not coalesce(p.teknik_kayit,false)
                and not (s.ad=:test and s.vergi_no=:vergi)))
            """;
        if (dolu(sirket)) {
            kontrol(sirket.matches("LS-[0-9]{1,19}"));
            args.put("kod",sirket);
            kaynak+=" where kod=:kod";
            denetim+=" and 'LS-'||d.sirket=:kod ";
        }
        kaynak+=") ";
        sonuc.put("kpi",db.queryForMap(kaynak+"""
            select count(*) toplam,count(*) filter(where aktif) aktif,count(*) filter(where not aktif) pasif,
                count(*) filter(where kilitli) kilitli,count(*) filter(where aktivasyon='Bekliyor') bekleyen,
                count(*) filter(where 'SIRKET_ADMIN'=any(roller)) yonetici,
                count(*) filter(where 'TEKNISYEN'=any(roller)) teknisyen,
                count(*) filter(where 'DENETCI'=any(roller)) denetci from secili
            """,args));
        var roller=new LinkedHashMap<String,Long>();
        db.queryForList(kaynak+"select rol,count(*) adet from secili cross join lateral unnest(roller) as t(rol) group by rol",args)
            .forEach(r->roller.put((String)r.get("rol"),((Number)r.get("adet")).longValue()));
        sonuc.put("roller",roller);
        sonuc.put("aylar",db.queryForList(kaynak+"""
            , aylar as (select date_trunc('month',now() at time zone 'Europe/Istanbul')-
                n*interval '1 month' ay from generate_series(0,5) n)
            select to_char(a.ay,'YYYY-MM') ay,count(s.id) kullanici from aylar a
            left join secili s on date_trunc('month',s.kayit at time zone 'Europe/Istanbul')=a.ay
            group by a.ay order by a.ay
            """,args));
        String olay="select d.no,d.zaman,d.islem,d.sonuc,d.onem,d.sirket,d.kullanici "+denetim;
        sonuc.put("uyarilar",db.queryForList(olay+
            " and d.kategori='Oturumlar' and d.onem in ('Yüksek','Kritik') order by d.zaman desc,d.no limit 5",args));
        sonuc.put("hareketler",db.queryForList(olay+
            " and d.kategori in ('Kullanıcılar','Rol ve yetki') order by d.zaman desc,d.no limit 5",args));
        return sonuc;
    }

    @Transactional(isolation=Isolation.REPEATABLE_READ)
    public byte[] rapor(OturumBilgisi o,Filtre f,String bicim) {
        yetki(o);
        ArizaAktarimi.tur(bicim);
        var liste=oku(sorgu(f),true);
        if (liste.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        byte[] dosya=aktarim.tablo(bicim,"Kullanıcı","Kullanıcılar",
            new String[]{"No","Ad soyad","E-posta","Şirket","Rol","Departman","Durum","Abonelik","Kayıt","Son giriş"},
            liste,h->new String[]{""+h.id,h.ad,h.eposta,Objects.toString(h.sirket,"—"),String.join(", ",h.roller),
                Objects.toString(h.departman,"—"),h.kilitli?"Kilitli":h.aktif?"Aktif":"Pasif",
                Objects.toString(h.abonelik,"—"),tarih(h.kayit),tarih(h.giris)});
        db.getJdbcTemplate().update("""
            insert into hesap_hareketleri(kullanici_id,sirket_id,islem)
            select id,sirket_id,? from kullanicilar where id=?
            ""","Kullanıcı listesi dışa aktarıldı ("+bicim+", "+liste.size()+" kayıt)",o.kullaniciId());
        return dosya;
    }

    private static String tarih(OffsetDateTime zaman) {
        return zaman==null?"—":zaman.atZoneSameInstant(BOLGE).toLocalDate().toString();
    }
}
