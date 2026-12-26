package com.liftsafe.dto;

public record GirisIstegi(String eposta, String parola, String yeniParola, String tekrar) {
    public GirisIstegi(String eposta, String parola) { this(eposta,parola,null,null); }

    @Override
    public String toString() {
        return "GirisIstegi";
    }
}
