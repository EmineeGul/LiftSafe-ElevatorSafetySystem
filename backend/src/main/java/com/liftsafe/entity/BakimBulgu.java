package com.liftsafe.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bakim_bulgulari")
public class BakimBulgu extends BakimKaydi {
    protected BakimBulgu() {}

    public BakimBulgu(long sirket, long bakim, long madde, long kim, java.time.OffsetDateTime an,
                      String baslik, String aciklama, String oncelik) {
        this.sirketId = sirket;
        this.bakimId = bakim;
        this.maddeId = madde;
        this.kullaniciId = kim;
        this.islemTarihi = an;
        this.baslik = baslik;
        this.aciklama = aciklama;
        this.oncelik = oncelik;
    }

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
