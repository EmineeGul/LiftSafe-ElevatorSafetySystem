package com.liftsafe.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@MappedSuperclass
public abstract class BakimKaydi {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;
    protected Long sirketId;
    protected Long bakimId;
    protected Long kullaniciId;
    protected OffsetDateTime islemTarihi;
    @Version
    protected long version;

    public Long getId() { return id; }
    public Long getSirketId() { return sirketId; }
    public Long getBakimId() { return bakimId; }
    public Long getKullaniciId() { return kullaniciId; }
    public OffsetDateTime getIslemTarihi() { return islemTarihi; }
    public long getVersion() { return version; }
}
