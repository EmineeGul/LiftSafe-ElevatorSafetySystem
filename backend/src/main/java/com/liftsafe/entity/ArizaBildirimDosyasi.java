package com.liftsafe.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "ariza_bildirim_dosyalari")
public class ArizaBildirimDosyasi {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sirket_id")
    private Long sirketId;

    @Column(name = "ariza_id")
    private Long arizaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "dosya_turu", length = 32)
    private ArizaBildirimDosyaTuru dosyaTuru;

    @Column(name = "dosya_adi", length = 255)
    private String dosyaAdi;

    @Column(name = "depolama_anahtari", length = 512)
    private String depolamaAnahtari;

    @Column(name = "mime_turu", length = 127)
    private String mimeTuru;

    @Column(name = "boyut_bayt")
    private Long boyutBayt;

    @Column(name = "yukleyen_kullanici_id")
    private Long yukleyenKullaniciId;

    @Column(name = "yukleme_zamani")
    private OffsetDateTime yuklemeZamani;

    @PrePersist
    void yuklemeZamaniniAyarla() {
        yuklemeZamani = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public Long getSirketId() { return sirketId; }
    public void setSirketId(Long sirketId) { this.sirketId = sirketId; }
    public Long getArizaId() { return arizaId; }
    public void setArizaId(Long arizaId) { this.arizaId = arizaId; }
    public ArizaBildirimDosyaTuru getDosyaTuru() { return dosyaTuru; }
    public void setDosyaTuru(ArizaBildirimDosyaTuru dosyaTuru) { this.dosyaTuru = dosyaTuru; }
    public String getDosyaAdi() { return dosyaAdi; }
    public void setDosyaAdi(String dosyaAdi) { this.dosyaAdi = dosyaAdi; }
    public String getDepolamaAnahtari() { return depolamaAnahtari; }
    public void setDepolamaAnahtari(String depolamaAnahtari) { this.depolamaAnahtari = depolamaAnahtari; }
    public String getMimeTuru() { return mimeTuru; }
    public void setMimeTuru(String mimeTuru) { this.mimeTuru = mimeTuru; }
    public Long getBoyutBayt() { return boyutBayt; }
    public void setBoyutBayt(Long boyutBayt) { this.boyutBayt = boyutBayt; }
    public Long getYukleyenKullaniciId() { return yukleyenKullaniciId; }
    public void setYukleyenKullaniciId(Long yukleyenKullaniciId) { this.yukleyenKullaniciId = yukleyenKullaniciId; }
    public OffsetDateTime getYuklemeZamani() { return yuklemeZamani; }
    public void setYuklemeZamani(OffsetDateTime yuklemeZamani) { this.yuklemeZamani = yuklemeZamani; }
}
