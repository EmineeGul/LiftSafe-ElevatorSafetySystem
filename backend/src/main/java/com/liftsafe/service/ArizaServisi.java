package com.liftsafe.service;

import com.liftsafe.dto.ArizaYaniti.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class ArizaServisi {
    private final ArizaRepository repo;
    private final Clock saat;

    public ArizaServisi(ArizaRepository repo, Clock saat) {
        this.repo = repo;
        this.saat = saat;
    }

    public Detay detay(OturumBilgisi oturum, long id) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        // Başka şirketin kaydıyla var olmayan kayıt aynı yanıtı verir.
        return repo.detay(sirket, id).orElseThrow(AsansorServisi::bulunamadi);
    }

    public List<Islem> islemGecmisi(OturumBilgisi oturum, long id) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        var islemler = repo.islemGecmisi(sirket, id);
        if (islemler.isEmpty() && repo.detay(sirket, id).isEmpty()) throw AsansorServisi.bulunamadi();
        return islemler;
    }

    public Filtreler filtreler(OturumBilgisi oturum) {
        return repo.filtreler(AsansorServisi.sirketKimligi(oturum));
    }

    public Liste liste(OturumBilgisi oturum, Sorgu q) {
        return sorgula(oturum, q, false);
    }

    public List<Satir> aktarilacaklar(OturumBilgisi oturum, Sorgu q) {
        return sorgula(oturum, q, true).kayitlar();
    }

    private Liste sorgula(OturumBilgisi oturum, Sorgu q, boolean tumu) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        int sayfa = q.sayfa() == null ? 1 : q.sayfa();
        int boyut = q.boyut() == null ? 10 : q.boyut();
        if (sayfa < 1 || !List.of(10, 25, 50).contains(boyut)) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Sayfa en az 1, boyut 10, 25 veya 50 olmalıdır.");
        }
        if (q.arama() != null && q.arama().length() > 200
                || q.kaynak() != null && q.kaynak().length() > 80
                || q.asansor() != null && q.asansor() < 1 || q.personel() != null && q.personel() < 1
                || q.baslangic() != null && q.bitis() != null && q.baslangic().isAfter(q.bitis())
                || q.sira() != null && !ArizaRepository.SIRALAR.containsKey(q.sira())
                || q.yon() != null && !List.of("ASC", "DESC").contains(q.yon())) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Arıza filtrelerini ve sıralamayı kontrol edin.");
        }
        return repo.liste(sirket, q, sayfa, boyut, saat.getZone(), tumu);
    }

    public Istatistikler istatistikler(OturumBilgisi oturum) {
        return repo.istatistikler(AsansorServisi.sirketKimligi(oturum));
    }

    public List<Ay> aylik(OturumBilgisi oturum, int ay) {
        long sirket = AsansorServisi.sirketKimligi(oturum);
        if (!List.of(3, 6, 12).contains(ay)) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Ay sayısı 3, 6 veya 12 olmalıdır.");
        }
        LocalDate ilkAy = LocalDate.now(saat).withDayOfMonth(1).minusMonths(ay - 1L);
        return repo.aylik(sirket, ilkAy, ay, saat.getZone());
    }

    public List<Dagilim> dagilim(OturumBilgisi oturum) {
        return repo.dagilim(AsansorServisi.sirketKimligi(oturum));
    }
}
