package com.liftsafe.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bakim_kanitlari")
public class BakimKanit extends BakimKaydi {
    protected Long maddeId;
    protected String ad;
    protected String mime;
    protected byte[] icerik;

    public Long getMaddeId() { return maddeId; }
    public String getAd() { return ad; }
    public String getMime() { return mime; }
    public byte[] getIcerik() { return icerik; }
}
