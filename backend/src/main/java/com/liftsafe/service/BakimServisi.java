package com.liftsafe.service;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.*;
import java.util.List;
import java.util.Objects;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Service
@Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
public class BakimServisi {
    private final BakimRepository repo;
    private final Clock saat;
    @org.springframework.beans.factory.annotation.Autowired
    private BakimPlanlamaServisi planlama;

    public List<KontrolMaddesi> maddeler(OturumBilgisi o, long id) {
        return repo.maddeler(okumaSirketi(o,id), id, null);
    }

    private long okumaSirketi(OturumBilgisi o, long id) {
        if (o != null && o.roller().contains("SIRKET_ADMIN")) return AsansorServisi.sirketKimligi(o);
        gorevDetayi(o,id);
        return o.sirket().id();
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public KontrolMaddesi degerlendir(OturumBilgisi o, long id, long maddeId, Degerlendirme istek) {
        long sirket = teknisyenSirketi(o);
        long kim = o.kullaniciId();
        if (gorev(sirket, kim, id, true) != Durum.DEVAM_EDIYOR)
            throw new AsansorApiException(HttpStatus.CONFLICT, "Yalnızca devam eden bakım düzenlenebilir.");
        var madde = repo.maddeler(sirket, id, maddeId).stream().findFirst()
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND, "Kontrol maddesi bulunamadı."));
        if (istek.version() == null || istek.version() < 0 || istek.sonuc() == null)
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Sonuç ve geçerli sürüm zorunludur.");
        KontrolSonucu sonuc;
        try {
            sonuc = KontrolSonucu.valueOf(istek.sonuc());
        } catch (IllegalArgumentException e) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Geçersiz kontrol sonucu.");
        }
        String metin = istek.aciklama();
        if (metin != null && metin.codePointCount(0, metin.length()) > 1000)
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Açıklama en fazla 1000 karakter olabilir.");
        if (metin == null || metin.isBlank()) {
            if (sonuc == KontrolSonucu.UYGUN_DEGIL || sonuc == KontrolSonucu.UYGULANAMAZ)
                throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Sorun açıklaması veya uygulanamama gerekçesi zorunludur.");
            metin = null;
        }
        if (sonuc == KontrolSonucu.UYGULANAMAZ && !madde.uygulanamazIzni())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Bu madde için uygulanamaz izni yok.");
        if (!repo.degerlendir(sirket, id, maddeId, kim, OffsetDateTime.now(saat), sonuc, metin, istek.version()))
            throw new AsansorApiException(HttpStatus.CONFLICT, "Madde güncellendi. Listeyi yenileyin.");
        return repo.maddeler(sirket, id, maddeId).get(0);
    }

    public BakimServisi(BakimRepository repo, Clock saat) {
        this.repo = repo;
        this.saat = saat;
    }

    public Liste liste(OturumBilgisi o, Sorgu q) {
        long sirket = AsansorServisi.sirketKimligi(o);
        int sayfa = q.sayfa()==null ? 1 : q.sayfa();
        int boyut = q.boyut()==null ? 10 : q.boyut();
        if (sayfa<1 || !List.of(10,25,50).contains(boyut)
                || q.baslangic()!=null && q.bitis()!=null && q.baslangic().isAfter(q.bitis())
                || q.arama()!=null && q.arama().length()>200
                || q.asansor()!=null && q.asansor()<1 || q.personel()!=null && q.personel()<1)
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Bakım filtrelerini ve sayfa bilgilerini kontrol edin.");
        return repo.liste(sirket,LocalDate.now(saat),q,sayfa,boyut);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Detay guncelle(OturumBilgisi o, long id, Guncelleme istek, Kapsam kapsam,
                          List<org.springframework.web.multipart.MultipartFile> dosyalar) {
        long sirket = AsansorServisi.sirketKimligi(o);
        if (o.kullaniciId() == null)
            throw new AsansorApiException(HttpStatus.FORBIDDEN, "Geçerli kullanıcı gerekir.");
        var eski = detay(o, id);
        // GECIKTI, veritabanındaki PLANLANDI durumundan türetilir.
        if ((eski.durum() != Durum.PLANLANDI && eski.durum() != Durum.GECIKTI)
                || eski.baslama() != null || eski.baslamaIslemi() != null || eski.baslik() == null)
            throw new AsansorApiException(HttpStatus.CONFLICT, "Bu bakım planı düzenlenemez.");
        if (istek.version() < 0 || istek.baslik() == null || istek.baslik().isBlank()
                || istek.baslik().length() > 160 || istek.baslik().contains("\0"))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Sürüm ve 1–160 karakterlik başlık gerekir.");
        if (istek.talimat() != null && (istek.talimat().length() > 1000 || istek.talimat().contains("\0")))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Talimat en fazla 1000 karakter olabilir.");
        if (java.util.Arrays.stream(Oncelik.values()).noneMatch(x -> x.name().equals(istek.oncelik())))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Geçerli öncelik gerekir.");
        if (istek.version() != eski.version()) throw surumCakismasi();

        String talimat = istek.talimat();
        if (talimat == null || talimat.isBlank())
            talimat = eski.talimat() == null || eski.talimat().isBlank() ? eski.talimat() : null;
        var yeni = new Guncelleme(istek.baslik().strip(), istek.oncelik(), talimat, istek.version(),
                istek.tarih() == null ? eski.tarih() : istek.tarih(),
                istek.baslangic() == null ? eski.baslangic() : istek.baslangic(),
                istek.bitis() == null ? eski.bitis() : istek.bitis(),
                istek.personel() == null ? eski.sorumluPersonelId() : istek.personel(), istek.gerekce());
        var fark = JsonNodeFactory.instance.objectNode();
        farkEkle(fark, "tarih", eski.tarih(), yeni.tarih());
        farkEkle(fark, "baslangic", eski.baslangic(), yeni.baslangic());
        farkEkle(fark, "bitis", eski.bitis(), yeni.bitis());
        farkEkle(fark, "personel", eski.sorumluPersonelId(), yeni.personel());
        Integer dakika = null;
        boolean zamanDegisti = !fark.isEmpty();
        Tur tur = kapsam.tur() == null ? eski.tur() : kapsam.tur();
        boolean sablonDegisti = kapsam.sablon()!=null && !Objects.equals(kapsam.sablon(), eski.sablonId());
        if (tur != eski.tur() && !sablonDegisti)
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Yeni bakım türüne uygun şablon seçin.");
        if (sablonDegisti && !eski.sablonDegisebilir())
            throw new AsansorApiException(HttpStatus.CONFLICT,"Teknik işlem bulunan bakımın şablonu değiştirilemez.");
        if (sablonDegisti && !kapsam.sablonOnayi())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Şablon değişikliğini onaylayın.");
        if (yeni.gerekce()!=null && (yeni.gerekce().length()>500 || yeni.gerekce().contains("\0")))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Gerekçe en fazla 500 karakter olabilir.");
        if (zamanDegisti || sablonDegisti) {
            String gerekce = yeni.gerekce();
            if (gerekce == null || gerekce.isBlank())
                throw new AsansorApiException(HttpStatus.BAD_REQUEST, "1–500 karakterlik değişiklik gerekçesi gerekir.");
        }
        if (zamanDegisti) {
            if (yeni.baslangic()==null || yeni.bitis()==null || yeni.personel()==null)
                throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Saat ve teknisyen seçin.");
            planlama.yenidenPlanla(sirket, new com.liftsafe.dto.BakimPlani.Aralik(eski.asansorId(),
                    yeni.tarih(), yeni.baslangic(), yeni.bitis(), yeni.personel()), id);
            dakika = (int) Duration.between(yeni.baslangic(), yeni.bitis()).toMinutes();
            farkEkle(fark, "dakika", eski.dakika(), dakika);
        } else if (sablonDegisti) {
            planlama.asansorKilitle(sirket, eski.asansorId());
        }
        farkEkle(fark, "baslik", eski.baslik(), yeni.baslik());
        farkEkle(fark, "oncelik", eski.oncelik().name(), yeni.oncelik());
        farkEkle(fark, "talimat", eski.talimat(), yeni.talimat());
        boolean belgeDegisti = !kapsam.kaldir().isEmpty() || !dosyalar.isEmpty();
        if (dosyalar.size()!=kapsam.kategoriler().size())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Belge kategorilerini kontrol edin.");
        if (fark.isEmpty() && !belgeDegisti && !sablonDegisti) return eski;
        if (yeni.gerekce()!=null && !yeni.gerekce().isBlank())
            fark.put("gerekce", yeni.gerekce().strip());
        var an = OffsetDateTime.now(saat);
        // Sürüm koşullu UPDATE bakım satırını geçmiş kaydı tamamlanana kadar kilitler.
        if (!repo.guncelle(sirket, id, o.kullaniciId(), an, yeni, dakika))
            throw surumCakismasi();
        if (sablonDegisti)
            planlama.sablonDegistir(sirket,id,eski.asansorId(),tur,kapsam.sablon());
        if (belgeDegisti)
            planlama.belgeleriDegistir(sirket,id,kapsam.kaldir(),kapsam.kategoriler(),dosyalar);
        var sonuc = detay(o,id);
        farkEkle(fark,"tur",eski.tur(),sonuc.tur());
        farkEkle(fark,"sablonId",eski.sablonId(),sonuc.sablonId());
        farkEkle(fark,"sablonAdi",eski.sablonAdi(),sonuc.sablonAdi());
        farkEkle(fark,"sablonSurumu",eski.sablonSurumu(),sonuc.sablonSurumu());
        farkEkle(fark,"referansBelgeleri",eski.referansBelgeleri(),sonuc.referansBelgeleri());
        repo.guncellemeGecmisi(sirket,id,o.kullaniciId(),an,fark.toString());
        return sonuc;
    }

    private static void farkEkle(ObjectNode fark, String alan, Object eski, Object yeni) {
        if (!Objects.equals(eski, yeni)) fark.putObject(alan).put("eski", Objects.toString(eski,null)).put("yeni", Objects.toString(yeni,null));
    }

    private static AsansorApiException surumCakismasi() {
        return new AsansorApiException(HttpStatus.CONFLICT, "Bakım değişti. Kaydı yeniden yükleyin.");
    }

    public Detay detay(OturumBilgisi o, long id) {
        return repo.detay(AsansorServisi.sirketKimligi(o), LocalDate.now(saat), id)
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND, "Bakım kaydı bulunamadı."));
    }

    long teknisyenSirketi(OturumBilgisi o) {
        if (o == null || o.sirket() == null || o.sirket().id() == null || o.kullaniciId() == null
                || !o.roller().contains("TEKNISYEN"))
            throw new AsansorApiException(HttpStatus.FORBIDDEN, "Teknisyen yetkisi gerekir.");
        return o.sirket().id();
    }

    public List<Gorev> gorevlerim(OturumBilgisi o) {
        return repo.gorevlerim(teknisyenSirketi(o), o.kullaniciId());
    }

    Durum gorev(long sirket, long kim, long id, boolean kilitle) {
        return repo.gorevDurumu(sirket,kim,id,kilitle)
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND, "Bakım görevi bulunamadı."));
    }

    public Detay gorevDetayi(OturumBilgisi o, long id) {
        long sirket = teknisyenSirketi(o);
        Durum durum = gorev(sirket,o.kullaniciId(),id,false);
        if (durum != Durum.PLANLANDI && durum != Durum.DEVAM_EDIYOR && durum != Durum.TAMAMLANDI)
            throw new AsansorApiException(HttpStatus.NOT_FOUND, "Açık bakım görevi bulunamadı.");
        return repo.detay(sirket,LocalDate.now(saat),id).orElseThrow();
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Detay baslat(OturumBilgisi o, long id) {
        long sirket = teknisyenSirketi(o);
        long kim = o.kullaniciId();
        Durum durum = gorev(sirket,kim,id,true);
        if (durum == Durum.PLANLANDI) {
            repo.baslat(sirket,kim,id,OffsetDateTime.now(saat));
        } else if (durum != Durum.DEVAM_EDIYOR) {
            throw new AsansorApiException(HttpStatus.CONFLICT, "Bu bakım başlatılamaz.");
        }
        return repo.detay(sirket,LocalDate.now(saat),id).orElseThrow();
    }

    public Gecmis gecmis(OturumBilgisi o, long id, GecmisSorgu q) {
        return gecmisGetir(AsansorServisi.sirketKimligi(o),id,q);
    }

    public Gecmis gorevGecmisi(OturumBilgisi o, long id, GecmisSorgu q) {
        return gecmisGetir(okumaSirketi(o,id),id,q);
    }

    private Gecmis gecmisGetir(long sirket, long id, GecmisSorgu q) {
        int sayfa = q.sayfa()==null ? 1 : q.sayfa();
        int boyut = q.boyut()==null ? 10 : q.boyut();
        if (sayfa<1 || !List.of(10,25,50).contains(boyut) || q.kullanici()!=null && q.kullanici()<1
                || q.tur()!=null && q.tur().length()>80
                || q.bitis()!=null && (q.bitis().getYear()>9999 || q.baslangic()!=null && q.baslangic().isAfter(q.bitis())))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"İşlem geçmişi filtrelerini kontrol edin.");
        return repo.gecmis(sirket,id,q,sayfa,boyut)
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND,"Bakım kaydı bulunamadı."));
    }

    public AsansorDosyaServisi.DosyaIcerigi gorevBelgesi(OturumBilgisi o, long id, long belgeId) {
        return repo.belge(okumaSirketi(o,id),id,belgeId)
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND,"Bakım belgesi bulunamadı."));
    }

    public AsansorDosyaServisi.DosyaIcerigi belge(OturumBilgisi o, long id, long belgeId) {
        return repo.belge(AsansorServisi.sirketKimligi(o), id, belgeId)
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND, "Bakım belgesi bulunamadı."));
    }

    public Ozet ozet(OturumBilgisi o) {
        return repo.ozet(AsansorServisi.sirketKimligi(o),LocalDate.now(saat));
    }

    public List<Ay> performans(OturumBilgisi o) {
        return repo.performans(AsansorServisi.sirketKimligi(o),LocalDate.now(saat));
    }

    public List<Satir> yaklasan(OturumBilgisi o) {
        return repo.yaklasan(AsansorServisi.sirketKimligi(o),LocalDate.now(saat));
    }

    public Secenekler secenekler(OturumBilgisi o) {
        return repo.secenekler(AsansorServisi.sirketKimligi(o),LocalDate.now(saat));
    }
}
