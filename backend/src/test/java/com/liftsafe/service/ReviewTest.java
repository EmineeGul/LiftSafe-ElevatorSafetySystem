package com.liftsafe.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.liftsafe.repository.RolRepository;

class ReviewTest {
    @Test
    void sadeceKayitliRolBulunur() {
        var depo = mock(RolRepository.class);
        when(depo.existsByAd("TEKNISYEN")).thenReturn(true);
        when(depo.existsByAd("BILINMEYEN")).thenReturn(false);
        var servis = new RolServisi(depo);

        // Kayıtlı rol ile bilinmeyen rolü ayırt et.
        boolean kayitli = servis.rolMevcutMu("TEKNISYEN");
        boolean bilinmeyen = servis.rolMevcutMu("BILINMEYEN");

        assertTrue(kayitli);
        assertFalse(bilinmeyen);
    }
}
