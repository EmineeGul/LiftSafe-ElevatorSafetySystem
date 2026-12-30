package com.liftsafe.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ReviewTest {
    @Test void junitBoundary() throws Exception {
        assertEquals("x".repeat(249) + ".abcde", DosyaBicimi.temizAd("x".repeat(256) + ".abcde"));
    }
}
