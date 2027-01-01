package com.liftsafe.unit.service;

import com.liftsafe.dto.DenetimYaniti.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.repository.DenetimRepository;
import com.liftsafe.service.DenetimServisi;
import java.time.*;
import java.util.List;
import org.junit.jupiter.api.Test;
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
    void aktarimSayfaSiniriniKaldirirSirketVeFiltreyiKorur() {
        var q = new Sorgu("A1",null,null,null,null,"UYARI","planlanan",bugun,bugun,2,5);
        var satir = satir(1,"PLANLANDI",0,1);
        when(repo.liste(9,bugun,q,2,5,true)).thenReturn(new Liste(List.of(satir),1,1,5,1));
        assertEquals(List.of(satir), servis.aktarilacaklar(admin,q));
    }
}
