package com.liftsafe.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import static org.springframework.http.HttpStatus.*;

@Service
public class PlatformHesapYonetimi {
    public enum Eylem { DUZENLE, ETKINLESTIR, PASIFLESTIR, KILIT_AC, PAROLA, OTURUM }
    public record Onay(@NotNull Eylem islem,@NotNull Long surum,@NotBlank String gerekce,
            @JsonProperty(access=JsonProperty.Access.WRITE_ONLY) String dogrulama,
            @JsonProperty(access=JsonProperty.Access.WRITE_ONLY) String gecici) {
        @Override public String toString() { return "Onay"; }
    }
    public record Duzenleme(@Valid @NotNull Onay onay,@NotBlank @Email @Size(max=254) String eposta,
            @Valid @NotNull Bilgiler bilgiler,@NotNull Bildirim bildirim,
            @NotNull @Size(max=5) List<@Valid @NotNull Belge> belgeler) {
        @Override public String toString() { return "Duzenleme"; }
    }
    private final JdbcTemplate db;
    private final PlatformAyarServisi ayar;
    private final PlatformHesapServisi hesap;
    private final PlatformKullaniciServisi kullanici;
    private final KullaniciEklemeServisi ekleme;
    private final KullaniciYonetimiRepository repo;
    private final TransactionTemplate islem;

    public PlatformHesapYonetimi(JdbcTemplate db,PlatformAyarServisi ayar,PlatformHesapServisi hesap,
            PlatformKullaniciServisi kullanici,KullaniciEklemeServisi ekleme,
            KullaniciYonetimiRepository repo,TransactionTemplate islem) {
        this.db=db; this.ayar=ayar; this.hesap=hesap; this.kullanici=kullanici;
        this.ekleme=ekleme; this.repo=repo; this.islem=islem;
    }

    private static void kontrol(boolean uygun,String mesaj) {
        if (!uygun) throw new AsansorApiException(CONFLICT,mesaj);
    }

    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Map<String,Object> form(OturumBilgisi o,long id) {
        PlatformSirketServisi.yetki(o);
        var h=kullanici.hesap(o,id);
        kontrol(!Arrays.asList(h.roller()).contains("SUPER_ADMIN") || id==o.kullaniciId()
                || hesap.izinli(o.kullaniciId()),"Ek yönetim yetkisi gerekli.");
        var veri=db.queryForMap("""
            select k.ad isim,k.soyad,k.eposta,k.telefon,k.dogum_tarihi dogum,k.departman,k.unvan,
              k.calisma_bolgesi bolge,k.ise_baslama_tarihi tarih,k.yaklasan_bakim "yaklasanBakim",
              k.geciken_bakim "gecikenBakim",k.yeni_ariza "yeniAriza",k.denetim,k.uygunluk,k.sistem,
              array_to_string(t.uzmanliklar,',') alan,t.deneyim_yil deneyim,t.yeterlilik,
              t.sertifika_no belge,t.sertifika_gecerlilik gecerli,to_jsonb(k)->>'yonetim_surumu' surum
            from kullanicilar k left join teknik_personel_bilgileri t
            on t.kullanici_id=k.id and t.sirket_id=k.sirket_id where k.id=?
            """,id);
        Long firma=firma(id);
        var belgeler=firma==null?List.of():repo.belgeler(firma,id).stream()
            .map(b->Map.of("id",b.id(),"tur",b.tur())).toList();
        return Map.of("hesap",h,"veri",veri,"ayar",hesap.form(o),"belgeler",belgeler);
    }

    private Long firma(long id) {
        return db.queryForObject("select sirket_id from kullanicilar where id=?",Long.class,id);
    }

    // Denetim kaydına yalnızca izinli durum alanları girer.
    private String durum(long id) {
        return db.queryForObject("""
            select jsonb_build_object('aktif',aktif,'zorunlu',parola_degistirilmeli,
              'kilitli',exists(select 1 from platform_giris_sayaci where kullanici_id=k.id
                and kapsam='GIRIS' and bitis>now()),'surum',yonetim_surumu,
              'rol',(select string_agg(r.ad,', ' order by r.ad) from kullanici_rolleri kr
                join roller r on r.id=kr.rol_id where kr.kullanici_id=k.id))::text
            from kullanicilar k where k.id=?
            """,String.class,id);
    }

