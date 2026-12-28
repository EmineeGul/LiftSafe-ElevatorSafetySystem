package com.liftsafe.unit.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.MerkeziDenetimServisi;
import com.liftsafe.service.MerkeziDenetimServisi.Filtre;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class MerkeziDenetimTest {
    private final MerkeziDenetimServisi servis=new MerkeziDenetimServisi(null,null,null);
    private final OturumBilgisi admin=new OturumBilgisi(1L,"","","",List.of("SUPER_ADMIN"),null);

    @Test void okumaYetkisi() {
        assertThrows(AccessDeniedException.class,()->servis.liste(null,null));
        var o=new OturumBilgisi(2L,"","","",List.of("SIRKET_ADMIN"),null);
        assertThrows(AccessDeniedException.class,()->servis.detay(o,"GUV-1"));
    }

    @Test void aktarimYetkisi() {
        for (String bicim:List.of("csv","xlsx","pdf"))
            assertThrows(AccessDeniedException.class,()->servis.rapor(
                new OturumBilgisi(2L,"","","",List.of("SIRKET_ADMIN"),null),null,bicim,UUID.randomUUID()));
    }

    @Test void tarihSiniri() {
        var son=LocalDate.of(2025,12,31);
        var f=new Filtre(son.minusDays(93),son,null,null,null,null,null,null,null,null,null,null,null,null);
        assertEquals(400,assertThrows(ResponseStatusException.class,
            ()->servis.rapor(admin,f,"csv",UUID.randomUUID())).getStatusCode().value());
    }

    @Test void gecersizKaynakVeSiralama() {
        for (String no:List.of("XXX-1","GUV--1","GUV-9999999999999999999"))
            assertThrows(ResponseStatusException.class,()->servis.detay(admin,no));
        var f=new Filtre(null,null,null,null,null,null,null,null,null,null,"zaman desc",null,null,null);
        assertThrows(ResponseStatusException.class,()->servis.liste(admin,f));
    }
}
