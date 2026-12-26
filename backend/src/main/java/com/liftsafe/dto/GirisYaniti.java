package com.liftsafe.dto;

public record GirisYaniti(String token, OturumBilgisi kullanici, String acilis, Integer boyut) {
    public GirisYaniti(String token, OturumBilgisi kullanici) {
        this(token, kullanici, null, null);
    }

    @Override
    public String toString() {
        return "GirisYaniti";
    }
}
