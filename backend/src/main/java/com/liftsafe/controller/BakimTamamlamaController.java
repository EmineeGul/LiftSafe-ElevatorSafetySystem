package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.BakimTamamlamaServisi;
import com.liftsafe.service.BakimTamamlamaServisi.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bakimlar/{id}")
public class BakimTamamlamaController {
    private final BakimTamamlamaServisi servis;

    public BakimTamamlamaController(BakimTamamlamaServisi servis) { this.servis = servis; }

    @GetMapping("/tamamlama")
    public Ozet denetle(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id) {
        return servis.denetle(o,id);
    }

    @PostMapping("/tamamla")
    public Bitis tamamla(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                          @RequestBody Onay onay) {
        return servis.tamamla(o,id,onay);
    }
}
