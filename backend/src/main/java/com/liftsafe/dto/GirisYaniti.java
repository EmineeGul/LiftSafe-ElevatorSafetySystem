package com.liftsafe.dto;

public record GirisYaniti(String token, OturumBilgisi kullanici) {

    @Override
    public String toString() {
        return "GirisYaniti";
    }
}
