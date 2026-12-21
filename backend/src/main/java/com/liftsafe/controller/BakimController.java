package com.liftsafe.controller;

import com.liftsafe.dto.Bakim.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.liftsafe.exception.AsansorApiException;
import org.springframework.http.HttpStatus;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.BakimServisi;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bakimlar")
public class BakimController {
    private final BakimServisi servis;

    public BakimController(BakimServisi servis) { this.servis = servis; }

    @GetMapping("/{id}/kontrol-maddeleri")
    public List<KontrolMaddesi> maddeler(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id) {
        return servis.maddeler(o, id);
    }

    @PutMapping("/{id}/kontrol-maddeleri/{maddeId}")
    public KontrolMaddesi degerlendir(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
            @PathVariable("maddeId") long maddeId, @RequestBody Degerlendirme istek) {
        return servis.degerlendir(o, id, maddeId, istek);
    }

    @GetMapping
    public Liste liste(@AuthenticationPrincipal OturumBilgisi o, @ModelAttribute Sorgu sorgu) {
        return servis.liste(o,sorgu);
    }

    @GetMapping("/{id}")
    public Detay detay(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id) {
        return o.roller().contains("SIRKET_ADMIN") ? servis.detay(o, id) : servis.gorevDetayi(o, id);
    }

    @GetMapping("/gorevlerim")
    public List<Gorev> gorevlerim(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.gorevlerim(o);
    }

    @PostMapping("/{id}/baslat")
    public Detay baslat(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id) {
        return servis.baslat(o, id);
    }

    @PutMapping("/{id}")
    public Detay guncelle(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                          @RequestBody JsonNode veri) {
        var version = veri.path("version");
        var talimat = veri.path("talimat");
        if (!veri.isObject() || veri.size() != 4 || !veri.path("baslik").isTextual()
                || !veri.path("oncelik").isTextual() || !(talimat.isTextual() || talimat.isNull())
                || !version.isIntegralNumber() || !version.canConvertToLong())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,
                    "Yalnızca baslik, oncelik, talimat ve version alanlarını gönderin.");
        return servis.guncelle(o, id, new Guncelleme(veri.get("baslik").textValue(),
                veri.get("oncelik").textValue(), talimat.textValue(), version.longValue()));
    }

    @GetMapping("/{id}/islem-gecmisi")
    public Gecmis gecmis(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                         @ModelAttribute GecmisSorgu sorgu) {
        return o.roller().contains("SIRKET_ADMIN") ? servis.gecmis(o,id,sorgu) : servis.gorevGecmisi(o,id,sorgu);
    }

    @GetMapping("/{id}/belgeler/{belgeId}/icerik")
    public ResponseEntity<byte[]> belge(@AuthenticationPrincipal OturumBilgisi o,
            @PathVariable("id") long id, @PathVariable("belgeId") long belgeId) {
        return AsansorController.dosyaYaniti(o.roller().contains("SIRKET_ADMIN") ? servis.belge(o,id,belgeId) : servis.gorevBelgesi(o,id,belgeId), false);
    }

    @GetMapping("/istatistikler")
    public Ozet ozet(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.ozet(o);
    }

    @GetMapping("/performans")
    public List<Ay> performans(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.performans(o);
    }

    @GetMapping("/yaklasan")
    public List<Satir> yaklasan(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.yaklasan(o);
    }

    @GetMapping("/filtre-secenekleri")
    public Secenekler secenekler(@AuthenticationPrincipal OturumBilgisi o) {
        return servis.secenekler(o);
    }
}
