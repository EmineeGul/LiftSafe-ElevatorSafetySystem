package com.liftsafe.dto;

import java.util.List;

public record AsansorIstatistikYaniti(long toplam, long uygun, long kosullu, long uygunsuz,
        long degerlendirilmedi, long geciken, long yaklasan, List<Konum> konumlar) {
    public record Konum(String il, String ilce) {}
}
