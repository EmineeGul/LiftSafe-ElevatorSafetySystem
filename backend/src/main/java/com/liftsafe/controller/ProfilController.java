package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.OturumZamanlari;
import org.springframework.security.core.Authentication;
import com.liftsafe.service.ProfilServisi;
import com.liftsafe.service.ProfilServisi.Degisiklik;
import com.liftsafe.service.ProfilServisi.Profil;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profil")
public class ProfilController {
    private final ProfilServisi servis;

    public ProfilController(ProfilServisi servis) { this.servis = servis; }

    @GetMapping("/guvenlik")
    public ProfilServisi.GuvenlikOzeti guvenlik(@AuthenticationPrincipal OturumBilgisi oturum,
                                                Authentication kimlik) {
        return servis.guvenlik(oturum, kimlik.getDetails() instanceof OturumZamanlari zamanlar ? zamanlar : null);
    }

    @GetMapping
    public Profil getir(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.getir(oturum);
    }

    @PutMapping
    public Profil kaydet(@AuthenticationPrincipal OturumBilgisi oturum,
                         @Valid @RequestBody Degisiklik istek) {
        return servis.kaydet(oturum, istek);
    }

    @PostMapping("/fotograf")
    public Profil yukle(@AuthenticationPrincipal OturumBilgisi oturum,
                        @RequestParam("dosya") MultipartFile dosya) {
        return servis.fotograf(oturum, dosya);
    }

    @DeleteMapping("/fotograf")
    public Profil kaldir(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.fotograf(oturum, null);
    }
}
