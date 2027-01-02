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

    private final OturumBilgisi yetkili = new OturumBilgisi(1L, "A", "B", "", List.of("SUPER_ADMIN"), null);

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
        "0,-1,10.05,Ödenmedi,Gecikti", "0,0,10.05,Ödenmedi,Bekliyor",
        "0.06,1,9.99,Kısmi ödeme,Bekliyor", "10.04,-1,0.01,Kısmi ödeme,Gecikti",
        "10.05,-1,0,Ödendi,Kapalı", "11,0,0,Ödendi,Kapalı"
    })
    void tahsilatVeVadeFaturaDurumunuBelirler(BigDecimal alinan, int gun, BigDecimal bakiye,
                                             String durum, String vade) {
        var db = mock(JdbcTemplate.class);
        var servis = new FinansServisi(db, null);
        var liste = faturalar(gun);
        var fatura = liste.get(0);
        fatura.remove("kalan");
        fatura.remove("vadeDurumu");
        fatura.put("tarih", java.sql.Date.valueOf(son));
        fatura.put("tutar", new BigDecimal("10.05"));
        fatura.put("alinan", alinan);
        when(db.queryForObject(anyString(), eq(Boolean.class))).thenReturn(true);
        when(db.queryForList(anyString(), any(Object[].class))).thenReturn(liste);

        var sonuc = servis.oku(yetkili, null, son, son, 1, "faturalar");

        assertEquals(liste, sonuc);
        assertEquals(0, bakiye.compareTo((BigDecimal) fatura.get("kalan")));
        assertEquals(durum, fatura.get("durum"));
        assertEquals(vade, fatura.get("vadeDurumu"));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
        "0,,2024-03-01", "7,,2024-03-01", "1,,9999-01-01", "1,,0001-01-01",
        "1,2024-03-02,2024-03-01", "6,2023-09-30,2024-03-01"
    })
    void gecersizFinansDonemiSorgulanmaz(int ay, LocalDate ilk, LocalDate bitis) {
        var db = mock(JdbcTemplate.class);
        var servis = new FinansServisi(db, null);

        var hata = assertThrows(com.liftsafe.exception.AsansorApiException.class,
                () -> servis.oku(yetkili, null, ilk, bitis, ay, "odemeler"));

        assertEquals(400, hata.getDurum().value());
        verifyNoInteractions(db);
    }
}
