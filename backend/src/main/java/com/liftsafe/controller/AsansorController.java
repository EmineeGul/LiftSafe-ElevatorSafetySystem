package com.liftsafe.controller;

import com.liftsafe.dto.*;
import com.liftsafe.service.AsansorDosyaServisi;
import com.liftsafe.service.AsansorServisi;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/asansorler")
public class AsansorController {
    private final AsansorServisi asansorler;
    private final AsansorDosyaServisi dosyalar;

    public AsansorController(AsansorServisi asansorler, AsansorDosyaServisi dosyalar) {
        this.asansorler = asansorler;
        this.dosyalar = dosyalar;
    }

    @GetMapping("/arsiv")
    public Arsiv.Liste arsiv(@AuthenticationPrincipal OturumBilgisi oturum, @Valid @ModelAttribute Arsiv.Sorgu sorgu) {
        return asansorler.arsiv(oturum, sorgu);
    }

    public record Degerlendirme(UygunlukKarari kanit, String sonuc) {}

    @GetMapping("/{id}/uygunluk")
    public Degerlendirme degerlendir(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id) {
        var kanit = asansorler.degerlendir(oturum, id);
        return new Degerlendirme(kanit, kanit.karar().name());
    }

    @PostMapping("/{id}/uygunluk")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void onayla(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id,
                       @RequestBody UygunlukKarari kanit) {
        asansorler.uygunluguOnayla(oturum, id, kanit);
    }

    @GetMapping("/{id}/silme-uygunlugu")
    public Arsiv.Uygunluk uygunluk(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id) {
        return asansorler.silmeUygunlugu(oturum, id);
    }

    @PatchMapping("/{id}/arsivle")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void arsivle(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id,
            @Valid @RequestBody Arsiv.Istek istek) {
        asansorler.arsivle(oturum, id, istek);
    }

    @PatchMapping("/{id}/geri-yukle")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void geriYukle(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id,
            @Valid @RequestBody Arsiv.GeriYukleme istek) {
        asansorler.geriYukle(oturum, id, istek);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void kaliciSil(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id,
            @Valid @RequestBody Arsiv.Silme istek) {
        asansorler.kaliciSil(oturum, id, istek);
    }

    @PostMapping
    public ResponseEntity<AsansorDetayYaniti> olustur(@AuthenticationPrincipal OturumBilgisi oturum,
                                                    @Valid @RequestBody AsansorOlusturmaIstegi istek) {
        var yanit = asansorler.olustur(oturum, istek);
        return ResponseEntity.created(URI.create("/api/asansorler/" + yanit.asansor().id())).body(yanit);
    }

    @GetMapping
    public AsansorListeYaniti listele(@AuthenticationPrincipal OturumBilgisi oturum,
                                     @Valid @ModelAttribute AsansorListeSorgusu sorgu) {
        return asansorler.listele(oturum, sorgu);
    }

    @GetMapping("/{id}")
    public AsansorDetayYaniti detay(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id) {
        return asansorler.detay(oturum, id);
    }

    @PutMapping("/{id}")
    public AsansorDetayYaniti guncelle(@AuthenticationPrincipal OturumBilgisi oturum,
            @PathVariable Long id, @Valid @RequestBody AsansorGuncellemeIstegi istek) {
        return asansorler.guncelle(oturum, id, istek);
    }

    @GetMapping("/teknisyenler")
    public List<TeknisyenSecenegi> teknisyenler(@AuthenticationPrincipal OturumBilgisi oturum) {
        return asansorler.teknisyenler(oturum);
    }

    @GetMapping("/istatistikler")
    public AsansorIstatistikYaniti istatistikler(@AuthenticationPrincipal OturumBilgisi oturum) {
        return asansorler.istatistikler(oturum);
    }

    @PostMapping(path = "/{id}/fotograflar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AsansorDosyaYaniti fotografYukle(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id,
                                            @RequestParam UUID yuklemeId, @RequestParam(defaultValue = "false") boolean ana,
                                            @RequestParam MultipartFile dosya) {
        return dosyalar.fotografYukle(oturum, id, yuklemeId, ana, dosya);
    }

    @PostMapping(path = "/{id}/belgeler", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AsansorDosyaYaniti belgeYukle(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id,
                                        @RequestParam UUID yuklemeId, @RequestParam String belgeTuru,
                                        @RequestParam MultipartFile dosya) {
        return dosyalar.belgeYukle(oturum, id, yuklemeId, belgeTuru, dosya);
    }

    @GetMapping("/{id}/fotograflar")
    public List<AsansorDosyaYaniti> fotograflar(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id) {
        return dosyalar.listele(oturum, id, true);
    }

    @GetMapping("/{id}/belgeler")
    public List<AsansorDosyaYaniti> belgeler(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id) {
        return dosyalar.listele(oturum, id, false);
    }

    @GetMapping("/{id}/fotograflar/{dosyaId}/icerik")
    public ResponseEntity<byte[]> fotograf(@AuthenticationPrincipal OturumBilgisi oturum,
                                           @PathVariable Long id, @PathVariable Long dosyaId) {
        return dosyaYaniti(dosyalar.icerik(oturum, id, dosyaId, true), true);
    }

    @GetMapping("/{id}/belgeler/{dosyaId}/icerik")
    public ResponseEntity<byte[]> belge(@AuthenticationPrincipal OturumBilgisi oturum,
                                       @PathVariable Long id, @PathVariable Long dosyaId) {
        return dosyaYaniti(dosyalar.icerik(oturum, id, dosyaId, false), false);
    }

    @GetMapping("/{id}/islem-gecmisi")
    public AsansorGecmisYaniti gecmis(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id,
            @RequestParam(defaultValue = "") String tur, @RequestParam(defaultValue = "0") int sayfa,
            @RequestParam(defaultValue = "0001-01-01") LocalDate baslangic,
            @RequestParam(defaultValue = "9999-12-31") LocalDate bitis) {
        return asansorler.gecmis(oturum, id, tur, baslangic, bitis, sayfa);
    }

    @PutMapping("/{id}/fotograflar/{dosyaId}/ana")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void anaYap(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id, @PathVariable Long dosyaId) {
        dosyalar.anaYap(oturum, id, dosyaId);
    }

    @DeleteMapping("/{id}/fotograflar/{dosyaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void fotografSil(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id, @PathVariable Long dosyaId) {
        dosyalar.sil(oturum, id, dosyaId, true);
    }

    @DeleteMapping("/{id}/belgeler/{dosyaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void belgeSil(@AuthenticationPrincipal OturumBilgisi oturum, @PathVariable Long id, @PathVariable Long dosyaId) {
        dosyalar.sil(oturum, id, dosyaId, false);
    }

    static ResponseEntity<byte[]> dosyaYaniti(AsansorDosyaServisi.DosyaIcerigi dosya, boolean fotograf) {
        var gosterim = (fotograf ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(dosya.ad(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(dosya.tur()))
                .header(HttpHeaders.CONTENT_DISPOSITION, gosterim.toString())
                .header("Content-Security-Policy", "default-src 'none'; sandbox")
                .body(dosya.baytlar());
    }
}
