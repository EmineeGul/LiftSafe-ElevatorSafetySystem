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
    public long getVersion() { return version; }
}
