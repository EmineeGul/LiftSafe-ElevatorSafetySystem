package com.liftsafe.controller;

import com.liftsafe.dto.KullaniciYonetimi.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.KullaniciYonetimiServisi;
import com.liftsafe.service.ArizaAktarimi;
import com.liftsafe.exception.AsansorApiException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sirket-admin/kullanicilar")
public class KullaniciYonetimiController {
    private final KullaniciYonetimiServisi servis;

    private final com.liftsafe.service.KullaniciEklemeServisi ekleme;

    public KullaniciYonetimiController(KullaniciYonetimiServisi servis, com.liftsafe.service.KullaniciEklemeServisi ekleme) {
        this.servis = servis;
        this.ekleme = ekleme;
    }

    @GetMapping("/yeni")
    public Form form(@AuthenticationPrincipal OturumBilgisi oturum) {
        return ekleme.form(oturum);
    }

    @PostMapping("/onizleme")
    public Onizleme onizleme(@AuthenticationPrincipal OturumBilgisi oturum, @Valid @RequestBody Bilgiler bilgiler) {
        return ekleme.onizleme(oturum,bilgiler);
    }

    @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Olusturulan olustur(@AuthenticationPrincipal OturumBilgisi oturum, @Valid @RequestBody Yeni istek) {
        return ekleme.olustur(oturum,istek,null,java.util.List.of());
    }

    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Olusturulan dosyali(@AuthenticationPrincipal OturumBilgisi oturum,
            @Valid @RequestPart("kayit") Yeni kayit,
            @RequestPart(value="fotograf",required=false) org.springframework.web.multipart.MultipartFile fotograf,
            @RequestPart(value="belgeler",required=false) java.util.List<org.springframework.web.multipart.MultipartFile> belgeler) {
        return ekleme.olustur(oturum,kayit,fotograf,belgeler==null ? java.util.List.of() : belgeler);
    }

    @GetMapping
    public Liste liste(@AuthenticationPrincipal OturumBilgisi oturum, @Valid @ModelAttribute Sorgu sorgu) {
        return servis.liste(oturum, sorgu);
    }

    @GetMapping("/istatistikler")
    public Istatistik istatistikler(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.istatistikler(oturum);
    }

    @GetMapping("/filtre-secenekleri")
    public Secenekler secenekler(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.secenekler(oturum);
    }

    @GetMapping("/disa-aktar")
    public ResponseEntity<byte[]> aktar(@AuthenticationPrincipal OturumBilgisi oturum,
            @Valid @ModelAttribute Sorgu sorgu, @RequestParam String bicim) {
        var tip = ArizaAktarimi.tur(bicim);
        return ResponseEntity.ok().contentType(tip).cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=kullanicilar." + bicim)
                .body(servis.aktar(oturum, sorgu, bicim));
    }

    @PatchMapping("/{id}/hesap")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hesap(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable long id,
                      @RequestBody JsonNode istek) {
        String durum = istek.path("hesap").asText();
        if (!istek.isObject() || istek.size()!=1 || !("AKTIF".equals(durum) || "PASIF".equals(durum)))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Yalnızca hesap durumu değiştirilebilir.");
        servis.hesapDegistir(oturum,id,Hesap.valueOf(durum));
    }

    @GetMapping("/gorev-durumu")
    public GorevOzeti gorevDurumu(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.gorevDurumu(oturum);
    }
}
