ALTER TABLE kullanicilar
    ADD COLUMN son_basarili_giris timestamptz,
    ADD COLUMN son_parola_degisimi timestamptz;

CREATE FUNCTION kaydet_parola_degisimi() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    NEW.son_parola_degisimi := clock_timestamp();
    RETURN NEW;
END;
$$;

CREATE TRIGGER kullanici_parola_degisimi
    BEFORE UPDATE OF parola ON kullanicilar
    FOR EACH ROW WHEN (OLD.parola IS DISTINCT FROM NEW.parola)
    EXECUTE FUNCTION kaydet_parola_degisimi();
