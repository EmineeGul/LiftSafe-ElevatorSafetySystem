package com.liftsafe.controller;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.PlatformAyarServisi;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/super-admin/sistem-ayarlari")
public class PlatformAyarController {
    private final PlatformAyarServisi servis;
    public PlatformAyarController(PlatformAyarServisi servis) { this.servis=servis; }

    public record Istek(long surum,JsonNode ayar,String gerekce,boolean onay,
                        @JsonProperty(access=JsonProperty.Access.WRITE_ONLY) String parola) {
        @JsonAnySetter public void bilinmeyen(String key,Object value) { throw new IllegalArgumentException(); }
        @Override public String toString() { return "Platform ayarı isteği"; }
    }

    @GetMapping
    public PlatformAyarServisi.Panel oku(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.panel(o);
    }

    @PostMapping("/dogrula")
    public PlatformAyarServisi.Ayar dogrula(@AuthenticationPrincipal OturumBilgisi o,@RequestBody Istek istek) {
        return servis.dogrula(o,istek.surum(),istek.ayar());
    }

    @PutMapping
    public PlatformAyarServisi.Panel kaydet(@AuthenticationPrincipal OturumBilgisi o,@RequestBody Istek istek) {
        if (!istek.onay()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        return servis.kaydet(o,istek.surum(),istek.ayar(),istek.gerekce(),istek.parola());
    }
}