    private void kaydet(Long firma,long yapan,long id,Onay q,String sonuc,String eski,String yeni) {
        db.update("""
            insert into platform_hesap_audit(sirket,kullanici,hedef,islem,gerekce,sonuc,eski,yeni)
            values(?,?,?,?,?,?,?::jsonb,?::jsonb)
            """,firma,yapan,id,switch(q.islem()) {
                case DUZENLE -> "Kullanıcı düzenleme";
                case ETKINLESTIR -> "Hesap etkinleştirme";
                case PASIFLESTIR -> "Hesap pasifleştirme";
                case PAROLA -> "Parola sıfırlama";
                case KILIT_AC -> "Giriş kilidini kaldırma";
                case OTURUM -> "Oturum sonlandırma";
            },q.gerekce(),sonuc,eski,yeni);
    }

    public void uygula(OturumBilgisi o,long id,Onay q,Duzenleme d,MultipartFile foto,List<MultipartFile> belgeler) {
        PlatformSirketServisi.yetki(o);
        kullanici.hesap(o,id);
        kontrol(Set.of("Bilgi düzeltme","Görev değişikliği","Güvenlik","Personel talebi","İşten ayrılma")
                .contains(q.gerekce()) && (q.islem()==Eylem.DUZENLE)==(d!=null),"Geçerli işlem ve gerekçe seçin.");
        kontrol(db.queryForObject("select to_regclass('platform_hesap_audit') is not null",Boolean.class),
                "Hesap yönetimi için V44 gerekli.");
        Long firma=firma(id);
        long yapan=o.kullaniciId();
        try {
            var ret=islem.execute(tx->{
                if (firma==null) db.queryForList("select id from kullanicilar where sirket_id is null order by id for update");
                else {
                    db.queryForList("select id from sirketler where id=? for update",firma);
                    repo.platformYoneticisi(firma,id);
                }
                long surum=db.queryForObject("select yonetim_surumu from kullanicilar where id=? for update",Long.class,id);
                kontrol(Objects.equals(firma,firma(id)) && q.surum()==surum,"Hesap değişti. Yenileyip tekrar deneyin.");
                String eski=durum(id);
                // Yanlış parola sayacı geri alınmamalı.
                try { ayar.yenidenDogrula(o,q.dogrulama()); }
                catch (PlatformAyarServisi.Ret hata) {
                    kaydet(firma,yapan,id,q,"Engellendi",eski,eski);
                    return hata;
                }
                var h=kullanici.hesap(o,id);
                var roller=Set.of(h.roller());
                kontrol(firma==null ? roller.equals(Set.of("SUPER_ADMIN")) && (id==yapan || hesap.izinli(yapan))
                        : !roller.isEmpty() && KullaniciYonetimiServisi.ROLLER.containsAll(roller),"Hesap yönetim yetkisi yok.");
                kontrol(id!=yapan || d!=null,"Kendi hesabınızda bu işlem yapılamaz.");
                boolean kapat=q.islem()==Eylem.PASIFLESTIR;
                var yeni=d==null?roller:d.bilgiler().roller();
                if (firma!=null && (kapat || !yeni.containsAll(roller))) {
                    if (h.aktif() && roller.contains("SIRKET_ADMIN") && (kapat || !yeni.contains("SIRKET_ADMIN")))
                        kontrol(repo.platformYoneticisi(firma,id).orElseThrow().aktifYonetici()>1,"Son şirket yöneticisi korunur.");
                    kontrol(!repo.acikGorev(firma,id),
                            "Önce açık görevleri tamamlayın veya devredin.");
                }
                // Kalan izinli yöneticinin giriş kilidi varsa son erişimi kapatma.
                if (firma==null && kapat) kontrol(!kullanici.hesap(o,yapan).kilitli(),
                        "Önce yönetici giriş kilidini kaldırın.");
                switch(q.islem()) {
                    case DUZENLE -> duzenle(firma,id,roller,d,foto,belgeler);
                    case KILIT_AC -> {
                        kontrol(db.update("delete from platform_giris_sayaci where kullanici_id=? and kapsam='GIRIS' and bitis>now()",id)==1,
                            "Aktif giriş kilidi bulunamadı.");
                        db.update("update kullanicilar set yonetim_surumu=yonetim_surumu+1 where id=?",id);
                    }
                    case PASIFLESTIR,ETKINLESTIR -> {
                        kontrol(h.aktif()==kapat,"Hesap durumu değişmiş.");
                        db.update("update kullanicilar set aktif=?,oturum_surumu=oturum_surumu+1 where id=?",!kapat,id);
                    }
                    case OTURUM -> db.update("update kullanicilar set oturum_surumu=oturum_surumu+1 where id=?",id);
                    case PAROLA -> db.update("""
                        update kullanicilar set parola=?,parola_degistirilmeli=true,
                          son_parola_degisimi=now(),oturum_surumu=oturum_surumu+1 where id=?
                        """,ekleme.geciciOzet(q.gecici()),id);
                }
                kaydet(firma,yapan,id,q,"Başarılı",eski,durum(id));
                return null;
            });
            if (ret!=null) throw ret;
        } catch (PlatformAyarServisi.Ret hata) { throw hata; }
        catch (RuntimeException hata) {
            String mevcut=durum(id);
            kaydet(firma,yapan,id,q,hata instanceof AsansorApiException?"Engellendi":"Başarısız",mevcut,mevcut);
            if (hata instanceof DataIntegrityViolationException)
                throw new AsansorApiException(CONFLICT,"E-posta, dosya kotası veya alan kısıtı ihlali.");
            throw hata;
        }
    }

