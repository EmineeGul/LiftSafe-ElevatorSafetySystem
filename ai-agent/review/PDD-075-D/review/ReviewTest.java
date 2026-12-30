package com.liftsafe.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.liftsafe.repository.RolRepository;
class ReviewTest {
    @Test void mockitoBoundary() throws Exception {
        var roles = mock(RolRepository.class);
        when(roles.existsByAd("TEKNISYEN")).thenReturn(true);
        assertTrue(new RolServisi(roles).rolMevcutMu("TEKNISYEN"));
    }
}
