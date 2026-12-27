ALTER TABLE platform_sirket_profili
    ADD COLUMN kisa_ad varchar(100),
    ADD COLUMN sirket_turu varchar(40),
    ADD COLUMN mersis varchar(16),
    ADD COLUMN vergi_dairesi varchar(120),
    ADD COLUMN ticaret_sicil varchar(80),
    ADD COLUMN kurulus date,
    ADD COLUMN ilce varchar(80),
    ADD COLUMN mahalle varchar(120),
    ADD COLUMN posta_kodu varchar(5),
    ADD COLUMN web varchar(500),
    ADD COLUMN kep varchar(254),
    ADD COLUMN sektor varchar(80),
    ADD COLUMN hizmet_bolgesi varchar(255),
    ADD COLUMN tse varchar(100),
    ADD COLUMN yetki_belgesi varchar(100),
    ADD COLUMN teknik_personel integer CHECK (teknik_personel >= 0),
    ADD COLUMN mevcut_asansor integer CHECK (mevcut_asansor >= 0);

CREATE UNIQUE INDEX profil_mersis_tek ON platform_sirket_profili(mersis) WHERE mersis IS NOT NULL;

CREATE TABLE sirket_olusturma_audit (
    sirket_id bigint PRIMARY KEY REFERENCES sirketler(id),
    yonetici_id bigint NOT NULL REFERENCES kullanicilar(id),
    islem_sahibi bigint NOT NULL REFERENCES kullanicilar(id),
    zaman timestamptz NOT NULL DEFAULT clock_timestamp()
);
CREATE TRIGGER sirket_olusturma_audit_koruma BEFORE UPDATE OR DELETE OR TRUNCATE
    ON sirket_olusturma_audit FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
