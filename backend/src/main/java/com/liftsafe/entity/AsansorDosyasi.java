package com.liftsafe.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@MappedSuperclass
public abstract class AsansorDosyasi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asansor_id")
    private Asansor asansor;

    @Column(nullable = false)
    private UUID yuklemeId;

    @Column(nullable = false, length = 255)
    protected String dosyaAdi;

    @Column(nullable = false, length = 32)
    protected String icerikTuru;

    @Column(nullable = false)
    protected int boyut;

    // bytea kullanarak metadata ile icerigi ayni transaction icinde sakla.
    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] icerik;

    @Column(nullable = false)
    protected OffsetDateTime yuklemeTarihi;

    protected AsansorDosyasi() {}

    protected AsansorDosyasi(Asansor asansor, UUID yuklemeId, String dosyaAdi, String icerikTuru, byte[] icerik) {
        this.asansor = asansor;
        this.yuklemeId = yuklemeId;
        this.dosyaAdi = dosyaAdi;
        this.icerikTuru = icerikTuru;
        this.icerik = icerik;
        this.boyut = icerik.length;
        this.yuklemeTarihi = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public String getDosyaAdi() { return dosyaAdi; }
    public String getIcerikTuru() { return icerikTuru; }
    public byte[] getIcerik() { return icerik; }
}
