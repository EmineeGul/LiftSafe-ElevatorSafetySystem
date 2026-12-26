package com.liftsafe.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "kullanicilar")
public class Kullanici {

    // Kimlik degerini PostgreSQL uretir.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    // Super adminin sirketi olmayabilir. Sirket bilgisi gerektiginde yuklenir.
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "sirket_id")
    private Sirket sirket;

    @Column(name = "ad", nullable = false, length = 100)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 100)
    private String soyad;

    @Column(name="acilis", insertable=false, updatable=false, columnDefinition="text")
    private String acilis;
    @Column(name="boyut", insertable=false, updatable=false)
    private Integer boyut;

    public String getAcilis() { return acilis; }
    public Integer getBoyut() { return boyut; }

    // Harf duyarsiz benzersizligi Flyway ile olusturulan LOWER(eposta) indeksi saglar.
    @Column(name = "eposta", nullable = false, length = 254)
    private String eposta;

    // Parola ozetini JSON ciktisindan gizle.
    @JsonIgnore
    @Column(name = "parola", nullable = false, columnDefinition = "text")
    private String parola;

    @Column(name = "aktif", nullable = false)
    private boolean aktif = true;

    @Column(name = "parola_degistirilmeli", nullable = false)
    private boolean parolaDegistirilmeli = true;

    @Column(name = "olusturma_tarihi", nullable = false)
    private OffsetDateTime olusturmaTarihi;

    // Rol atamalari mevcut ara tabloda tutulur ve gerektiginde yuklenir.
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "kullanici_rolleri",
            joinColumns = @JoinColumn(name = "kullanici_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "rol_id", nullable = false)
    )
    private Set<Rol> roller = new HashSet<>();

    protected Kullanici() {
    }

    public Kullanici(String ad, String soyad, String eposta, String parola) {
        this.ad = ad;
        this.soyad = soyad;
        this.eposta = eposta;
        this.parola = parola;
    }

    // JPA ile eklenen kayitlarda, tarih verilmediyse olusturma zamanini ata.
    @PrePersist
    private void olusturmaTarihiniAyarla() {
        if (olusturmaTarihi == null) {
            olusturmaTarihi = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }

    public Long getId() {
        return id;
    }

    public Sirket getSirket() {
        return sirket;
    }

    public void setSirket(Sirket sirket) {
        this.sirket = sirket;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
    }

    public String getParola() {
        return parola;
    }

    public void setParola(String parola) {
        this.parola = parola;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean isParolaDegistirilmeli() {
        return parolaDegistirilmeli;
    }

    public void setParolaDegistirilmeli(boolean parolaDegistirilmeli) {
        this.parolaDegistirilmeli = parolaDegistirilmeli;
    }

    public OffsetDateTime getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(OffsetDateTime olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }

    public Set<Rol> getRoller() {
        return roller;
    }

    public void setRoller(Set<Rol> roller) {
        this.roller = roller;
    }

    @JsonIgnore
    @Column(name="oturum_surumu",insertable=false,updatable=false)
    private long oturumSurumu;

    @JsonIgnore
    public long getOturumSurumu() { return oturumSurumu; }
}
