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
import java.util.ArrayList;
import org.springframework.web.multipart.MultipartFile;
import com.liftsafe.dto.BakimPlani.Kategori;
import java.time.*;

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

    @PutMapping(value="/{id}", consumes="multipart/form-data")
    public Detay belgeliGuncelle(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
            @RequestPart("plan") JsonNode veri,
            @RequestPart(value="belgeler", required=false) List<MultipartFile> dosyalar) {
        return uygula(o,id,veri,dosyalar == null ? List.of() : dosyalar);
    }

    @PutMapping(value="/{id}", consumes="application/json")
    public Detay guncelle(@AuthenticationPrincipal OturumBilgisi o, @PathVariable("id") long id,
                          @RequestBody JsonNode veri) {
        return uygula(o,id,veri,List.of());
    }

    private static long kimlik(JsonNode deger) {
        if (!deger.isIntegralNumber() || !deger.canConvertToLong() || deger.longValue()<1)
            throw new IllegalArgumentException();
        return deger.longValue();
    }

    private Detay uygula(OturumBilgisi o, long id, JsonNode veri, List<MultipartFile> dosyalar) {
        var version = veri.path("version");
        var talimat = veri.path("talimat");
        var ek = List.of("tarih","baslangic","bitis","personel","gerekce",
                "tur","sablon","sablonOnayi","kaldir","kategoriler");
        var kisi = veri.path("personel");
        if (!veri.isObject() || veri.size() != 4 + ek.stream().filter(veri::has).count()
                || veri.has("sablonOnayi") && !veri.get("sablonOnayi").isBoolean()
                || veri.has("kaldir") && !veri.get("kaldir").isArray()
                || veri.has("kategoriler") && !veri.get("kategoriler").isArray()
                || veri.has("personel") && (!kisi.isIntegralNumber() || !kisi.canConvertToLong() || kisi.longValue()<1)
                || veri.hasNonNull("gerekce") && !veri.get("gerekce").isTextual() || !veri.path("baslik").isTextual()
                || !veri.path("oncelik").isTextual() || !(talimat.isTextual() || talimat.isNull())
                || !version.isIntegralNumber() || !version.canConvertToLong())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,
                    "Geçersiz bakım güncelleme alanları.");
        Guncelleme istek;
        Kapsam kapsam;
        try {
            var kaldir = new ArrayList<Long>();
            veri.path("kaldir").forEach(x -> kaldir.add(kimlik(x)));
            var kategoriler = new ArrayList<Kategori>();
            veri.path("kategoriler").forEach(x -> kategoriler.add(Kategori.valueOf(x.asText())));
            kapsam = new Kapsam(veri.has("tur") ? Tur.valueOf(veri.get("tur").asText()) : null,
                    veri.has("sablon") ? kimlik(veri.get("sablon")) : null,
                    veri.path("sablonOnayi").asBoolean(), kaldir, kategoriler);
            istek = new Guncelleme(veri.get("baslik").textValue(), veri.get("oncelik").textValue(),
                    talimat.textValue(), version.longValue(),
                    veri.has("tarih") ? LocalDate.parse(veri.get("tarih").asText()) : null,
                    veri.has("baslangic") ? LocalTime.parse(veri.get("baslangic").asText()) : null,
                    veri.has("bitis") ? LocalTime.parse(veri.get("bitis").asText()) : null,
                    veri.has("personel") ? kisi.longValue() : null, veri.path("gerekce").textValue());
        } catch (IllegalArgumentException e) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Geçersiz bakım türü, şablon veya belge.");
        } catch (DateTimeException e) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Geçersiz tarih veya saat.");
        }
        return servis.guncelle(o, id, istek, kapsam, dosyalar);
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
