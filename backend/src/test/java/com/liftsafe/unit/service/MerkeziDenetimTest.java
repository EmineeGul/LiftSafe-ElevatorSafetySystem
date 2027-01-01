package com.liftsafe.unit.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.MerkeziDenetimServisi;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import static org.junit.jupiter.api.Assertions.*;

class MerkeziDenetimTest {
    private final MerkeziDenetimServisi servis=new MerkeziDenetimServisi(null,null,null);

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
}
