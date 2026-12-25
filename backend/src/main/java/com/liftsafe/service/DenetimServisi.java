package com.liftsafe.service;

import com.liftsafe.dto.DenetimYaniti.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.DenetimRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class DenetimServisi {
    private final DenetimRepository repo;
    private final Clock saat;

    public DenetimServisi(DenetimRepository repo, Clock saat) {
        this.repo = repo;
        this.saat = saat;
    }

    public Liste liste(OturumBilgisi oturum, Sorgu q) {
        return sorgula(oturum,q,false);
    }

    public List<Satir> aktarilacaklar(OturumBilgisi oturum, Sorgu q) {
        return sorgula(oturum,q,true).kayitlar();
    }

    private Liste sorgula(OturumBilgisi oturum, Sorgu q, boolean tumu) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        int sayfa = q.sayfa()==null ? 1 : q.sayfa();
        int boyut = q.boyut()==null ? 10 : q.boyut();
        if (sayfa<1 || !List.of(5,10,20,50).contains(boyut)
                || q.arama()!=null && q.arama().length()>200
                || q.baslangic()!=null && q.bitis()!=null && q.baslangic().isAfter(q.bitis())
                || q.tarih()!=null && !List.of("planlanan","gerceklesen").contains(q.tarih())
                || q.durum()!=null && !List.of("","PLANLANDI","DEVAM_EDIYOR","TAMAMLANDI","GECIKEN",
                    "IPTAL_EDILDI","UYARI","TARIHLER").contains(q.durum())) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Denetim filtreleri geçersiz.");
        }
        return repo.liste(sirket,LocalDate.now(saat),q,sayfa,boyut,tumu);
    }

    public Ozet ozet(OturumBilgisi oturum) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        var bugun = LocalDate.now(saat);
        var kayitlar = repo.kayitlar(sirket,bugun);
        var kodlar = repo.tarihKodlari(sirket);
        var sayilar = kayitlar.stream().collect(Collectors.groupingBy(Satir::durum,Collectors.counting()));
        sayilar.put("TOPLAM",(long)kayitlar.size());
        sayilar.put("TARIHLER",(long)kodlar.size());
        sayilar.put("GECIKEN",kayitlar.stream().filter(Satir::geciken).count());
        var aktif = kayitlar.stream().filter(r -> !"IPTAL_EDILDI".equals(r.durum())).toList();
        var uyarilar = aktif.stream().filter(r -> r.kritik()>0 || r.geciken())
                .sorted(Comparator.comparingLong(Satir::kritik).reversed()
                    .thenComparing(Satir::planlanan,Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparingLong(Satir::id)).toList();
        sayilar.put("UYARI",(long)uyarilar.size());
        var tamam = aktif.stream().filter(r -> "TAMAMLANDI".equals(r.durum())).toList();
        var dagilim = tamam.stream().filter(r -> r.teknikSonuc()!=null)
                .collect(Collectors.groupingBy(Satir::teknikSonuc,TreeMap::new,Collectors.counting()));
        var aylar = new ArrayList<Ay>();
        for (int i=5;i>=0;i--) {
            var ay = bugun.withDayOfMonth(1).minusMonths(i);
            var plan = aktif.stream().filter(r -> r.planlanan()!=null && ay.equals(r.planlanan().withDayOfMonth(1))).toList();
            aylar.add(new Ay(ay,plan.size(),tamam.stream().filter(r -> ay.equals(r.gerceklesen().withDayOfMonth(1))).count(),
                    plan.stream().filter(Satir::geciken).count()));
        }
        long yakin = aktif.stream().filter(r -> "PLANLANDI".equals(r.durum()) && !r.planlanan().isBefore(bugun)
                && !r.planlanan().isAfter(bugun.plusDays(7))).count();
        var tumKodlar = new TreeSet<>(kodlar);
        kayitlar.forEach(r -> tumKodlar.add(r.kod()));
        return new Ozet(sayilar,aylar,dagilim,aktif.stream().mapToLong(Satir::acik).sum(),
                aktif.stream().mapToLong(Satir::kritik).sum(),yakin,aktif.stream().filter(Satir::yenidenBekliyor).count(),
                uyarilar.stream().limit(3).toList(),List.copyOf(tumKodlar),
                kayitlar.stream().map(Satir::tur).distinct().sorted().toList(),
                kayitlar.stream().map(Satir::personel).filter(Objects::nonNull).distinct().sorted().toList());
    }
}
