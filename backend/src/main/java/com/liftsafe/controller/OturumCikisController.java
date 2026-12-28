package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.OturumZamanlari;
import com.liftsafe.service.ErisimDenetimi;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class OturumCikisController {
    private final ErisimDenetimi denetim;
    public OturumCikisController(ErisimDenetimi denetim) { this.denetim=denetim; }

    @PostMapping("/api/auth/cikis")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void cikis(Authentication auth) {
        denetim.cikis((OturumBilgisi)auth.getPrincipal(),((OturumZamanlari)auth.getDetails()).baslangic());
    }
}
