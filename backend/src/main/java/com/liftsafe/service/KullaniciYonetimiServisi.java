package com.liftsafe.service;

import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
public class KullaniciYonetimiServisi {
    static final Set<String> ROLLER = Set.of("SIRKET_ADMIN", "TEKNISYEN", "DENETCI");
    private final KullaniciYonetimiRepository repo;
    private final Clock saat;
    private final ArizaAktarimi aktarim;

    public KullaniciYonetimiServisi(KullaniciYonetimiRepository repo, Clock saat, ArizaAktarimi aktarim) {
        this.repo = repo;
        this.saat = saat;
        this.aktarim = aktarim;
    }

    public Liste liste(OturumBilgisi oturum, Sorgu q) {
        return sorgula(oturum,q,false);
    }

    private Liste sorgula(OturumBilgisi oturum, Sorgu q, boolean tumu) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        int sayfa = q.sayfa() == null ? 1 : q.sayfa();
        int boyut = q.boyut() == null ? 10 : q.boyut();
        boolean tarihVar = q.sonGirisBaslangic() != null || q.sonGirisBitis() != null
                || Boolean.TRUE.equals(q.otuzGundurGirmeyen());
        if (sayfa < 1 || !Set.of(5,10,20,50).contains(boyut)
                || q.rol() != null && !ROLLER.contains(q.rol())
                || tarihVar && Boolean.TRUE.equals(q.girisKaydiYok())
                || q.sonGirisBaslangic() != null && q.sonGirisBitis() != null
                   && q.sonGirisBaslangic().isAfter(q.sonGirisBitis())) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Kullanıcı filtreleri veya sayfalama geçersiz.");
        }
        return repo.liste(sirket, q, sayfa, boyut, girisEsigi(), tumu);
    }

    public Secenekler secenekler(OturumBilgisi oturum) {
        return repo.secenekler(AsansorServisi.sirketKimligi(oturum));
    }

    @Transactional(isolation=Isolation.REPEATABLE_READ)
    public byte[] aktar(OturumBilgisi oturum, Sorgu q, String bicim) {
        var kayitlar = sorgula(oturum, q, true).kayitlar();
        if (kayitlar.isEmpty()) throw new AsansorApiException(HttpStatus.NOT_FOUND, "Aktarılacak kayıt yok.");
        var veri = aktarim.tablo(bicim, "Kullanıcı", "Kullanıcılar",
                new String[]{"No","Ad Soyad","E-posta","Rol","Departman","Unvan","Telefon","Hesap","Açık iş","Devam eden"},
                kayitlar, k -> new String[]{Long.toString(k.kullaniciId()), k.ad()+" "+k.soyad(), k.eposta(),
                    String.join(", ", k.roller()), metin(k.departman()), metin(k.unvan()), metin(k.telefon()),
                    k.hesap().name(), Long.toString(k.gorev().acik()),
                    Long.toString(k.gorev().devamEdenBakim()+k.gorev().devamEdenAriza()+k.gorev().devamEdenDenetim())});
        repo.hareket(oturum.sirket().id(), oturum.kullaniciId(),
                "Kullanıcı listesi dışa aktarıldı (" + bicim + ", " + kayitlar.size() + " kayıt)");
        return veri;
    }

    private static String metin(String deger) { return deger == null ? "" : deger; }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void hesapDegistir(OturumBilgisi oturum, long hedef, Hesap durum) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        long yapan = oturum.kullaniciId();
        if (hedef == yapan)
            throw new AsansorApiException(HttpStatus.FORBIDDEN, "Kendi hesabınızın durumunu değiştiremezsiniz.");
        var bilgi = repo.kilitle(sirket, yapan, hedef).orElseThrow(AsansorServisi::bulunamadi);
        boolean aktif = durum == Hesap.AKTIF;
        durumuUygula(sirket,hedef,bilgi,aktif);
        String islem = aktif ? "etkinleştirildi" : "pasifleştirildi";
        repo.hareket(sirket, hedef, "Hesap " + islem + " · Yönetici #" + yapan);
        repo.hareket(sirket, yapan, "Kullanıcı #" + hedef + " " + islem);
    }

    @Transactional(propagation=org.springframework.transaction.annotation.Propagation.MANDATORY)
    void durumuUygula(long sirket,long hedef,KullaniciYonetimiRepository.Yetki bilgi,boolean aktif) {
        if (bilgi.aktif()==aktif)
            throw new AsansorApiException(HttpStatus.CONFLICT, "Hesap durumu değişmiş. Listeyi yenileyin.");
        if (aktif && !bilgi.rolVar())
            throw new AsansorApiException(HttpStatus.CONFLICT, "Rolü olmayan hesap etkinleştirilemez.");
        if (!aktif && bilgi.yonetici() && bilgi.aktifYonetici()<=1)
            throw new AsansorApiException(HttpStatus.CONFLICT, "Son aktif şirket yöneticisi pasifleştirilemez.");
        if (!aktif && bilgi.acik()>0)
            throw new AsansorApiException(HttpStatus.CONFLICT, "Önce açık bakım, arıza ve denetim işlerini tamamlayın veya devredin.");
        if (!repo.durumYaz(sirket,hedef,aktif))
            throw new AsansorApiException(HttpStatus.CONFLICT, "Hesap güncellenemedi.");
    }

    private OffsetDateTime girisEsigi() {
        return OffsetDateTime.now(saat).minusDays(30);
    }

    public Istatistik istatistikler(OturumBilgisi oturum) {
        return repo.istatistikler(AsansorServisi.sirketKimligi(oturum), girisEsigi());
    }

    public GorevOzeti gorevDurumu(OturumBilgisi oturum) {
        return repo.gorevDurumu(AsansorServisi.sirketKimligi(oturum));
    }

    public Detay detay(OturumBilgisi oturum, long id) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        var ad = repo.yoneticiSirketi(sirket,oturum.kullaniciId(),false).orElseThrow(() ->
                new AsansorApiException(HttpStatus.FORBIDDEN,"Şirket yöneticisi yetkisi gerekir."));
        var kisi = repo.profil(sirket,id).orElseThrow(() ->
                new AsansorApiException(HttpStatus.NOT_FOUND,"Kullanıcı bulunamadı."));
        var an = OffsetDateTime.now(saat.withZone(java.time.ZoneId.of("Europe/Istanbul")));
        return new Detay(kisi,ad,an.toLocalDate(),repo.isler(sirket,id,an),repo.belgeler(sirket,id),
                repo.guvenlik(sirket,id),repo.gecmis(sirket,id),repo.notlar(sirket,id));
    }

    private long hedefSirket(OturumBilgisi oturum, long id, boolean yazma) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        if (repo.yoneticiSirketi(sirket,oturum.kullaniciId(),yazma).isEmpty())
            throw new AsansorApiException(HttpStatus.FORBIDDEN,"Şirket yöneticisi yetkisi gerekir.");
        if (!repo.uye(sirket,id))
            throw new AsansorApiException(HttpStatus.NOT_FOUND,"Kullanıcı bulunamadı.");
        return sirket;
    }

    @Transactional(isolation=Isolation.REPEATABLE_READ)
    public java.util.List<YoneticiNotu> notEkle(OturumBilgisi oturum, long id, YeniNot istek) {
        long sirket = hedefSirket(oturum,id,true);
        String metin = istek.metin().strip();
        if (metin.isBlank() || metin.length()>1000 || metin.indexOf(0)>=0)
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Not 1–1000 karakter olmalıdır.");
        repo.notEkle(sirket,id,oturum.kullaniciId(),metin);
        return repo.notlar(sirket,id);
    }

    public ArizaDosyaServisi.Icerik belge(OturumBilgisi oturum, long id, long belge, boolean indir) {
        long sirket = hedefSirket(oturum,id,false);
        var dosya = repo.belge(sirket,id,belge).orElseThrow(() ->
                new AsansorApiException(HttpStatus.NOT_FOUND,"Belge bulunamadı."));
        return belgeIcerigi(dosya,indir);
    }

    static ArizaDosyaServisi.Icerik belgeIcerigi(KullaniciYonetimiRepository.Dosya dosya, boolean indir) {
        String ad = DosyaBicimi.temizAd(dosya.ad());
        String mime = DosyaBicimi.dogrula(ad,dosya.icerik(),false);
        if (!mime.equals(dosya.mime()))
            throw new AsansorApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Belge türü uyuşmuyor.");
        if (indir || !mime.equals("application/pdf"))
            return new ArizaDosyaServisi.Icerik(ad,mime,dosya.icerik());

        // PDF içeriğini tarayıcıda çalıştırmadan ilk sayfayı göster.
        try (var pdf = org.apache.pdfbox.Loader.loadPDF(dosya.icerik());
             var cikti = new java.io.ByteArrayOutputStream()) {
            var alan = pdf.getPage(0).getCropBox();
            float boyut = Math.max(alan.getWidth(),alan.getHeight());
            if (!Float.isFinite(boyut) || boyut<=0) throw new java.io.IOException();
            var renderer = new org.apache.pdfbox.rendering.PDFRenderer(pdf);
            renderer.setSubsamplingAllowed(true);
            var resim = renderer.renderImage(0,Math.min(2f,1400f/boyut));
            javax.imageio.ImageIO.write(resim,"png",cikti);
            return new ArizaDosyaServisi.Icerik("ilk-sayfa.png","image/png",cikti.toByteArray());
        } catch (java.io.IOException | RuntimeException e) {
            throw new AsansorApiException(HttpStatus.UNPROCESSABLE_ENTITY,"Belge ön izlenemedi.");
        }
    }
}
