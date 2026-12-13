package com.liftsafe.service;

import com.liftsafe.exception.AsansorApiException;
import org.springframework.http.HttpStatus;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

final class DosyaBicimi {
    private DosyaBicimi() {}

    // Dosya adi yalnizca metadata ve indirme etiketi olarak kullanilir.
    static String temizAd(String ad) {
        if (ad == null) return "dosya";
        String temiz = ad.replace('\\', '/');
        temiz = temiz.substring(temiz.lastIndexOf('/') + 1)
                .replaceAll("[\\p{Cc}\\p{Cf}:]", "_").strip();
        if (temiz.length() > 255) {
            int sonEk = temiz.lastIndexOf('.');
            if (sonEk >= 0 && temiz.length() - sonEk <= 6) {
                temiz = temiz.substring(0, 255 - (temiz.length() - sonEk)) + temiz.substring(sonEk);
            } else {
                temiz = temiz.substring(0, 255);
            }
        }
        return temiz.isBlank() ? "dosya" : temiz;
    }

    // Istek MIME degerine guvenme. Uzanti ve dosyanin bicim imzasi birlikte dogrulanir.
    static String dogrula(String ad, byte[] b, boolean fotograf) {
        int nokta = ad.lastIndexOf('.');
        String uzanti = nokta < 0 ? "" : ad.substring(nokta + 1).toLowerCase(Locale.ROOT);
        String tur = switch (uzanti) {
            case "jpg", "jpeg" -> b.length > 4 && basliyor(b, 0, 0xff, 0xd8, 0xff)
                    && basliyor(b, b.length - 2, 0xff, 0xd9) ? "image/jpeg" : null;
            case "png" -> b.length >= 45 && basliyor(b, 0, 0x89, 0x50, 0x4e, 0x47, 13, 10, 26, 10)
                    && metin(b, 12, "IHDR") && metin(b, b.length - 8, "IEND") ? "image/png" : null;
            case "webp" -> fotograf && webp(b) ? "image/webp" : null;
            case "pdf" -> !fotograf && pdf(b) ? "application/pdf" : null;
            default -> null;
        };
        if (tur == null) throw new AsansorApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Dosya uzantısı ve içeriği desteklenen bir biçimde olmalıdır.");
        return tur;
    }

    private static boolean webp(byte[] b) {
        if (b.length < 20 || !metin(b, 0, "RIFF") || !metin(b, 8, "WEBP")) return false;
        int boyut = ByteBuffer.wrap(b, 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
        return boyut == b.length - 8 && (metin(b, 12, "VP8 ") || metin(b, 12, "VP8L") || metin(b, 12, "VP8X"));
    }

    private static boolean pdf(byte[] b) {
        int son = Math.max(0, b.length - 1024);
        return b.length > 12 && metin(b, 0, "%PDF-")
                && new String(b, son, b.length - son, StandardCharsets.US_ASCII).stripTrailing().endsWith("%%EOF");
    }

    private static boolean metin(byte[] b, int baslangic, String metin) {
        if (baslangic < 0 || baslangic + metin.length() > b.length) return false;
        for (int i = 0; i < metin.length(); i++) {
            if (b[baslangic + i] != metin.charAt(i)) return false;
        }
        return true;
    }

    private static boolean basliyor(byte[] b, int baslangic, int... imza) {
        if (baslangic < 0 || baslangic + imza.length > b.length) return false;
        for (int i = 0; i < imza.length; i++) {
            if (Byte.toUnsignedInt(b[baslangic + i]) != imza[i]) return false;
        }
        return true;
    }
}
