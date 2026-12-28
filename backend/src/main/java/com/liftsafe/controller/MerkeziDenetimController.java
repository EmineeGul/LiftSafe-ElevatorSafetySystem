package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.MerkeziDenetimServisi;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/super-admin/islem-gecmisi")
public class MerkeziDenetimController {
    private final MerkeziDenetimServisi servis;
    public MerkeziDenetimController(MerkeziDenetimServisi servis) { this.servis=servis; }

    @GetMapping
    public Map<String,Object> liste(@AuthenticationPrincipal OturumBilgisi o,
                                    @ModelAttribute MerkeziDenetimServisi.Filtre filtre) {
        return servis.liste(o,filtre);
    }

    @GetMapping("/{no}")
    public Map<String,Object> detay(@AuthenticationPrincipal OturumBilgisi o,@PathVariable String no) {
        return servis.detay(o,no);
    }

    @PostMapping("/rapor/{bicim}")
    public org.springframework.http.ResponseEntity<byte[]> rapor(@AuthenticationPrincipal OturumBilgisi o,
            @RequestBody MerkeziDenetimServisi.Filtre filtre,@PathVariable String bicim,
            @RequestParam("istek") java.util.UUID istek) {
        byte[] dosya=servis.rapor(o,filtre,bicim,istek);
        return org.springframework.http.ResponseEntity.ok()
            .header("Cache-Control","no-store")
            .header("Content-Disposition","attachment; filename=denetim."+bicim)
            .contentType(com.liftsafe.service.ArizaAktarimi.tur(bicim)).body(dosya);
    }
}
