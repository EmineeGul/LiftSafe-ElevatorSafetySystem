package com.liftsafe.service;

import com.liftsafe.dto.GirisIstegi;
import com.liftsafe.dto.GirisYaniti;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.Kullanici;
import com.liftsafe.entity.Rol;
import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.IsKuraliException;
import com.liftsafe.exception.KayitBulunamadiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class KimlikDogrulamaServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platformAyarlari;

    private PlatformAyarServisi.Ayar politika() {
        return platformAyarlari == null ? PlatformAyarServisi.TEMEL : platformAyarlari.politika();
    }


    public static final String TOKEN_YAYIMCISI = "LiftSafe";
    private static final Set<String> DESTEKLENEN_ROLLER =
            Set.of("SUPER_ADMIN", "SIRKET_ADMIN", "DENETCI", "TEKNISYEN");
    private static final String GIRIS_HATASI = "E-posta veya şifre hatalı.";

    private final KullaniciServisi kullaniciServisi;
    private final PasswordEncoder parolaKodlayici;
    private final JwtEncoder jwtKodlayici;
    private final Duration tokenSuresi;
    private final String karsilastirmaOzeti;

    public KimlikDogrulamaServisi(KullaniciServisi kullaniciServisi, PasswordEncoder parolaKodlayici,
                                JwtEncoder jwtKodlayici,
                                @Value("${liftsafe.jwt.sure}") Duration tokenSuresi) {
        if (tokenSuresi.isZero() || tokenSuresi.isNegative()) {
            throw new IllegalArgumentException("JWT suresi pozitif olmalidir.");
        }
        this.kullaniciServisi = kullaniciServisi;
        this.parolaKodlayici = parolaKodlayici;
        this.jwtKodlayici = jwtKodlayici;
        this.tokenSuresi = tokenSuresi;
        this.karsilastirmaOzeti = parolaKodlayici.encode(UUID.randomUUID().toString());
    }

    // Hesap bulunmadiginda da BCrypt karsilastirmasi yapilir.
    private static final class YanlisParola extends BadCredentialsException {
        YanlisParola() { super(GIRIS_HATASI); }
    }

    public void eksikGirisKaydi(BadCredentialsException hata) {
        if (!(hata instanceof YanlisParola)) kullaniciServisi.anonimGirisHatasi();
    }

    @Transactional(noRollbackFor=YanlisParola.class)
    public GirisYaniti girisYap(GirisIstegi istek) {
        if (istek == null || istek.eposta() == null || istek.eposta().isBlank()
                || istek.eposta().length() > 254 || istek.parola() == null
                || istek.parola().isBlank() || istek.parola().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException(GIRIS_HATASI);
        }

        Kullanici kullanici;
        try {
            kullanici = kullaniciServisi.girisIcinBul(istek.eposta().strip());
        } catch (KayitBulunamadiException | IsKuraliException hata) {
            parolaKodlayici.matches(istek.parola(), karsilastirmaOzeti);
            throw new BadCredentialsException(GIRIS_HATASI);
        }
        var ayar=politika();
        boolean kilit=ayar.deneme()>0;
        if (kilit && platformAyarlari.kilitli(kullanici.getId(),"GIRIS")) {
            parolaKodlayici.matches(istek.parola(),karsilastirmaOzeti);
            kullaniciServisi.engellenenGiris(kullanici.getId());
            throw new YanlisParola();
        }
        boolean gecerli=parolaKodlayici.matches(istek.parola(), kullanici.getParola());
        if (kilit) platformAyarlari.deneme(kullanici.getId(),"GIRIS",gecerli,ayar.deneme(),ayar.kilit());
        if (!gecerli) {
            kullaniciServisi.basarisizGiris(kullanici.getId(),
                    kullanici.getSirket()==null ? null : kullanici.getSirket().getId());
            throw new YanlisParola();
        }

        OturumBilgisi oturum = oturumBilgisiniOlustur(kullanici);
        if (kullanici.isParolaDegistirilmeli()) {
            String yeni = istek.yeniParola();
            if (yeni==null || yeni.isBlank() || yeni.length()<ayar.minimum() || yeni.getBytes(StandardCharsets.UTF_8).length>72
                    || !yeni.equals(istek.tekrar()) || parolaKodlayici.matches(yeni,kullanici.getParola()))
                throw new ParolaDegisimiGerekli(ayar.minimum());
            if (!kullaniciServisi.ilkParola(kullanici,parolaKodlayici.encode(yeni)))
                throw new BadCredentialsException(GIRIS_HATASI);
        }
        Instant simdi = Instant.now();
        JwtClaimsSet talepler = JwtClaimsSet.builder()
                .issuer(TOKEN_YAYIMCISI)
                .subject(oturum.kullaniciId().toString())
                .issuedAt(simdi)
                .expiresAt(simdi.plus(ayar.jwt()==null ? tokenSuresi : Duration.ofMinutes(ayar.jwt())))
                .build();
        String token = jwtKodlayici.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).header("surum",kullanici.getOturumSurumu()).build(), talepler)
        ).getTokenValue();
        if (!kullaniciServisi.girisiKaydet(oturum.kullaniciId(),
                oturum.sirket() == null ? null : oturum.sirket().id())) {
            throw new BadCredentialsException(GIRIS_HATASI);
        }
        return new GirisYaniti(token, oturum, kullanici.getAcilis(), kullanici.getBoyut());
    }

    // Rolleri ve sirketi her korumali istekte guncel kayittan al.
    public OturumBilgisi oturumuDogrula(String konu) {
        return oturumuDogrula(konu,0L);
    }

    public OturumBilgisi oturumuDogrula(String konu, Number surum) {
        try {
            Long kullaniciId = Long.valueOf(konu);
            var kullanici = kullaniciServisi.girisIcinIdIleBul(kullaniciId);
            if (kullanici.getOturumSurumu() != (surum==null ? 0L : surum.longValue()) || kullanici.isParolaDegistirilmeli()) throw new BadCredentialsException(GIRIS_HATASI);
            return oturumBilgisiniOlustur(kullanici);
        } catch (NumberFormatException | KayitBulunamadiException | IsKuraliException hata) {
            throw new BadCredentialsException("Oturum geçersiz.");
        }
    }

    public static final class ParolaDegisimiGerekli extends RuntimeException {
        public final int minimum;
        public ParolaDegisimiGerekli() { this(12); }
        public ParolaDegisimiGerekli(int minimum) { this.minimum=minimum; }
    }

    private OturumBilgisi oturumBilgisiniOlustur(Kullanici kullanici) {
        List<String> roller = kullanici.getRoller().stream().map(Rol::getAd)
                .filter(DESTEKLENEN_ROLLER::contains).sorted().toList();
        if (roller.isEmpty()) {
            throw new BadCredentialsException(GIRIS_HATASI);
        }

        Sirket sirket = kullanici.getSirket();
        OturumBilgisi.SirketBilgisi sirketBilgisi = sirket == null ? null
                : new OturumBilgisi.SirketBilgisi(sirket.getId(), sirket.getAd());
        return new OturumBilgisi(kullanici.getId(), kullanici.getAd(), kullanici.getSoyad(),
                kullanici.getEposta(), roller, sirketBilgisi);
    }
}
