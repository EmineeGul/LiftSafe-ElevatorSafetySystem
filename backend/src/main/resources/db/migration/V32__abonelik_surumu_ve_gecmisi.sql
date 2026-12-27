-- İlk kayıt, geçmişe dönük bir satış veya fiyat değişikliği değildir.
CREATE TABLE abonelik_izleme (
    tek boolean PRIMARY KEY DEFAULT true CHECK (tek),
    baslangic timestamptz NOT NULL DEFAULT clock_timestamp()
);
INSERT INTO abonelik_izleme DEFAULT VALUES;

ALTER TABLE platform_paket ADD COLUMN surum bigint NOT NULL DEFAULT 1;
CREATE TABLE paket_fiyat_gecmisi (
    paket_id bigint NOT NULL REFERENCES platform_paket(id),
    surum bigint NOT NULL,
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    aylik numeric(14,2), yillik numeric(14,2), kdv numeric(5,2) NOT NULL,
    ilk_gozlem boolean NOT NULL DEFAULT false,
    PRIMARY KEY(paket_id,surum)
);
INSERT INTO paket_fiyat_gecmisi(paket_id,surum,aylik,yillik,kdv,ilk_gozlem)
SELECT id,surum,aylik,yillik,kdv,true FROM platform_paket;

CREATE FUNCTION paket_surumu_yaz() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_WHEN='BEFORE' THEN
        NEW.surum := OLD.surum;
        IF (NEW.aylik,NEW.yillik,NEW.kdv,NEW.kullanici,NEW.asansor,NEW.depolama_gb,NEW.deneme_gun,NEW.moduller)
           IS DISTINCT FROM
           (OLD.aylik,OLD.yillik,OLD.kdv,OLD.kullanici,OLD.asansor,OLD.depolama_gb,OLD.deneme_gun,OLD.moduller)
        THEN NEW.surum := OLD.surum+1;
        END IF;
    ELSIF TG_OP='INSERT' OR NEW.surum<>OLD.surum THEN
        INSERT INTO paket_fiyat_gecmisi(paket_id,surum,aylik,yillik,kdv)
        VALUES (NEW.id,NEW.surum,NEW.aylik,NEW.yillik,NEW.kdv);
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER paket_surumu BEFORE UPDATE ON platform_paket FOR EACH ROW EXECUTE FUNCTION paket_surumu_yaz();
CREATE TRIGGER paket_fiyati AFTER INSERT OR UPDATE ON platform_paket FOR EACH ROW EXECUTE FUNCTION paket_surumu_yaz();

ALTER TABLE sirket_yapilandirma
    ADD COLUMN abonelik_no bigint GENERATED ALWAYS AS IDENTITY UNIQUE,
    ADD COLUMN paket_surumu bigint,
    ADD FOREIGN KEY(paket_id,paket_surumu) REFERENCES paket_fiyat_gecmisi(paket_id,surum);
-- Eski sözleşmelerin gerçek katalog sürümü bilinmiyor.
CREATE FUNCTION sozlesme_surumu_yaz() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP='INSERT' OR NEW.paket_id<>OLD.paket_id OR NEW.hesap IS DISTINCT FROM OLD.hesap
        OR (NEW.ayarlar->>'donem') IS DISTINCT FROM (OLD.ayarlar->>'donem') THEN
        SELECT surum INTO STRICT NEW.paket_surumu FROM platform_paket WHERE id=NEW.paket_id FOR SHARE;
    ELSE
        NEW.paket_surumu := OLD.paket_surumu;
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER sozlesme_surumu BEFORE INSERT OR UPDATE ON sirket_yapilandirma
    FOR EACH ROW EXECUTE FUNCTION sozlesme_surumu_yaz();

ALTER TABLE platform_sirket_profili DROP CONSTRAINT platform_sirket_profili_abonelik_durumu_check,
    ADD CHECK (abonelik_durumu IN ('AKTIF','DENEME','PASIF','ASKIDA','SURESI_DOLDU','IPTAL','PLANLANDI'));

