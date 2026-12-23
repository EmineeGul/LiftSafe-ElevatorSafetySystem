package com.liftsafe.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "ariza_islem_gecmisi")
@Immutable
public class ArizaIslemi {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "sirket_id")
    private Long sirketId;

    @Column(name = "ariza_id")
    private Long arizaId;

    @Column(name = "kullanici_id")
    private Long kullaniciId;

    @Enumerated(EnumType.STRING)
    @Column(name = "islem_turu", length = 32)
    private ArizaIslemTuru islemTuru;

    @Enumerated(EnumType.STRING)
    @Column(name = "onceki_durum", length = 24)
    private ArizaDurumu oncekiDurum;

    @Enumerated(EnumType.STRING)
    @Column(name = "yeni_durum", length = 24)
    private ArizaDurumu yeniDurum;

    @Column(name = "onceki_personel_id")
    private Long oncekiPersonelId;

    @Column(name = "yeni_personel_id")
    private Long yeniPersonelId;

    @Column(name = "aciklama", columnDefinition = "text")
    private String aciklama;

    @Column(name = "islem_tarihi")
    private OffsetDateTime islemTarihi;

    protected ArizaIslemi() {}

    public Long getId() { return id; }
    public Long getSirketId() { return sirketId; }
    public Long getArizaId() { return arizaId; }
    public Long getKullaniciId() { return kullaniciId; }
    public ArizaIslemTuru getIslemTuru() { return islemTuru; }
    public ArizaDurumu getOncekiDurum() { return oncekiDurum; }
    public ArizaDurumu getYeniDurum() { return yeniDurum; }
    public Long getOncekiPersonelId() { return oncekiPersonelId; }
    public Long getYeniPersonelId() { return yeniPersonelId; }
    public String getAciklama() { return aciklama; }
    public OffsetDateTime getIslemTarihi() { return islemTarihi; }
}
