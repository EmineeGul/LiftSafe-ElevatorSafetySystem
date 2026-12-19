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

@Service
@Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
public class BakimServisi {
    private final BakimRepository repo;
    private final Clock saat;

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

    public Detay detay(OturumBilgisi o, long id) {
        return repo.detay(AsansorServisi.sirketKimligi(o), LocalDate.now(saat), id)
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND, "Bakım kaydı bulunamadı."));
    }

    public Gecmis gecmis(OturumBilgisi o, long id, GecmisSorgu q) {
        long sirket = AsansorServisi.sirketKimligi(o);
        int sayfa = q.sayfa()==null ? 1 : q.sayfa();
        int boyut = q.boyut()==null ? 10 : q.boyut();
        if (sayfa<1 || !List.of(10,25,50).contains(boyut) || q.kullanici()!=null && q.kullanici()<1
                || q.tur()!=null && q.tur().length()>80
                || q.bitis()!=null && (q.bitis().getYear()>9999 || q.baslangic()!=null && q.baslangic().isAfter(q.bitis())))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"İşlem geçmişi filtrelerini kontrol edin.");
        return repo.gecmis(sirket,id,q,sayfa,boyut)
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND,"Bakım kaydı bulunamadı."));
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
