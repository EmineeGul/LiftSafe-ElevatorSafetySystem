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
    private static final Set<String> ROLLER = Set.of("SIRKET_ADMIN", "TEKNISYEN", "DENETCI");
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
        String islem = aktif ? "etkinleştirildi" : "pasifleştirildi";
        repo.hareket(sirket, hedef, "Hesap " + islem + " · Yönetici #" + yapan);
        repo.hareket(sirket, yapan, "Kullanıcı #" + hedef + " " + islem);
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
}
