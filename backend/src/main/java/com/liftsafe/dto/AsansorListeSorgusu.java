package com.liftsafe.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AsansorListeSorgusu(
        @Size(max = 250) String arama, @Size(max = 30) String tur, @Size(max = 100) String il,
        @Size(max = 100) String ilce, @Size(max = 201) String konum,
        @Pattern(regexp = "uygun|kosullu|uygunsuz|degerlendirilmedi") String uygunluk,
        @Pattern(regexp = "Aktif|Pasif") String kayitDurumu,
        @Pattern(regexp = "Güncel|Yaklaşan|Gecikmiş|Bakım Planı Oluşturulmadı") String bakimDurumu,
        @Min(0) @Max(1000000) Integer sayfa, @Min(1) @Max(100) Integer boyut,
        @Pattern(regexp = "kod|bina|sonBakim|sonrakiBakim") String sirala,
        @Pattern(regexp = "asc|desc") String yon) {}
