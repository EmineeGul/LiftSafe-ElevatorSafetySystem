package com.liftsafe.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record AsansorGecmisYaniti(List<Satir> kayitlar, int toplamSayfa, long toplam) {
    public record Satir(Long id, OffsetDateTime tarih, String tur, String kullanici, String aciklama) {}
}
