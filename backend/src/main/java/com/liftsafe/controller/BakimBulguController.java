package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.BakimBulguServisi;
import com.liftsafe.service.BakimBulguServisi.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bakimlar/{id}/bulgular")
public class BakimBulguController {
    private final BakimBulguServisi servis;

    public BakimBulguController(BakimBulguServisi servis) { this.servis = servis; }

    @GetMapping
    public List<Bulgu> liste(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id) {
        return servis.liste(o, id);
    }

    @PostMapping
    public Bulgu olustur(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                         @RequestBody Istek istek) {
        return servis.olustur(o, id, istek);
    }
}