CREATE VIEW abonelik_kaynagi AS
SELECT y.sirket_id,y.abonelik_no,y.paket_id,y.paket_surumu,y.baslangic,y.bitis,
       (y.ayarlar->>'deneme')::integer deneme,y.ayarlar->>'donem' donem,
       (y.ayarlar->>'yenile')::boolean yenile,p.abonelik_durumu durum,
       (y.hesap->>'matrah')::numeric bedel
FROM sirket_yapilandirma y JOIN platform_sirket_profili p USING(sirket_id);

CREATE TABLE abonelik_gecmisi AS SELECT * FROM abonelik_kaynagi WITH NO DATA;
ALTER TABLE abonelik_gecmisi ADD COLUMN id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ADD COLUMN zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    ADD COLUMN olay text NOT NULL DEFAULT 'BAZ';
INSERT INTO abonelik_gecmisi SELECT * FROM abonelik_kaynagi;
CREATE INDEX abonelik_gecmisi_sira ON abonelik_gecmisi(sirket_id,zaman DESC,id DESC);
CREATE INDEX abonelik_gecmisi_tarih ON abonelik_gecmisi(zaman);

CREATE FUNCTION abonelik_kaydet() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE tur text := 'DEGISIM';
BEGIN
    IF TG_OP='DELETE' THEN
        INSERT INTO abonelik_gecmisi(sirket_id,abonelik_no,olay) VALUES(OLD.sirket_id,OLD.abonelik_no,'SILINDI');
        RETURN OLD;
    ELSIF TG_OP='INSERT' THEN tur := 'YENI';
    ELSIF TG_TABLE_NAME='platform_sirket_profili' THEN
        IF NEW.abonelik_durumu IS NOT DISTINCT FROM OLD.abonelik_durumu THEN RETURN NEW; END IF;
        IF NEW.abonelik_durumu='IPTAL' THEN tur := 'IPTAL'; END IF;
    ELSIF NEW.bitis>OLD.bitis AND NEW.baslangic>OLD.bitis THEN tur := 'YENILEME';
    END IF;
    INSERT INTO abonelik_gecmisi(sirket_id,abonelik_no,paket_id,paket_surumu,baslangic,bitis,deneme,donem,yenile,durum,bedel,olay)
    SELECT a.*,tur FROM abonelik_kaynagi a WHERE a.sirket_id=NEW.sirket_id;
    RETURN NEW;
END $$;
CREATE TRIGGER abonelik_izle AFTER INSERT OR UPDATE OF paket_id,baslangic,bitis,hesap OR DELETE ON sirket_yapilandirma
    FOR EACH ROW EXECUTE FUNCTION abonelik_kaydet();
CREATE TRIGGER abonelik_durum_izle AFTER UPDATE OF abonelik_durumu ON platform_sirket_profili
    FOR EACH ROW EXECUTE FUNCTION abonelik_kaydet();
CREATE TRIGGER abonelik_gecmisi_koru BEFORE UPDATE OR DELETE OR TRUNCATE ON abonelik_gecmisi
    FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE TRIGGER paket_fiyat_koru BEFORE UPDATE OR DELETE OR TRUNCATE ON paket_fiyat_gecmisi
    FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();

CREATE FUNCTION abonelik_durumu(kod text, bas date, son date, deneme integer, gun date)
RETURNS text LANGUAGE sql IMMUTABLE AS $$
    SELECT CASE WHEN kod='IPTAL' THEN 'İptal'
        WHEN kod='PASIF' THEN 'Pasif' WHEN kod='ASKIDA' THEN 'Askıya alındı'
        WHEN kod='SURESI_DOLDU' OR son<gun THEN 'Süresi doldu'
        WHEN kod IS NULL THEN NULL WHEN bas>gun THEN 'Planlandı'
        WHEN deneme IS NULL THEN NULL WHEN bas+deneme>gun THEN 'Deneme' ELSE 'Aktif' END
$$;
CREATE FUNCTION abonelik_aylik(bedel numeric,donem text) RETURNS numeric LANGUAGE sql IMMUTABLE AS $$
    SELECT CASE donem WHEN 'Aylık' THEN bedel WHEN 'Yıllık' THEN bedel/12 END
$$;
