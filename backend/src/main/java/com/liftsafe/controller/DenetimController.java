package com.liftsafe.controller;

import com.liftsafe.dto.DenetimYaniti.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.DenetimServisi;
import com.liftsafe.service.ArizaAktarimi;
import org.springframework.http.ResponseEntity;
import java.util.Objects;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/denetimler")
public class DenetimController {
    private final DenetimServisi servis;

    private final ArizaAktarimi aktarim;

    public DenetimController(DenetimServisi servis, ArizaAktarimi aktarim) {
        this.servis = servis;
        this.aktarim = aktarim;
    }

    @GetMapping("/disa-aktar")
    public ResponseEntity<byte[]> aktar(@AuthenticationPrincipal OturumBilgisi oturum,
            @ModelAttribute Sorgu sorgu, @RequestParam("bicim") String bicim) {
        var tur = ArizaAktarimi.tur(bicim);
        var liste = servis.aktarilacaklar(oturum, sorgu);
        if (liste.isEmpty()) return ResponseEntity.noContent().build();
        boolean eski = "TARIHLER".equals(sorgu.durum());
        String ad = eski ? "Asansör Tarih" : "Denetim";
        String dosya = eski ? "asansor-tarihleri" : "denetimler";
        String[] baslik = eski ? new String[]{"Asansör", "Bina", "Sonraki plan", "Son denetim"}
                : new String[]{"Denetim No", "Asansör", "Bina", "Tür", "Planlanan", "Gerçekleşen",
                    "Personel", "Bulgu", "Açık bulgu", "Açık kritik", "Durum", "Geciken", "Teknik sonuç"};
        return ResponseEntity.ok().contentType(tur)
                .header("Content-Disposition", "attachment; filename=" + dosya + "." + bicim)
                .body(aktarim.tablo(bicim, ad, eski ? "Asansör Tarihleri" : "Denetimler", baslik, liste,
                        r -> eski ? new String[]{r.kod(),r.bina(),metin(r.planlanan()),metin(r.gerceklesen())}
                            : new String[]{r.numara(),r.kod(),r.bina(),r.tur(),metin(r.planlanan()),
                                metin(r.gerceklesen()),metin(r.personel()),metin(r.bulgu()),metin(r.acik()),
                                metin(r.kritik()),r.durum(),r.geciken() ? "Evet" : "Hayır",metin(r.teknikSonuc())}));
    }

    private static String metin(Object deger) { return Objects.toString(deger, ""); }

    @GetMapping
    public Liste liste(@AuthenticationPrincipal OturumBilgisi oturum, @ModelAttribute Sorgu sorgu) {
        return servis.liste(oturum, sorgu);
    }

    @GetMapping("/ozet")
    public Ozet ozet(@AuthenticationPrincipal OturumBilgisi oturum) {
        return servis.ozet(oturum);
    }
}
