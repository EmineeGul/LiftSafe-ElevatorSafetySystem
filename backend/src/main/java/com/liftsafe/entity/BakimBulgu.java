package com.liftsafe.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bakim_bulgulari")
public class BakimBulgu extends BakimKaydi {
    protected Long maddeId;
    protected String baslik;
    @Column(columnDefinition = "text")
    protected String aciklama;
    protected String oncelik;

    public Long getMaddeId() { return maddeId; }
    public String getBaslik() { return baslik; }
    public String getAciklama() { return aciklama; }
    public String getOncelik() { return oncelik; }
}
