package com.liftsafe.service;

import com.liftsafe.dto.Bakim.Tur;
import com.liftsafe.dto.BakimPlani.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimPlanlamaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.*;
import java.util.*;

@Service
@Transactional(readOnly=true)
public class BakimPlanlamaServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platform;
    private IslemPolitikasi kurallar() {
        return platform==null ? IslemPolitikasi.TEMEL : platform.politika().ek();
    }

    private final BakimPlanlamaRepository repo;
    private final Clock saat;

    public BakimPlanlamaServisi(BakimPlanlamaRepository repo, Clock saat) {
        this.repo = repo;
        this.saat = saat;
    }

    public List<Asansor> asansorAra(OturumBilgisi o, String arama) {
        return repo.asansorler(AsansorServisi.sirketKimligi(o), arama, null);
    }

    public List<Asansor> asansorler(OturumBilgisi o) {
        return repo.asansorler(AsansorServisi.sirketKimligi(o));
    }

    public Map<String,LocalDate> ilkGorev(OturumBilgisi o, long asansor) {
        return Collections.singletonMap("tarih",repo.ilkGorev(AsansorServisi.sirketKimligi(o),asansor));
    }

    public List<Personel> personeller(OturumBilgisi o) {
        return repo.personeller(AsansorServisi.sirketKimligi(o));
    }

    public List<Sablon> sablonlar(OturumBilgisi o, long asansor, Tur tur) {
        return repo.sablonlar(AsansorServisi.sirketKimligi(o),asansor,tur);
    }

    private AsansorApiException hata(String alan, String mesaj) {
        return new AsansorApiException(HttpStatus.BAD_REQUEST,mesaj,Map.of(alan,mesaj));
    }

    private void zaman(Aralik a) {
        var simdi = LocalDateTime.now(saat);
        if (a.tarih().isBefore(simdi.toLocalDate())) throw hata("tarih","Geçmiş bir gün seçilemez.");
        if (a.tarih().getYear()>9999) throw hata("tarih","Geçerli bir yıl seçin.");
        if (a.baslangic().toNanoOfDay()%60_000_000_000L!=0) throw hata("baslangic","Saat ve dakika girin.");
        if (a.bitis().toNanoOfDay()%60_000_000_000L!=0) throw hata("bitis","Saat ve dakika girin.");
        if (a.tarih().atTime(a.baslangic()).isBefore(simdi)) throw hata("baslangic","Geçmiş saat seçilemez.");
        if (!a.bitis().isAfter(a.baslangic())) throw hata("bitis","Bitiş aynı gün başlangıçtan sonra olmalıdır.");
    }

    private void kaynaklar(long sirket, Aralik a, boolean kilitle) {
        if (!repo.asansorVar(sirket,a.asansor(),kilitle)) throw hata("asansor","Aktif bir asansör seçin.");
        if (a.personel()!=null && !repo.teknisyenVar(sirket,a.personel(),kilitle))
            throw hata("personel","Aktif bir teknisyen seçin.");
    }

    public Musaitlik musaitlik(OturumBilgisi o, Aralik a) {
        return musaitlik(o,a,null);
    }

    public Musaitlik musaitlik(OturumBilgisi o, Aralik a, Long haric) {
        long sirket = AsansorServisi.sirketKimligi(o);
        zaman(a);
        kaynaklar(sirket,a,false);
        return denetle(sirket,a,haric);
    }

    private Musaitlik denetle(long sirket, Aralik a, Long haric) {
        boolean dolu = false;
        var personeller = new HashSet<Long>();
        var program = new ArrayList<Gorev>();
        for (var g : haric == null ? repo.gorevler(sirket,a.tarih()) : repo.gorevler(sirket,a.tarih(),haric)) {
            if (a.personel()!=null && a.personel().equals(g.personel())) program.add(g);
            if (!g.cakisir(a)) continue;
            if (g.asansor()==a.asansor()) dolu = true;
            if (g.personel()!=null) personeller.add(g.personel());
        }
        personeller.addAll(repo.arizaIleMesgul(sirket,
                a.tarih().atTime(a.baslangic()).atZone(saat.getZone()).toOffsetDateTime(),
                a.tarih().atTime(a.bitis()).atZone(saat.getZone()).toOffsetDateTime()));
        return new Musaitlik(dolu,personeller,program);
    }

    @Transactional(propagation=Propagation.MANDATORY)
    public void yenidenPlanla(long sirket, Aralik a, long id) {
        planSiniri(a.tarih(),false);
        araligiDogrulaVeKilitle(sirket,a,id);
    }

    @Transactional(propagation=Propagation.MANDATORY)
    public void araligiDogrulaVeKilitle(long sirket, Aralik a, Long haric) {
        kaynaklar(sirket,a,true);
        cakismaKontrolu(sirket,a,haric);
    }

    private void cakismaKontrolu(long sirket, Aralik a, Long haric) {
        zaman(a);
        var sonuc = denetle(sirket,a,haric);
        var hatalar = new LinkedHashMap<String,String>();
        if (sonuc.asansorDolu()) hatalar.put("asansor","Asansörde açık görev var. Başka saat seçin.");
        if (sonuc.doluPersonel().contains(a.personel())) hatalar.put("personel","Başka teknisyen veya saat seçin.");
        if (!hatalar.isEmpty()) throw new AsansorApiException(HttpStatus.CONFLICT,"Görev saatleri çakışıyor.",hatalar);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Yanit planla(OturumBilgisi o, Istek p, List<MultipartFile> dosyalar) {
        long sirket = AsansorServisi.sirketKimligi(o);
        var a = new Aralik(p.asansor(),p.tarih(),p.baslangic(),p.bitis(),p.personel());
        // Arşivleme ile aynı asansör satırı, ardından teknisyen. Bekleme sonrası yeni sorgu güncel işleri görür.
        kaynaklar(sirket,a,true);
        var onceki = repo.onceki(sirket,o.kullaniciId(),p.istekId());
        if (onceki.isPresent()) return onceki.get();
        planSiniri(p.tarih(),false);
        cakismaKontrolu(sirket,a,null);

        if (dosyalar.size()!=p.kategoriler().size() || dosyalar.size()>5 ||
                dosyalar.stream().anyMatch(d -> d.isEmpty() || d.getSize()>10L*1024*1024) ||
                dosyalar.stream().mapToLong(MultipartFile::getSize).sum()>10L*1024*1024)
            throw hata("belgeler","En fazla 5 kategorili dosya ve toplam 10 MB yükleyin.");
        long dakika = Duration.between(a.baslangic(),a.bitis()).toMinutes();
        var plan = repo.kaydet(sirket,o.kullaniciId(),p,dakika)
                .orElseThrow(() -> hata("sablon","Asansör ve bakım türüne uygun bir şablon seçin."));
        belgeEkle(sirket, plan.id(), p.kategoriler(), dosyalar);
        repo.gecmis(sirket,plan.id(),o.kullaniciId());
        return plan;
    }

    @Transactional(propagation=Propagation.MANDATORY)
    void planSiniri(LocalDate tarih,boolean denetim) {
        int gun=denetim ? kurallar().denetimGun() : kurallar().bakimGun();
        if (gun>0 && tarih!=null && tarih.isAfter(LocalDate.now(saat).plusDays(gun)))
            throw hata("tarih","Planlama süresi platform sınırını aşıyor.");
    }

    @Transactional(propagation=Propagation.MANDATORY)
    public void asansorKilitle(long sirket, long asansor) {
        if (!repo.asansorVar(sirket,asansor,true)) throw hata("asansor","Aktif bir asansör seçin.");
    }

    @Transactional(propagation=Propagation.MANDATORY)
    public void sablonDegistir(long sirket, long id, long asansor, Tur tur, long sablon) {
        try {
            if (!repo.sablonDegistir(sirket,id,asansor,tur,sablon))
                throw hata("sablon","Asansör ve bakım türüne uygun bir şablon seçin.");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new AsansorApiException(HttpStatus.CONFLICT,"Bakımın kontrol listesi değiştirilemiyor.");
        }
    }

    @Transactional(propagation=Propagation.MANDATORY)
    public void belgeleriDegistir(long sirket, long id, List<Long> kaldir,
            List<Kategori> kategoriler, List<MultipartFile> dosyalar) {
        if (dosyalar.size()>5)
            throw hata("belgeler","Bir defada en fazla 5 belge ekleyin.");
        for (long belge : kaldir)
            if (!repo.belgeKaldir(sirket,id,belge))
                throw hata("belgeler","Referans belgesi bulunamadı.");
        belgeEkle(sirket,id,kategoriler,dosyalar);
    }

    private void belgeEkle(long sirket, long id, List<Kategori> kategoriler, List<MultipartFile> dosyalar) {
        for (int i=0;i<dosyalar.size();i++) {
            var dosya = dosyalar.get(i);
            if (dosya.isEmpty() || dosya.getSize()>10L*1024*1024)
                throw hata("belgeler","Boş olmayan, en fazla 10 MB dosya seçin.");
            try {
                String ad = DosyaBicimi.temizAd(dosya.getOriginalFilename());
                byte[] veri = dosya.getBytes();
                String mime = DosyaBicimi.dogrula(ad,veri,false);
                if (!mime.equalsIgnoreCase(dosya.getContentType())) throw hata("belgeler","Dosya türü içeriğiyle uyuşmuyor.");
                repo.belge(sirket,id,kategoriler.get(i),ad,mime,veri);
            } catch (IOException e) {
                throw hata("belgeler","Dosya okunamadı.");
            } catch (AsansorApiException e) {
                throw new AsansorApiException(e.getDurum(),e.getMessage(),Map.of("belgeler",e.getMessage()));
            }
        }
    }
}
