package com.liftsafe.service;

import com.liftsafe.dto.*;
import com.liftsafe.entity.Asansor;
import com.liftsafe.entity.AsansorIslemi;
import com.liftsafe.entity.Kullanici;
import com.liftsafe.entity.Sirket;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorRepository;
import com.liftsafe.repository.AsansorSorgulari;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;
import java.util.Objects;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AsansorServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platformAyarlari;
    private final AsansorRepository asansorler;
    private final EntityManager entityManager;
    private final Clock asansorSaati;

    private final int saklamaGun;

    public AsansorServisi(AsansorRepository asansorler, EntityManager entityManager, Clock asansorSaati) {
        this(asansorler, entityManager, asansorSaati, 365);
    }

    @org.springframework.beans.factory.annotation.Autowired
    public AsansorServisi(AsansorRepository asansorler, EntityManager entityManager, Clock asansorSaati,
            @org.springframework.beans.factory.annotation.Value("${liftsafe.asansor.arsiv.saklama-suresi-gun:365}") int gun) {
        this.asansorler = asansorler;
        this.entityManager = entityManager;
        this.asansorSaati = asansorSaati;
        if (gun < 0 || gun > 3650000) throw new IllegalArgumentException("Geçersiz arşiv saklama süresi");
        saklamaGun = gun;
    }

    static void yazilabilir(Asansor a) {
        if (a.arsivde()) throw new AsansorApiException(HttpStatus.CONFLICT, "Arşivlenmiş asansör salt okunurdur.");
    }

    // Dosya işlemleriyle aynı satırı kilitle, eski ekrandan gelen istekleri sürümle reddet.
    private Asansor kilitle(OturumBilgisi oturum, Long id, long surum) {
        var a = asansorler.yuklemeIcinKilitle(id, sirketKimligi(oturum)).orElseThrow(AsansorServisi::bulunamadi);
        if (a.getSurum() != surum) throw new AsansorApiException(HttpStatus.CONFLICT, "Kayıt değişti. Sayfayı yenileyin.");
        return a;
    }

    public UygunlukKarari degerlendir(OturumBilgisi oturum, Long id) {
        var sirket = sirketKimligi(oturum);
        var a = asansorler.findByIdAndSirket_Id(id, sirket).orElseThrow(AsansorServisi::bulunamadi);
        return karar(sirket, id, a);
    }

    private UygunlukKarari karar(Long sirket, Long id, Asansor a) {
        var k = asansorler.uygunlukKaniti(sirket, id);
        return new UygunlukKarari(a.getSurum(), k.getDenetim(), k.getTeknik(), k.getYeniden(),
                k.getBakim(), k.getSonuc(), k.getAcik(), k.getKritik());
    }

    @Transactional
    public void uygunluguOnayla(OturumBilgisi oturum, Long id, UygunlukKarari onay) {
        var a = kilitle(oturum, id, onay.surum());
        if (a.arsivde()) throw bulunamadi();
        var veri = karar(sirketKimligi(oturum), id, a);
        if (!veri.equals(onay))
            throw new AsansorApiException(HttpStatus.CONFLICT, "Kayıtlar değişti. Değerlendirmeyi yenileyin.");
        var sonuc = veri.karar();
        if (sonuc == Asansor.Uygunluk.DEGERLENDIRILMEDI)
            throw new AsansorApiException(HttpStatus.CONFLICT, "Teknik karar için yeterli kayıt yok.");
        var kim = entityManager.getReference(Kullanici.class, oturum.kullaniciId());
        String aciklama = "%s → %s · Denetim %s (%s) · Bakım %s (%s) · Açık %d · Kritik %d · Tekrar %s"
                .formatted(a.getUygunluk(), sonuc, java.util.Objects.toString(veri.denetimNo(), "—"),
                        java.util.Objects.toString(veri.teknikSonuc(), "—"), java.util.Objects.toString(veri.bakimNo(), "—"),
                        java.util.Objects.toString(veri.bakimSonucu(), "—"), veri.acik(), veri.kritik(), veri.yeniden() ? "var" : "yok");
        a.uygunluguKaydet(sonuc, kim);
        entityManager.persist(new AsansorIslemi(a, kim, "Uygunluk kararı", aciklama));
    }

    @Transactional
    public void arsivle(OturumBilgisi oturum, Long id, Arsiv.Istek istek) {
        var a = kilitle(oturum, id, istek.surum());
        yazilabilir(a);
        String aciklama = istek.aciklama() == null ? "" : istek.aciklama().strip();
        if (istek.neden() == Asansor.Neden.DIGER && aciklama.isBlank())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Diğer için açıklama girin.");
        var kim = entityManager.getReference(Kullanici.class, oturum.kullaniciId());
        if (asansorler.acikBakimVar(sirketKimligi(oturum), id))
            throw new AsansorApiException(HttpStatus.CONFLICT,
                    "Planlanmış veya devam eden bakımı bulunan asansör arşivlenemez.");
        a.arsivle(kim, OffsetDateTime.now(asansorSaati), saklamaGun, istek.neden(), aciklama);
        entityManager.persist(new AsansorIslemi(a, kim, "Asansör arşivlendi",
                istek.neden().metin + (aciklama.isEmpty() ? "" : " — " + aciklama)));
    }

    @Transactional
    public void geriYukle(OturumBilgisi oturum, Long id, Arsiv.GeriYukleme istek) {
        var a = kilitle(oturum, id, istek.surum());
        if (!a.arsivde()) throw new AsansorApiException(HttpStatus.CONFLICT, "Asansör arşivde değil.");
        var kim = entityManager.getReference(Kullanici.class, oturum.kullaniciId());
        a.geriYukle(kim);
        entityManager.persist(new AsansorIslemi(a, kim, "Asansör geri yüklendi", "Önceki durum geri getirildi: " + a.getKayitDurumu()));
    }

    public Arsiv.Liste arsiv(OturumBilgisi oturum, Arsiv.Sorgu s) {
        Long sirket = sirketKimligi(oturum);
        var simdi = OffsetDateTime.now(asansorSaati);
        if (s.tarih() != null && (s.tarih().getYear() < 1 || s.tarih().getYear() > 9999))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Geçersiz tarih.");
        var sort = Sort.by("asc".equals(s.yon()) ? Sort.Direction.ASC : Sort.Direction.DESC,
                s.sirala() == null ? "arsivTarihi" : s.sirala()).and(Sort.by("id"));
        var sonuc = asansorler.findAll(AsansorSorgulari.arsiv(sirket, s, simdi, asansorSaati.getZone()),
                PageRequest.of(s.sayfa() == null ? 0 : s.sayfa(), s.boyut() == null ? 10 : s.boyut(), sort));
        return new Arsiv.Liste(sonuc.stream().map(a -> listeSatiri(a, simdi.toLocalDate())).toList(),
                sonuc.getTotalElements(), sonuc.getTotalPages(), asansorler.countBySirket_IdAndArsivTarihiIsNotNull(sirket),
                asansorler.countBySirket_IdAndSilmeTarihiLessThanEqual(sirket, simdi));
    }

    private Arsiv.Uygunluk uygunluk(Asansor a, OffsetDateTime simdi) {
        if (!a.arsivde()) return new Arsiv.Uygunluk(false, "Yalnızca arşivdeki kayıtlar değerlendirilebilir.");
        if (simdi.isBefore(a.getSilmeTarihi())) return new Arsiv.Uygunluk(false, "Saklama süresi devam ediyor.");
        // Yükümlülüklerin sona erdiğini kanıtlayan bir veri kaynağı henüz yok.
        return new Arsiv.Uygunluk(false, "Yasal ve sözleşmesel saklama yükümlülükleri doğrulanamıyor.");
    }

    public Arsiv.Uygunluk silmeUygunlugu(OturumBilgisi oturum, Long id) {
        var a = asansorler.findByIdAndSirket_Id(id, sirketKimligi(oturum)).orElseThrow(AsansorServisi::bulunamadi);
        return uygunluk(a, OffsetDateTime.now(asansorSaati));
    }

    @Transactional
    public void kaliciSil(OturumBilgisi oturum, Long id, Arsiv.Silme istek) {
        var a = kilitle(oturum, id, istek.surum());
        if (!istek.onay() || !a.bilgileri().kod().equals(istek.kod()) || istek.neden().isBlank())
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Kod, neden ve açık onay gereklidir.");
        var karar = uygunluk(a, OffsetDateTime.now(asansorSaati));
        if (a.arsivde() && !OffsetDateTime.now(asansorSaati).isBefore(a.getSilmeTarihi())
                && asansorler.korunanKayitVar(id, sirketKimligi(oturum))) {
            throw new AsansorApiException(HttpStatus.CONFLICT, karar.engel() + " İlişkili dosya veya işlem geçmişi korunuyor.");
        }
        throw new AsansorApiException(HttpStatus.CONFLICT, karar.engel());
    }

    private Arsiv.Bilgi arsivBilgisi(Asansor a) {
        if (!a.arsivde()) return null;
        var simdi = OffsetDateTime.now(asansorSaati);
        return new Arsiv.Bilgi(a.getArsivTarihi(), a.getArsivNedeni().metin, a.getArsivAciklamasi(),
                a.getArsivleyenAdi(), a.getSilmeTarihi(), !simdi.isBefore(a.getSilmeTarihi()), uygunluk(a, simdi));
    }

    // Sirket kilidi, ayni kapsamda es zamanli kod ve istek kimligi kontrollerini siralar.
    @Transactional
    public AsansorDetayYaniti olustur(OturumBilgisi oturum, AsansorOlusturmaIstegi istek) {
        Long sirketId = sirketKimligi(oturum);
        LocalDate bugun = bugun();
        tarihleriDogrula(istek, bugun);
        Sirket sirket = entityManager.find(Sirket.class, sirketId, LockModeType.PESSIMISTIC_WRITE);
        if (sirket == null || !sirket.isAktif()) throw new AsansorApiException(HttpStatus.FORBIDDEN, "Şirket erişimi yok.");

        String kod = koduDogrula(istek.kod());
        Kullanici olusturan = entityManager.getReference(Kullanici.class, oturum.kullaniciId());
        Asansor yeniKayit = new Asansor(sirket, olusturan, istek);
        var mevcut = asansorler.findBySirket_IdAndIstekId(sirketId, istek.istekId());
        if (mevcut.isPresent()) {
            Asansor kayit = mevcut.get();
            if (!oturum.kullaniciId().equals(kayit.getOlusturanId()) || !yeniKayit.bilgileri().equals(kayit.bilgileri())) {
                throw new AsansorApiException(HttpStatus.CONFLICT, "Bu işlem kimliği farklı bir kayıt isteğinde kullanıldı.");
            }
            return detayYaniti(kayit, bugun);
        }

        if (platformAyarlari!=null) {
            var ayar=platformAyarlari.politika();
            if (ayar.ek().seriZorunlu() && (istek.seriNumarasi()==null || istek.seriNumarasi().isBlank()))
                throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Yeni asansör için seri numarası zorunludur.");
            platformAyarlari.kapasite(sirketId,false,ayar.asansorSiniri());
        }
        if (asansorler.kodVar(sirketId, kod)) {
            throw new AsansorApiException(HttpStatus.CONFLICT, "Bu asansör kodu şirketinizde zaten kayıtlı.",
                    Map.of("kod", "Bu asansör kodu şirketinizde zaten kayıtlı."));
        }
        var kayit = asansorler.saveAndFlush(yeniKayit);
        entityManager.persist(new AsansorIslemi(kayit, olusturan, "Asansör oluşturuldu", kod + " kaydedildi."));
        return detayYaniti(kayit, bugun);
    }

    private String koduDogrula(String deger) {
        String kod = deger.strip().toUpperCase(Locale.ROOT);
        if (kod.length() > 60) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Asansör kodu çok uzun.", Map.of("kod", "En fazla 60 karakter girin."));
        }
        return kod;
    }

    public List<TeknisyenSecenegi> teknisyenler(OturumBilgisi oturum) {
        return asansorler.teknisyenler(sirketKimligi(oturum));
    }

    @Transactional
    public AsansorDetayYaniti guncelle(OturumBilgisi oturum, Long id, AsansorGuncellemeIstegi istek) {
        Long sirketId = sirketKimligi(oturum);
        var kayit = asansorler.findByIdAndSirket_Id(id, sirketId).orElseThrow(AsansorServisi::bulunamadi);
        yazilabilir(kayit);
        // Form açıldıktan sonra yapılan değişiklikleri ve yazma anındaki yarışları ayrı ayrı koru.
        if (kayit.getSurum() != istek.surum()) {
            throw new AsansorApiException(HttpStatus.CONFLICT, "Kayıt başka bir işlemle değişti. Güncel kaydı yeniden açın.");
        }
        String kod = koduDogrula(istek.kod());
        if (asansorler.baskaKayittaKodVar(sirketId, id, kod)) {
            String mesaj = "Bu asansör kodu şirketinizde zaten kayıtlı.";
            throw new AsansorApiException(HttpStatus.CONFLICT, mesaj, Map.of("kod", mesaj));
        }

        var eski = kayit.bilgileri();
        Long oncekiId = kayit.getTeknisyenId();
        Long secim = istek.teknisyenId();
        // Eski serbest metni kendiliğinden bir kullanıcı hesabına bağlama.
        String ad = eski.teknikPersonel();
        if (secim != null) {
            ad = asansorler.teknisyenler(sirketId).stream().filter(t -> istek.teknisyenId().equals(t.id()))
                    .findFirst().orElseThrow(() -> new AsansorApiException(HttpStatus.BAD_REQUEST,
                            "Teknisyen seçimi geçersiz.", Map.of("teknikPersonel", "Şirketinizden aktif bir teknisyen seçin."))).ad();
        } else if (istek.personeliKaldir()) {
            ad = null;
        } else {
            secim = oncekiId;
        }
        var bilgiler = istek.birlestir(eski, ad);
        LocalDate bugun = bugun();
        tarihleriDogrula(bilgiler, bugun);
        var kullanici = entityManager.getReference(Kullanici.class, oturum.kullaniciId());
        kayit.guncelle(bilgiler, secim, kullanici);
        String fark = AsansorDegisiklikleri.karsilastir(eski, kayit.bilgileri(), !Objects.equals(oncekiId, secim));
        if (!fark.isEmpty()) {
            asansorler.flush();
            entityManager.persist(new AsansorIslemi(kayit, kullanici, "Asansör güncellendi", fark));
        }
        return detayYaniti(kayit, bugun);
    }

    // Bitiş günü dahil olacak şekilde İstanbul saatinde yarı açık aralık kullanılır.
    public AsansorGecmisYaniti gecmis(OturumBilgisi oturum, Long id, String tur,
                                      LocalDate baslangic, LocalDate bitis, int sayfa) {
        Long sirketId = sirketKimligi(oturum);
        asansorler.findByIdAndSirket_Id(id, sirketId).orElseThrow(AsansorServisi::bulunamadi);
        if (sayfa < 0 || sayfa > Integer.MAX_VALUE / 10 || baslangic.isAfter(bitis)
                || baslangic.getYear() < 1 || bitis.getYear() > 9999) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Tarih aralığını ve sayfa numarasını kontrol edin.");
        }
        var bolge = asansorSaati.getZone();
        var sonuc = asansorler.gecmis(id, sirketId, tur, baslangic.atStartOfDay(bolge).toOffsetDateTime(),
                bitis.plusDays(1).atStartOfDay(bolge).toOffsetDateTime(), PageRequest.of(sayfa, 10));
        return new AsansorGecmisYaniti(sonuc.getContent(), sonuc.getTotalPages(), sonuc.getTotalElements());
    }

    // Filtre ve siralama PostgreSQL tarafinda uygulanir. Kayitlar sayfa boyutuyla sinirlidir.
    public AsansorListeYaniti listele(OturumBilgisi oturum, AsansorListeSorgusu sorgu) {
        LocalDate bugun = bugun();
        var yon = "desc".equals(sorgu.yon()) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String alan = sorgu.sirala() == null ? "kod" : sorgu.sirala();
        var siralama = Sort.by(yon, alan).and(Sort.by("id"));
        var sayfa = PageRequest.of(sorgu.sayfa() == null ? 0 : sorgu.sayfa(),
                sorgu.boyut() == null ? 10 : sorgu.boyut(), siralama);
        var sonuc = asansorler.findAll(AsansorSorgulari.filtrele(sirketKimligi(oturum), sorgu, bugun), sayfa);
        return new AsansorListeYaniti(sonuc.getContent().stream().map(a -> listeSatiri(a, bugun)).toList(),
                sonuc.getTotalElements(), sonuc.getTotalPages());
    }

    public AsansorDetayYaniti detay(OturumBilgisi oturum, Long id) {
        return detayYaniti(asansorler.findByIdAndSirket_Id(id, sirketKimligi(oturum))
                .orElseThrow(AsansorServisi::bulunamadi), bugun());
    }

    // Sayaclar tablo filtrelerinden bagimsiz olarak sirket kapsamini ozetler.
    public AsansorIstatistikYaniti istatistikler(OturumBilgisi oturum) {
        Long sirketId = sirketKimligi(oturum);
        LocalDate bugun = bugun();
        var sayaclar = asansorler.sayaclar(sirketId, bugun, bugun.plusDays(7));
        return new AsansorIstatistikYaniti(sayaclar.getToplam(), sayaclar.getUygun(), sayaclar.getKosullu(),
                sayaclar.getUygunsuz(), sayaclar.getDegerlendirilmedi(), sayaclar.getGeciken(),
                sayaclar.getYaklasan(), asansorler.konumlar(sirketId), sayaclar.getAktif(),
                asansorler.countBySirket_IdAndArsivTarihiIsNotNull(sirketId), saklamaGun);
    }

    static Long sirketKimligi(OturumBilgisi oturum) {
        if (oturum == null || oturum.sirket() == null || oturum.sirket().id() == null || !oturum.roller().contains("SIRKET_ADMIN")) {
            throw new AsansorApiException(HttpStatus.FORBIDDEN, "Bu işlem için şirket yöneticisi yetkisi gerekir.");
        }
        return oturum.sirket().id();
    }

    static AsansorApiException bulunamadi() {
        return new AsansorApiException(HttpStatus.NOT_FOUND, "İstenen kayıt bulunamadı.");
    }

    private LocalDate bugun() {
        return LocalDate.now(asansorSaati);
    }

    private void tarihleriDogrula(AsansorOlusturmaIstegi istek, LocalDate bugun) {
        Map<String, String> hatalar = new LinkedHashMap<>();
        if (istek.uretimYili() != null && istek.uretimYili() > bugun.getYear()) {
            hatalar.put("uretimYili", "Üretim yılı gelecekte olamaz.");
        }
        if (istek.ilce() != null && !istek.ilce().isBlank() && (istek.il() == null || istek.il().isBlank())) {
            hatalar.put("il", "İlçe için il seçin.");
        }
        tarihSirasi(hatalar, "hizmeteBaslama", istek.montajTarihi(), istek.hizmeteBaslama(), "Hizmete başlama tarihi montaj tarihinden önce olamaz.");
        tarihSirasi(hatalar, "sonrakiBakim", istek.sonBakim(), istek.sonrakiBakim(), "Planlanan bakım tarihi son bakım tarihinden önce olamaz.");
        tarihSirasi(hatalar, "sonrakiDenetim", istek.sonDenetim(), istek.sonrakiDenetim(), "Planlanan denetim tarihi son denetim tarihinden önce olamaz.");
        if (!hatalar.isEmpty()) throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Form alanlarını kontrol edin.", hatalar);
    }

    private void tarihSirasi(Map<String, String> hatalar, String alan, LocalDate once, LocalDate sonra, String mesaj) {
        if (once != null && sonra != null && sonra.isBefore(once)) hatalar.put(alan, mesaj);
    }

    private AsansorDetayYaniti detayYaniti(Asansor asansor, LocalDate bugun) {
        return new AsansorDetayYaniti(listeSatiri(asansor, bugun), asansor.bilgileri(), "Henüz Denetlenmedi",
                asansor.getOlusturanId(), asansor.getOlusturmaTarihi(), asansor.getGuncellemeTarihi(),
                asansor.getSurum(), asansor.getTeknisyenId(), asansor.getOlusturanAdi(), asansor.getGuncelleyenAdi());
    }

    private AsansorListeSatiri listeSatiri(Asansor asansor, LocalDate bugun) {
        var bilgi = asansor.bilgileri();
        var durum = asansor.arsivde() ? "Arşivlenmiş" : asansor.getKayitDurumu() == Asansor.KayitDurumu.AKTIF ? "Aktif" : "Pasif";
        return new AsansorListeSatiri(asansor.getId(), bilgi.kod(), bilgi.ad(), bilgi.bina(), bilgi.il(), bilgi.ilce(),
                bilgi.marka(), bilgi.model(), bilgi.tur(), bilgi.kapasite(), bilgi.kisiSayisi(),
                bilgi.sonBakim(), bilgi.sonrakiBakim(), asansor.getUygunluk().name().toLowerCase(Locale.ROOT),
                durum, bakimDurumu(bilgi.sonrakiBakim(), bugun), asansor.getSurum(), arsivBilgisi(asansor));
    }

    private String bakimDurumu(LocalDate tarih, LocalDate bugun) {
        if (tarih == null) return "Bakım Planı Oluşturulmadı";
        if (tarih.isBefore(bugun)) return "Gecikmiş";
        if (!tarih.isAfter(bugun.plusDays(7))) return "Yaklaşan";
        return "Güncel";
    }
}
