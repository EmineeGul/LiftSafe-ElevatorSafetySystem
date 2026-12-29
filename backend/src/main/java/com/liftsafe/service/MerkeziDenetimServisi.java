package com.liftsafe.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.OturumBilgisi;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.*;

@Service
@Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ, timeout=20)
public class MerkeziDenetimServisi {
    private static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");
    private static final String KAPSAM = """
         from merkezi_denetim d
         left join sirketler s on s.id=d.sirket
         left join platform_sirket_profili p on p.sirket_id=s.id
         where (d.sirket is null or (s.id is not null and not coalesce(p.teknik_kayit,false)
             and not (s.ad=:test and s.vergi_no=:vergi)))
        """;
    private static final String ALANLAR = """
        d.no,d.zaman,d.kullanici,d.sirket,d.kategori,d.islem,d.sonuc,d.onem,d.tur,d.modul,d.kaynak
        """;
    private static final Map<String,List<String>> SECENEK = Map.of(
        "kategori",List.of("Şirketler","Kullanıcılar","Oturumlar","Rol ve yetki","Teknik operasyon","Abonelik","Finans","Sistem"),
        "sonuc",List.of("Başarılı","Başarısız","Engellendi","İptal edildi"),
        "onem",List.of("Normal","Yüksek","Kritik"),
        "tur",List.of("Sistem","Kullanıcı"),
        "kaynak",List.of("AYR","SRK","DRM","PKT","YNT","ABN","HSP","ASN","BKM","ARZ",
                "MDH","KRR","GDN","UYG","KNT","ROL","GUV","PLN","SLM","RPR","KUL"));
    private static final Map<String,String> SIRA = Map.of("zaman","d.zaman","islem","d.islem",
        "sonuc","d.sonuc","sirket","d.sirket","kullanici","d.kullanici","kategori","d.kategori",
        "onem","case d.onem when 'Kritik' then 3 when 'Yüksek' then 2 else 1 end");
    private final NamedParameterJdbcTemplate db;
    private final ObjectMapper json;

    private final ArizaAktarimi aktarim;

    public MerkeziDenetimServisi(NamedParameterJdbcTemplate db,ObjectMapper json,ArizaAktarimi aktarim) {
        this.aktarim=aktarim;
        this.db=db;
        this.json=json;
    }

    public record Filtre(LocalDate ilk,LocalDate son,String ara,Long sirket,Long kullanici,
        String kategori,String sonuc,String onem,String tur,String kaynak,String sira,String yon,Integer sayfa,Integer boyut) {}

    private static Map<String,Object> kapsam() {
        return new HashMap<>(Map.of("test",TEST_SIRKETI,"vergi",TEST_VERGI_NO));
    }
    private static void gerekli(boolean uygun) {
        if (!uygun) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Geçersiz denetim filtresi");
    }

    private record Sorgu(Map<String,Object> args,String kosul,String secili,String simdi,String siralama) {}
    private Sorgu sorgu(Filtre f) {
        var son=Objects.requireNonNullElse(f.son(),LocalDate.now(BOLGE));
        gerekli(son.getYear()>=2000 && !son.isAfter(LocalDate.now(BOLGE)));
        var ilk=Objects.requireNonNullElseGet(f.ilk(),()->son.minusDays(13));
        long gun=ChronoUnit.DAYS.between(ilk,son)+1;
        int sayfa=Objects.requireNonNullElse(f.sayfa(),1), boyut=Objects.requireNonNullElse(f.boyut(),10);
        String sira=SIRA.get(Objects.requireNonNullElse(f.sira(),"zaman"));
        String yon=Objects.requireNonNullElse(f.yon(),"desc");
        gerekli(gun>0 && gun<=93 && sayfa>=1 && List.of(10,25,50,100).contains(boyut)
                && (long)(sayfa-1)*boyut<=100000 && sira!=null && List.of("asc","desc").contains(yon));
        var args=kapsam();
        args.put("ilk",ilk.atStartOfDay(BOLGE).toOffsetDateTime());
        args.put("son",son.plusDays(1).atStartOfDay(BOLGE).toOffsetDateTime());
        args.put("once",ilk.minusDays(gun).atStartOfDay(BOLGE).toOffsetDateTime());
        args.put("boyut",boyut);
        args.put("atla",(sayfa-1)*boyut);
        args.put("kategori",f.kategori());
        args.put("sonuc",f.sonuc());
        args.put("onem",f.onem());
        args.put("tur",f.tur());
        args.put("kaynak",f.kaynak());
        args.put("sirket",f.sirket());
        args.put("kullanici",f.kullanici());
        String kosul=KAPSAM+" and d.zaman<:son";
        for (String k:List.of("sirket","kullanici","sonuc","onem","tur","kaynak","kategori")) {
            Object v=args.get(k);
            if (v==null) continue;
            gerekli(v instanceof Long id ? id>0 : SECENEK.get(k).contains(v));
            if (!k.equals("kategori")) kosul+=" and d."+k+"=:"+k;
        }
        if (f.ara()!=null && !f.ara().isBlank()) {
            gerekli(f.ara().length()<=80 && f.ara().matches("[\\p{L}\\p{N} .#_/-]+"));
            args.put("ara",f.ara().strip());
            kosul+="""
                 and strpos(lower(concat_ws(' ',d.no,d.islem,d.modul,d.referans,d.korelasyon,
                   'LS-'||d.sirket,'#'||d.kullanici)),lower(:ara))>0
                """;
        }
        String secili=f.kategori()==null ? "" : " and d.kategori=:kategori";
        String simdi=kosul+" and d.zaman>=:ilk";
        return new Sorgu(args,kosul,secili,simdi," order by "+sira+" "+yon+" nulls last,d.no desc");
    }

