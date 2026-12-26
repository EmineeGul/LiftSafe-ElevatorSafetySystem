package com.liftsafe.unit.service;

import com.liftsafe.dto.DenetimYaniti.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.DenetimRepository;
import com.liftsafe.service.DenetimServisi;
import java.time.*;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DenetimServisiTest {
    private final DenetimRepository repo = mock(DenetimRepository.class);
    private final Clock saat = Clock.fixed(Instant.parse("2026-12-31T22:00:00Z"), ZoneId.of("Europe/Istanbul"));
    private final LocalDate bugun = LocalDate.of(2027, 1, 1);
    private final DenetimServisi servis = new DenetimServisi(repo, saat);
    private final OturumBilgisi admin = new OturumBilgisi(7L, "A", "B", null,
            List.of("SIRKET_ADMIN"), new OturumBilgisi.SirketBilgisi(9L, "Şirket"));

    private Satir satir(long id, String durum, int gun, int kritik) {
        boolean tamam = durum.equals("TAMAMLANDI");
        return new Satir(id, 1, "D"+id, "A1", "B", "Yıllık", null, bugun.plusDays(gun),
                tamam ? bugun : null, durum, tamam ? "UYGUN" : null, false, kritik, kritik, kritik,
                gun < 0 && durum.equals("PLANLANDI"));
    }

    @Test
    void yakinPlanlarBugunVeYedinciGunuIcerirIptalleriDislar() {
        when(repo.kayitlar(9, bugun)).thenReturn(List.of(satir(1,"PLANLANDI",0,0),
                satir(2,"PLANLANDI",7,0), satir(3,"PLANLANDI",8,0), satir(4,"IPTAL_EDILDI",2,5),
                satir(5,"TAMAMLANDI",-1,0)));
        var ozet = servis.ozet(admin);
        assertEquals(2, ozet.yakin());
        assertEquals(0, ozet.kritik());
        assertEquals(Map.of("UYGUN", 1L), ozet.dagilim());
        assertEquals(new Ay(bugun.minusMonths(1),1,0,0), ozet.aylar().get(4));
        assertEquals(new Ay(bugun,3,1,0), ozet.aylar().get(5));
    }

    @Test
    void uyariSayisiTumunuKapsarIlkUcKritikSayisiVeTariheGoreSiralidir() {
        var geciken = satir(1,"PLANLANDI",-1,0);
        var ilk = satir(2,"PLANLANDI",4,3);
        var erken = satir(3,"PLANLANDI",1,1);
        var gec = satir(4,"PLANLANDI",3,1);
        when(repo.kayitlar(9, bugun)).thenReturn(List.of(geciken, gec, erken, ilk));
        var ozet = servis.ozet(admin);
        assertEquals(4L, ozet.sayilar().get("UYARI"));
        assertEquals(List.of(ilk, erken, gec), ozet.uyarilar());
        assertEquals(1L, ozet.sayilar().get("GECIKEN"));
    }

    @Test
    void tersTarihAraligiAktarimdaDaReddedilir() {
        var q = new Sorgu(null,null,null,null,null,null,"planlanan",bugun,bugun.minusDays(1),1,10);
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(AsansorApiException.class,
                () -> servis.aktarilacaklar(admin,q)).getDurum());
        verifyNoInteractions(repo);
    }

    @Test
    void aktarimSayfaSiniriniKaldirirSirketVeFiltreyiKorur() {
        var q = new Sorgu("A1",null,null,null,null,"UYARI","planlanan",bugun,bugun,2,5);
        var satir = satir(1,"PLANLANDI",0,1);
        when(repo.liste(9,bugun,q,2,5,true)).thenReturn(new Liste(List.of(satir),1,1,5,1));
        assertEquals(List.of(satir), servis.aktarilacaklar(admin,q));
    }
}
