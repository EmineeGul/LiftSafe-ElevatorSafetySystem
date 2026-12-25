package com.liftsafe.controller;

import com.liftsafe.dto.ArizaMudahalesi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.ArizaMudahaleServisi;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/arizalar/{id}/mudahale")
public class ArizaMudahaleController {
    private final ArizaMudahaleServisi servis;

    public ArizaMudahaleController(ArizaMudahaleServisi servis) {
        this.servis = servis;
    }

    @GetMapping
    public Yanit getir(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable long id) {
        return servis.getir(oturum, id);
    }

    @PostMapping(value="/belgeler", consumes="multipart/form-data")
    public Yanit yukle(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable long id,
                       @Valid @RequestPart("kanit") Kanit kanit,
                       @RequestPart("dosyalar") List<MultipartFile> dosyalar) {
        return servis.yukle(oturum, id, kanit, dosyalar);
    }

    @PostMapping("/tamamla")
    public Yanit tamamla(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable long id,
                         @Valid @RequestBody Tamamlama istek) {
        return servis.tamamla(oturum, id, istek);
    }

    @PostMapping
    public Yanit kaydet(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable long id,
                        @Valid @RequestBody TeknikKayit kayit) {
        return servis.teknikKaydet(oturum, id, kayit);
    }
}
