package com.liftsafe.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bakim_degerlendirmeleri")
public class BakimDegerlendirme extends BakimKaydi {
    protected int kategoriNo;
    protected int maddeNo;
    protected String sonuc;
    @Column(columnDefinition = "text")
    protected String aciklama;

    public int getKategoriNo() { return kategoriNo; }
    public int getMaddeNo() { return maddeNo; }
    public String getSonuc() { return sonuc; }
    public String getAciklama() { return aciklama; }
}
