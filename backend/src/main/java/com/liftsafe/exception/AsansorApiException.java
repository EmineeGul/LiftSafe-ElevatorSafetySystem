package com.liftsafe.exception;

import org.springframework.http.HttpStatus;
import java.util.Map;

public class AsansorApiException extends RuntimeException {
    private final HttpStatus durum;
    private final Map<String, String> alanlar;

    public AsansorApiException(HttpStatus durum, String mesaj) {
        this(durum, mesaj, Map.of());
    }

    public AsansorApiException(HttpStatus durum, String mesaj, Map<String, String> alanlar) {
        super(mesaj);
        this.durum = durum;
        this.alanlar = Map.copyOf(alanlar);
    }

    public HttpStatus getDurum() { return durum; }
    public Map<String, String> getAlanlar() { return alanlar; }
}