    private boolean hazir() {
        return Boolean.TRUE.equals(db.getJdbcTemplate().queryForObject(
            "select to_regclass('denetim_kontrol') is not null",Boolean.class));
    }

    public Map<String,Object> liste(OturumBilgisi o, Filtre f) {
        PlatformSirketServisi.yetki(o);
        var q=sorgu(f);
        var args=q.args();
        String simdi=q.simdi(),kosul=q.kosul(),secili=q.secili();
        var veri=new LinkedHashMap<String,Object>();
        veri.put("sekmeler",db.queryForList("select d.kategori,count(*) adet "+simdi+" group by d.kategori",args));
        veri.put("ozet",db.queryForList("""
            select d.zaman>=:ilk as guncel,to_char(d.zaman at time zone 'Europe/Istanbul','YYYY-MM-DD') as gun,
                d.kategori,d.sonuc,d.tur,d.onem,d.islem='Başarısız giriş' girishatasi,count(*) adet
            """+kosul+" and d.zaman>=:once"+secili+" group by 1,2,3,4,5,6,7",args));
        veri.put("aktif",db.queryForList("""
            select d.zaman>=:ilk guncel,count(distinct d.kullanici) adet
            """+kosul+" and d.zaman>=:once and d.tur='Kullanıcı'"+secili+" group by 1",args));
        veri.put("satirlar",db.queryForList("select "+ALANLAR+simdi+secili+
            q.siralama()+" limit :boyut offset :atla",args));
        veri.put("sirketler",db.queryForList("""
            select d.sirket,count(*) adet,count(*) filter(where d.onem='Kritik') kritik,
              count(distinct d.kullanici) filter(where d.tur='Kullanıcı') aktif,
              count(distinct cast(d.zaman at time zone 'Europe/Istanbul' as date)) gun,
              count(*) filter(where d.sonuc='Başarısız') hata,max(d.zaman) son
            """+simdi+secili+" and d.sirket is not null group by d.sirket order by adet desc,d.sirket limit 10",args));
        veri.put("sonIslemler",db.queryForList("""
            select * from (select
            """+ALANLAR+",row_number() over(partition by d.kategori order by d.zaman desc,d.no desc) as rn "
            +simdi+secili+") x where rn<=5 order by zaman desc,no desc",args));
        veri.put("kritik",db.queryForList("select "+ALANLAR+simdi+secili+
            " and d.onem='Kritik' order by d.zaman desc,d.no desc limit 8",args));
        boolean hazir=hazir();
        String kapsam=hazir ? KAPSAM.replace("merkezi_denetim","denetim_kontrol") : KAPSAM;
        if (f.sirket()!=null) kapsam+=" and d.sirket=:sirket";
        var durum=db.queryForMap("select count(d.zaman) toplam,min(d.zaman) ilk,max(d.zaman) son"
            +(hazir ? ",count(*) filter(where d.hata) sorun" : "")+kapsam,args);
        if (hazir) durum.put("kontrol",Instant.now());
        durum.put("hazir",hazir);
        durum.put("saklama","Süre sınırı tanımlı değil");
        durum.put("arsiv","Otomatik arşivleme yok");
        veri.put("durum",durum);
        return veri;
    }

