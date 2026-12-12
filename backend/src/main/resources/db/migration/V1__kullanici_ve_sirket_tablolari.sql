CREATE TABLE sirketler (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ad VARCHAR(255) NOT NULL,
    vergi_no VARCHAR(20) NOT NULL UNIQUE,
    eposta VARCHAR(254),
    telefon VARCHAR(32),
    adres TEXT,
    aktif BOOLEAN NOT NULL DEFAULT TRUE,
    olusturma_tarihi TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE kullanicilar (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Super admin icin sirket_id bos birakilabilir.
    sirket_id BIGINT REFERENCES sirketler (id),
    ad VARCHAR(100) NOT NULL,
    soyad VARCHAR(100) NOT NULL,
    eposta VARCHAR(254) NOT NULL,
    -- Bu alan parola ozetini saklamak icindir.
    parola TEXT NOT NULL,
    aktif BOOLEAN NOT NULL DEFAULT TRUE,
    parola_degistirilmeli BOOLEAN NOT NULL DEFAULT TRUE,
    olusturma_tarihi TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- E-posta benzersizligi buyuk ve kucuk harf farkindan etkilenmez.
CREATE UNIQUE INDEX kullanicilar_eposta_benzersiz ON kullanicilar (LOWER(eposta));
CREATE INDEX kullanicilar_sirket_id_idx ON kullanicilar (sirket_id);

CREATE TABLE roller (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ad VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE kullanici_rolleri (
    kullanici_id BIGINT REFERENCES kullanicilar (id),
    rol_id BIGINT REFERENCES roller (id),
    PRIMARY KEY (kullanici_id, rol_id)
);

CREATE INDEX kullanici_rolleri_rol_id_idx ON kullanici_rolleri (rol_id);

-- Baslangicta yalnizca rol tanimlari eklenir.
INSERT INTO roller (ad) VALUES
    ('SUPER_ADMIN'),
    ('SIRKET_ADMIN'),
    ('DENETCI'),
    ('TEKNISYEN');
