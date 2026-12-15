package com.liftsafe.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "asansor_islem_gecmisi")
public class AsansorIslemi {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Asansor asansor;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Kullanici kullanici;
    @Column(length = 64, nullable = false)
    private String islemTuru;
    @Column(columnDefinition = "text", nullable = false)
    private String aciklama;
    @Column(insertable = false, updatable = false)
    private OffsetDateTime islemTarihi;

    protected AsansorIslemi() {}

    public AsansorIslemi(Asansor asansor, Kullanici kullanici, String tur, String aciklama) {
        this.asansor = asansor;
        this.kullanici = kullanici;
        this.islemTuru = tur;
        this.aciklama = aciklama;
    }
}
