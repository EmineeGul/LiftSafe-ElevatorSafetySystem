package com.liftsafe.service;

import com.fasterxml.jackson.databind.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.http.HttpStatus.*;

@Service
public class PlatformAyarServisi {
    public record Ayar(String ad,String bolge,String tarih,String saat,boolean sirketAktif,int kullaniciSiniri,int asansorSiniri,
                       int minimum,Integer jwt,int deneme,int kilit,boolean ilkGiris,String rol,boolean tekRol,IslemPolitikasi ek) {}
    public record Kayit(long surum,OffsetDateTime guncelleme,Ayar ayar) {}
    public record Degisim(long surum,long yonetici,OffsetDateTime zaman,String gerekce,JsonNode eski,JsonNode yeni) {}
    public record Panel(Kayit kayit,long varsayilanSaniye,List<Degisim> gecmis,Ayar varsayilan) {}
    public static final Ayar TEMEL = new Ayar("LiftSafe","Europe/Istanbul","GG.AA.YYYY","24",true,0,0,
        12,null,0,0,false,"SECIM",false,IslemPolitikasi.TEMEL);
    private final JdbcTemplate db;
    private final ObjectMapper json;
    private final PasswordEncoder encoder;
    private final Duration sure;

    public PlatformAyarServisi(JdbcTemplate db,ObjectMapper json,PasswordEncoder encoder,
                               @Value("${liftsafe.jwt.sure}") Duration sure) {
        this.db=db;
        this.json=json;
        this.encoder=encoder;
        this.sure=sure;
    }

    private Kayit oku() {
        return db.queryForObject("select p.*,to_jsonb(p)->>'ek' as politikalar from platform_ayarlari p where id=1",(r,i) ->
            new Kayit(r.getLong("surum"),r.getObject("guncelleme",OffsetDateTime.class),
            new Ayar(r.getString("ad"),r.getString("bolge"),r.getString("tarih"),r.getString("saat"),
                r.getBoolean("sirket_aktif"),r.getInt("kullanici_siniri"),r.getInt("asansor_siniri"),r.getInt("minimum"),r.getObject("jwt",Integer.class),
                r.getInt("deneme"),r.getInt("kilit"),r.getBoolean("ilk_giris"),r.getString("rol"),r.getBoolean("tek_rol"),
                r.getString("politikalar")==null ? IslemPolitikasi.TEMEL :
                    politikalar(r.getString("politikalar")))));
    }

    private IslemPolitikasi politikalar(String veri) {
        com.fasterxml.jackson.databind.node.ObjectNode defaults=json.valueToTree(IslemPolitikasi.TEMEL);
        defaults.setAll((com.fasterxml.jackson.databind.node.ObjectNode)parse(veri));
        return json.convertValue(defaults,IslemPolitikasi.class);
    }

    public Ayar politika() {
        if (!Boolean.TRUE.equals(db.queryForObject("select to_regclass('platform_ayarlari') is not null",Boolean.class)))
            return TEMEL;
        return oku().ayar();
    }

    void kapasite(long sirket,boolean kullanici,int sinir) {
        if (sinir==0) return;
        db.queryForObject("select id from sirketler where id=? for update",Long.class,sirket);
        String sql=kullanici ? "select count(*) from kullanicilar where sirket_id=?"
            : "select count(*) from asansorler where sirket_id=?";
        if (db.queryForObject(sql,Long.class,sirket)>=sinir)
            throw new AsansorApiException(CONFLICT,"Şirket için platform kayıt sınırına ulaşıldı.");
    }

    private JsonNode parse(String text) {
        try { return json.readTree(text); }
        catch (java.io.IOException e) { throw new IllegalStateException("Ayar geçmişi okunamadı."); }
    }

    private void altyapiKontrolu() {
        if (!Boolean.TRUE.equals(db.queryForObject("""
            select exists(select 1 from pg_attribute where attrelid=to_regclass('platform_ayarlari')
                and attname='ek' and not attisdropped)
            """,Boolean.class))) throw new AsansorApiException(SERVICE_UNAVAILABLE,"Platform ayarları için V39 gerekli.");
    }

