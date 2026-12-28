package com.liftsafe.service;

import com.liftsafe.dto.BakimPlani.Aralik;
import com.liftsafe.dto.DenetimPlani.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.DenetimRepository;
import com.liftsafe.repository.ArizaKayitRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.HashSet;

@Service
public class DenetimPlanlamaServisi {
    private final DenetimRepository repo;
    private final BakimPlanlamaServisi takvim;

    private final ArizaKayitRepository gorevler;

    public DenetimPlanlamaServisi(DenetimRepository repo, BakimPlanlamaServisi takvim,
                                  ArizaKayitRepository gorevler) {
        this.gorevler = gorevler;
        this.repo = repo;
        this.takvim = takvim;
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Yanit planla(OturumBilgisi oturum, Istek p) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        takvim.planSiniri(p.tarih(),true);
        takvim.araligiDogrulaVeKilitle(sirket,
                new Aralik(p.asansor(), p.tarih(), p.baslangic(), p.bitis(), p.personel()), null);
        if (p.arizaId() != null && !repo.arizaVar(sirket, p.asansor(), p.arizaId()))
            throw iliskiHatasi("arizaId");
        if (p.bakimId() != null && !repo.bakimVar(sirket, p.asansor(), p.bakimId()))
            throw iliskiHatasi("bakimId");
        return repo.planla(sirket, oturum.kullaniciId(), p, kapsam(sirket,p));
    }

    private AsansorApiException iliskiHatasi(String alan) {
        String mesaj = "Seçilen asansöre ait bir kayıt seçin.";
        return new AsansorApiException(HttpStatus.BAD_REQUEST, mesaj, Map.of(alan, mesaj));
    }

    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public Detay detay(OturumBilgisi oturum, long asansor, String tur) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        // V16 türleri hem serbest metin hem de kod olarak saklanabiliyor.
        String ad = tur.toLowerCase(java.util.Locale.ROOT).replace("ı","i").replace("\u0307","");
        return repo.planDetayi(sirket, asansor, ad.contains("ariza"), ad.contains("bakim"))
                .orElseThrow(AsansorServisi::bulunamadi);
    }

    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public Program program(OturumBilgisi oturum, Aralik aralik) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        // Takvim önce asansör ve teknisyenin şirkete ait olduğunu doğrular.
        var sonuc = takvim.musaitlik(oturum, aralik);
        return new Program(sonuc, aralik.personel() == null ? java.util.List.of()
                : gorevler.aktifGorevler(sirket, aralik.personel()));
    }

    @Transactional(readOnly=true)
    public List<Sablon> sablonlar(OturumBilgisi oturum, long asansor, String tur) {
        return repo.sablonlar(AsansorServisi.sirketKimligi(oturum),asansor,tur,null).stream()
                .filter(this::gecerli).toList();
    }

    private boolean gecerli(Sablon s) {
        var kodlar = new HashSet<String>();
        return !s.kategoriler().isEmpty() && s.kategoriler().stream().allMatch(k ->
                k.kod()!=null && !k.kod().isBlank() && kodlar.add(k.kod()) &&
                k.ad()!=null && !k.ad().isBlank() && k.maddeler()!=null && !k.maddeler().isEmpty() &&
                k.maddeler().stream().allMatch(m -> m!=null && !m.isBlank()));
    }

    private Sablon kapsam(long sirket, Istek p) {
        var sablon = repo.sablonlar(sirket,p.asansor(),p.tur(),p.sablonId()).stream()
                .filter(s -> s.surum()==p.sablonSurumu() && gecerli(s)).findFirst()
                .orElseThrow(() -> sablonHatasi("sablonId","Geçerli ve aktif bir şablon sürümü seçin."));
        // Kapsamı kilitli şablon sürümünden oluştur.
        var kodlar = new HashSet<>(p.kategoriKodlari());
        var secilen = sablon.kategoriler().stream().filter(k -> kodlar.contains(k.kod())).toList();
        if (kodlar.isEmpty() || kodlar.size()!=p.kategoriKodlari().size() || secilen.size()!=kodlar.size())
            throw sablonHatasi("kategoriKodlari","Şablondan en az bir kategori seçin. Kodlar benzersiz olmalıdır.");
        if (sablon.kategoriler().stream().anyMatch(k -> k.zorunlu() && !kodlar.contains(k.kod())))
            throw sablonHatasi("kategoriKodlari","Zorunlu kategoriler kaldırılamaz.");
        return new Sablon(sablon.id(),sablon.ad(),sablon.surum(),secilen);
    }

    private AsansorApiException sablonHatasi(String alan, String mesaj) {
        return new AsansorApiException(HttpStatus.BAD_REQUEST,mesaj,Map.of(alan,mesaj));
    }

    public int dogrula(OturumBilgisi oturum, long asansor, List<MultipartFile> belgeler) {
        if (!repo.aktifAsansor(AsansorServisi.sirketKimligi(oturum), asansor))
            throw AsansorServisi.bulunamadi();
        return oku(belgeler).size();
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Yanit belgeliPlanla(OturumBilgisi oturum, Istek p, List<MultipartFile> belgeler) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        var dosyalar = oku(belgeler);
        var sonuc = planla(oturum,p);
        for (var b : dosyalar) repo.belge(sirket,sonuc.id(),b.ad(),b.mime(),b.veri());
        return sonuc;
    }

    private record Belge(String ad, String mime, byte[] veri) {}

    private List<Belge> oku(List<MultipartFile> belgeler) {
        if (belgeler.isEmpty() || belgeler.size()>5 ||
                belgeler.stream().mapToLong(MultipartFile::getSize).sum()>10L*1024*1024)
            throw belgeHatasi("En fazla 5 belge ve toplam 10 MB yükleyin.");
        return belgeler.stream().map(d -> {
            try {
                String ad = DosyaBicimi.temizAd(d.getOriginalFilename());
                byte[] veri = d.getBytes();
                String mime = DosyaBicimi.dogrula(ad,veri,false);
                if (!mime.equalsIgnoreCase(d.getContentType()))
                    throw belgeHatasi("Dosya türü içeriğiyle uyuşmuyor.");
                return new Belge(ad,mime,veri);
            } catch (java.io.IOException e) {
                throw belgeHatasi("Belge okunamadı.");
            }
        }).toList();
    }

    private AsansorApiException belgeHatasi(String mesaj) {
        return new AsansorApiException(HttpStatus.BAD_REQUEST,mesaj,Map.of("belgeler",mesaj));
    }
}
