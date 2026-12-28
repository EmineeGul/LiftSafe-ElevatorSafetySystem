package com.liftsafe.config;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.PlatformAyarServisi;
import jakarta.servlet.http.*;
import java.util.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.*;
import org.springframework.web.servlet.config.annotation.*;

@Component
public class DosyaPolitikasi implements WebMvcConfigurer, HandlerInterceptor {
    private final ObjectProvider<PlatformAyarServisi> ayarlar;
    private static final Set<String> ALANLAR=Set.of("dosya","dosyalar","belgeler","belge","logo","fotograf");
    public DosyaPolitikasi(ObjectProvider<PlatformAyarServisi> ayarlar) { this.ayarlar=ayarlar; }

    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/**");
    }

    @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler) {
        String pattern=String.valueOf(req.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
        if (pattern.startsWith("/api/bakimlar/") && pattern.endsWith("/icerik")
                && req.getUserPrincipal() instanceof Authentication auth && auth.getPrincipal() instanceof OturumBilgisi o
                && !o.roller().contains("SIRKET_ADMIN") && o.roller().contains("TEKNISYEN")
                && !ayarlar.getObject().politika().ek().teknisyenIndirme())
            throw new AsansorApiException(HttpStatus.FORBIDDEN,"Teknisyenler için bakım dosyası indirme kapalı.");
        var multipart=org.springframework.web.util.WebUtils.getNativeRequest(req,MultipartHttpServletRequest.class);
        if (multipart==null) return true;
        var files=multipart.getMultiFileMap().entrySet().stream().filter(e -> ALANLAR.contains(e.getKey()))
            .flatMap(e -> e.getValue().stream()).filter(f -> !f.isEmpty()).toList();
        if (files.isEmpty()) return true;
        var k=ayarlar.getObject().politika().ek();
        for (var file : files) {
            if (k.dosyaMb()>0 && file.getSize()>k.dosyaMb()*1048576L)
                throw new AsansorApiException(HttpStatus.PAYLOAD_TOO_LARGE,"Platform dosya boyutu sınırı aşıldı.");
            String name=Objects.toString(file.getOriginalFilename(),"").toLowerCase(Locale.ROOT);
            String ext=name.contains(".") ? name.substring(name.lastIndexOf('.')+1) : "";
            boolean izin=switch (k.uzantilar()) {
                case "TUMU" -> true;
                case "PDF_JPG_PNG" -> Set.of("pdf","jpg","jpeg","png").contains(ext);
                case "JPG_PNG" -> Set.of("jpg","jpeg","png").contains(ext);
                case "PDF" -> ext.equals("pdf");
                default -> false;
            };
            if (!izin) throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Dosya uzantısı platform politikasına uygun değil.");
        }
        return true;
    }
}