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

    public String getGenelAciklama() { return genelAciklama; }
    public String getYapilanIslemler() { return yapilanIslemler; }
    public String getOneriler() { return oneriler; }
    public String getSonuc() { return sonuc; }
}
