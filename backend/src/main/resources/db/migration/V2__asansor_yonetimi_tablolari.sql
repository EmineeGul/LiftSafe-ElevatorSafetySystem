CREATE TABLE asansorler (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id BIGINT NOT NULL REFERENCES sirketler (id),
    olusturan_id BIGINT NOT NULL REFERENCES kullanicilar (id),
    istek_id UUID NOT NULL,
    kod VARCHAR(60) NOT NULL CHECK (btrim(kod) <> ''),
    ad VARCHAR(160) NOT NULL CHECK (btrim(ad) <> ''),
    marka VARCHAR(120) NOT NULL CHECK (btrim(marka) <> ''),
    model VARCHAR(120) NOT NULL CHECK (btrim(model) <> ''),
    seri_numarasi VARCHAR(120),
    uretim_yili INTEGER CHECK (uretim_yili > 0),
    montaj_tarihi DATE,
    hizmete_baslama DATE,
    bina VARCHAR(200) NOT NULL CHECK (btrim(bina) <> ''),
    bina_turu VARCHAR(50) CHECK (bina_turu IN ('Konut', 'İş Merkezi', 'Alışveriş Merkezi', 'Hastane', 'Otel', 'Kamu Binası', 'Eğitim Kurumu', 'Diğer')),
    il VARCHAR(100),
    ilce VARCHAR(100),
    mahalle VARCHAR(120),
    blok_numarasi VARCHAR(80),
    adres VARCHAR(1000) NOT NULL CHECK (btrim(adres) <> ''),
    bina_ici_konum VARCHAR(250),
    tur VARCHAR(30) CHECK (tur IN ('Elektrikli', 'Hidrolik', 'Diğer')),
    kullanim_turu VARCHAR(50) CHECK (kullanim_turu IN ('Yolcu Asansörü', 'Yük Asansörü', 'Yolcu ve Yük Asansörü', 'Sedye Asansörü', 'Servis Asansörü', 'Diğer')),
    kapasite INTEGER CHECK (kapasite > 0),
    kisi_sayisi INTEGER CHECK (kisi_sayisi > 0),
    durak_sayisi INTEGER CHECK (durak_sayisi > 0),
    seyir_mesafesi NUMERIC(16, 6) CHECK (seyir_mesafesi >= 0),
    nominal_hiz NUMERIC(16, 6) CHECK (nominal_hiz >= 0),
    makine_dairesi VARCHAR(30) CHECK (makine_dairesi IN ('Makine Daireli', 'Makine Dairesiz')),
    kapi_turu VARCHAR(30) CHECK (kapi_turu IN ('Otomatik', 'Yarı Otomatik', 'Manuel')),
    kontrol_sistemi VARCHAR(200),
    son_bakim DATE,
    bakim_periyodu VARCHAR(30) CHECK (bakim_periyodu IN ('Aylık', 'İki Aylık', 'Üç Aylık', 'Altı Aylık', 'Yıllık')),
    sonraki_bakim DATE,
    son_denetim DATE,
    sonraki_denetim DATE,
    teknik_personel VARCHAR(200),
    teknik_notlar VARCHAR(1000),
    kayit_durumu VARCHAR(8) NOT NULL DEFAULT 'AKTIF' CHECK (kayit_durumu IN ('AKTIF', 'PASIF')),
    uygunluk VARCHAR(24) NOT NULL DEFAULT 'DEGERLENDIRILMEDI'
        CHECK (uygunluk IN ('UYGUN', 'KOSULLU', 'UYGUNSUZ', 'DEGERLENDIRILMEDI')),
    olusturma_tarihi TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    guncelleme_tarihi TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (sirket_id, istek_id),
    CHECK (ilce IS NULL OR il IS NOT NULL),
    CHECK (hizmete_baslama >= montaj_tarihi),
    CHECK (sonraki_bakim >= son_bakim),
    CHECK (sonraki_denetim >= son_denetim)
);

-- Ayni kod farkli sirketlerde kullanilabilir. Harf farki ikinci kayit olusturmaz.
CREATE UNIQUE INDEX asansorler_sirket_kod_uk ON asansorler (sirket_id, lower(kod));
CREATE INDEX asansorler_sirket_kod_idx ON asansorler (sirket_id, kod);
CREATE INDEX asansorler_sirket_konum_idx ON asansorler (sirket_id, il, ilce);
CREATE INDEX asansorler_sirket_bakim_idx ON asansorler (sirket_id, sonraki_bakim);
CREATE INDEX asansorler_olusturan_idx ON asansorler (olusturan_id);

CREATE TABLE asansor_fotograflari (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    asansor_id BIGINT NOT NULL REFERENCES asansorler (id) ON DELETE CASCADE,
    yukleme_id UUID NOT NULL,
    dosya_adi VARCHAR(255) NOT NULL,
    icerik_turu VARCHAR(32) NOT NULL CHECK (icerik_turu IN ('image/jpeg', 'image/png', 'image/webp')),
    boyut INTEGER NOT NULL CHECK (boyut BETWEEN 1 AND 5242880),
    icerik BYTEA NOT NULL CHECK (octet_length(icerik) = boyut),
    yukleme_tarihi TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ana BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (asansor_id, yukleme_id)
);

CREATE TABLE asansor_belgeleri (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    asansor_id BIGINT NOT NULL REFERENCES asansorler (id) ON DELETE CASCADE,
    yukleme_id UUID NOT NULL,
    dosya_adi VARCHAR(255) NOT NULL,
    icerik_turu VARCHAR(32) NOT NULL CHECK (icerik_turu IN ('application/pdf', 'image/jpeg', 'image/png')),
    boyut INTEGER NOT NULL CHECK (boyut BETWEEN 1 AND 10485760),
    icerik BYTEA NOT NULL CHECK (octet_length(icerik) = boyut),
    yukleme_tarihi TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    belge_turu VARCHAR(50) NOT NULL CHECK (belge_turu IN ('Asansör Tescil Belgesi', 'CE Uygunluk Belgesi', 'Teknik Doküman', 'Bakım Raporu', 'Periyodik Kontrol Raporu', 'Diğer')),
    UNIQUE (asansor_id, yukleme_id)
);

CREATE UNIQUE INDEX asansor_tek_ana_fotograf ON asansor_fotograflari (asansor_id) WHERE ana;
