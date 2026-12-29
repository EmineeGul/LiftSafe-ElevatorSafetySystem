package com.liftsafe.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.*;
import static com.liftsafe.service.PlatformSirketServisi.yetki;
import static org.springframework.http.HttpStatus.*;

@Service
public class PlatformHesapServisi {
    private final JdbcTemplate db;
    private final KullaniciEklemeServisi ekleme;
    private final KullaniciYonetimiRepository repo;
    private final PlatformAyarServisi ayarlar;
    private final Set<Long> izinli;

    public PlatformHesapServisi(JdbcTemplate db,KullaniciEklemeServisi ekleme,KullaniciYonetimiRepository repo,
            PlatformAyarServisi ayarlar,@Value("${LIFTSAFE_SUPER_ADMIN_CREATORS:}") String izin) {
        this.db=db;
        this.ekleme=ekleme;
        this.repo=repo;
        this.ayarlar=ayarlar;
        izinli=new HashSet<>();
        for (String no:izin.split(",")) if (!no.isBlank()) izinli.add(Long.valueOf(no.strip()));
    }

    public enum Tur { SIRKET, PLATFORM }
    public record Aday(@NotNull Tur tur,@Positive Long sirket,@NotBlank @Size(max=100) String ad,
                       @NotBlank @Size(max=100) String soyad) {}
    public record Kayit(@NotNull Tur tur,@Positive Long sirket,@NotNull @Valid Yeni hesap,
                        @Size(max=800) String notMetni,
                        @JsonProperty(access=JsonProperty.Access.WRITE_ONLY) String dogrulama) {
        @Override public String toString() { return "Platform kullanıcı kaydı"; }
    }

    boolean izinli(long id) { return izinli.contains(id); }

    public Map<String,Object> form(OturumBilgisi o) {
        yetki(o);
        var a=ayarlar.politika();
        return Map.of("platform",izinli.contains(o.kullaniciId()),"tekRol",a.tekRol(),"minimum",a.minimum(),
            "sinir",a.kullaniciSiniri(),"uzmanliklar",KullaniciEklemeServisi.UZMANLIKLAR,
            "kapali",a.ek().kapaliBildirimler(),"hazir",hazir());
    }

    private boolean hazir() {
        return Boolean.TRUE.equals(db.queryForObject("select to_regclass('platform_kullanici_kaydi') is not null",Boolean.class));
    }

    public Map<String,String> onizleme(OturumBilgisi o,Aday aday) {
        yetki(o);
        String firma;
        if (aday.tur()==Tur.PLATFORM) {
            if (aday.sirket()!=null || !izinli.contains(o.kullaniciId()))
                throw new AsansorApiException(FORBIDDEN,"Ek yetki gerekli.");
            firma="LiftSafe";
        } else {
            gerekli(aday.sirket()!=null,"Şirket seçin.");
            firma=db.queryForList("""
                select s.ad from sirketler s join platform_sirket_profili p on p.sirket_id=s.id
                where s.id=? and s.aktif and not p.teknik_kayit and not (s.ad=? and s.vergi_no=?)
                """,String.class,aday.sirket(),TEST_SIRKETI,TEST_VERGI_NO).stream().findFirst()
                .orElseThrow(()->new AsansorApiException(NOT_FOUND,"Şirket bulunamadı."));
        }
        String kok=KullaniciEklemeServisi.epostaKoku(aday.ad(),aday.soyad(),firma);
        for (int i=1;i<=1000;i++) {
            String adres=KullaniciEklemeServisi.adres(kok,i);
            if (!repo.dolu(adres)) return Map.of("eposta",adres);
        }
        throw new AsansorApiException(CONFLICT,"Benzersiz adres üretilemedi.");
    }

    private static void gerekli(boolean uygun,String mesaj) {
        if (!uygun) throw new AsansorApiException(BAD_REQUEST,mesaj);
    }

