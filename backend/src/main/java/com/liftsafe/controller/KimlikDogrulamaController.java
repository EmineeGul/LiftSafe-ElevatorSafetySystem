package com.liftsafe.controller;

import com.liftsafe.dto.GirisIstegi;
import com.liftsafe.dto.GirisYaniti;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.KimlikDogrulamaServisi;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class KimlikDogrulamaController {

    private final KimlikDogrulamaServisi kimlikDogrulamaServisi;

    public KimlikDogrulamaController(KimlikDogrulamaServisi kimlikDogrulamaServisi) {
        this.kimlikDogrulamaServisi = kimlikDogrulamaServisi;
    }

    @PostMapping("/giris")
    public ResponseEntity<GirisYaniti> giris(@RequestBody GirisIstegi istek) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(kimlikDogrulamaServisi.girisYap(istek));
    }

    // Oturum bilgisi, JWT dogrulamasi sirasinda veritabanindan yuklenir.
    @GetMapping("/oturum")
    public OturumBilgisi oturum(@AuthenticationPrincipal OturumBilgisi kullanici) {
        return kullanici;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> girisHatasi(BadCredentialsException hata) {
        kimlikDogrulamaServisi.eksikGirisKaydi(hata);
        return ResponseEntity.status(401).body(Map.of("mesaj", "E-posta veya şifre hatalı."));
    }

    @ExceptionHandler(KimlikDogrulamaServisi.ParolaDegisimiGerekli.class)
    public ResponseEntity<Map<String, String>> ilkParola(KimlikDogrulamaServisi.ParolaDegisimiGerekli hata) {
        return ResponseEntity.status(409).cacheControl(CacheControl.noStore())
                .body(Map.of("kod","PAROLA_DEGISIMI_GEREKLI","minimum",Integer.toString(hata.minimum)));
    }
}
