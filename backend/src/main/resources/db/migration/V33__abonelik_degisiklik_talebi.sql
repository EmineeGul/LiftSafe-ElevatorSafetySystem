ALTER TABLE abonelik_izleme ADD COLUMN talep_baslangici timestamptz NOT NULL DEFAULT clock_timestamp();
ALTER TABLE sirket_yapilandirma ADD UNIQUE (sirket_id,abonelik_no);

CREATE TABLE abonelik_degisiklik_talebi (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    abonelik_no bigint NOT NULL,
    FOREIGN KEY (sirket_id,abonelik_no) REFERENCES sirket_yapilandirma(sirket_id,abonelik_no),
    mevcut_paket bigint NOT NULL REFERENCES platform_paket(id),
    hedef_paket bigint REFERENCES platform_paket(id),
    tur text NOT NULL CHECK (tur IN ('YUKSELTME','DUSURME','KOTA','UZATMA')),
    durum text NOT NULL DEFAULT 'BEKLIYOR' CHECK (durum IN ('BEKLIYOR','ONAYLANDI','REDDEDILDI','UYGULANDI')),
    talep timestamptz NOT NULL DEFAULT clock_timestamp(),
    onay timestamptz,
    uygulama timestamptz,
    CHECK (tur NOT IN ('YUKSELTME','DUSURME') OR (hedef_paket IS NOT NULL AND hedef_paket<>mevcut_paket)),
    CHECK ((durum IN ('ONAYLANDI','UYGULANDI')) = (onay IS NOT NULL)),
    CHECK ((durum='UYGULANDI') = (uygulama IS NOT NULL)),
    CHECK (onay>=talep AND uygulama>=onay)
);
CREATE INDEX abonelik_talep_sira ON abonelik_degisiklik_talebi(sirket_id,abonelik_no,talep DESC);
CREATE INDEX abonelik_talep_uygulama ON abonelik_degisiklik_talebi(uygulama) WHERE durum='UYGULANDI';
