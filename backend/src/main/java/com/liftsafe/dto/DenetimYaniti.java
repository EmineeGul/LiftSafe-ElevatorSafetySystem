package com.liftsafe.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface DenetimYaniti {
    record Sorgu(String arama, String kod, String tur, String personel, String sonuc, String durum,
                 String tarih, LocalDate baslangic, LocalDate bitis, Integer sayfa, Integer boyut) {}
    record Satir(long id, long asansorId, String numara, String kod, String bina, String tur, String personel,
                 LocalDate planlanan, LocalDate gerceklesen, String durum, String teknikSonuc,
                 boolean yenidenBekliyor, long bulgu, long acik, long kritik, boolean geciken) {}
    record Liste(List<Satir> kayitlar, long toplam, int sayfa, int sayfaBoyutu, long sayfaSayisi) {}
    record Ay(LocalDate ay, long planlanan, long tamamlanan, long geciken) {}
    record Ozet(Map<String,Long> sayilar, List<Ay> aylar, Map<String,Long> dagilim,
                long acik, long kritik, long yakin, long yeniden, List<Satir> uyarilar,
                List<String> kodlar, List<String> turler, List<String> personeller) {}
}
