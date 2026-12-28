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
}
