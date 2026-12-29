package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
public class PlatformKullaniciDetayi {
    private final JdbcTemplate db;
    private final PlatformKullaniciServisi kullanici;
    private final KullaniciYonetimiRepository repo;
    private static final ZoneId BOLGE=ZoneId.of("Europe/Istanbul");

    public PlatformKullaniciDetayi(JdbcTemplate db,PlatformKullaniciServisi kullanici,KullaniciYonetimiRepository repo) {
        this.db=db;
        this.kullanici=kullanici;
        this.repo=repo;
    }

    private Long sirket(PlatformKullaniciServisi.Satir h) {
        if (h.kod()==null || Arrays.asList(h.roller()).contains("SUPER_ADMIN")) return null;
        return Long.valueOf(h.kod().substring(3));
    }

    private static String belgeAdi(long id,String ad) {
        String uzanti=ad.substring(ad.lastIndexOf('.')+1).toLowerCase(Locale.ROOT);
        if (!Set.of("jpeg","jpg","png","pdf").contains(uzanti)) throw new ResponseStatusException(NOT_FOUND);
        return "belge-"+id+"."+uzanti;
    }

    public ArizaDosyaServisi.Icerik belge(OturumBilgisi o,long id,long belge,boolean indir) {
        Long firma=sirket(kullanici.hesap(o,id));
        if (firma==null) throw new ResponseStatusException(NOT_FOUND);
        var d=repo.belge(firma,id,belge).orElseThrow(()->new ResponseStatusException(NOT_FOUND));
        var veri=KullaniciYonetimiServisi.belgeIcerigi(d,indir);
        return new ArizaDosyaServisi.Icerik(belgeAdi(belge,veri.ad()),veri.mime(),veri.veri());
    }

    public Map<String,Object> detay(OturumBilgisi o,long id) {
        var h=kullanici.hesap(o,id);
        Long firma=sirket(h);
        var sonuc=new LinkedHashMap<String,Object>();
        sonuc.put("hesap",h);
        sonuc.put("bugun",LocalDate.now(BOLGE));
        sonuc.put("profil",db.queryForMap("""
            select to_jsonb(k)->>'yonetim_surumu' surum,k.unvan,k.calisma_bolgesi bolge,k.ise_baslama_tarihi baslangic,
              case when length(k.telefon)>3 then '***'||right(k.telefon,2) end telefon,
              extract(year from k.dogum_tarihi) yil, k.ilk_basarili_giris ilk,
              k.son_parola_degisimi degisim,k.parola_degistirilmeli zorunlu,
              array_to_string(t.uzmanliklar,', ') uzmanlik,t.deneyim_yil deneyim,t.yeterlilik,
              case when t.sertifika_no is not null then '***' end sertifika,t.sertifika_gecerlilik gecerlilik,
              k.kritik_ariza,k.kritik_bulgu,k.yaklasan_bakim,k.geciken_bakim,k.yeni_ariza,k.denetim,k.uygunluk,k.sistem
            from kullanicilar k left join teknik_personel_bilgileri t on t.kullanici_id=k.id
              and t.sirket_id=k.sirket_id and t.sirket_id=? where k.id=?
            """,firma,id));
        var isler=firma==null ? List.<Is>of() : repo.isler(firma,id,OffsetDateTime.now(BOLGE));
        sonuc.put("gorevler",isler);
        sonuc.put("belgeler",firma==null ? List.of() : repo.belgeler(firma,id).stream().map(b->
                new BelgeOzeti(b.id(),belgeAdi(b.id(),b.ad()),b.tur(),b.gecerlilik(),b.dogrulamaZamani())).toList());
        // Ham günlük, işlem gerekçesi ve eski/yeni alanlar istemciye gitmez.
        String olay="""
            select d.no,d.zaman,d.islem,d.kategori,d.sonuc,d.onem,d.sirket,d.kullanici
            from merkezi_denetim d
            where (d.kullanici=? or (d.kaynak in ('HSP','ROL','KUL') and d.referans=?))
            """;
        if (firma!=null) olay+=" and d.sirket=? ";
        Object[] args=firma==null ? new Object[]{id,"Hesap "+id} : new Object[]{id,"Hesap "+id,firma};
        sonuc.put("oturumlar",db.queryForList(olay+" and d.kategori='Oturumlar' order by d.zaman desc,d.no limit 30",args));
        sonuc.put("audit",db.queryForList(olay+" order by d.zaman desc,d.no limit 50",args));
        sonuc.put("sayilar",db.queryForMap("""
            select count(*) filter(where kategori='Oturumlar' and islem='Başarılı giriş') giris,
                count(*) filter(where kategori='Oturumlar' and sonuc in ('Başarısız','Engellendi')) hata,
                count(*) filter(where kategori='Şirketler') sirket,
                count(*) filter(where kategori in ('Kullanıcılar','Rol ve yetki')) hesap,
                count(*) filter(where kategori='Sistem') sistem,
                count(*) filter(where kategori='Teknik operasyon') teknik,
                count(*) filter(where onem='Kritik') kritik,
                count(*) toplam from (
            """+olay+") oz",args));
        return sonuc;
    }
}
