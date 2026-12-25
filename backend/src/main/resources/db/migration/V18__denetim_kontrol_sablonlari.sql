-- Şablon içeriği şirketin teknik verisidir. Örnek madde eklenmez.
CREATE TABLE denetim_sablonlari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL REFERENCES sirketler(id),
    ad varchar(160) NOT NULL CHECK (btrim(ad) <> ''),
    surum integer NOT NULL CHECK (surum > 0),
    denetim_turu varchar(100) NOT NULL CHECK (btrim(denetim_turu) <> ''),
    asansor_turu varchar(100),
    aktif boolean NOT NULL DEFAULT false,
    kategoriler jsonb NOT NULL CHECK (jsonb_typeof(kategoriler)='array' AND jsonb_array_length(kategoriler)>0),
    UNIQUE (sirket_id,id),
    UNIQUE (sirket_id,denetim_turu,ad,surum)
);

-- İçerik değişikliği yeni sürüm gerektirir. Eski sürüm pasifleştirilebilir.
CREATE FUNCTION denetim_sablonunu_koru() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF (to_jsonb(NEW) - 'aktif') IS DISTINCT FROM (to_jsonb(OLD) - 'aktif') THEN
        RAISE EXCEPTION 'Denetim şablonu için yeni sürüm oluşturun.' USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER denetim_sablonu_koruma BEFORE UPDATE ON denetim_sablonlari
    FOR EACH ROW EXECUTE FUNCTION denetim_sablonunu_koru();

ALTER TABLE guvenlik_denetimleri
    ADD COLUMN sablon_id bigint,
    ADD COLUMN sablon_kopyasi jsonb,
    ADD FOREIGN KEY (sirket_id,sablon_id) REFERENCES denetim_sablonlari(sirket_id,id),
    ADD CHECK ((sablon_id IS NULL) = (sablon_kopyasi IS NULL));