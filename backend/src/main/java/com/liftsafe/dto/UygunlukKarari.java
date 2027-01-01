package com.liftsafe.dto;

import com.liftsafe.entity.Asansor.Uygunluk;

public record UygunlukKarari(long surum, String denetimNo, String teknikSonuc, boolean yeniden,
                             String bakimNo, String bakimSonucu, long acik, long kritik) {
    // Olumlu kararı yalnızca tamamlanmış denetimin açık teknik sonucu destekleyebilir.
    public Uygunluk karar() {
        if (kritik > 0 || "KRITIK_BULGU_TESPIT_EDILDI".equals(bakimSonucu))
            return Uygunluk.UYGUNSUZ;
        return switch (teknikSonuc == null ? "" : teknikSonuc) {
            case "UYGUNSUZ", "UYGUN_DEGIL", "KRITIK" -> Uygunluk.UYGUNSUZ;
            case "KOSULLU", "YENIDEN_DENETIM" -> Uygunluk.KOSULLU;
            case "UYGUN" -> yeniden || acik > 0 || "DUZELTICI_ISLEM_GEREKLI".equals(bakimSonucu)
                    ? Uygunluk.KOSULLU : Uygunluk.UYGUN;
            default -> Uygunluk.DEGERLENDIRILMEDI;
        };
    }
}
