package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.BakimKanitServisi;
import com.liftsafe.service.BakimKanitServisi.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/bakimlar/{id}/kanitlar")
public class BakimKanitController {
    private final BakimKanitServisi servis;

    public BakimKanitController(BakimKanitServisi servis) { this.servis = servis; }

    @GetMapping
    public Liste liste(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id) {
        return servis.liste(o,id);
    }

    @PostMapping
    public Islem yukle(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                       @RequestParam("maddeId") long madde, @RequestParam("dosya") MultipartFile dosya,
                       @RequestParam(value="aciklama",defaultValue="") String metin) {
        return servis.yukle(o,id,madde,dosya,metin);
    }

    @DeleteMapping("/{kanit}")
    public Islem kaldir(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                        @PathVariable("kanit") long no) {
        return servis.kaldir(o,id,no);
    }

    @GetMapping("/{kanit}/icerik")
    public ResponseEntity<byte[]> icerik(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                                         @PathVariable("kanit") long no) {
        var d = servis.icerik(o,id,no);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.parseMediaType(d.tur()))
                .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment()
                        .filename(d.ad(),StandardCharsets.UTF_8).build().toString()).body(d.baytlar());
    }
}
