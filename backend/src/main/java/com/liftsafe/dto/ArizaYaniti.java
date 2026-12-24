package com.liftsafe.dto;

import com.liftsafe.entity.ArizaDurumu;
import com.liftsafe.entity.ArizaOnceligi;
import com.liftsafe.entity.ArizaTuru;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class ArizaYaniti {
    private ArizaYaniti() {}

    public record Sorgu(String arama, Long asansor, ArizaTuru tur, ArizaOnceligi oncelik,
                        ArizaDurumu durum, Boolean acik, Long personel, String kaynak,
                        LocalDate baslangic, LocalDate bitis, Boolean kritik, Boolean atanmamis,
                        String sira, String yon, Integer sayfa, Integer boyut) {}
    public record Secenek(long id, String ad) {}
    public record Filtreler(List<Secenek> asansorler, List<Secenek> personeller, List<String> kaynaklar,
                            List<String> kanallar) {
        public Filtreler(List<Secenek> asansorler, List<Secenek> personeller, List<String> kaynaklar) {
            this(asansorler, personeller, kaynaklar, List.of());
        }

        public List<ArizaTuru> getTurler() { return List.of(ArizaTuru.values()); }
    }

    public record Satir(long id, String numara, long asansorId, String kod, String bina,
                        String baslik, ArizaTuru tur, String bildirimKaynagi, ArizaOnceligi oncelik,
                        ArizaDurumu durum, Long sorumluPersonelId, String personel,
                        OffsetDateTime bildirimZamani, OffsetDateTime mudahaleBaslangici,
                        OffsetDateTime cozumZamani, BigDecimal ilkMudahaleSaniye) {}
    public record Liste(List<Satir> kayitlar, long toplam, long sayfaSayisi, int sayfa, int sayfaBoyutu) {}
    public record Sayilar(long toplam, long acik, long mudahaleBekliyor, long mudahaleEdiliyor,
                          long cozumlendi, long kritikAcik) {}
    public record Performans(BigDecimal ortalamaIlkMudahaleSaniye, BigDecimal ortalamaCozumSaniye,
                             Long hedefSuresiniAsanAcik, Long buAyTekrarlayan, List<String> eksikPolitikalar) {}
    public record Istatistikler(Sayilar sayilar, Performans performans) {}
    public record Ay(LocalDate ay, long bildirilen, long cozumlenen) {}
    public record Dagilim(ArizaTuru tur, long sayi) {}
}
