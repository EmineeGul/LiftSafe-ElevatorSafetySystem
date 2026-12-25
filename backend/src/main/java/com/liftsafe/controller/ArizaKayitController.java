package com.liftsafe.controller;

import com.liftsafe.dto.ArizaKaydi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.ArizaKayitServisi;
import com.liftsafe.service.ArizaDuzenlemeServisi;
import com.liftsafe.service.ArizaDosyaServisi;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/arizalar")
public class ArizaKayitController {
    private final ArizaKayitServisi servis;

    private final ArizaDosyaServisi belgeler;
    private final ArizaDuzenlemeServisi duzenleme;

    public ArizaKayitController(ArizaKayitServisi servis, ArizaDosyaServisi belgeler,
                                ArizaDuzenlemeServisi duzenleme) {
        this.duzenleme = duzenleme;
        this.belgeler = belgeler;
        this.servis = servis;
    }

    @PostMapping("/{id}/duzenleme-kontrolu")
    public long kontrolEt(@AuthenticationPrincipal OturumBilgisi o, @PathVariable long id,
                          @Valid @RequestBody Guncelleme istek) {
        return duzenleme.kontrolEt(o, id, istek);
    }

    @PutMapping("/{id}")
    public long guncelle(@AuthenticationPrincipal OturumBilgisi o, @PathVariable long id,
                         @Valid @RequestBody Guncelleme istek) {
        return duzenleme.guncelle(o, id, istek);
    }

    @GetMapping("/asansorler/{id}/ozet")
    public Ozet ozet(@AuthenticationPrincipal OturumBilgisi o, @PathVariable long id) {
        return servis.ozet(o, id);
    }

    @PostMapping("/musaitlik-kontrolu")
    public Musaitlik musaitlik(@AuthenticationPrincipal OturumBilgisi o, @Valid @RequestBody Aralik aralik) {
        return servis.musaitlik(o, aralik);
    }

    @PostMapping(value="/{id}/belgeler", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public BelgeSonucu belgeEkle(@AuthenticationPrincipal OturumBilgisi o, @PathVariable long id,
                                  @Valid @RequestPart("ek") BelgeEki ek,
                                  @RequestPart("dosyalar") List<MultipartFile> dosyalar) {
        return duzenleme.belgeEkle(o, id, ek, dosyalar);
    }

    @GetMapping("/{id}/belgeler")
    public List<ArizaDosyaServisi.Belge> liste(@AuthenticationPrincipal OturumBilgisi o, @PathVariable long id) {
        return belgeler.liste(o, id);
    }

    @GetMapping("/{id}/belgeler/{dosya}/icerik")
    public ResponseEntity<byte[]> icerik(@AuthenticationPrincipal OturumBilgisi o, @PathVariable long id,
            @PathVariable long dosya, @RequestParam(defaultValue="false") boolean indir) {
        var veri = belgeler.icerik(o, id, dosya);
        var sunum = indir ? ContentDisposition.attachment() : ContentDisposition.inline();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(veri.mime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, sunum.filename(veri.ad(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff").body(veri.veri());
    }

    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public Yanit belgeliOlustur(@AuthenticationPrincipal OturumBilgisi o, @Valid @RequestPart("istek") Istek istek,
            @RequestPart("dosyalar") List<MultipartFile> dosyalar,
            @RequestPart(value="aciklamalar", required=false) List<String> aciklamalar) {
        return servis.olustur(o, istek, dosyalar, aciklamalar == null ? List.of() : aciklamalar);
    }

    @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE)
    public Yanit olustur(@AuthenticationPrincipal OturumBilgisi o, @Valid @RequestBody Istek istek) {
        return servis.olustur(o, istek);
    }
}
