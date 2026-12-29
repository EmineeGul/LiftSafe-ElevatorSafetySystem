package com.liftsafe.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.liftsafe.controller.AsansorController;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(assignableTypes = {AsansorController.class, com.liftsafe.controller.BakimController.class,
        com.liftsafe.controller.PlatformAyarController.class,
        com.liftsafe.controller.PlatformSirketController.class,
        com.liftsafe.controller.PlatformKullaniciController.class,
        com.liftsafe.controller.AbonelikController.class,
        com.liftsafe.controller.FinansController.class,
        com.liftsafe.controller.YeniSirketController.class,
        com.liftsafe.controller.SirketIslemController.class,
        com.liftsafe.controller.ArizaController.class,
        com.liftsafe.controller.ProfilController.class,
        com.liftsafe.controller.KullaniciYonetimiController.class,
        com.liftsafe.controller.ArizaMudahaleController.class,
        com.liftsafe.controller.ArizaKayitController.class,
        com.liftsafe.controller.DenetimPlanlamaController.class,
        com.liftsafe.controller.BakimPlanlamaController.class})
public class AsansorHataYonetimi {
    public record HataYaniti(String mesaj, Map<String, String> alanlar) {}

    @ExceptionHandler(AsansorApiException.class)
    ResponseEntity<HataYaniti> isKurali(AsansorApiException hata) {
        return ResponseEntity.status(hata.getDurum()).body(new HataYaniti(hata.getMessage(), hata.getAlanlar()));
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    HataYaniti alanHatasi(BindException hata) {
        Map<String, String> alanlar = new LinkedHashMap<>();
        hata.getFieldErrors().forEach(alan -> alanlar.putIfAbsent(alan.getField(), switch (alan.getCode()) {
            case "NotBlank", "NotNull" -> "Bu alan zorunludur.";
            case "Size" -> "Alan izin verilen uzunluğu aşıyor.";
            case "Positive" -> "Pozitif bir değer girin.";
            case "PositiveOrZero" -> "Negatif değer girilemez.";
            case "PastOrPresent" -> "Bu tarih gelecekte olamaz.";
            case "Digits" -> "En fazla 10 tam ve 6 ondalık basamak girin.";
            default -> "Geçerli bir değer girin.";
        }));
        return new HataYaniti("Form alanlarını kontrol edin.", alanlar);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    HataYaniti gecersizGirdi(HttpMessageNotReadableException hata) {
        if (hata.getCause() instanceof JsonMappingException esleme && !esleme.getPath().isEmpty()) {
            String alan = esleme.getPath().get(0).getFieldName();
            if (alan != null) return new HataYaniti("Form alanlarını kontrol edin.", Map.of(alan, "Geçerli bir değer girin."));
        }
        return gecersizIstek();
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class,
            MissingServletRequestPartException.class, org.springframework.web.bind.MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    HataYaniti gecersizIstek() {
        return new HataYaniti("İstek biçimi geçersiz veya gerekli bir alan eksik.", Map.of());
    }

    @ExceptionHandler(org.springframework.dao.OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    HataYaniti surumCakismasi() {
        return new HataYaniti("Kayıt başka bir işlemle değişti. Güncel kaydı yeniden açın.", Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    HataYaniti cakisma(DataIntegrityViolationException hata) {
        if (String.valueOf(hata.getMostSpecificCause().getMessage()).contains("Platform depolama kotası"))
            return new HataYaniti("Şirket depolama kotası aşıldı.",Map.of());
        if (hata.getCause() instanceof ConstraintViolationException kisit
                && "asansorler_sirket_kod_uk".equals(kisit.getConstraintName())) {
            String mesaj = "Bu asansör kodu şirketinizde zaten kayıtlı.";
            return new HataYaniti(mesaj, Map.of("kod", mesaj));
        }
        return new HataYaniti("Kayıt mevcut verilerle çakışıyor.", Map.of());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    HataYaniti yuklemeBoyutu() {
        return new HataYaniti("Dosya yükleme boyutu sınırı aşıldı.", Map.of());
    }
}
