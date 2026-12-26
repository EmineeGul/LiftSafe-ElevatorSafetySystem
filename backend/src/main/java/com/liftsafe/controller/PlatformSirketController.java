package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.PlatformSirketServisi;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.liftsafe.service.ArizaAktarimi;
import com.liftsafe.service.SirketListeServisi;
import com.liftsafe.service.SirketDurumServisi;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/super-admin/sirketler")
public class PlatformSirketController {
    private final PlatformSirketServisi servis;
    private final SirketListeServisi tablo;
    private final SirketDurumServisi durum;

    public PlatformSirketController(PlatformSirketServisi servis, SirketListeServisi tablo, SirketDurumServisi durum) {
        this.servis = servis;
        this.tablo = tablo;
        this.durum = durum;
    }

    @GetMapping
    public ResponseEntity<PlatformSirketServisi.Ozet> liste(@AuthenticationPrincipal OturumBilgisi oturum) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(servis.ozet(oturum));
    }

    @PostMapping("/liste")
    public ResponseEntity<SirketListeServisi.Sayfa> sayfa(@AuthenticationPrincipal OturumBilgisi oturum,
            @RequestBody SirketListeServisi.Sorgu sorgu) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tablo.liste(oturum,sorgu));
    }

    @PostMapping("/sutunlar")
    public ResponseEntity<Void> tercih(@AuthenticationPrincipal OturumBilgisi oturum,
            @RequestBody java.util.List<String> sutunlar) {
        tablo.tercih(oturum,sutunlar);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/aktar/{bicim}")
    public ResponseEntity<byte[]> aktar(@AuthenticationPrincipal OturumBilgisi oturum,
            @RequestBody SirketListeServisi.Sorgu sorgu, @PathVariable String bicim) {
        var tur = ArizaAktarimi.tur(bicim);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(tur)
                .header("Content-Disposition","attachment; filename=\"sirketler."+bicim+"\"")
                .body(tablo.aktar(oturum,sorgu,bicim));
    }

    @PatchMapping("/LS-{id}/durum")
    public ResponseEntity<Void> degistir(@AuthenticationPrincipal OturumBilgisi oturum,
            @PathVariable long id, @RequestBody SirketDurumServisi.Degisiklik istek) {
        durum.degistir(oturum,id,istek);
        return ResponseEntity.noContent().build();
    }
}
