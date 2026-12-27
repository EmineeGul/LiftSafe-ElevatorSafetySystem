-- Yalnız platform yönetimi. Not içeriği şirket hesap hareketlerine kopyalanmaz.
CREATE TABLE sirket_yonetim_audit (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL REFERENCES sirketler(id),
    islem_sahibi bigint NOT NULL REFERENCES kullanicilar(id),
    istek uuid NOT NULL,
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    islem varchar(120) NOT NULL CHECK (btrim(islem)<>''),
    gerekce varchar(500) NOT NULL CHECK (btrim(gerekce)<>''),
    dahili_not varchar(2000) CHECK (btrim(dahili_not)<>''),
    onceki jsonb,
    sonraki jsonb,
    UNIQUE (sirket_id,islem_sahibi,istek)
);
CREATE INDEX sirket_yonetim_audit_sira ON sirket_yonetim_audit(sirket_id,id DESC);
CREATE INDEX sirket_guvenlik_hareketleri ON hesap_hareketleri(sirket_id,islem,zaman DESC)
    WHERE islem IN ('Başarılı giriş','Başarısız giriş','Parola değiştirildi');
CREATE TRIGGER sirket_yonetim_audit_koruma BEFORE UPDATE OR DELETE OR TRUNCATE
    ON sirket_yonetim_audit FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
