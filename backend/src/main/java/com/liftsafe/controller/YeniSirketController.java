package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.YeniSirket;
import com.liftsafe.dto.SirketAyarlari;
import com.liftsafe.service.SirketAyarServisi;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.liftsafe.service.YeniSirketServisi;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/super-admin/sirketler/yeni")
public class YeniSirketController {
    private final YeniSirketServisi servis;

    private final SirketAyarServisi ayarlar;

    public YeniSirketController(YeniSirketServisi servis, SirketAyarServisi ayarlar) {
        this.servis = servis;
        this.ayarlar = ayarlar;
    }

    @PostMapping("/katalog")
    public ResponseEntity<SirketAyarlari.Katalog> katalog(@AuthenticationPrincipal OturumBilgisi o) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ayarlar.katalog(o));
    }

    @PostMapping("/ayarlar")
    public ResponseEntity<SirketAyarlari.Ozet> ayarlar(@AuthenticationPrincipal OturumBilgisi o,
                                                       @RequestBody SirketAyarlari form) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ayarlar.onizleme(o,form));
    }

    @PostMapping(value="/dosya",consumes="multipart/form-data")
    public ResponseEntity<Void> dosya(@AuthenticationPrincipal OturumBilgisi o, @RequestParam("logo") boolean logo,
                                      @RequestPart("dosya") List<MultipartFile> dosyalar) {
        ayarlar.dosyalar(o,logo,dosyalar);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/onizleme")
    public ResponseEntity<YeniSirket.Onizleme> onizleme(@AuthenticationPrincipal OturumBilgisi oturum,
                                                       @RequestBody YeniSirket form) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(servis.onizleme(oturum, form));
    }

    @PostMapping(consumes="multipart/form-data")
    public ResponseEntity<YeniSirket.Sonuc> olustur(@AuthenticationPrincipal OturumBilgisi o,
            @RequestParam("istekId") java.util.UUID istekId, @RequestPart("sirket") YeniSirket sirket,
            @RequestPart("ayar") SirketAyarlari ayar, @RequestPart("parola") String parola,
            @RequestPart(value="logo",required=false) List<MultipartFile> logo,
            @RequestPart(value="belge",required=false) List<MultipartFile> belgeler) {
        var sonuc = servis.olustur(o,istekId,sirket,parola,ayar,
                logo==null ? List.of() : logo, belgeler==null ? List.of() : belgeler);
        return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).body(sonuc);
    }
}
