package com.liftsafe.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
class ReviewTest {
    static String clean(String input) { return DosyaBicimi.temizAd(input); }
    @org.junit.jupiter.api.Test void boundary() {
        assertEquals("x".repeat(249) + ".abcde", clean("x".repeat(256) + ".abcde"));
    }
}
