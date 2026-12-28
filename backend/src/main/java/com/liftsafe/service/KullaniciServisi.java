package com.liftsafe.service;

import com.liftsafe.entity.Kullanici;
import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.IsKuraliException;
import com.liftsafe.exception.KayitBulunamadiException;
import com.liftsafe.repository.KullaniciRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

@Service
@Transactional(readOnly = true)
public class KullaniciServisi {

    private static final String SUPER_ADMIN_ROLU = "SUPER_ADMIN";

    private final KullaniciRepository kullaniciRepository;

    public KullaniciServisi(KullaniciRepository kullaniciRepository) {
        this.kullaniciRepository = kullaniciRepository;
    }

    @Transactional
    public boolean ilkParola(Kullanici k, String yeniOzet) {
        return kullaniciRepository.ilkParola(k.getId(),k.getParola(),yeniOzet)==1;
    }

    @Transactional
    public boolean girisiKaydet(Long kullaniciId, Long sirketId) {
        return kullaniciRepository.girisiKaydet(kullaniciId, sirketId) == 1;
    }

    // Kullaniciyi kimligine gore bulur.
    public Kullanici idIleBul(Long kullaniciId) {
        return kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> new KayitBulunamadiException("Kullanici bulunamadi."));
    }

    // Kullaniciyi e-posta adresine gore harf farki gozetmeden bulur.
    public Kullanici epostaIleBul(String eposta) {
        return kullaniciRepository.findByEpostaIgnoreCase(eposta)
                .orElseThrow(() -> new KayitBulunamadiException("Kullanici bulunamadi."));
    }

    // E-posta adresinin kayitli olup olmadigini harf farki gozetmeden kontrol eder.
    public boolean epostaKayitliMi(String eposta) {
        return kullaniciRepository.existsByEpostaIgnoreCase(eposta);
    }

    // Kullanici hesabinin aktiflik durumunu kontrol eder.
    public boolean aktifMi(Long kullaniciId) {
        return idIleBul(kullaniciId).isAktif();
    }

    // Kullanicinin verilen rol adina sahip olup olmadigini kontrol eder.
    public boolean roleSahipMi(Long kullaniciId, String rolAdi) {
        return rolAtanmisMi(idIleBul(kullaniciId), rolAdi);
    }

    // Yalnizca sirket uyeligini kontrol eder. Yetkilendirme ayrica yapilir.
    public boolean sirketeAitMi(Long kullaniciId, Long sirketId) {
        return sirketId != null && kullaniciId != null
                && kullaniciRepository.findByIdAndSirket_Id(kullaniciId, sirketId).isPresent();
    }

    // Girise uygun kullaniciyi yuklenmis rolleriyle birlikte dondurur.
    public Kullanici girisIcinBul(String eposta) {
        Kullanici kullanici = kullaniciRepository.findGirisIcinByEpostaIgnoreCase(eposta)
                .orElseThrow(() -> new KayitBulunamadiException("Kullanici bulunamadi."));
        girisUygunlugunuDogrula(kullanici);
        return kullanici;
    }

    // Kimligi verilen kullanicinin hesap ve sirket durumunu dogrular.
    public void girisUygunlugunuDogrula(Long kullaniciId) {
        girisIcinIdIleBul(kullaniciId);
    }

    // Korumali istek icin kimlikten guncel hesabi bulur ve giris kurallarini uygular.
    public Kullanici girisIcinIdIleBul(Long kullaniciId) {
        Kullanici kullanici = idIleBul(kullaniciId);
        girisUygunlugunuDogrula(kullanici);
        return kullanici;
    }

    // Atanmis rollerde tam ad eslesmesi arar.
    private boolean rolAtanmisMi(Kullanici kullanici, String rolAdi) {
        return kullanici.getRoller().stream().anyMatch(rol -> rol.getAd().equals(rolAdi));
    }

    // Sirket uyeligi istisnasi yalnizca super admin icin gecerlidir.
    private void girisUygunlugunuDogrula(Kullanici kullanici) {
        if (!kullanici.isAktif()) {
            throw new IsKuraliException("Kullanici hesabi aktif degil.");
        }

        Sirket sirket = kullanici.getSirket();
        if (sirket == null && !rolAtanmisMi(kullanici, SUPER_ADMIN_ROLU)) {
            throw new IsKuraliException("Kullanici bir sirkete bagli olmalidir.");
        }
        if (sirket != null && !sirket.isAktif()) {
            throw new IsKuraliException("Kullanicinin sirketi aktif degil.");
        }
    }

    @Transactional(propagation=Propagation.REQUIRES_NEW)
    public void basarisizGiris(Long id, Long sirket) {
        kullaniciRepository.basarisizGiris(id,sirket);
    }

    @Transactional(propagation=Propagation.REQUIRES_NEW)
    public void engellenenGiris(Long id) {
        kullaniciRepository.engellenenGiris(id);
    }

    @Transactional(propagation=Propagation.REQUIRES_NEW)
    public void anonimGirisHatasi() {
        kullaniciRepository.anonimGirisHatasi();
    }
}
