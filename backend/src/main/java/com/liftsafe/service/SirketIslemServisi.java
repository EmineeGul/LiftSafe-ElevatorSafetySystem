package com.liftsafe.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.SirketAyarlari;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class SirketIslemServisi {
    public enum Tur { NOT, EKLE, AC, KAPAT, SIFIRLA, ABONELIK, KOTA }
    public record Istek(@NotNull Tur tur, @NotNull UUID istek, @NotNull Long surum,
                        @NotBlank @Size(max=500) String gerekce, @Size(max=2000) String metin,
                        Long hedef, @Size(max=100) String ad, @Size(max=100) String soyad,
                        @JsonProperty(access=JsonProperty.Access.WRITE_ONLY) String gecici,
                        Long paket, String donem, LocalDate basla, LocalDate bitis, Integer deneme, Boolean yenile,
                        Boolean ozel, Integer kullanici, Integer asansor, Integer depolama) {
        @Override public String toString() { return tur+" "+istek; }
    }
    private final JdbcTemplate db;
    private final PlatformSirketServisi platform;
    private final KullaniciYonetimiRepository hesap;
    private final KullaniciYonetimiServisi yonetim;
    private final KullaniciEklemeServisi ekleme;
    private final SirketAyarServisi ayar;
    private final ObjectMapper json;
    private final ArizaAktarimi aktarim;

    public SirketIslemServisi(JdbcTemplate db,PlatformSirketServisi platform,KullaniciYonetimiRepository hesap,
            KullaniciYonetimiServisi yonetim,KullaniciEklemeServisi ekleme,SirketAyarServisi ayar,
            ObjectMapper json,ArizaAktarimi aktarim) {
        this.db=db; this.platform=platform; this.hesap=hesap; this.yonetim=yonetim;
        this.ekleme=ekleme; this.ayar=ayar; this.json=json; this.aktarim=aktarim;
    }

    private JsonNode oku(String deger) {
        try { return json.readTree(deger); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Şirket verisi okunamadı."); }
    }

    @Transactional
    public String uygula(OturumBilgisi o,long id,Istek q) {
        PlatformSirketServisi.yetki(o);
        if (o.sirket()!=null && Objects.equals(o.sirket().id(),id)) {
            com.liftsafe.izleme.TeknikKayitlar.izolasyonEngeli();
            throw new AsansorApiException(FORBIDDEN,"Kendi şirketiniz için bu işlem kullanılamaz.");
        }
        if (db.queryForList("select id from sirketler where id=? for update",Long.class,id).isEmpty())
            throw new AsansorApiException(NOT_FOUND,"Şirket bulunamadı.");
        JsonNode s=oku(platform.detay(o,id,null,null));
        if (!s.path("yonetimSurumu").isNumber())
            throw new AsansorApiException(SERVICE_UNAVAILABLE,"Yönetim geçmişi altyapısı hazır değil.");
        if (q.surum()!=s.get("yonetimSurumu").asLong())
            throw new AsansorApiException(CONFLICT,"Kayıt değişti. Şirketi yenileyin.");
        String mesaj,not=null,once=null,sonra=null;
        switch (q.tur()) {
            case NOT -> {
                if (q.metin()==null || q.metin().isBlank()) throw hata("Not boş olamaz.");
                not=q.metin().strip();
                mesaj="Dahili not eklendi";
            }
            case EKLE -> {
                if (q.ad()==null || q.soyad()==null || q.ad().isBlank() || q.soyad().isBlank())
                    throw hata("Ad ve soyad gerekli.");
                var kota=s.path("kullanici");
                if (kota.path("limit").isNumber() && kota.path("kullanim").asLong()>=kota.get("limit").asLong())
                    throw new AsansorApiException(CONFLICT,"Kullanıcı kotası dolu.");
                var yeni=ekleme.platformYoneticisi(id,o.kullaniciId(),s.get("ad").asText(),q.istek(),
                        q.ad().strip(),q.soyad().strip(),q.gecici());
                mesaj="Şirket yöneticisi eklendi #"+yeni.kullaniciNo();
                hesap.hareket(id,yeni.kullaniciNo(),"Şirket yöneticisi hesabı oluşturuldu");
            }
            case AC,KAPAT,SIFIRLA -> {
                Long hedef=q.hedef();
                if (hedef==null || hedef.equals(o.kullaniciId())) throw hata("Geçersiz yönetici.");
                var bilgi=hesap.platformYoneticisi(id,hedef).orElseThrow(() ->
                    new AsansorApiException(NOT_FOUND,"Şirket yöneticisi bulunamadı."));
                if (q.tur()==Tur.SIFIRLA) {
                    if (!bilgi.aktif()) throw hata("Pasif hesap için parola sıfırlanamaz.");
                    hesap.parolaIslemi(id,hedef,ekleme.geciciOzet(q.gecici()));
                    mesaj="Yönetici parolası sıfırlandı";
                } else {
                    yonetim.durumuUygula(id,hedef,bilgi,q.tur()==Tur.AC);
                    mesaj=q.tur()==Tur.AC ? "Yönetici etkinleştirildi" : "Yönetici pasifleştirildi";
                }
                hesap.hareket(id,hedef,mesaj+" · Super Admin");
                mesaj+=" #"+hedef;
            }
            case ABONELIK,KOTA -> {
                once=anlik(id);
                guncelle(o,id,q,s);
                sonra=anlik(id);
                if (once.equals(sonra)) throw hata("Değişiklik bulunamadı.");
                mesaj=q.tur()==Tur.KOTA ? "Kotalar güncellendi" : "Paket ve abonelik güncellendi";
            }
            default -> throw hata("Geçersiz işlem.");
        }
        db.update("""
            insert into sirket_yonetim_audit(sirket_id,islem_sahibi,istek,islem,gerekce,dahili_not,onceki,sonraki)
            values (?,?,?,?,?,?,?::jsonb,?::jsonb)
            """,id,o.kullaniciId(),q.istek(),mesaj,q.gerekce().strip(),not,once,sonra);
        return mesaj;
    }

    String anlik(long id) {
        return db.queryForList("""
            select jsonb_build_object('paket',y.paket_id,'ad',p.paket,'baslangic',y.baslangic,'bitis',y.bitis,
              'durum',p.abonelik_durumu,'yenile',y.ayarlar->'yenile','donem',y.ayarlar->'donem',
              'deneme',y.ayarlar->'deneme','ozel',y.ayarlar->'ozel','hesap',y.hesap,
              'moduller',y.ayarlar->'moduller','paketSurumu',to_jsonb(y)->'paket_surumu',
              'kullanici',p.kullanici_limiti,'asansor',p.asansor_limiti,'gb',y.depolama_gb)::text
            from sirket_yapilandirma y join platform_sirket_profili p using(sirket_id)
            where y.sirket_id=? for update of y,p
            """,String.class,id).stream().findFirst().orElseThrow(() -> hata("Kayıtlı abonelik bulunamadı."));
    }

    private void guncelle(OturumBilgisi o,long id,Istek q,JsonNode s) {
        ObjectNode a=(ObjectNode)oku(db.queryForObject("select ayarlar::text from sirket_yapilandirma where sirket_id=?",String.class,id));
        boolean kota=q.tur()==Tur.KOTA;
        if (kota) {
            if (q.ozel()==null) throw hata("Kota türünü seçin.");
            a.put("ozel",q.ozel()).put("kullanici",q.kullanici()).put("asansor",q.asansor())
                .put("depolama",q.depolama()).put("gerekce",q.gerekce());
        } else {
            if (q.paket()==null || q.yenile()==null || q.deneme()==null || q.basla()==null ||
                q.basla().getYear()<1 || q.basla().getYear()>9997 || q.bitis()==null || q.bitis().isBefore(q.basla()))
                throw hata("Paket, dönem ve tarihleri kontrol edin.");
            a.put("paket",q.paket()).put("donem",q.donem()).put("basla",q.basla().toString())
                .put("bitis",q.bitis().toString()).put("deneme",q.deneme()).put("yenile",q.yenile());
        }
        if (db.queryForList("select id from platform_paket where id=? and aktif for share",Long.class,a.path("paket").asLong()).isEmpty())
            throw hata("Etkin bir paket gerekli.");
        try {
            var form=json.treeToValue(a,SirketAyarlari.class);
            var sonuc=ayar.onizleme(o,form);
            if (!sonuc.hatalar().isEmpty()) throw hata(String.join(" ",sonuc.hatalar().values()));
            if (sonuc.kullanici()<s.at("/kullanici/kullanim").asLong() || sonuc.asansor()<s.at("/asansor/kullanim").asLong()
                    || sonuc.depolama()*1_000_000_000L<s.path("depolanan").asLong())
                throw hata("Kota mevcut kullanımdan düşük olamaz.");
            if (kota) {
                db.update("update sirket_yapilandirma set depolama_gb=?,ayarlar=?::jsonb where sirket_id=?",
                    sonuc.depolama(),a.toString(),id);
                db.update("update platform_sirket_profili set kullanici_limiti=?,asansor_limiti=? where sirket_id=?",
                    sonuc.kullanici(),sonuc.asansor(),id);
            } else {
                db.update("""
                    update sirket_yapilandirma set paket_id=?,baslangic=?,bitis=?,depolama_gb=?,ayarlar=?::jsonb,
                        hesap=case when paket_id=? and ayarlar->>'donem'=? then hesap else ?::jsonb end
                        where sirket_id=?
                    """,form.paket(),form.basla(),sonuc.bitis(),sonuc.depolama(),a.toString(),
                    form.paket(),form.donem(),json.writeValueAsString(sonuc.hesap()),id);
                ayar.profilYaz(id,form,sonuc);
            }
        } catch (JsonProcessingException e) { throw hata("Abonelik bilgileri okunamadı."); }
    }

    private static AsansorApiException hata(String mesaj) { return new AsansorApiException(BAD_REQUEST,mesaj); }

    public byte[] rapor(OturumBilgisi o,long id) {
        var s=oku(platform.detay(o,id,null,null));
        var satirlar=new ArrayList<String[]>();
        for (String[] alan:new String[][]{{"Şirket","/ad"},{"Kod","/kod"},{"Durum","/durum"},{"Paket","/paket"},
                {"Abonelik","/abonelik"},{"Bitiş","/bitis"},{"Ödeme","/odeme"},{"Kullanıcı","/kullanici/kullanim"},
                {"Aktif kullanıcı","/aktif"},{"Asansör","/asansor/kullanim"},{"Depolama (bayt)","/depolanan"},
                {"Bu ay bakım","/bakim"},{"Açık arıza","/acik"},{"Tamamlanan denetim","/tamamlanan"},
                {"Bekleyen (TRY)","/finans/bekleyen"},{"Gecikmiş (TRY)","/finans/geciken"},{"Rapor tarihi","/bugun"}})
            satirlar.add(new String[]{alan[0],s.at(alan[1]).asText("—")});
        return aktarim.tablo("xlsx","Şirket Detayı","Şirket",new String[]{"Alan","Değer"},satirlar,r->r);
    }
}
