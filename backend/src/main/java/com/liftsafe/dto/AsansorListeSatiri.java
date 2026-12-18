package com.liftsafe.dto;

import java.time.LocalDate;

public record AsansorListeSatiri(Long id, String kod, String ad, String bina, String il, String ilce,
        String marka, String model, String tur, Integer kapasite, Integer kisiSayisi,
        LocalDate sonBakim, LocalDate sonrakiBakim, String uygunluk, String kayitDurumu, String bakimDurumu, long surum, Arsiv.Bilgi arsiv) {}
