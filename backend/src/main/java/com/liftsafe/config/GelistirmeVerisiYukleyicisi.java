package com.liftsafe.config;

import com.liftsafe.entity.Kullanici;
import com.liftsafe.entity.Rol;
import com.liftsafe.entity.Sirket;
import com.liftsafe.repository.KullaniciRepository;
import com.liftsafe.repository.RolRepository;
import com.liftsafe.repository.SirketRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@Profile("dev")
@ConditionalOnProperty(name = "liftsafe.test-admin.etkin", havingValue = "true")
public class GelistirmeVerisiYukleyicisi implements ApplicationRunner {

    private static final String TEST_EPOSTASI = "jwt-test@crm.example.invalid";
    private static final String TEST_SIRKETI = "CRM JWT Test Organizatio";
    private static final String TEST_VERGI_NO = "0000000001";

    private final SirketRepository sirketRepository;
    private final KullaniciRepository kullaniciRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder parolaKodlayici;
    private final JdbcTemplate jdbc;
    private final String testParolasi;

    public GelistirmeVerisiYukleyicisi(SirketRepository sirketRepository, KullaniciRepository kullaniciRepository,
                                     RolRepository rolRepository, PasswordEncoder parolaKodlayici, JdbcTemplate jdbc,
                                     @Value("${LIFTSAFE_TEST_ADMIN_PASSWORD:}") String testParolasi) {
        this.sirketRepository = sirketRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.rolRepository = rolRepository;
        this.parolaKodlayici = parolaKodlayici;
        this.jdbc = jdbc;
        this.testParolasi = testParolasi;
    }

    // Eszamanli baslatmalarda test verisini tek transaction ile olustur.
    @Override
    @Transactional
    public void run(ApplicationArguments argumanlar) {
        if (!"liftsafe_db".equals(jdbc.queryForObject("SELECT current_database()", String.class))) {
            throw new IllegalStateException("Test verisi yalnizca liftsafe_db icin yuklenebilir.");
        }
        jdbc.execute("SELECT pg_advisory_xact_lock(746231, 1)");
        if (kullaniciRepository.existsByEpostaIgnoreCase(TEST_EPOSTASI)) {
            return;
        }
        if (testParolasi.isBlank() || testParolasi.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("LIFTSAFE_TEST_ADMIN_PASSWORD bos olmamali ve 72 bayti asmamalidir.");
        }

        Rol rol = rolRepository.findByAd("SIRKET_ADMIN")
                .orElseThrow(() -> new IllegalStateException("SIRKET_ADMIN rolu bulunamadi."));
        Sirket sirket = testSirketiniBulVeyaOlustur();
        if (!sirket.isAktif()) {
            throw new IllegalStateException("Test sirketi aktif degil.");
        }

        Kullanici kullanici = new Kullanici("Test", "Yonetici", TEST_EPOSTASI, parolaKodlayici.encode(testParolasi));
        kullanici.setSirket(sirket);
        kullanici.setParolaDegistirilmeli(false);
        kullanici.getRoller().add(rol);
        kullaniciRepository.save(kullanici);
    }

    // Mevcut sirketi yeniden kullan, celiskili kayitlarda islem yapma.
    private Sirket testSirketiniBulVeyaOlustur() {
        return sirketRepository.findByVergiNo(TEST_VERGI_NO).map(sirket -> {
            if (!TEST_SIRKETI.equals(sirket.getAd())) {
                throw new IllegalStateException("Test vergi numarasi baska bir sirkete ait.");
            }
            return sirket;
        }).orElseGet(() -> {
            List<Sirket> sirketler = sirketRepository.findAllByAd(TEST_SIRKETI);
            if (sirketler.size() > 1) {
                throw new IllegalStateException("Test sirketi adi birden cok kayitla eslesiyor.");
            }
            if (sirketler.isEmpty()) {
                return sirketRepository.save(new Sirket(TEST_SIRKETI, TEST_VERGI_NO));
            }
            return sirketler.get(0);
        });
    }
}
