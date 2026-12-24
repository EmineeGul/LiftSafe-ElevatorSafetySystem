package com.liftsafe.controller;

import com.liftsafe.dto.Bakim.Tur;
import com.liftsafe.dto.BakimPlani.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.BakimPlanlamaServisi;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/bakimlar")
public class BakimPlanlamaController {
    private final BakimPlanlamaServisi servis;

    public BakimPlanlamaController(BakimPlanlamaServisi servis) {
        this.servis = servis;
    }

    @GetMapping("/planlama/asansorler")
    public List<Asansor> asansorler(@AuthenticationPrincipal OturumBilgisi o,
            @RequestParam(defaultValue = "") String arama) {
        return arama.isBlank() ? servis.asansorler(o) : servis.asansorAra(o, arama.strip());
    }

    @GetMapping("/planlama/asansorler/{id}/ilk-gorev")
    public Map<String,LocalDate> ilkGorev(@AuthenticationPrincipal OturumBilgisi o, @PathVariable long id) {
        return servis.ilkGorev(o,id);
    }

    @GetMapping("/planlama/personeller")
    public List<Personel> personeller(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.personeller(o);
    }

    @GetMapping("/planlama/kontrol-listeleri")
    public List<Sablon> sablonlar(@AuthenticationPrincipal OturumBilgisi o, @RequestParam long asansor,
                                   @RequestParam Tur tur) {
        return servis.sablonlar(o,asansor,tur);
    }

    @PostMapping("/planlama/musaitlik-kontrolu")
    public Musaitlik musaitlik(@AuthenticationPrincipal OturumBilgisi o, @Valid @RequestBody Aralik aralik,
            @RequestParam(value="bakimId", required=false) Long bakimId) {
        return servis.musaitlik(o,aralik,bakimId);
    }

    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Yanit planla(@AuthenticationPrincipal OturumBilgisi o, @Valid @RequestPart("plan") Istek plan,
                        @RequestPart(value="belgeler",required=false) List<MultipartFile> belgeler) {
        return servis.planla(o,plan,belgeler==null ? List.of() : belgeler);
    }
}
