package com.liftsafe.controller;

import com.liftsafe.dto.ArizaYaniti.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.ArizaServisi;
import com.liftsafe.service.ArizaAktarimi;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/arizalar")
public class ArizaController {
    private final ArizaServisi servis;
    private final ArizaAktarimi aktarim;

    public ArizaController(ArizaServisi servis, ArizaAktarimi aktarim) {
        this.servis = servis;
        this.aktarim = aktarim;
    }

    @GetMapping("/{id}")
    public Detay detay(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable long id) {
        return servis.detay(oturum, id);
    }

    @GetMapping("/{id}/islem-gecmisi")
    public List<Islem> islemGecmisi(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable long id) {
        return servis.islemGecmisi(oturum, id);
    }

    @GetMapping("/disa-aktar")
    public ResponseEntity<byte[]> aktar(@AuthenticationPrincipal OturumBilgisi oturum,
            @ModelAttribute Sorgu sorgu, @RequestParam("bicim") String bicim) {
        var tur = ArizaAktarimi.tur(bicim);
        var satirlar = servis.aktarilacaklar(oturum, sorgu);
        if (satirlar.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok().contentType(tur)
                .header("Content-Disposition", "attachment; filename=arizalar." + bicim)
                .body(aktarim.olustur(bicim, satirlar));
    }

    @GetMapping
    public Liste liste(@AuthenticationPrincipal OturumBilgisi oturum, @ModelAttribute Sorgu sorgu) {
        return servis.liste(oturum, sorgu);
    }

    @GetMapping("/filtre-secenekleri")
    public Filtreler filtreler(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.filtreler(oturum);
    }

    @GetMapping("/istatistikler")
    public Istatistikler istatistikler(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.istatistikler(oturum);
    }

    @GetMapping("/aylik")
    public List<Ay> aylik(@AuthenticationPrincipal OturumBilgisi oturum,
                          @RequestParam(name = "ay", defaultValue = "6") int ay) {
        return servis.aylik(oturum, ay);
    }

    @GetMapping("/tur-dagilimi")
    public List<Dagilim> dagilim(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.dagilim(oturum);
    }
}
