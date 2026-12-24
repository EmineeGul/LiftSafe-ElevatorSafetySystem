package com.liftsafe.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "arizalar")
public class Ariza {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "sirket_id")
    private Long sirketId;

    @Column(name = "asansor_id")
    private Long asansorId;

    @Column(name = "ariza_numarasi", length = 60)
    private String arizaNumarasi;

    @Column(name = "baslik")
    private String baslik;

    @Column(name = "aciklama", columnDefinition = "text")
    private String aciklama;

    @Enumerated(EnumType.STRING)
    @Column(name = "ariza_turu", length = 40)
    private ArizaTuru arizaTuru;

    @Column(name = "bildirim_kaynagi", length = 80)
    private String bildirimKaynagi;

    @Enumerated(EnumType.STRING)
    @Column(name = "oncelik", length = 10)
    private ArizaOnceligi oncelik;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", length = 24)
    private ArizaDurumu durum = ArizaDurumu.MUDAHALE_BEKLIYOR;

    @Column(name = "sorumlu_personel_id")
    private Long sorumluPersonelId;

    @Column(name = "bildirim_zamani")
    private OffsetDateTime bildirimZamani;

    @Column(name = "tespit_zamani")
    private OffsetDateTime tespitZamani;

    @Column(name = "teknik_gozlemler", columnDefinition = "text")
    private String teknikGozlemler;

    @Column(name = "belirtiler", columnDefinition = "text")
    private String belirtiler;

    @Column(name = "hata_kodu", length = 100)
    private String hataKodu;

    @Column(name = "oncelik_gerekcesi", columnDefinition = "text")
    private String oncelikGerekcesi;

    @Enumerated(EnumType.STRING)
    @Column(name = "bildirilen_calisma_durumu", length = 32)
    private BildirilenCalismaDurumu bildirilenCalismaDurumu;

    @Enumerated(EnumType.STRING)
    @Column(name = "bildirilen_guvenlik_riski", length = 32)
    private BildirilenGuvenlikRiski bildirilenGuvenlikRiski;

    @Column(name = "kabinde_mahsur_kalan_var")
    private Boolean kabindeMahsurKalanVar;

    @Column(name = "yaralanma_bildirildi")
    private Boolean yaralanmaBildirildi;

    @Column(name = "asansor_devre_disi_birakildi")
    private Boolean asansorDevreDisiBirakildi;

    @Column(name = "guvenlik_onlemleri_alindi")
    private Boolean guvenlikOnlemleriAlindi;

    @Column(name = "ek_guvenlik_bildirimi", columnDefinition = "text")
    private String ekGuvenlikBildirimi;

    @Column(name = "bildiren_ad_soyad", length = 160)
    private String bildirenAdSoyad;

    @Column(name = "bildiren_telefon", length = 40)
    private String bildirenTelefon;

    @Column(name = "bildiren_eposta", length = 254)
    private String bildirenEposta;

    @Column(name = "bildirim_kanali", length = 80)
    private String bildirimKanali;

    @Column(name = "planlanan_mudahale_zamani")
    private OffsetDateTime planlananMudahaleZamani;

    @Column(name = "tahmini_sure_dakika")
    private Integer tahminiSureDakika;

    @Column(name = "ek_teknik_talimatlar", columnDefinition = "text")
    private String ekTeknikTalimatlar;

    @Column(name = "bakim_id")
    private Long bakimId;

    @Column(name = "mudahale_baslangici")
    private OffsetDateTime mudahaleBaslangici;

    @Column(name = "cozum_zamani")
    private OffsetDateTime cozumZamani;

    @Column(name = "cozum_aciklamasi", columnDefinition = "text")
    private String cozumAciklamasi;

    @Column(name = "iptal_gerekcesi", columnDefinition = "text")
    private String iptalGerekcesi;

    @Column(name = "olusturan_kullanici_id")
    private Long olusturanKullaniciId;

    @Column(name = "guncelleyen_kullanici_id")
    private Long guncelleyenKullaniciId;

    @Column(name = "olusturma_tarihi")
    private OffsetDateTime olusturmaTarihi;

    @Column(name = "guncelleme_tarihi")
    private OffsetDateTime guncellemeTarihi;

    @Version
    @Column(name = "version")
    private long version;

    @PrePersist
    void kayitZamani() {
        olusturmaTarihi = OffsetDateTime.now();
        if (bildirimZamani == null) bildirimZamani = olusturmaTarihi;
    }

    @PreUpdate
    void guncellemeZamani() {
        guncellemeTarihi = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public Long getSirketId() { return sirketId; }
    public void setSirketId(Long sirketId) { this.sirketId = sirketId; }
    public Long getAsansorId() { return asansorId; }
    public void setAsansorId(Long asansorId) { this.asansorId = asansorId; }
    public String getArizaNumarasi() { return arizaNumarasi; }
    public void setArizaNumarasi(String arizaNumarasi) { this.arizaNumarasi = arizaNumarasi; }
    public String getBaslik() { return baslik; }
    public void setBaslik(String baslik) { this.baslik = baslik; }
    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }
    public ArizaTuru getArizaTuru() { return arizaTuru; }
    public void setArizaTuru(ArizaTuru arizaTuru) { this.arizaTuru = arizaTuru; }
    public String getBildirimKaynagi() { return bildirimKaynagi; }
    public void setBildirimKaynagi(String bildirimKaynagi) { this.bildirimKaynagi = bildirimKaynagi; }
    public ArizaOnceligi getOncelik() { return oncelik; }
    public void setOncelik(ArizaOnceligi oncelik) { this.oncelik = oncelik; }
    public ArizaDurumu getDurum() { return durum; }
    public void setDurum(ArizaDurumu durum) { this.durum = durum; }
    public Long getSorumluPersonelId() { return sorumluPersonelId; }
    public void setSorumluPersonelId(Long sorumluPersonelId) { this.sorumluPersonelId = sorumluPersonelId; }
    public OffsetDateTime getBildirimZamani() { return bildirimZamani; }
    public void setBildirimZamani(OffsetDateTime bildirimZamani) { this.bildirimZamani = bildirimZamani; }
    public OffsetDateTime getMudahaleBaslangici() { return mudahaleBaslangici; }
    public void setMudahaleBaslangici(OffsetDateTime mudahaleBaslangici) { this.mudahaleBaslangici = mudahaleBaslangici; }
    public OffsetDateTime getCozumZamani() { return cozumZamani; }
    public void setCozumZamani(OffsetDateTime cozumZamani) { this.cozumZamani = cozumZamani; }
    public String getCozumAciklamasi() { return cozumAciklamasi; }
    public void setCozumAciklamasi(String cozumAciklamasi) { this.cozumAciklamasi = cozumAciklamasi; }
    public String getIptalGerekcesi() { return iptalGerekcesi; }
    public void setIptalGerekcesi(String iptalGerekcesi) { this.iptalGerekcesi = iptalGerekcesi; }
    public Long getOlusturanKullaniciId() { return olusturanKullaniciId; }
    public void setOlusturanKullaniciId(Long olusturanKullaniciId) { this.olusturanKullaniciId = olusturanKullaniciId; }
    public Long getGuncelleyenKullaniciId() { return guncelleyenKullaniciId; }
    public void setGuncelleyenKullaniciId(Long guncelleyenKullaniciId) { this.guncelleyenKullaniciId = guncelleyenKullaniciId; }
    public OffsetDateTime getOlusturmaTarihi() { return olusturmaTarihi; }
    public OffsetDateTime getGuncellemeTarihi() { return guncellemeTarihi; }
    public void setGuncellemeTarihi(OffsetDateTime guncellemeTarihi) { this.guncellemeTarihi = guncellemeTarihi; }
    public OffsetDateTime getTespitZamani() { return tespitZamani; }
    public void setTespitZamani(OffsetDateTime tespitZamani) { this.tespitZamani = tespitZamani; }
    public String getTeknikGozlemler() { return teknikGozlemler; }
    public void setTeknikGozlemler(String teknikGozlemler) { this.teknikGozlemler = teknikGozlemler; }
    public String getBelirtiler() { return belirtiler; }
    public void setBelirtiler(String belirtiler) { this.belirtiler = belirtiler; }
    public String getHataKodu() { return hataKodu; }
    public void setHataKodu(String hataKodu) { this.hataKodu = hataKodu; }
    public String getOncelikGerekcesi() { return oncelikGerekcesi; }
    public void setOncelikGerekcesi(String oncelikGerekcesi) { this.oncelikGerekcesi = oncelikGerekcesi; }
    public BildirilenCalismaDurumu getBildirilenCalismaDurumu() { return bildirilenCalismaDurumu; }
    public void setBildirilenCalismaDurumu(BildirilenCalismaDurumu bildirilenCalismaDurumu) { this.bildirilenCalismaDurumu = bildirilenCalismaDurumu; }
    public BildirilenGuvenlikRiski getBildirilenGuvenlikRiski() { return bildirilenGuvenlikRiski; }
    public void setBildirilenGuvenlikRiski(BildirilenGuvenlikRiski bildirilenGuvenlikRiski) { this.bildirilenGuvenlikRiski = bildirilenGuvenlikRiski; }
    public Boolean getKabindeMahsurKalanVar() { return kabindeMahsurKalanVar; }
    public void setKabindeMahsurKalanVar(Boolean kabindeMahsurKalanVar) { this.kabindeMahsurKalanVar = kabindeMahsurKalanVar; }
    public Boolean getYaralanmaBildirildi() { return yaralanmaBildirildi; }
    public void setYaralanmaBildirildi(Boolean yaralanmaBildirildi) { this.yaralanmaBildirildi = yaralanmaBildirildi; }
    public Boolean getAsansorDevreDisiBirakildi() { return asansorDevreDisiBirakildi; }
    public void setAsansorDevreDisiBirakildi(Boolean asansorDevreDisiBirakildi) { this.asansorDevreDisiBirakildi = asansorDevreDisiBirakildi; }
    public Boolean getGuvenlikOnlemleriAlindi() { return guvenlikOnlemleriAlindi; }
    public void setGuvenlikOnlemleriAlindi(Boolean guvenlikOnlemleriAlindi) { this.guvenlikOnlemleriAlindi = guvenlikOnlemleriAlindi; }
    public String getEkGuvenlikBildirimi() { return ekGuvenlikBildirimi; }
    public void setEkGuvenlikBildirimi(String ekGuvenlikBildirimi) { this.ekGuvenlikBildirimi = ekGuvenlikBildirimi; }
    public String getBildirenAdSoyad() { return bildirenAdSoyad; }
    public void setBildirenAdSoyad(String bildirenAdSoyad) { this.bildirenAdSoyad = bildirenAdSoyad; }
    public String getBildirenTelefon() { return bildirenTelefon; }
    public void setBildirenTelefon(String bildirenTelefon) { this.bildirenTelefon = bildirenTelefon; }
    public String getBildirenEposta() { return bildirenEposta; }
    public void setBildirenEposta(String bildirenEposta) { this.bildirenEposta = bildirenEposta; }
    public String getBildirimKanali() { return bildirimKanali; }
    public void setBildirimKanali(String bildirimKanali) { this.bildirimKanali = bildirimKanali; }
    public OffsetDateTime getPlanlananMudahaleZamani() { return planlananMudahaleZamani; }
    public void setPlanlananMudahaleZamani(OffsetDateTime planlananMudahaleZamani) { this.planlananMudahaleZamani = planlananMudahaleZamani; }
    public Integer getTahminiSureDakika() { return tahminiSureDakika; }
    public void setTahminiSureDakika(Integer tahminiSureDakika) { this.tahminiSureDakika = tahminiSureDakika; }
    public String getEkTeknikTalimatlar() { return ekTeknikTalimatlar; }
    public void setEkTeknikTalimatlar(String ekTeknikTalimatlar) { this.ekTeknikTalimatlar = ekTeknikTalimatlar; }
    public Long getBakimId() { return bakimId; }
    public void setBakimId(Long bakimId) { this.bakimId = bakimId; }
    public long getVersion() { return version; }
}