    @Transactional(readOnly=true)
    public Panel panel(OturumBilgisi o) {
        PlatformSirketServisi.yetki(o);
        altyapiKontrolu();
        var kayit=oku();
        var gecmis=db.query("""
            select * from platform_ayar_audit where surum<=? order by surum desc limit 30
            """,(r,i) -> new Degisim(r.getLong("surum"),r.getLong("yonetici"),r.getObject("zaman",OffsetDateTime.class),
                r.getString("gerekce"),parse(r.getString("eski")),parse(r.getString("yeni"))),kayit.surum());
        return new Panel(kayit,sure.toSeconds(),gecmis,TEMEL);
    }

    private static AsansorApiException hata(String mesaj) { return new AsansorApiException(BAD_REQUEST,mesaj); }
    private static AsansorApiException cakisma() {
        return new AsansorApiException(CONFLICT,"Ayarlar değişmiş. Güncel sürümü yeniden yükleyin.");
    }

    private void turKontrolu(JsonNode input,JsonNode schema) {
        if (input==null || !input.isObject()) throw hata("Ayarlar eksik.");

        if (schema.size()!=input.size()) throw hata("Yalnızca desteklenen alanları gönderin.");
        var fields=schema.fieldNames();
        while (fields.hasNext()) {
            String key=fields.next();
            var v=input.path(key);
            var expected=schema.get(key);
            if (expected.isObject()) {
                turKontrolu(v,expected);
                continue;
            }
            if (key.equals("jwt") && v.isNull()) continue;
            if (expected.isTextual() ? !v.isTextual() : expected.isBoolean() ? !v.isBoolean() :
                    !v.isIntegralNumber() || !v.canConvertToInt()) throw hata("Eksik alan veya geçersiz veri tipi.");
        }
    }

    private Ayar kontrol(JsonNode input) {
        turKontrolu(input,json.valueToTree(TEMEL));
        Ayar a=json.convertValue(input,Ayar.class);
        a.ek().dogrula();
        if (!a.ad().matches("[\\p{L}][\\p{L}\\p{N} .&-]{1,59}") || !a.ad().equals(a.ad().strip())
                || a.ad().matches("(?i).*(bearer|password|parola|secret|token|eyJ[\\w-]+\\.).*"))
            throw hata("Platform adı 2–60 karakter olmalı ve yalnızca kurum adını içermelidir.");
        if (!Set.of("Europe/Istanbul","UTC").contains(a.bolge()) || !Set.of("24","12").contains(a.saat())
            || !Set.of("GG.AA.YYYY","YYYY-AA-GG").contains(a.tarih())) throw hata("Geçersiz tarih veya saat tercihi.");
        if (a.kullaniciSiniri()<0 || a.kullaniciSiniri()>1000000 || a.asansorSiniri()<0 || a.asansorSiniri()>1000000)
            throw hata("Kayıt sınırları 0–1.000.000 arasında olmalıdır.");
        if (a.minimum()<12 || a.minimum()>20) throw hata("Parola alt sınırı 12–20 karakter olmalıdır.");
        if (a.jwt()!=null && (a.jwt()<5 || a.jwt()>120)) throw hata("JWT süresi 5–120 dakika olmalıdır.");
        if (!(a.deneme()==0 && a.kilit()==0 || a.deneme()>=3 && a.deneme()<=10 && a.kilit()>=1 && a.kilit()<=60))
            throw hata("Kilit için 3–10 deneme ve 1–60 dakika girin. Kapatmak için ikisini de 0 yapın.");
        if (!Set.of("SECIM","TEKNISYEN","DENETCI").contains(a.rol())) throw hata("Varsayılan rol geçersiz.");
        return a;
    }

    @Transactional(readOnly=true)
    public Ayar dogrula(OturumBilgisi o,long surum,JsonNode input) {
        PlatformSirketServisi.yetki(o);
        altyapiKontrolu();
        if (oku().surum()!=surum) throw cakisma();
        return kontrol(input);
    }

    // Aynı hesabın eşzamanlı giriş denemeleri tek satır üzerinde sıralanır.
    boolean kilitli(long id,String kapsam) {
        db.update("""
            insert into platform_giris_sayaci(kullanici_id,kapsam) values (?,?) on conflict do nothing
            """,id,kapsam);
        return Boolean.TRUE.equals(db.queryForObject("""
            select coalesce(bitis>clock_timestamp(),false) from platform_giris_sayaci
            where kullanici_id=? and kapsam=? for update
            """,Boolean.class,id,kapsam));
    }

