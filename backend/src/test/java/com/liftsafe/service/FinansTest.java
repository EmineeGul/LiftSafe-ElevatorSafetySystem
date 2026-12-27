package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class FinansTest {
    private final LocalDate son=LocalDate.of(2024,3,1);

    @Test void yetkisizFinansErisimiDbOncesindeKesilir() {
        var db=mock(JdbcTemplate.class);
        var finans=new FinansServisi(db,null);
        var tahsilat=new TahsilatServisi(db,null);
        var admin=new OturumBilgisi(1L,"A","B","",List.of("SIRKET_ADMIN"),null);
        assertThrows(AccessDeniedException.class,()->finans.oku(admin,1L,null,null,6,"ozet"));
        assertThrows(AccessDeniedException.class,()->tahsilat.uygula(admin,1,null,null));
        assertThrows(AccessDeniedException.class,()->tahsilat.belge(admin,1,"dekont",1));
        verifyNoInteractions(db);
    }

    private List<Map<String,Object>> faturalar(int... gunler) {
        List<Map<String,Object>> liste=new ArrayList<>();
        for (int g:gunler) liste.add(new HashMap<>(Map.of("vade",java.sql.Date.valueOf(son.plusDays(g)),
            "vadeDurumu",g<0?"Gecikti":"Bekliyor","kalan",new BigDecimal("0.11"))));
        return liste;
    }

    @Test void yaslandirmaEsikleriVeKuruslar() {
        var liste=faturalar(0,-1,-30,-31,-60,-61,-90,-91,-150);
        var sonuc=FinansListeServisi.alacaklar(liste,"yas",son.minusMonths(5),son,7);
        assertEquals(List.of("1–30 gün","31–60 gün","61–90 gün","91+ gün"),
            sonuc.stream().map(x->x.get("aralik")).toList());
        for (var x:sonuc) {
            assertEquals(2,x.get("adet"));
            assertEquals(new BigDecimal("0.22"),x.get("kalan"));
        }
    }

    @Test void yaklasanVadelerBugunuVeSonGunuIcerir() {
        var liste=faturalar(-1,0,7,8,15,16,30,31);
        for (var gun:List.of(7,15,30)) {
            var sonuc=FinansListeServisi.alacaklar(liste,"yaklasan",son.minusMonths(5),son,gun);
            assertEquals(liste.subList(1,gun==7?3:gun==15?5:7),sonuc);
        }
    }
}
