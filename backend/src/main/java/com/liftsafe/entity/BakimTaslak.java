package com.liftsafe.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bakim_taslaklari")
public class BakimTaslak extends BakimKaydi {
    @Column(columnDefinition = "text")
    protected String genelAciklama;
    @Column(columnDefinition = "text")
    protected String yapilanIslemler;
    @Column(columnDefinition = "text")
    protected String oneriler;
    protected String sonuc;

    protected BakimTaslak() {}

    public BakimTaslak(long sirket, long bakim) {
        sirketId = sirket;
        bakimId = bakim;
    }

    public void duzenle(long kim, java.time.OffsetDateTime an, String islemler, String genel, String oneri) {
        kullaniciId = kim;
        islemTarihi = an;
        yapilanIslemler = islemler;
        genelAciklama = genel;
        oneriler = oneri;
    }

    public String getGenelAciklama() { return genelAciklama; }
    public String getYapilanIslemler() { return yapilanIslemler; }
    public String getOneriler() { return oneriler; }
    public String getSonuc() { return sonuc; }
}
