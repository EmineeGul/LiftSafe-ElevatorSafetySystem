package com.liftsafe.controller;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.ArizaAktarimi;
import com.liftsafe.service.PlatformKullaniciServisi;
import com.liftsafe.service.PlatformKullaniciServisi.Filtre;
import com.liftsafe.service.PlatformHesapServisi;
import com.liftsafe.service.PlatformKullaniciDetayi;
import jakarta.validation.Valid;
import com.liftsafe.service.PlatformHesapYonetimi;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/super-admin/kullanicilar")
public class PlatformKullaniciController {
    private final PlatformKullaniciServisi servis;

    private final PlatformHesapYonetimi yonetim;

    @GetMapping("/{id}/duzenle")
    public Map<String,Object> duzenle(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id) {
        return yonetim.form(o,id);
    }

    @PostMapping("/{id}/guncelle")
    public Map<String,Long> guncelle(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id,
            @Valid @RequestPart("kayit") PlatformHesapYonetimi.Duzenleme d,
            @RequestPart(value="fotograf",required=false) MultipartFile foto,
            @RequestPart(value="belgeler",required=false) List<MultipartFile> belgeler) {
        yonetim.uygula(o,id,d.onay(),d,foto,belgeler==null?List.of():belgeler);
        return Map.of("id",id);
    }

    @PostMapping("/{id}/islem")
    public Map<String,Long> islem(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id,
            @Valid @RequestBody PlatformHesapYonetimi.Onay q) {
        yonetim.uygula(o,id,q,null,null,List.of());
        return Map.of("id",id);
    }

    private final PlatformHesapServisi hesap;
    private final PlatformKullaniciDetayi detay;

    public PlatformKullaniciController(PlatformKullaniciServisi servis,PlatformHesapServisi hesap,
                                       PlatformKullaniciDetayi detay,PlatformHesapYonetimi yonetim) {
        this.yonetim=yonetim;
        this.servis=servis;
        this.hesap=hesap;
        this.detay=detay;
    }

    @GetMapping("/form")
    public Map<String,Object> form(@AuthenticationPrincipal OturumBilgisi o) { return hesap.form(o); }

    @PostMapping("/onizleme")
    public Map<String,String> onizleme(@AuthenticationPrincipal OturumBilgisi o,
                                        @Valid @RequestBody PlatformHesapServisi.Aday aday) {
        return hesap.onizleme(o,aday);
    }

    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public com.liftsafe.dto.KullaniciYonetimi.Olusturulan olustur(@AuthenticationPrincipal OturumBilgisi o,
            @Valid @RequestPart("kayit") PlatformHesapServisi.Kayit kayit,
            @RequestPart(value="fotograf",required=false) MultipartFile fotograf,
            @RequestPart(value="belgeler",required=false) List<MultipartFile> belgeler) {
        return hesap.olustur(o,kayit,fotograf,belgeler==null?List.of():belgeler);
    }

    @GetMapping("/{id}")
    public Map<String,Object> detay(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id) {
        return detay.detay(o,id);
    }

    @GetMapping("/{id}/belgeler/{belge}")
    public ResponseEntity<byte[]> belge(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id,
            @PathVariable long belge,@RequestParam(defaultValue="false") boolean indir) {
        var veri=detay.belge(o,id,belge,indir);
        var sunum=indir?ContentDisposition.attachment():ContentDisposition.inline();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .header("X-Content-Type-Options","nosniff")
            .header("Content-Security-Policy","default-src 'none'; sandbox")
            .header(HttpHeaders.CONTENT_DISPOSITION,sunum.filename(veri.ad()).build().toString())
            .contentType(MediaType.parseMediaType(veri.mime())).body(veri.veri());
    }

    // Kişisel arama ifadeleri URL ve erişim günlüklerine taşınmaz.
    @PostMapping("/liste")
    public Map<String,Object> liste(@AuthenticationPrincipal OturumBilgisi o,@RequestBody Filtre filtre) {
        return servis.liste(o,filtre);
    }

    @GetMapping("/istatistik")
    public Map<String,Object> istatistik(@AuthenticationPrincipal OturumBilgisi o,
                                         @RequestParam(required=false) String sirket) {
        return servis.istatistik(o,sirket);
    }

    @GetMapping("/{id}/fotograf")
    public ResponseEntity<byte[]> fotograf(@AuthenticationPrincipal OturumBilgisi o,@PathVariable long id) {
        var foto=servis.foto(o,id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(foto.tur())).body(foto.icerik());
    }

    @PostMapping("/aktar/{bicim}")
    public ResponseEntity<byte[]> aktar(@AuthenticationPrincipal OturumBilgisi o,@PathVariable String bicim,
                                         @RequestBody Filtre filtre) {
        byte[] dosya=servis.rapor(o,filtre,bicim);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=kullanicilar."+bicim)
                .contentType(ArizaAktarimi.tur(bicim)).body(dosya);
    }
}
