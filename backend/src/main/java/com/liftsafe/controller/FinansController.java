package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.FinansServisi;
import com.liftsafe.service.FinansRaporServisi;
import com.liftsafe.service.ArizaAktarimi;
import com.liftsafe.service.FinansListeServisi;
import com.liftsafe.service.TahsilatServisi;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.http.ContentDisposition;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/super-admin/sirketler/finans")
public class FinansController {
    private final FinansServisi servis;

    private final FinansListeServisi liste;
    private final TahsilatServisi tahsilat;

    private final FinansRaporServisi rapor;
    public FinansController(FinansRaporServisi rapor,FinansServisi servis,FinansListeServisi liste,TahsilatServisi tahsilat) {
        this.rapor=rapor;
        this.servis=servis;
        this.liste=liste;
        this.tahsilat=tahsilat;
    }

    @GetMapping("/belgeler/rapor/{tur}/{bicim}")
    public ResponseEntity<byte[]> aktar(@AuthenticationPrincipal OturumBilgisi o,
            @PathVariable String tur,@PathVariable String bicim,@RequestParam(required=false) Long sirketId,
            @RequestParam(required=false) LocalDate baslangic,@RequestParam(required=false) LocalDate bitis,
            @RequestParam(defaultValue="6") int ay,@RequestParam(defaultValue="7") int gun) {
        var dosya=rapor.aktar(o,sirketId,baslangic,bitis,ay,gun,tur,bicim);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(ArizaAktarimi.tur(bicim))
            .header("Content-Disposition","attachment; filename=finans-"+tur+"."+bicim)
            .header("X-Content-Type-Options","nosniff").body(dosya);
    }

    @GetMapping("/liste")
    public ResponseEntity<FinansListeServisi.Sayfa> liste(@AuthenticationPrincipal OturumBilgisi o,
            @ModelAttribute FinansListeServisi.Sorgu q) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(liste.liste(o,q));
    }

    @PostMapping(value="/{id}/islem",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Object> uygula(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id,
            @RequestPart("veri") @Valid TahsilatServisi.Istek q,
            @RequestPart(value="dosya",required=false) MultipartFile dosya) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(Map.of("mesaj",tahsilat.uygula(o,id,q,dosya)));
    }

    @ExceptionHandler({org.springframework.dao.ConcurrencyFailureException.class,
                       org.springframework.dao.DataIntegrityViolationException.class})
    public ResponseEntity<Object> cakisma() {
        return ResponseEntity.status(409).body(Map.of("mesaj","Yinelenen veya çakışan kayıt. Listeyi yenileyin."));
    }

    @GetMapping("/{id}/belgeler/{tur}/{no}")
    public ResponseEntity<byte[]> belge(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id,
            @PathVariable String tur,@PathVariable long no) {
        var belge=tahsilat.belge(o,id,tur,no);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .contentType(MediaType.parseMediaType(belge.mime()))
            .header("Content-Disposition",ContentDisposition.attachment().filename(belge.ad(),StandardCharsets.UTF_8).build().toString())
            .header("X-Content-Type-Options","nosniff")
            .header("Content-Security-Policy","sandbox; default-src 'none'")
            .body(belge.veri());
    }

    @GetMapping("/{kaynak:ozet|faturalar|odemeler}")
    public ResponseEntity<Object> oku(@AuthenticationPrincipal OturumBilgisi oturum,
            @PathVariable String kaynak,@RequestParam(required=false) Long sirketId,
            @RequestParam(required=false) LocalDate baslangic,@RequestParam(required=false) LocalDate bitis,
            @RequestParam(defaultValue="6") int ay) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(servis.oku(oturum,sirketId,baslangic,bitis,ay,kaynak));
    }
}
