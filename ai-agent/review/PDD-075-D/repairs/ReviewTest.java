package com.liftsafe.service;
import static org.junit.jupiter.api.Assertions.*;
class ReviewTest {
    @org.junit.jupiter.api.Test void check() {
        assertEquals("rapor___1.pdf", DosyaBicimi.temizAd("../../klasor\\rapor:\r\n1.pdf"));
        assertEquals("dosya", DosyaBicimi.temizAd("../"));
        assertEquals("dosya", DosyaBicimi.temizAd(null));
        assertEquals("a".repeat(251) + ".PDF", DosyaBicimi.temizAd("a".repeat(300) + ".PDF"));
    }
}
