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
    private final BakimPlanlamaRepository repo;
    private final Clock saat;

    public BakimPlanlamaServisi(BakimPlanlamaRepository repo, Clock saat) {
        this.repo = repo;
        this.saat = saat;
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
        long sirket = AsansorServisi.sirketKimligi(o);
        zaman(a);
        kaynaklar(sirket,a,false);
        return denetle(sirket,a);
    }

    private Musaitlik denetle(long sirket, Aralik a) {
        boolean dolu = false;
        var personeller = new HashSet<Long>();
        var program = new ArrayList<Gorev>();
        for (var g : repo.gorevler(sirket,a.tarih())) {
            if (a.personel()!=null && a.personel().equals(g.personel())) program.add(g);
            if (!g.cakisir(a)) continue;
            if (g.asansor()==a.asansor()) dolu = true;
            if (g.personel()!=null) personeller.add(g.personel());
        }
        return new Musaitlik(dolu,personeller,program);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Yanit planla(OturumBilgisi o, Istek p, List<MultipartFile> dosyalar) {
        long sirket = AsansorServisi.sirketKimligi(o);
        var a = new Aralik(p.asansor(),p.tarih(),p.baslangic(),p.bitis(),p.personel());
        // Arşivleme ile aynı asansör satırı, ardından teknisyen. Bekleme sonrası yeni sorgu güncel işleri görür.
        kaynaklar(sirket,a,true);
        var onceki = repo.onceki(sirket,o.kullaniciId(),p.istekId());
        if (onceki.isPresent()) return onceki.get();
        zaman(a);
        var sonuc = denetle(sirket,a);
        var hatalar = new LinkedHashMap<String,String>();
        if (sonuc.asansorDolu()) hatalar.put("asansor","Asansörde açık görev var. Başka saat seçin.");
        if (sonuc.doluPersonel().contains(p.personel())) hatalar.put("personel","Başka teknisyen veya saat seçin.");
        if (!hatalar.isEmpty()) throw new AsansorApiException(HttpStatus.CONFLICT,"Bakım saatleri çakışıyor.",hatalar);

        if (dosyalar.size()!=p.kategoriler().size() || dosyalar.size()>5 ||
                dosyalar.stream().anyMatch(d -> d.isEmpty() || d.getSize()>10L*1024*1024) ||
                dosyalar.stream().mapToLong(MultipartFile::getSize).sum()>10L*1024*1024)
            throw hata("belgeler","En fazla 5 kategorili dosya ve toplam 10 MB yükleyin.");
        long dakika = Duration.between(a.baslangic(),a.bitis()).toMinutes();
        var plan = repo.kaydet(sirket,o.kullaniciId(),p,dakika)
                .orElseThrow(() -> hata("sablon","Asansör ve bakım türüne uygun bir şablon seçin."));
        // Bir dosya bile reddedilirse plan ve önceki belgeler de geri alınır.
        for (int i=0;i<dosyalar.size();i++) {
            var dosya = dosyalar.get(i);
            try {
                String ad = DosyaBicimi.temizAd(dosya.getOriginalFilename());
                byte[] veri = dosya.getBytes();
                String mime = DosyaBicimi.dogrula(ad,veri,false);
                if (!mime.equalsIgnoreCase(dosya.getContentType())) throw hata("belgeler","Dosya türü içeriğiyle uyuşmuyor.");
                repo.belge(sirket,plan.id(),p.kategoriler().get(i),ad,mime,veri);
            } catch (IOException e) {
                throw hata("belgeler","Dosya okunamadı.");
            } catch (AsansorApiException e) {
                throw new AsansorApiException(e.getDurum(),e.getMessage(),Map.of("belgeler",e.getMessage()));
            }
        }
        repo.gecmis(sirket,plan.id(),o.kullaniciId());
        return plan;
    }
}
