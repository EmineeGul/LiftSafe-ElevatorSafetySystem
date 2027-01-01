package com.liftsafe.entity;

import com.liftsafe.dto.AsansorOlusturmaIstegi;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "asansorler")
public class Asansor {
    public enum KayitDurumu { AKTIF, PASIF, ARSIVLENMIS }
    public enum Neden {
        SOZLESME("Bakım sözleşmesi sona erdi"), DEVIR("Bakım hizmeti başka firmaya geçti"),
        GECICI("Müşteri hizmeti geçici olarak durdurdu"), HIZMET_DISI("Asansör hizmet dışı bırakıldı"), DIGER("Diğer");
        public final String metin;
        Neden(String metin) { this.metin = metin; }
    }

    @Enumerated(EnumType.STRING)
    private KayitDurumu oncekiDurum;
    private OffsetDateTime arsivTarihi;
    private OffsetDateTime silmeTarihi;
    @ManyToOne(fetch = FetchType.LAZY)
    private Kullanici arsivleyen;
    @Enumerated(EnumType.STRING)
    private Neden arsivNedeni;
    @Column(length = 1000)
    private String arsivAciklamasi;

    public void arsivle(Kullanici kim, OffsetDateTime simdi, int gun, Neden neden, String aciklama) {
        oncekiDurum = kayitDurumu;
        kayitDurumu = KayitDurumu.ARSIVLENMIS;
        arsivleyen = guncelleyen = kim;
        arsivTarihi = simdi;
        silmeTarihi = simdi.plusDays(gun);
        arsivNedeni = neden;
        arsivAciklamasi = aciklama;
    }

    public void geriYukle(Kullanici kim) {
        guncelleyen = kim;
        kayitDurumu = oncekiDurum;
        oncekiDurum = null;
        arsivleyen = null;
        arsivTarihi = silmeTarihi = null;
        arsivNedeni = null;
        arsivAciklamasi = null;
    }

    public boolean arsivde() { return kayitDurumu == KayitDurumu.ARSIVLENMIS; }
    public OffsetDateTime getArsivTarihi() { return arsivTarihi; }
    public OffsetDateTime getSilmeTarihi() { return silmeTarihi; }
    public String getArsivleyenAdi() { return adSoyad(arsivleyen); }
    public Neden getArsivNedeni() { return arsivNedeni; }
    public String getArsivAciklamasi() { return arsivAciklamasi; }
    public enum Uygunluk { UYGUN, KOSULLU, UYGUNSUZ, DEGERLENDIRILMEDI }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long surum;

    @ManyToOne(fetch = FetchType.LAZY)
    private Kullanici guncelleyen;

    private Long teknisyenId;

