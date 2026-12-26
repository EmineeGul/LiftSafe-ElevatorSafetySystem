CREATE TABLE sirket_durum_audit (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL REFERENCES sirketler(id),
    eski_durum varchar(24) NOT NULL CHECK (eski_durum IN ('Aktif','Deneme','Pasif','Askıya alındı')),
    yeni_durum varchar(24) NOT NULL CHECK (yeni_durum IN ('Aktif','Pasif','Askıya alındı')),
    gerekce varchar(500) NOT NULL CHECK (btrim(gerekce) <> ''),
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    islem_sahibi bigint NOT NULL REFERENCES kullanicilar(id),
    CHECK (eski_durum <> yeni_durum)
);
CREATE INDEX sirket_durum_audit_sira ON sirket_durum_audit(sirket_id,id DESC);

CREATE FUNCTION sirket_durum_audit_koru() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Şirket durum geçmişi değiştirilemez.';
END;
$$;
CREATE TRIGGER sirket_durum_audit_koruma BEFORE UPDATE OR DELETE OR TRUNCATE
    ON sirket_durum_audit FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();

CREATE TABLE sirket_liste_tercihi (
    kullanici_id bigint PRIMARY KEY REFERENCES kullanicilar(id),
    sutunlar varchar(255) NOT NULL CHECK (btrim(sutunlar) <> '')
);
