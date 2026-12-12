package com.liftsafe.dto;

public record GirisIstegi(String eposta, String parola) {

    @Override
    public String toString() {
        return "GirisIstegi";
    }
}