    void deneme(long id,String kapsam,boolean basarili,int sinir,int dakika) {
        if (basarili) {
            db.update("delete from platform_giris_sayaci where kullanici_id=? and kapsam=?",id,kapsam);
        } else {
            db.update("""
                update platform_giris_sayaci set adet=case when adet+1>=? then 0 else adet+1 end,
                    bitis=case when adet+1>=? then clock_timestamp()+make_interval(mins=>?) else null end
                where kullanici_id=? and kapsam=?
                """,sinir,sinir,dakika,id,kapsam);
        }
    }

    private com.fasterxml.jackson.databind.node.ObjectNode duzlestir(Ayar ayar) {
        com.fasterxml.jackson.databind.node.ObjectNode veri=json.valueToTree(ayar);
        veri.setAll((com.fasterxml.jackson.databind.node.ObjectNode)veri.remove("ek"));
        return veri;
    }

    static class Ret extends AsansorApiException {
        Ret() { super(FORBIDDEN,"Yönetici doğrulanamadı veya deneme sınırı aşıldı."); }
    }

    void yenidenDogrula(OturumBilgisi o,String parola) {
        PlatformSirketServisi.yetki(o);
        long id=o.kullaniciId();
        if (parola==null || parola.isBlank() || parola.getBytes(StandardCharsets.UTF_8).length>72 || kilitli(id,"AYAR")) throw new Ret();
        var hashes=db.queryForList("""
            select k.parola from kullanicilar k where k.id=? and k.aktif and not k.parola_degistirilmeli
            and exists (select 1 from kullanici_rolleri kr join roller r on r.id=kr.rol_id
                where kr.kullanici_id=k.id and r.ad='SUPER_ADMIN') for share
            """,String.class,id);
        boolean ok=hashes.size()==1 && encoder.matches(parola,hashes.get(0));
        deneme(id,"AYAR",ok,5,15);
        if (!ok) throw new Ret();
    }

    @Transactional(noRollbackFor=Ret.class)
    public Panel kaydet(OturumBilgisi o,long surum,JsonNode input,String gerekce,String parola) {
        PlatformSirketServisi.yetki(o);
        altyapiKontrolu();
        var old=oku();
        if (old.surum()!=surum) throw cakisma();
        Ayar a=kontrol(input);
        if (a.equals(old.ayar())) throw hata("Değişiklik bulunamadı.");
        if (gerekce==null || !Set.of("Platform düzenlemesi","Güvenlik iyileştirmesi","Operasyon gereksinimi","Uyumluluk").contains(gerekce))
            throw hata("Değişiklik gerekçesi seçin.");
        long id=o.kullaniciId();
        yenidenDogrula(o,parola);
        int changed=db.update("""
            update platform_ayarlari set ad=?,bolge=?,tarih=?,saat=?,sirket_aktif=?,kullanici_siniri=?,asansor_siniri=?,minimum=?,jwt=?,
                deneme=?,kilit=?,ilk_giris=?,rol=?,tek_rol=?,ek=?::jsonb,surum=surum+1,guncelleme=clock_timestamp()
            where id=1 and surum=?
            """,a.ad(),a.bolge(),a.tarih(),a.saat(),a.sirketAktif(),a.kullaniciSiniri(),a.asansorSiniri(),a.minimum(),a.jwt(),a.deneme(),a.kilit(),
            a.ilkGiris(),a.rol(),a.tekRol(),json.valueToTree(a.ek()).toString(),surum);
        if (changed!=1) throw cakisma();
        var before=duzlestir(old.ayar());
        var after=duzlestir(a);
        var previous=json.createObjectNode();
        var next=json.createObjectNode();
        after.properties().forEach(entry -> {
            String key=entry.getKey();
            if (!entry.getValue().equals(before.get(key))) {
                previous.set(key,before.get(key));
                next.set(key,entry.getValue());
            }
        });
        db.update("""
            insert into platform_ayar_audit(surum,yonetici,zaman,gerekce,eski,yeni)
            select surum,?,guncelleme,?,?::jsonb,?::jsonb from platform_ayarlari where id=1
            """,id,gerekce,previous.toString(),next.toString());
        return panel(o);
    }
}