    public Map<String,Object> detay(OturumBilgisi o,String no) {
        PlatformSirketServisi.yetki(o);
        gerekli(no.matches("[A-Z]{3}-[0-9]{1,19}") && SECENEK.get("kaynak").contains(no.substring(0,3)));
        var args=kapsam();
        try { args.put("id",Long.parseLong(no.substring(4))); }
        catch (NumberFormatException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST); }
        args.put("kaynak",no.substring(0,3));
        var satir=db.queryForList("select "+ALANLAR+"""
            ,d.referans,d.korelasyon,d.gerekce,cast(d.eski as text) eski,cast(d.yeni as text) yeni,
            (select string_agg(r.ad,', ' order by r.ad) from kullanicilar k
             join kullanici_rolleri kr on kr.kullanici_id=k.id join roller r on r.id=kr.rol_id
             where k.id=d.kullanici and (k.sirket_id is null or k.sirket_id=d.sirket)
             and r.ad in ('SUPER_ADMIN','SIRKET_ADMIN','TEKNISYEN','DENETCI')) rol
            """+KAPSAM+" and d.kaynak=:kaynak and d.id=:id",args).stream().findFirst()
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        for (String k:List.of("eski","yeni")) {
            try { var temiz=json.createObjectNode();
                // V40/V41 sayısal ve mantıksal ayarları izin listesiyle seçer.
                json.readTree(Objects.toString(satir.get(k),"{}")).fields().forEachRemaining(e->{
                    var v=e.getValue();
                    String ad=e.getKey();
                    if (v.isBoolean() || v.isNumber()
                        || ad.equals("rol") && v.asText().matches("(SUPER_ADMIN|SIRKET_ADMIN|TEKNISYEN|DENETCI|Diğer)(, (SIRKET_ADMIN|TEKNISYEN|DENETCI))*")
                        || ad.equals("durum") && v.asText().matches("(Aktif|Deneme|Pasif|Askıya alındı|AKTIF|PASIF|DENEME|ASKIDA|IPTAL|PLANLANDI|DEVAM_EDIYOR|TAMAMLANDI|IPTAL_EDILDI|MUDAHALE_BEKLIYOR|MUDAHALE_EDILIYOR|COZUMLENDI|BEKLIYOR|ONAY|RET|TALEP|ISLEM|TAMAM|DOGRULANDI|REDDEDILDI|COZULDU|BASARISIZ|UYGUN|UYGUNSUZ|UYGUN_DEGIL|KOSULLU|KRITIK|YENIDEN_DENETIM)( · (UYGUN|UYGUNSUZ|KOSULLU|UYGUN_DEGIL|KRITIK|YENIDEN_DENETIM|Sonuç gizli))?"))
                        temiz.set(ad,v);
                    else temiz.put(ad,"***");
                });
                satir.put(k,temiz); }
            catch (com.fasterxml.jackson.core.JsonProcessingException e) { throw new IllegalStateException(); }
        }
        return satir;
    }

    @Transactional(isolation=Isolation.READ_COMMITTED,timeout=45)
    public byte[] rapor(OturumBilgisi o,Filtre f,String bicim,UUID istek) {
        PlatformSirketServisi.yetki(o);
        ArizaAktarimi.tur(bicim);
        var q=sorgu(f);
        if (!hazir()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        var a=q.args();
        var rows=db.queryForList("select "+ALANLAR+q.simdi()+q.secili()+q.siralama()+" limit 1001",a);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if (rows.size()>1000) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
        a.put("istek",istek);
        a.put("yonetici",o.kullaniciId());
        a.put("bicim",bicim);
        a.put("adet",rows.size());
        var kayit=db.queryForList("""
            insert into denetim_raporu(istek,kullanici,sirket,bicim,adet)
            values(:istek,:yonetici,:sirket,:bicim,:adet) on conflict(istek) do nothing
            returning id,zaman
            """,a);
        if (kayit.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT);
        var r=kayit.get(0);
        var filtre=new StringJoiner(" / ");
        filtre.add(((OffsetDateTime)a.get("ilk")).toLocalDate()+" - "+
            ((OffsetDateTime)a.get("son")).toLocalDate().minusDays(1));
        for (String k:List.of("sirket","kullanici","kategori","sonuc","onem","tur","kaynak","ara"))
            if (a.get(k)!=null) filtre.add(k+"="+(k.equals("ara")?"***":a.get(k)));
        filtre.add(Objects.requireNonNullElse(f.sira(),"zaman")+" "+Objects.requireNonNullElse(f.yon(),"desc"));
        return aktarim.tablo(bicim,"Denetim","Denetim",
            new String[]{"Rapor","Oluşturma (İstanbul)","Yönetici","Filtreler","Toplam","Kayıt","Zaman (İstanbul)",
                "Şirket","Kullanıcı","Tür","Kategori","Modül","İşlem","Sonuç","Önem"},rows,
            x->new String[]{"RPR-"+r.get("id"),zaman(r),"#"+o.kullaniciId(),filtre.toString(),""+rows.size(),
                ""+x.get("no"),zaman(x),x.get("sirket")==null?"—":"LS-"+x.get("sirket"),
                x.get("kullanici")==null?"—":"#"+x.get("kullanici"),""+x.get("tur"),""+x.get("kategori"),
                ""+x.get("modul"),""+x.get("islem"),""+x.get("sonuc"),""+x.get("onem")});
    }

    private static String zaman(Map<String,Object> row) {
        return ((java.sql.Timestamp)row.get("zaman")).toInstant().atZone(BOLGE).toLocalDateTime().toString();
    }
}
