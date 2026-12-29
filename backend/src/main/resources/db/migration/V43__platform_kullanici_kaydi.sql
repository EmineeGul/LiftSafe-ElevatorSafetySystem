-- Platform yöneticisi şirket üyesi olmayabilir. Dahili notu şirket notlarından ayrı tut.
CREATE TABLE platform_kullanici_kaydi (
    yapan bigint NOT NULL REFERENCES kullanicilar(id),
    istek uuid NOT NULL,
    hedef bigint NOT NULL UNIQUE REFERENCES kullanicilar(id),
    yonetici_notu varchar(800),
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (yapan, istek)
);
