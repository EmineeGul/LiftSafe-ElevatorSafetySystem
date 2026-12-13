package com.liftsafe.dto;

import java.util.List;

public record AsansorListeYaniti(List<AsansorListeSatiri> kayitlar, long toplam, int sayfaSayisi) {}
