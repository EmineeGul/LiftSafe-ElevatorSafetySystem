package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.AbonelikServisi;
import com.liftsafe.service.AbonelikYonetimServisi;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/super-admin/sirketler")
public class AbonelikController {
    private final AbonelikServisi servis;

    private final AbonelikYonetimServisi yonetim;
    public AbonelikController(AbonelikServisi servis,AbonelikYonetimServisi yonetim) {
        this.servis=servis;
        this.yonetim=yonetim;
    }

    @PostMapping("/paketler/{id}/islem")
    public ResponseEntity<Object> paketIslemi(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id,
            @Valid @RequestBody AbonelikYonetimServisi.Istek q) {
        return yanit(Map.of("mesaj",yonetim.paketIslemi(o,id,q)));
    }

    @PostMapping("/abonelikler/ABN-{no}/islem")
    public ResponseEntity<Object> abonelikIslemi(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long no,
            @Valid @RequestBody AbonelikYonetimServisi.Istek q) {
        return yanit(Map.of("mesaj",yonetim.uygula(o,no,q)));
    }

    @ExceptionHandler({org.springframework.dao.ConcurrencyFailureException.class,
                       org.springframework.dao.DuplicateKeyException.class})
    public ResponseEntity<Object> cakisma() {
        return ResponseEntity.status(409).body(Map.of("mesaj","Eşzamanlı veya yinelenen işlem. Verileri yenileyin."));
    }

    private ResponseEntity<Object> yanit(Object veri) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(veri);
    }

    @GetMapping({"/paketler","/paketler/{id}"})
    public ResponseEntity<Object> paket(@AuthenticationPrincipal OturumBilgisi o,
            @PathVariable(required=false) Long id) {
        return yanit(servis.paket(o,id));
    }

    @GetMapping({"/abonelikler","/abonelikler/ABN-{no}"})
    public ResponseEntity<Object> abonelik(@AuthenticationPrincipal OturumBilgisi o,
            @PathVariable(required=false) Long no) {
        return yanit(servis.abonelik(o,no));
    }

    @GetMapping("/abonelikler/panel")
    public ResponseEntity<Object> panel(@AuthenticationPrincipal OturumBilgisi o,
            @RequestParam(required=false) LocalDate baslangic,@RequestParam(required=false) LocalDate bitis,
            @RequestParam(defaultValue="false") boolean sadeceTrend) {
        return yanit(servis.panel(o,baslangic,bitis,sadeceTrend));
    }
}
