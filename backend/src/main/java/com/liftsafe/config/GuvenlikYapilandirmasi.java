package com.liftsafe.config;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.OturumZamanlari;
import com.liftsafe.service.KimlikDogrulamaServisi;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

@Configuration
public class GuvenlikYapilandirmasi {

    @Bean
    PasswordEncoder parolaKodlayici() {
        return new BCryptPasswordEncoder();
    }

    // Anahtar yalnizca ortam degiskeninden gelir.
    @Bean
    SecretKey jwtAnahtari(@Value("${LIFTSAFE_JWT_SECRET:}") String deger) {
        byte[] anahtar;
        try {
            anahtar = Base64.getDecoder().decode(deger);
        } catch (IllegalArgumentException hata) {
            throw new IllegalStateException("LIFTSAFE_JWT_SECRET Base64 olmali.");
        }
        if (anahtar.length < 32) {
            throw new IllegalStateException("LIFTSAFE_JWT_SECRET en az 32 rastgele bayt icermeli.");
        }
        return new SecretKeySpec(anahtar, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtKodlayici(SecretKey jwtAnahtari) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtAnahtari));
    }

    @Bean
    JwtDecoder jwtCozucu(SecretKey jwtAnahtari) {
        NimbusJwtDecoder cozucu = NimbusJwtDecoder.withSecretKey(jwtAnahtari)
                .macAlgorithm(MacAlgorithm.HS256).build();
        cozucu.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtIssuerValidator(KimlikDogrulamaServisi.TOKEN_YAYIMCISI),
                new JwtTimestampValidator(Duration.ZERO),
                token -> token.getExpiresAt() != null && token.getSubject() != null
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"))
        ));
        return cozucu;
    }

    @Bean
    SecurityFilterChain guvenlikZinciri(HttpSecurity http, KimlikDogrulamaServisi kimlikDogrulamaServisi,
            com.liftsafe.service.ErisimDenetimi denetim)
            throws Exception {
        return http
                .addFilterBefore(new ErisimDenetimFiltresi(denetim),
                    org.springframework.security.web.access.ExceptionTranslationFilter.class)
                .cors(Customizer.withDefaults())
                // Kimlik dogrulamasi yalnizca Authorization basligindaki Bearer token ile yapilir.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(ayar -> ayar.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(izin -> izin
                        .requestMatchers("/actuator", "/actuator/**").denyAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/giris").permitAll()
                        .requestMatchers("/api/super-admin/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/api/sirket-admin/**").hasRole("SIRKET_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/bakimlar/{id}/kanitlar", "/api/bakimlar/{id}/kanitlar/{kanit}/icerik").hasAnyRole("SIRKET_ADMIN","TEKNISYEN")
                        .requestMatchers(HttpMethod.POST, "/api/bakimlar/{id}/kanitlar").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.DELETE, "/api/bakimlar/{id}/kanitlar/{kanit}").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.GET, "/api/bakimlar/{id}/bulgular").hasAnyRole("SIRKET_ADMIN","TEKNISYEN")
                        .requestMatchers(HttpMethod.POST, "/api/bakimlar/{id}/bulgular").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.POST, "/api/bakimlar/{id}/baslat").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.GET, "/api/bakimlar/{id}/taslak", "/api/bakimlar/{id}/sonuc-onerisi").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.PUT, "/api/bakimlar/{id}/taslak").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.GET, "/api/bakimlar/{id}/kontrol-maddeleri",
                                "/api/bakimlar/{id}/islem-gecmisi","/api/bakimlar/{id}/belgeler/{belgeId}/icerik").hasAnyRole("SIRKET_ADMIN","TEKNISYEN")
                        .requestMatchers(HttpMethod.GET, "/api/bakimlar/{id}/tamamlama").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.POST, "/api/bakimlar/{id}/tamamla").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.PUT, "/api/bakimlar/{id}/kontrol-maddeleri/{maddeId}").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.GET, "/api/bakimlar/gorevlerim").hasRole("TEKNISYEN")
                        .requestMatchers(HttpMethod.GET, "/api/bakimlar/{id:[0-9]+}").hasAnyRole("TEKNISYEN","SIRKET_ADMIN")
                        .requestMatchers("/api/denetimler", "/api/denetimler/**").hasRole("SIRKET_ADMIN")
                        .requestMatchers("/api/arizalar", "/api/arizalar/**").hasRole("SIRKET_ADMIN")
                        .requestMatchers("/api/bakimlar", "/api/bakimlar/**", "/api/asansorler", "/api/asansorler/**").hasRole("SIRKET_ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(kaynak -> kaynak.authenticationEntryPoint((request,response,error) -> {
                    if (error instanceof InvalidBearerTokenException) {
                        request.setAttribute("liftsafe.invalidJwt",true);
                        denetim.ret(null,401,"");
                    }
                    new org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint()
                        .commence(request,response,error);
                }).jwt(jwt -> jwt.jwtAuthenticationConverter(token -> {
                    OturumBilgisi oturum;
                    try {
                        oturum = kimlikDogrulamaServisi.oturumuDogrula(token.getSubject(),(Number)token.getHeaders().get("surum"));
                    } catch (BadCredentialsException hata) {
                        throw new InvalidBearerTokenException("Oturum geçersiz.");
                    }
                    var yetkiler = oturum.roller().stream()
                            .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol)).toList();
                    var kimlik = UsernamePasswordAuthenticationToken.authenticated(oturum, null, yetkiler);
                    kimlik.setDetails(new OturumZamanlari(token.getIssuedAt(), token.getExpiresAt()));
                    return kimlik;
                })))
                .build();
    }

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of("http://localhost:5175", "http://127.0.0.1:5175"));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource kaynak = new UrlBasedCorsConfigurationSource();
        kaynak.registerCorsConfiguration("/api/**", cors);
        return kaynak;
    }
}