    private String sirket(OturumBilgisi o,long id,int sinir) {
        if (o.sirket()!=null && Objects.equals(o.sirket().id(),id))
            throw new AsansorApiException(FORBIDDEN,"Kendi şirketiniz için bu işlem kullanılamaz.");
        // Şirket kilidinden sonra kapasiteyi ayrı sorguyla yeniden oku.
        var ad=db.queryForList("""
            select ad from sirketler where id=? and aktif and not (ad=? and vergi_no=?) for update
            """,String.class,id,TEST_SIRKETI,TEST_VERGI_NO);
        gerekli(!ad.isEmpty(),"Aktif bir şirket seçin.");
        var profil=db.queryForList("""
            select coalesce(kullanici_limiti,0) from platform_sirket_profili
            where sirket_id=? and not teknik_kayit and abonelik_durumu in ('AKTIF','DENEME')
              and (abonelik_bitisi is null or abonelik_bitisi >= (now() at time zone 'Europe/Istanbul')::date)
            for update
            """,Integer.class,id);
        gerekli(!profil.isEmpty(),"Geçerli aktif veya deneme aboneliği gerekli.");
        int kota=profil.get(0);
        if (kota>0 && db.queryForObject("""
            select count(*) from kullanicilar k where k.sirket_id=? and not exists
              (select 1 from kullanici_rolleri kr join roller r on r.id=kr.rol_id
               where kr.kullanici_id=k.id and r.ad='SUPER_ADMIN')
            """,Long.class,id)>=kota) throw new AsansorApiException(CONFLICT,"Kullanıcı kotası dolu.");
        ayarlar.kapasite(id,true,sinir);
        return ad.get(0);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED,noRollbackFor=PlatformAyarServisi.Ret.class)
    public Olusturulan olustur(OturumBilgisi o,Kayit q,MultipartFile foto,List<MultipartFile> belgeler) {
        yetki(o);
        if (!hazir()) throw new AsansorApiException(SERVICE_UNAVAILABLE,"Merkezi kayıt için V43 gerekli.");
        long yapan=o.kullaniciId();
        var y=q.hesap();
        var b=y.bilgiler();
        boolean platform=q.tur()==Tur.PLATFORM;
        var a=ayarlar.politika();
        if (platform) {
            if (!izinli.contains(yapan)) throw new AsansorApiException(FORBIDDEN,"Ek oluşturma yetkisi gerekli.");
            gerekli(q.sirket()==null && b.roller().equals(Set.of("SUPER_ADMIN")) && b.teknik()==null,
                    "Platform hesabının şirketi veya ek rolü olamaz.");
            ayarlar.yenidenDogrula(o,q.dogrulama());
            gerekli(!q.dogrulama().equals(y.parola()),"Geçici parola farklı olmalıdır.");
        } else {
            gerekli(q.sirket()!=null && !b.roller().isEmpty() && KullaniciYonetimiServisi.ROLLER.containsAll(b.roller())
                && (!a.tekRol() || b.roller().size()==1),"Şirket ve rol seçimini kontrol edin.");
        }
        gerekli(!Boolean.FALSE.equals(y.aktif()) && !Boolean.FALSE.equals(y.parolaDegistirilmeli())
            && Objects.equals(y.parola(),y.parolaTekrari()),"İlk giriş değişikliği zorunludur. Parolaları kontrol edin.");
        gerekli(b.aciklama()==null,"Dahili not alanını kullanın.");
        gerekli(q.notMetni()==null || (!q.notMetni().contains(Objects.toString(y.parola(),""))
            && (!platform || !q.notMetni().contains(q.dogrulama()))
            && !q.notMetni().matches("(?is).*(bearer |parola|password|jwt|eyJ[\\w-]+\\.).*")),
            "Not alanında kimlik bilgisi kullanmayın.");
        // Aynı yönetici ve istek kimliğinin eşzamanlı tekrarını tekilleştir.
        db.queryForObject("select pg_advisory_xact_lock(hashtextextended(?,0))",Object.class,yapan+":"+y.istekId());
        var onceki=db.query("""
            select k.id,k.sirket_id,k.eposta from platform_kullanici_kaydi p join kullanicilar k on k.id=p.hedef
            where p.yapan=? and p.istek=?
            """,(r,i)->{
                if (!Objects.equals(q.sirket(),r.getObject(2,Long.class)))
                    throw new AsansorApiException(CONFLICT,"İstek başka bir kapsamda kullanılmış.");
                return new Olusturulan(r.getLong(1),r.getString(3));
            },yapan,y.istekId());
        if (!onceki.isEmpty()) return onceki.get(0);
        var meta=y.belgeler()==null?List.<Belge>of():y.belgeler();
        gerekli(meta.size()==belgeler.size() && meta.size()<=5 && (meta.isEmpty() || b.teknik()!=null),
                "Teknik belge bilgilerini kontrol edin.");
        var resim=foto==null ? null : ekleme.oku(foto,true);
        var dosyalar=belgeler.stream().map(d->ekleme.oku(d,false)).toList();
        for (int i=0;i<dosyalar.size();i++) {
            gerekli(Set.of("image/png","image/jpeg","application/pdf").contains(dosyalar.get(i).mime()),"Belge biçimi geçersiz.");
            for (int j=0;j<i;j++) gerekli(!Arrays.equals(dosyalar.get(i).veri(),dosyalar.get(j).veri()),"Mükerrer belge.");
        }
        String ozet=ekleme.geciciOzet(y.parola());
        String kok=platform ? KullaniciEklemeServisi.epostaKoku(b.ad(),b.soyad(),"LiftSafe")
                : ekleme.kok(b,sirket(o,q.sirket(),a.kullaniciSiniri()));
        var yeni=ekleme.bildirimleriSinirla(new Yeni(y.istekId(),b,y.bildirim(),meta,null,null,true,true),a.ek());
        for (int i=1;i<=1000;i++) {
            String adres=KullaniciEklemeServisi.adres(kok,i);
            var eklenen=repo.hesapEkle(q.sirket(),yapan,yeni,adres,ozet,
                resim==null?null:resim.veri(),resim==null?null:resim.mime());
            if (eklenen.isEmpty()) {
                if (!repo.dolu(adres)) throw new AsansorApiException(CONFLICT,"Kayıt isteği çakıştı.");
                continue;
            }
            long id=eklenen.get();
            int adet=platform ? db.update("""
                insert into kullanici_rolleri(kullanici_id,rol_id) select ?,id from roller where ad='SUPER_ADMIN'
                """,id) : repo.rolAta(id,b.roller());
            gerekli(adet==b.roller().size(),"Rol atanamadı.");
            if (b.teknik()!=null) repo.teknikEkle(q.sirket(),id,b.teknik());
            for (int j=0;j<meta.size();j++) {
                var d=dosyalar.get(j);
                repo.belgeEkle(q.sirket(),id,meta.get(j),d.ad(),d.mime(),d.veri());
            }
            db.update("insert into platform_kullanici_kaydi(yapan,istek,hedef,yonetici_notu) values (?,?,?,?)",
                    yapan,y.istekId(),id,q.notMetni());
            db.update("""
                insert into hesap_hareketleri(kullanici_id,sirket_id,islem)
                select id,sirket_id,? from kullanicilar where id=?
                ""","Kullanıcı oluşturuldu #"+id,yapan);
            // V41 rol tetikleyicisi kaydeden_id ile hedef hesabı aynı olaya bağlar.
            return new Olusturulan(id,adres);
        }
        throw new AsansorApiException(CONFLICT,"Benzersiz adres üretilemedi.");
    }
}
