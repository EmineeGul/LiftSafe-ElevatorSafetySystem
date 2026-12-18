package com.liftsafe.dto;

import java.util.List;

public record AsansorIstatistikYaniti(long toplam, long uygun, long kosullu, long uygunsuz,
        long degerlendirilmedi, long geciken, long yaklasan, List<Konum> konumlar, long aktif, long arsivlenen, int saklamaGun) {
    public record Konum(String il, String ilce) {}
}
