-- Paket silme API'si yoktur. V29 ve V32 yabancı anahtarları paket geçmişini korur.
CREATE TABLE paket_yonetim_audit (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    paket_id bigint NOT NULL REFERENCES platform_paket(id),
    islem_sahibi bigint NOT NULL REFERENCES kullanicilar(id),
    istek uuid NOT NULL,
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    islem varchar(120) NOT NULL,
    gerekce varchar(500) NOT NULL CHECK (btrim(gerekce)<>''),
    onceki jsonb NOT NULL,
    sonraki jsonb NOT NULL,
    UNIQUE (islem_sahibi,istek)
);
CREATE TRIGGER paket_yonetim_koruma BEFORE UPDATE OR DELETE OR TRUNCATE ON paket_yonetim_audit
    FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();

ALTER TABLE abonelik_degisiklik_talebi
    ADD COLUMN kullanici integer CHECK (kullanici>0),
    ADD COLUMN asansor integer CHECK (asansor>0),
    ADD COLUMN depolama integer CHECK (depolama>0),
    ADD COLUMN bitis date,
    ADD COLUMN onay_sozlesme text,
    ADD COLUMN onay_paket text;
ALTER TABLE abonelik_degisiklik_talebi ADD CONSTRAINT talep_hedef_degerleri CHECK (
    durum='REDDEDILDI' OR ((tur<>'KOTA' OR (kullanici IS NOT NULL AND asansor IS NOT NULL AND depolama IS NOT NULL))
    AND (tur<>'UZATMA' OR bitis IS NOT NULL))
) NOT VALID;

-- Dönem ve yenileme tercihi değişikliklerini de sözleşme geçmişine al.
DROP TRIGGER abonelik_izle ON sirket_yapilandirma;
CREATE TRIGGER abonelik_izle AFTER INSERT OR UPDATE OF paket_id,baslangic,bitis,hesap,ayarlar OR DELETE
    ON sirket_yapilandirma FOR EACH ROW EXECUTE FUNCTION abonelik_kaydet();
