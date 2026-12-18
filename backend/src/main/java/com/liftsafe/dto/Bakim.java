package com.liftsafe.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class Bakim {
    private Bakim() {}
    public enum Tur { PERIYODIK, ONLEYICI, DUZELTICI, ARIZA_SONRASI }
    public enum Durum { PLANLANDI, DEVAM_EDIYOR, TAMAMLANDI, GECIKTI, IPTAL_EDILDI }
    public enum Oncelik { DUSUK, NORMAL, YUKSEK, KRITIK }
    public enum Sonuc { SORUN_TESPIT_EDILMEDI, DUZELTICI_ISLEM_GEREKLI, KRITIK_BULGU_TESPIT_EDILDI }
    public enum Sira { numara, tarih, oncelik, durum }
    public enum Yon { ASC, DESC }
    public record Sorgu(String arama, Long asansor, Tur tur, Durum durum, Long personel, Oncelik oncelik,
                        LocalDate baslangic, LocalDate bitis, Integer sayfa, Integer boyut, Sira sira, Yon yon) {}
    public record Satir(long id, String numara, String kod, String bina, boolean arsiv, String personel,
                        Tur tur, Durum durum, Oncelik oncelik, Sonuc sonuc, LocalDate tarih,
                        LocalDate gerceklesme, int gun) {}
    public record Liste(List<Satir> kayitlar, long toplam, long sayfaSayisi, int sayfa, int sayfaBoyutu) {}
    public record Ay(LocalDate ay, long planlanan, long tamamlanan, long geciken) {}
    public record Secenek(long id, String ad) {}
    public record Secenekler(List<Secenek> asansor, List<Secenek> personel, LocalDate bugun) {}
    public record Ozet(Map<String,Long> sayilar, long gecikenAsansor) {}
}
