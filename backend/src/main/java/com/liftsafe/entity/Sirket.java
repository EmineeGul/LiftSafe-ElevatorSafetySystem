package com.liftsafe.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "sirketler")
public class Sirket {

    // Kimlik degerini PostgreSQL uretir.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "ad", nullable = false, length = 255)
    private String ad;

    @Column(name = "vergi_no", nullable = false, unique = true, length = 20)
    private String vergiNo;

    @Column(name = "eposta", length = 254)
    private String eposta;

    @Column(name = "telefon", length = 32)
    private String telefon;

    @Column(name = "adres", columnDefinition = "text")
    private String adres;

    @Column(name = "aktif", nullable = false)
    private boolean aktif = true;

    @Column(name = "olusturma_tarihi", nullable = false)
    private OffsetDateTime olusturmaTarihi;

    protected Sirket() {
    }

    public Sirket(String ad, String vergiNo) {
        this.ad = ad;
        this.vergiNo = vergiNo;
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

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getVergiNo() {
        return vergiNo;
    }

    public void setVergiNo(String vergiNo) {
        this.vergiNo = vergiNo;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public OffsetDateTime getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(OffsetDateTime olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }
}
