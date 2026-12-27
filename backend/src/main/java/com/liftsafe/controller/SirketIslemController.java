package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.ArizaAktarimi;
import com.liftsafe.service.SirketIslemServisi;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/super-admin/sirketler/{id}")
public class SirketIslemController {
    private final SirketIslemServisi servis;
    public SirketIslemController(SirketIslemServisi servis) { this.servis=servis; }

    @PostMapping("/islem")
    public ResponseEntity<Map<String,String>> islem(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id,
                                                   @Valid @RequestBody SirketIslemServisi.Istek istek) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("mesaj",servis.uygula(o,id,istek)));
    }

    @GetMapping("/rapor")
    public ResponseEntity<byte[]> rapor(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(ArizaAktarimi.tur("xlsx"))
            .header("Content-Disposition","attachment; filename=LS-"+id+".xlsx").body(servis.rapor(o,id));
    }
}
