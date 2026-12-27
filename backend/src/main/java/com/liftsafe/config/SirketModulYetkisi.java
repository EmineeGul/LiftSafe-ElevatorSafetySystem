package com.liftsafe.config;

import com.liftsafe.dto.OturumBilgisi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Map;

@Configuration
public class SirketModulYetkisi implements WebMvcConfigurer {
    private final JdbcTemplate db;

    public SirketModulYetkisi(JdbcTemplate db) { this.db = db; }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Mevcut rol ve kayıt bazlı şirket kontrollerine ek kısıt.
        Map.of("asansorler","ASANSOR", "arizalar","ARIZA", "bakimlar","BAKIM",
                "sirket-admin/kullanicilar","KULLANICI").forEach((yol, modul) -> {
            String kok = "/api/" + yol;
            registry.addInterceptor(new HandlerInterceptor() {
                @Override
                public boolean preHandle(HttpServletRequest istek, HttpServletResponse cevap, Object hedef) {
                    if (!(istek.getUserPrincipal() instanceof Authentication kimlik)
                            || !(kimlik.getPrincipal() instanceof OturumBilgisi o) || o.sirket() == null)
                        throw new AccessDeniedException("Şirket oturumu gerekli.");
                    if (Boolean.TRUE.equals(db.queryForObject(
                            "select to_regclass('sirket_yapilandirma') is not null",Boolean.class))
                            && Boolean.TRUE.equals(db.queryForObject("""
                                select exists(select 1 from sirket_yapilandirma where sirket_id=?
                                    and jsonb_exists(ayarlar->'moduller',?) is not true)
                                """,Boolean.class,o.sirket().id(),modul)))
                        throw new AccessDeniedException("Şirketin bu modüle erişimi kapalı.");
                    return true;
                }
            }).addPathPatterns(kok,kok+"/**");
        });
    }
}
