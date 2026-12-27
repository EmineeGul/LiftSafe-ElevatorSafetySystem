-- Fiyatlar KDV hariç, TRY. Katalog için örnek kayıt oluşturulmaz.
ALTER TABLE sirket_olusturma_audit ADD COLUMN istek_id uuid,
    ADD UNIQUE (islem_sahibi,istek_id);
CREATE TABLE platform_paket (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ad varchar(100) NOT NULL UNIQUE CHECK (btrim(ad) <> ''),
    aktif boolean NOT NULL DEFAULT false,
    aylik numeric(14,2) CHECK (aylik >= 0),
    yillik numeric(14,2) CHECK (yillik >= 0),
    kdv numeric(5,2) NOT NULL CHECK (kdv BETWEEN 0 AND 100),
    kullanici integer NOT NULL CHECK (kullanici > 0),
    asansor integer NOT NULL CHECK (asansor > 0),
    depolama_gb integer NOT NULL CHECK (depolama_gb > 0),
    deneme_gun integer NOT NULL DEFAULT 0 CHECK (deneme_gun BETWEEN 0 AND 365),
    moduller text[] NOT NULL DEFAULT '{}',
    CHECK (aylik IS NOT NULL OR yillik IS NOT NULL),
    CHECK (moduller <@ ARRAY['ASANSOR','BAKIM','ARIZA','KULLANICI','MUSTERI','STOK','BELGE','BILDIRIM'])
);

ALTER TABLE platform_sirket_profili DROP CONSTRAINT platform_sirket_profili_abonelik_durumu_check,
    ADD CHECK (abonelik_durumu IN ('AKTIF','DENEME','PASIF','SURESI_DOLDU','IPTAL','PLANLANDI'));

CREATE TABLE sirket_yapilandirma (
    sirket_id bigint PRIMARY KEY REFERENCES platform_sirket_profili(sirket_id),
    paket_id bigint NOT NULL REFERENCES platform_paket(id),
    baslangic date NOT NULL,
    bitis date NOT NULL CHECK (bitis >= baslangic),
    depolama_gb integer NOT NULL CHECK (depolama_gb > 0),
    odeme_durumu varchar(32) NOT NULL DEFAULT 'DOGRULANMADI',
    ayarlar jsonb NOT NULL CHECK (jsonb_typeof(ayarlar)='object'),
    hesap jsonb NOT NULL CHECK (jsonb_typeof(hesap)='object'),
    CHECK (jsonb_typeof(ayarlar->'moduller')='array' AND
           ((ayarlar->'moduller') @> '["GUVENLIK","AUDIT"]'::jsonb) IS TRUE)
);

CREATE TABLE sirket_kayit_dosyasi (
    sirket_id bigint NOT NULL REFERENCES sirket_yapilandirma(sirket_id),
    sira smallint NOT NULL CHECK (sira BETWEEN 0 AND 5),
    ad varchar(255) NOT NULL,
    mime varchar(32) NOT NULL CHECK (mime IN ('image/png','image/jpeg','application/pdf')),
    icerik bytea NOT NULL,
    PRIMARY KEY (sirket_id,sira),
    CHECK (sira <> 0 OR mime <> 'application/pdf'),
    CHECK (octet_length(icerik) BETWEEN 1 AND CASE WHEN sira=0 THEN 2097152 ELSE 5242880 END)
);
