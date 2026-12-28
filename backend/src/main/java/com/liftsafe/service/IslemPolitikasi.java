package com.liftsafe.service;

import com.liftsafe.exception.AsansorApiException;
import org.springframework.http.HttpStatus;
import java.util.Set;

public record IslemPolitikasi(
    int denemeGun,boolean yenileme,boolean otomatikTercih,int ekGun,boolean paketDegisimi,
    boolean fiyatDegisimi,boolean ozelKota,int kdv,int vade,String onEk,
    boolean kismiOdeme,boolean dekontZorunlu,boolean iade,boolean kismiIade,
    boolean seriZorunlu,int bakimGun,int denetimGun,int mudahaleSaat,
    boolean yaklasanBakim,boolean gecikenBakim,boolean yeniAriza,boolean denetim,boolean uygunluk,boolean sistem,
    int dosyaMb,int kotaGb,String uzantilar,boolean teknisyenIndirme) {

    public static final IslemPolitikasi TEMEL = new IslemPolitikasi(
        -1,true,true,-1,true,true,true,-1,-1,"",true,false,true,true,
        false,0,0,0,true,true,true,true,true,true,0,0,"TUMU",true);

    public Set<String> kapaliBildirimler() {
        var kapali=new java.util.HashSet<String>();
        if (!yaklasanBakim) kapali.add("yaklasanBakim");
        if (!gecikenBakim) kapali.add("gecikenBakim");
        if (!yeniAriza) kapali.add("yeniAriza");
        if (!denetim) kapali.add("denetim");
        if (!uygunluk) kapali.add("uygunluk");
        if (!sistem) kapali.add("sistem");
        return Set.copyOf(kapali);
    }

    public void dogrula() {
        if (denemeGun < -1 || denemeGun>365 || ekGun < -1 || ekGun>365)
            throw hata("Deneme ve ek süre boş veya 0–365 gün olmalıdır.");
        if (kdv < -1 || kdv>100 || vade < -1 || vade>365 || !onEk.matches("[A-Z0-9-]{0,10}"))
            throw hata("KDV 0–100, vade 0–365 olmalı. Ön ek en fazla 10 büyük harf, rakam veya tire içerebilir.");
        if (bakimGun<0 || bakimGun>730 || denetimGun<0 || denetimGun>730 || mudahaleSaat<0 || mudahaleSaat>720)
            throw hata("Planlama sınırı 0–730 gün, müdahale sınırı 0–720 saat olmalıdır.");
        if (dosyaMb<0 || dosyaMb>10 || kotaGb<0 || kotaGb>100000 ||
            !Set.of("TUMU","PDF_JPG_PNG","JPG_PNG","PDF").contains(uzantilar))
            throw hata("Dosya sınırı 0–10 MB, şirket kotası 0–100.000 GB olmalıdır.");
    }
    private static AsansorApiException hata(String mesaj) {
        return new AsansorApiException(HttpStatus.BAD_REQUEST,mesaj);
    }
}