    private void duzenle(Long firma,long id,Set<String> eski,Duzenleme d,MultipartFile foto,List<MultipartFile> dosyalar) {
        var b=d.bilgiler();
        var a=ayar.politika();
        var roller=b.roller();
        boolean degisti=!roller.equals(eski);
        kontrol(!roller.isEmpty() && (firma==null ? !degisti :
                KullaniciYonetimiServisi.ROLLER.containsAll(roller) && (!degisti || !a.tekRol() || roller.size()==1)),
                "Hesap türü veya rol politikası ile uyumsuz seçim.");
        var t=b.teknik();
        kontrol((t!=null)==roller.contains("TEKNISYEN") && (t==null || KullaniciEklemeServisi.UZMANLIKLAR.containsAll(t.uzmanliklar()))
                && dosyalar.size()==d.belgeler().size() && (dosyalar.isEmpty() || t!=null),"Teknik bilgileri kontrol edin.");
        kontrol(!db.queryForObject("select exists(select 1 from kullanicilar where lower(eposta)=lower(?) and id<>?)",
                Boolean.class,d.eposta(),id),"E-posta kullanılıyor.");
        var n=ekleme.bildirimleriSinirla(new Yeni(UUID.randomUUID(),b,d.bildirim(),d.belgeler(),null,null,true,true),a.ek()).bildirim();
        db.update("""
            update kullanicilar set ad=?,soyad=?,eposta=?,telefon=?,dogum_tarihi=?,departman=?,unvan=?,
              calisma_bolgesi=?,ise_baslama_tarihi=?,yaklasan_bakim=?,geciken_bakim=?,yeni_ariza=?,
              denetim=?,uygunluk=?,sistem=?,oturum_surumu=oturum_surumu+? where id=?
            """,b.ad().strip(),b.soyad().strip(),d.eposta(),b.telefon(),b.dogum(),b.departman(),b.unvan(),
            b.bolge(),b.baslangic(),n.yaklasanBakim(),n.gecikenBakim(),n.yeniAriza(),n.denetim(),n.uygunluk(),n.sistem(),degisti?1:0,id);
        if (degisti) {
            for (String r:eski) if (!roller.contains(r))
                db.update("delete from kullanici_rolleri where kullanici_id=? and rol_id=(select id from roller where ad=?)",id,r);
            var ek=new HashSet<>(roller);
            ek.removeAll(eski);
            if (!ek.isEmpty()) kontrol(repo.rolAta(id,ek)==ek.size(),"Rol atanamadı.");
        }
        if (foto!=null) {
            var resim=ekleme.oku(foto,true);
            db.update("update kullanicilar set profil_fotografi=?,profil_mime=? where id=?",resim.veri(),resim.mime(),id);
        }
        // Rol kaldırıldığında teknik geçmiş ve eski belgeler yerinde kalır.
        if (t!=null && db.update("""
            update teknik_personel_bilgileri set uzmanliklar=string_to_array(?,','),deneyim_yil=?,
              yeterlilik=?,sertifika_no=?,sertifika_gecerlilik=? where sirket_id=? and kullanici_id=?
            """,String.join(",",t.uzmanliklar()),t.deneyim(),t.yeterlilik(),t.sertifikaNo(),t.gecerlilik(),firma,id)==0)
            repo.teknikEkle(firma,id,t);
        for (int i=0;i<dosyalar.size();i++) {
            var dosya=ekleme.oku(dosyalar.get(i),false);
            repo.belgeEkle(firma,id,d.belgeler().get(i),dosya.ad(),dosya.mime(),dosya.veri());
        }
    }
}
