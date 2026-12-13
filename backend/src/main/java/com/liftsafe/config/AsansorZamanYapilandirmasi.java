package com.liftsafe.config;

import org.springframework.boot.autoconfigure.validation.ValidationConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class AsansorZamanYapilandirmasi {
    @Bean
    Clock asansorSaati() {
        return Clock.system(ZoneId.of("Europe/Istanbul"));
    }

    // Tarih dogrulamasi ve bakim hesaplari ayni is gunu sinirini kullanir.
    @Bean
    ValidationConfigurationCustomizer dogrulamaSaati(Clock asansorSaati) {
        return ayarlar -> ayarlar.clockProvider(() -> asansorSaati);
    }
}
