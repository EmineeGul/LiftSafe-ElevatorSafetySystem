-- Kesilmiş faturalar ve kesinleşmiş tahsilatlar. Tutarlar KDV dahil TRY.
CREATE TABLE sirket_fatura (
    sirket_id bigint NOT NULL REFERENCES sirketler(id),
    numara varchar(80) NOT NULL CHECK (btrim(numara) <> ''),
    donem varchar(80) NOT NULL CHECK (btrim(donem) <> ''),
    tarih date NOT NULL,
    vade date NOT NULL CHECK (vade >= tarih),
    tutar numeric(16,2) NOT NULL CHECK (tutar >= 0 AND tutar <> 'NaN'::numeric),
    PRIMARY KEY (sirket_id,numara)
);
CREATE INDEX sirket_fatura_tarih ON sirket_fatura(sirket_id,tarih DESC);

CREATE TABLE sirket_tahsilat (
    sirket_id bigint NOT NULL,
    referans varchar(120) NOT NULL CHECK (btrim(referans) <> ''),
    fatura_no varchar(80) NOT NULL,
    zaman timestamptz NOT NULL,
    tutar numeric(16,2) NOT NULL CHECK (tutar > 0 AND tutar <> 'NaN'::numeric),
    yontem varchar(60) NOT NULL CHECK (btrim(yontem) <> ''),
    PRIMARY KEY (sirket_id,referans),
    FOREIGN KEY (sirket_id,fatura_no) REFERENCES sirket_fatura(sirket_id,numara)
);
CREATE INDEX sirket_tahsilat_fatura ON sirket_tahsilat(sirket_id,fatura_no);
CREATE INDEX sirket_tahsilat_zaman ON sirket_tahsilat(sirket_id,zaman DESC);

-- Önceki dosyaların bilinmeyen yükleme tarihi ve doğrulama durumu boş kalır.
ALTER TABLE sirket_kayit_dosyasi
    ADD COLUMN tur varchar(120) CHECK (btrim(tur) <> ''),
    ADD COLUMN yukleme_zamani timestamptz,
    ADD COLUMN gecerlilik date,
    ADD COLUMN dogrulama varchar(16) CHECK (dogrulama IN ('BEKLIYOR','DOGRULANDI','REDDEDILDI'));
ALTER TABLE sirket_kayit_dosyasi ALTER COLUMN yukleme_zamani SET DEFAULT CURRENT_TIMESTAMP;
