package com.liftsafe.controller;

import com.liftsafe.dto.DenetimPlani.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.DenetimPlanlamaServisi;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class DenetimPlanlamaController {
    private final DenetimPlanlamaServisi servis;

    public DenetimPlanlamaController(DenetimPlanlamaServisi servis) {
        this.servis = servis;
    }

    @PostMapping("/api/denetimler")
    @ResponseStatus(HttpStatus.CREATED)
    public Yanit planla(@AuthenticationPrincipal OturumBilgisi oturum, @Valid @RequestBody Istek plan) {
        return servis.planla(oturum, plan);
    }

    @GetMapping("/api/denetimler/planlama/asansorler/{id}")
    public Detay detay(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable long id,
                       @RequestParam(defaultValue="") String tur) {
        return servis.detay(oturum, id, tur);
    }

    @PostMapping("/api/denetimler/planlama/musaitlik-kontrolu")
    public Program program(@AuthenticationPrincipal OturumBilgisi oturum,
                           @Valid @RequestBody com.liftsafe.dto.BakimPlani.Aralik aralik) {
        return servis.program(oturum, aralik);
    }

    @GetMapping("/api/denetimler/planlama/kontrol-listeleri")
    public java.util.List<Sablon> sablonlar(@AuthenticationPrincipal OturumBilgisi oturum,
                                            @RequestParam long asansor, @RequestParam String tur) {
        return servis.sablonlar(oturum,asansor,tur);
    }
}
