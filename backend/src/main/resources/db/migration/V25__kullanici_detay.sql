ALTER TABLE teknik_yeterlilik_belgeleri ADD COLUMN dogrulama_zamani timestamptz;
ALTER TABLE kullanicilar ADD COLUMN ilk_basarili_giris timestamptz, ADD COLUMN oturum_surumu bigint NOT NULL DEFAULT 0;

-- V22 eski hesaplarda yalnızca son girişi taşıdı. İlk tarih geriye dönük çıkarılamaz.
CREATE FUNCTION ilk_girisi_kaydet() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF OLD.son_basarili_giris IS NULL AND OLD.ilk_basarili_giris IS NULL THEN
        NEW.ilk_basarili_giris := NEW.son_basarili_giris;
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER ilk_girisi_kaydet BEFORE UPDATE OF son_basarili_giris ON kullanicilar
    FOR EACH ROW EXECUTE FUNCTION ilk_girisi_kaydet();

CREATE TABLE kullanici_yonetici_notlari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    kullanici_id bigint NOT NULL,
    yonetici_id bigint NOT NULL,
    metin varchar(1000) NOT NULL CHECK (btrim(metin) <> ''),
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id) ON DELETE CASCADE,
    FOREIGN KEY (sirket_id,yonetici_id) REFERENCES kullanicilar(sirket_id,id)
);
CREATE INDEX kullanici_not_sirasi ON kullanici_yonetici_notlari(sirket_id,kullanici_id,zaman DESC,id DESC);

CREATE FUNCTION denetim_plan_hareketi() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.planlayan_id IS NOT NULL THEN
        INSERT INTO hesap_hareketleri(sirket_id,kullanici_id,islem)
        VALUES (NEW.sirket_id,NEW.planlayan_id,'Denetim planlandı · ' || NEW.numara);
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER denetim_plan_hareketi AFTER INSERT ON guvenlik_denetimleri
    FOR EACH ROW EXECUTE FUNCTION denetim_plan_hareketi();
