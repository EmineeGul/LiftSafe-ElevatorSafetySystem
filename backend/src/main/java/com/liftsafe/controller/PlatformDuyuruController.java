package com.liftsafe.controller;

import com.liftsafe.service.PlatformAyarServisi;
import jakarta.servlet.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
import java.util.Map;

@RestController
public class PlatformDuyuruController implements WebMvcConfigurer {
    private final PlatformAyarServisi servis;
    public PlatformDuyuruController(PlatformAyarServisi servis) { this.servis=servis; }

    @GetMapping("/api/platform-duyuru")
    public Map<String,Object> duyuru() {
        var p=servis.politika().ek();
        return Map.of("bakim",p.bakimAktif(),"duyuru",p.duyuru(),
            "plan",p.bakimModu() && !p.baslangic().isEmpty() &&
                java.time.LocalDateTime.now(java.time.ZoneId.of("Europe/Istanbul")).isBefore(java.time.LocalDateTime.parse(p.bitis()))
                ? p.baslangic()+" – "+p.bitis() : "");
    }

    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler) {
                if (!java.util.Set.of("POST","PUT","DELETE","PATCH").contains(req.getMethod())
                    || !servis.politika().ek().bakimAktif()) return true;
                throw new com.liftsafe.exception.AsansorApiException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                    "Bakım süresince bu işlem kapalı.");
            }
        }).addPathPatterns("/api/profil/fotograf","/api/super-admin/sirketler/paketler/**",
            "/api/super-admin/sirketler/abonelikler/**");
    }
}
