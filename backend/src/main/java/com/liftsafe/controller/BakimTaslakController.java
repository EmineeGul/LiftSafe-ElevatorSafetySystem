package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.BakimTaslakServisi;
import com.liftsafe.service.BakimTaslakServisi.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bakimlar/{id}")
public class BakimTaslakController {
    private final BakimTaslakServisi servis;

    public BakimTaslakController(BakimTaslakServisi servis) { this.servis = servis; }

    @GetMapping("/taslak")
    public Taslak getir(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id) {
        return servis.getir(o,id);
    }

    @PutMapping("/taslak")
    public Taslak kaydet(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                         @RequestBody Istek istek) {
        return servis.kaydet(o,id,istek);
    }

    @GetMapping("/sonuc-onerisi")
    public Oneri oneri(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id) {
        return servis.oneri(o,id);
    }
}