    // Her iki iliski de kimlik referansidir. Asansor islemi kullaniciya veya sirkete yayilmaz.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sirket_id")
    private Sirket sirket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "olusturan_id")
    private Kullanici olusturan;

    @OneToMany(mappedBy = "asansor", fetch = FetchType.LAZY)
    private List<AsansorFotografi> fotograflar = new ArrayList<>();

    @OneToMany(mappedBy = "asansor", fetch = FetchType.LAZY)
    private List<AsansorBelgesi> belgeler = new ArrayList<>();

    @Column(nullable = false)
    private UUID istekId;

    @Column(length = 60, nullable = false)
    private String kod;

    @Column(length = 160, nullable = false)
    private String ad;

    @Column(length = 120, nullable = false)
    private String marka;

    @Column(length = 120, nullable = false)
    private String model;

    @Column(length = 120)
    private String seriNumarasi;

    @Column()
    private Integer uretimYili;

    @Column()
    private LocalDate montajTarihi;

    @Column()
    private LocalDate hizmeteBaslama;

    @Column(length = 200, nullable = false)
    private String bina;

    @Column(length = 50)
    private String binaTuru;

    @Column(length = 100)
    private String il;

    @Column(length = 100)
    private String ilce;

    @Column(length = 120)
    private String mahalle;

    @Column(length = 80)
    private String blokNumarasi;

    @Column(length = 1000, nullable = false)
    private String adres;

    @Column(length = 250)
    private String binaIciKonum;

    @Column(length = 30)
    private String tur;

    @Column(length = 50)
    private String kullanimTuru;

    @Column()
    private Integer kapasite;

    @Column()
    private Integer kisiSayisi;

    @Column()
    private Integer durakSayisi;

    @Column(precision = 16, scale = 6)
    private BigDecimal seyirMesafesi;

    @Column(precision = 16, scale = 6)
    private BigDecimal nominalHiz;

    @Column(length = 30)
    private String makineDairesi;

    @Column(length = 30)
    private String kapiTuru;

    @Column(length = 200)
    private String kontrolSistemi;

    @Column()
    private LocalDate sonBakim;

    @Column(length = 30)
    private String bakimPeriyodu;

    @Column()
    private LocalDate sonrakiBakim;

    @Column()
    private LocalDate sonDenetim;

    @Column()
    private LocalDate sonrakiDenetim;

    @Column(length = 200)
    private String teknikPersonel;

    @Column(length = 1000)
    private String teknikNotlar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private KayitDurumu kayitDurumu = KayitDurumu.AKTIF;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private Uygunluk uygunluk = Uygunluk.DEGERLENDIRILMEDI;

    @Column(nullable = false)
    private OffsetDateTime olusturmaTarihi;

    @Column(nullable = false)
    private OffsetDateTime guncellemeTarihi;

    protected Asansor() {}

    public Asansor(Sirket sirket, Kullanici olusturan, AsansorOlusturmaIstegi istek) {
        this.sirket = sirket;
        this.olusturan = olusturan;
        this.istekId = istek.istekId();
        this.sonBakim = istek.sonBakim();
        this.sonDenetim = istek.sonDenetim();
        bilgileriAta(istek);
    }

    public void guncelle(AsansorOlusturmaIstegi bilgiler, Long teknisyenId, Kullanici kullanici) {
        var eski = bilgileri();
        bilgileriAta(bilgiler);
        if (!eski.equals(bilgileri()) || !java.util.Objects.equals(this.teknisyenId, teknisyenId)) {
            this.teknisyenId = teknisyenId;
            this.guncelleyen = kullanici;
        }
    }

    private void bilgileriAta(AsansorOlusturmaIstegi istek) {
        this.kod = istek.kod().strip().toUpperCase(java.util.Locale.ROOT);
        this.ad = bosDegeriTemizle(istek.ad());
        this.marka = bosDegeriTemizle(istek.marka());
        this.model = bosDegeriTemizle(istek.model());
        this.seriNumarasi = bosDegeriTemizle(istek.seriNumarasi());
        this.uretimYili = istek.uretimYili();
        this.montajTarihi = istek.montajTarihi();
        this.hizmeteBaslama = istek.hizmeteBaslama();
        this.bina = bosDegeriTemizle(istek.bina());
        this.binaTuru = bosDegeriTemizle(istek.binaTuru());
        this.il = bosDegeriTemizle(istek.il());
        this.ilce = bosDegeriTemizle(istek.ilce());
        this.mahalle = bosDegeriTemizle(istek.mahalle());
        this.blokNumarasi = bosDegeriTemizle(istek.blokNumarasi());
        this.adres = bosDegeriTemizle(istek.adres());
        this.binaIciKonum = bosDegeriTemizle(istek.binaIciKonum());
        this.tur = bosDegeriTemizle(istek.tur());
        this.kullanimTuru = bosDegeriTemizle(istek.kullanimTuru());
        this.kapasite = istek.kapasite();
        this.kisiSayisi = istek.kisiSayisi();
        this.durakSayisi = istek.durakSayisi();
        this.seyirMesafesi = istek.seyirMesafesi();
        this.nominalHiz = istek.nominalHiz();
        this.makineDairesi = bosDegeriTemizle(istek.makineDairesi());
        this.kapiTuru = bosDegeriTemizle(istek.kapiTuru());
        this.kontrolSistemi = bosDegeriTemizle(istek.kontrolSistemi());
        this.bakimPeriyodu = bosDegeriTemizle(istek.bakimPeriyodu());
        this.sonrakiBakim = istek.sonrakiBakim();
        this.sonrakiDenetim = istek.sonrakiDenetim();
        this.teknikPersonel = bosDegeriTemizle(istek.teknikPersonel());
        this.teknikNotlar = bosDegeriTemizle(istek.teknikNotlar());
    }

    private static String bosDegeriTemizle(String deger) {
        return deger == null || deger.isBlank() ? null : deger.strip();
    }

    @PrePersist
    void zamanAta() {
        olusturmaTarihi = OffsetDateTime.now(ZoneOffset.UTC);
        guncellemeTarihi = olusturmaTarihi;
    }

    @PreUpdate
    void guncellemeZamaniniAta() {
        guncellemeTarihi = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public long getSurum() { return surum; }
    public Long getTeknisyenId() { return teknisyenId; }
    public String getOlusturanAdi() { return adSoyad(olusturan); }
    public String getGuncelleyenAdi() { return adSoyad(guncelleyen); }

    private String adSoyad(Kullanici kullanici) {
        if (kullanici == null || kullanici.getAd() == null) return null;
        return kullanici.getAd() + " " + kullanici.getSoyad();
    }

    public Long getId() { return id; }

    public Long getOlusturanId() { return olusturan.getId(); }

    public OffsetDateTime getOlusturmaTarihi() { return olusturmaTarihi; }

    public OffsetDateTime getGuncellemeTarihi() { return guncellemeTarihi; }

    public KayitDurumu getKayitDurumu() { return kayitDurumu; }

    public Uygunluk getUygunluk() { return uygunluk; }

    public void uygunluguKaydet(Uygunluk karar, Kullanici kim) {
        uygunluk = karar;
        guncelleyen = kim;
    }

    public AsansorOlusturmaIstegi bilgileri() {
        return new AsansorOlusturmaIstegi(istekId,
                kod, ad, marka, model, seriNumarasi, uretimYili, montajTarihi,
                hizmeteBaslama, bina, binaTuru, il, ilce, mahalle, blokNumarasi,
                adres, binaIciKonum, tur, kullanimTuru, kapasite, kisiSayisi, durakSayisi,
                ondaligiNormalizeEt(seyirMesafesi), ondaligiNormalizeEt(nominalHiz), makineDairesi, kapiTuru, kontrolSistemi, sonBakim, bakimPeriyodu,
                sonrakiBakim, sonDenetim, sonrakiDenetim, teknikPersonel, teknikNotlar);
    }

    private static BigDecimal ondaligiNormalizeEt(BigDecimal deger) {
        return deger == null ? null : deger.stripTrailingZeros();
    }
}
