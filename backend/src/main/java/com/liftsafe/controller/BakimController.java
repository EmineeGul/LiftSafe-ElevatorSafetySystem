package com.liftsafe.controller;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.BakimServisi;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bakimlar")
public class BakimController {
    private final BakimServisi servis;

    public BakimController(BakimServisi servis) { this.servis = servis; }

    @GetMapping
    public Liste liste(@AuthenticationPrincipal OturumBilgisi o, @ModelAttribute Sorgu sorgu) {
        return servis.liste(o,sorgu);
    }

    @GetMapping("/istatistikler")
    public Ozet ozet(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.ozet(o);
    }

    @GetMapping("/performans")
    public List<Ay> performans(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.performans(o);
    }

    @GetMapping("/yaklasan")
    public List<Satir> yaklasan(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.yaklasan(o);
    }

    @GetMapping("/filtre-secenekleri")
    public Secenekler secenekler(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.secenekler(o);
    }
}
