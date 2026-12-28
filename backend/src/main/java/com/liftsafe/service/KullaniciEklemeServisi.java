package com.liftsafe.service;

import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import static com.liftsafe.service.KullaniciYonetimiServisi.ROLLER;

@Service
@Transactional(readOnly=true)
public class KullaniciEklemeServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platformAyarlari;

    private PlatformAyarServisi.Ayar politika() {
        return platformAyarlari == null ? PlatformAyarServisi.TEMEL : platformAyarlari.politika();
    }

    private static final List<String> UZMANLIKLAR = List.of(
            "Elektrik", "Mekanik", "Hidrolik", "Otomasyon", "Bakım", "Arıza tespiti");
    private final KullaniciYonetimiRepository repo;
    private final PasswordEncoder encoder;

    public KullaniciEklemeServisi(KullaniciYonetimiRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    private Yeni bildirimleriSinirla(Yeni q,IslemPolitikasi k) {
        if (k.kapaliBildirimler().isEmpty()) return q;
        var n=q.bildirim()==null ? new Bildirim(true,true,true,true,true,false) : q.bildirim();
        var bildirim=new Bildirim(n.yaklasanBakim() && k.yaklasanBakim(),n.gecikenBakim() && k.gecikenBakim(),
            n.yeniAriza() && k.yeniAriza(),n.denetim() && k.denetim(),n.uygunluk() && k.uygunluk(),n.sistem() && k.sistem());
        return new Yeni(q.istekId(),q.bilgiler(),bildirim,q.belgeler(),q.parola(),q.parolaTekrari(),q.parolaDegistirilmeli(),q.aktif());
    }

    public Form form(OturumBilgisi o) {
        long sirket = AsansorServisi.sirketKimligi(o);
        sirketAdi(o,sirket,false);
        var admin = List.of("SIRKET_ADMIN");
        var teknik = List.of("TEKNISYEN");
        var ortak = List.of("SIRKET_ADMIN","TEKNISYEN");
        var roller = repo.roller(ROLLER);
        List<String> yok = List.of();
        var ayar=politika();
        return new Form(roller,repo.secenekler(sirket),UZMANLIKLAR,List.of(
                new YetkiSatiri("Asansör Yönetimi",admin,admin,admin,yok),
                new YetkiSatiri("Bakım Yönetimi",ortak,admin,admin,yok),
                new YetkiSatiri("Bakım Gerçekleştirme",teknik,teknik,teknik,yok),
                new YetkiSatiri("Arıza Yönetimi",admin,admin,admin,admin),
                new YetkiSatiri("Güvenlik Denetimleri",admin,admin,yok,admin),
                new YetkiSatiri("Kullanıcı Yönetimi",admin,admin,admin,admin),
                new YetkiSatiri("Profil ve Ayarlar",roller,yok,roller,yok)),
                ayar.minimum(),ayar.ilkGiris(),ayar.rol(),ayar.tekRol(),ayar.ek().kapaliBildirimler());
    }

    private String sirketAdi(OturumBilgisi o, long sirket, boolean kilitle) {
        return repo.yoneticiSirketi(sirket,o.kullaniciId(),kilitle).orElseThrow(() ->
                new AsansorApiException(HttpStatus.FORBIDDEN,"Aktif şirket yöneticisi gerekli."));
    }

    static String sade(String ad) {
        return Normalizer.normalize(ad.toLowerCase(Locale.ROOT).replace('ı','i'), Normalizer.Form.NFD)
                .replaceAll("[^a-z0-9]","");
    }

    private String kok(Bilgiler b, String sirket) {
        if (!ROLLER.containsAll(b.roller()) || !repo.roller(ROLLER).containsAll(b.roller()))
            throw hata("Geçersiz kullanıcı rolü.");
        if (b.teknik()!=null && (!b.roller().contains("TEKNISYEN")
                || !UZMANLIKLAR.containsAll(b.teknik().uzmanliklar())))
            throw hata("Teknik bilgileri ve teknisyen rolünü kontrol edin.");
        return epostaKoku(b.ad(), b.soyad(), sirket);
    }

    static String epostaKoku(String isim, String soyisim, String sirket) {
        String ad = sade(isim), soyad = sade(soyisim), firma = sade(sirket);
        if (ad.isEmpty() || soyad.isEmpty() || firma.isEmpty())
            throw hata("Ad, soyad veya şirket adından e-posta oluşturulamadı.");
        return ad.substring(0,1) + soyad.substring(0,1) + "." + firma;
    }

    static String adres(String kok, int sira) {
        String ek = sira == 1 ? "" : Integer.toString(sira);
        return kok.substring(0,Math.min(kok.length(),64-ek.length())) + ek + "@gmail.com";
    }

    public Onizleme onizleme(OturumBilgisi o, Bilgiler b) {
        var kok = kok(b,sirketAdi(o,AsansorServisi.sirketKimligi(o),false));
        int i = 1;
        String aday;
        do { aday = adres(kok,i++); } while (repo.dolu(aday));
        return new Onizleme(aday,b.departman()==null ? null : b.departman().strip(),b.teknik());
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Olusturulan olustur(OturumBilgisi o, Yeni istek, MultipartFile fotograf, List<MultipartFile> belgeler) {
        long sirket = AsansorServisi.sirketKimligi(o);
        var b = istek.bilgiler();
        if (b.roller().isEmpty()) throw hata("En az bir rol seçin.");
        var ayar=politika();
        if (ayar.tekRol() && b.roller().size()>1) throw hata("Yeni kullanıcı için tek rol seçin.");
        if (ayar.ilkGiris() && Boolean.FALSE.equals(istek.parolaDegistirilmeli()))
            throw hata("Platform ilk girişte parola değişikliğini zorunlu tutuyor.");
        String p = istek.parola();
        if (p==null || p.isBlank() || p.length()<ayar.minimum() || p.getBytes(StandardCharsets.UTF_8).length>72
                || !p.equals(istek.parolaTekrari()))
            throw hata("Parolalar eşleşmeli, en az "+ayar.minimum()+" karakter ve en fazla 72 bayt olmalıdır.");
        String kok = kok(b,sirketAdi(o,sirket,true));
        int adet = istek.belgeler()==null ? 0 : istek.belgeler().size();
        if (adet!=belgeler.size() || adet>5 || (adet>0 && b.teknik()==null))
            throw hata("Belge bilgileri ve teknisyen rolünü kontrol edin.");
        var onceki = repo.onceki(sirket,o.kullaniciId(),istek.istekId());
        if (onceki.isPresent()) return onceki.get();
        if (ayar.kullaniciSiniri()>0) platformAyarlari.kapasite(sirket,true,ayar.kullaniciSiniri());
        var foto = fotograf==null ? null : oku(fotograf,true);
        var dosyalar = belgeler.stream().map(d -> oku(d,false)).toList();
        for (int j=0;j<adet;j++)
            for (int k=0;k<j;k++)
                if (java.util.Arrays.equals(dosyalar.get(j).veri(),dosyalar.get(k).veri()))
                    throw hata("Aynı belge birden fazla eklenemez.");
        String ozet = encoder.encode(p);
        // Ön izleme rezervasyon yapmaz. Son kararı V1 benzersiz indeksi verir.
        for (int i=1; ; i++) {
            String aday = adres(kok,i);
            var sonuc = repo.ekle(sirket,o.kullaniciId(),bildirimleriSinirla(istek,ayar.ek()),aday,ozet,
                    foto==null ? null : foto.veri(),foto==null ? null : foto.mime());
            if (sonuc.isEmpty()) {
                // Eşzamanlı tekrar aynı sonucu alır. Yalnız adres çakışmasında sonraki eki dene.
                var tekrar = repo.onceki(sirket,o.kullaniciId(),istek.istekId());
                if (tekrar.isPresent()) return tekrar.get();
                continue;
            }
            long id = sonuc.get();
            if (repo.rolAta(id,b.roller()) != b.roller().size()) throw hata("Rol ataması yapılamadı.");
            if (b.teknik()!=null) repo.teknikEkle(sirket,id,b.teknik());
            for (int j=0;j<adet;j++) {
                var d = dosyalar.get(j);
                repo.belgeEkle(sirket,id,istek.belgeler().get(j),d.ad(),d.mime(),d.veri());
            }
            String yapan = " · Yönetici #" + o.kullaniciId();
            String atama = "Roller atandı: " + String.join(", ",b.roller());
            repo.hareket(sirket,id,"Kullanıcı oluşturuldu" + yapan);
            repo.hareket(sirket,id,atama + yapan);
            repo.hareket(sirket,o.kullaniciId(),"Kullanıcı #" + id + " oluşturuldu · " + atama);
            return new Olusturulan(id,aday);
        }
    }

    // Şirket ve yetki kontrolü platform işleminin kilitli transaction'ında yapılır.
    @Transactional(propagation=org.springframework.transaction.annotation.Propagation.MANDATORY)
    Olusturulan platformYoneticisi(long sirket,long yapan,String firma,java.util.UUID istek,
                                  String ad,String soyad,String gecici) {
        var b = new Bilgiler(ad,soyad,null,null,null,null,null,null,java.util.Set.of("SIRKET_ADMIN"),null,null);
        var yeni = bildirimleriSinirla(new Yeni(istek,b,null,List.of(),null,null,true,true),politika().ek());
        String temel = kok(b,firma);
        String hash = geciciOzet(gecici);
        if (platformAyarlari!=null) platformAyarlari.kapasite(sirket,true,politika().kullaniciSiniri());
        for (int i=1;i<=1000;i++) {
            String posta = adres(temel,i);
            var id = repo.ekle(sirket,yapan,yeni,posta,hash,null,null);
            if (id.isEmpty()) {
                if (repo.onceki(sirket,yapan,istek).isPresent()) throw hata("Bu kayıt isteği daha önce kullanıldı.");
                continue;
            }
            if (repo.rolAta(id.get(),b.roller())!=1) throw hata("Rol atanamadı.");
            return new Olusturulan(id.get(),posta);
        }
        throw hata("Benzersiz e-posta oluşturulamadı.");
    }

    String geciciOzet(String p) {
        if (p==null || p.length()<politika().minimum() || p.getBytes(StandardCharsets.UTF_8).length>72 ||
            !p.matches("(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^a-zA-Z0-9\\s]).+"))
            throw hata("Güçlü bir geçici parola üretin.");
        return encoder.encode(p);
    }

    private ArizaDosyaServisi.Icerik oku(MultipartFile dosya, boolean foto) {
        if (dosya.isEmpty() || dosya.getSize()>5242880) throw hata("Dosya boş veya 5 MB sınırını aşıyor.");
        var dosyaVerisi = ArizaDosyaServisi.oku(dosya);
        if (foto && !List.of("image/jpeg","image/png").contains(dosyaVerisi.mime()))
            throw hata("Fotoğraf için JPG veya PNG seçin.");
        return dosyaVerisi;
    }

    private static AsansorApiException hata(String mesaj) {
        return new AsansorApiException(HttpStatus.BAD_REQUEST,mesaj);
    }

    @Transactional
    public void parolaIslemi(OturumBilgisi o, long id, String gecici) {
        long sirket = AsansorServisi.sirketKimligi(o);
        if (o.kullaniciId()==id)
            throw new AsansorApiException(HttpStatus.FORBIDDEN,"Kendi hesabınız için profil ayarlarını kullanın.");
        if (gecici!=null && (gecici.isBlank() || gecici.length()<politika().minimum() || gecici.getBytes(StandardCharsets.UTF_8).length>72))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Geçici parola en az "+politika().minimum()+" karakter, en fazla 72 bayt olmalıdır.");
        sirketAdi(o,sirket,false);
        repo.kilitle(sirket,o.kullaniciId(),id).orElseThrow(() ->
                new AsansorApiException(HttpStatus.NOT_FOUND,"Kullanıcı bulunamadı."));
        repo.parolaIslemi(sirket,id,gecici==null ? null : encoder.encode(gecici));
        String islem = gecici==null ? "Parola değişikliği zorunlu kılındı" : "Geçici parola tanımlandı";
        repo.hareket(sirket,id,islem+" · Yönetici #"+o.kullaniciId());
        repo.hareket(sirket,o.kullaniciId(),"Kullanıcı #"+id+" · "+islem);
    }
}
