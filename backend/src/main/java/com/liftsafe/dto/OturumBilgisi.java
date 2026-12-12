package com.liftsafe.dto;

import java.util.List;

public record OturumBilgisi(Long kullaniciId, String ad, String soyad, String eposta,
                           List<String> roller, SirketBilgisi sirket) {

    public record SirketBilgisi(Long id, String ad) {
    }
}
