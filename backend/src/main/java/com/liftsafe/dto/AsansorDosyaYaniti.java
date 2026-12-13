package com.liftsafe.dto;

import java.time.OffsetDateTime;

// Dosya listesi yalnizca metadata dondurur. Icerik ayri bir yetkili uctan gelir.
public record AsansorDosyaYaniti(Long id, String dosyaAdi, String icerikTuru, int boyut,
        OffsetDateTime yuklemeTarihi, Boolean ana, String belgeTuru) {}
