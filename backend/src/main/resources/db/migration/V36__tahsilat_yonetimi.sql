ALTER TABLE sirket_tahsilat
    DROP CONSTRAINT sirket_tahsilat_durum_check,
    ADD CONSTRAINT sirket_tahsilat_durum_check
        CHECK (durum IN ('BEKLIYOR','DOGRULANDI','BASARISIZ','IPTAL','REDDEDILDI')),
    ADD CONSTRAINT finans_odeme_sirket UNIQUE (sirket_id,odeme_id);

CREATE TABLE finans_dekont (
    sirket_id bigint NOT NULL,
    odeme_id bigint NOT NULL,
    ad varchar(255) NOT NULL,
    mime varchar(40) NOT NULL CHECK (mime IN ('application/pdf','image/png','image/jpeg')),
    icerik bytea NOT NULL CHECK (octet_length(icerik) BETWEEN 1 AND 10485760),
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (sirket_id,odeme_id),
    FOREIGN KEY (sirket_id,odeme_id) REFERENCES sirket_tahsilat(sirket_id,odeme_id)
);
CREATE TRIGGER finans_dekont_koru BEFORE UPDATE OR DELETE OR TRUNCATE ON finans_dekont
    FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();

-- Kesinleşmiş tahsilatın kimliği ve tutarı sabittir. V35 iade_toplam güncellemesi serbesttir.
CREATE FUNCTION finans_odeme_koru() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE bedel numeric;
BEGIN
    IF TG_OP='DELETE' THEN
        RAISE EXCEPTION 'Ödeme silinemez';
    END IF;
    IF TG_OP='UPDATE' THEN
        IF (NEW.sirket_id,NEW.odeme_id,NEW.referans,NEW.fatura_no,NEW.zaman,NEW.tutar,NEW.yontem,NEW.istek)
          IS DISTINCT FROM (OLD.sirket_id,OLD.odeme_id,OLD.referans,OLD.fatura_no,OLD.zaman,OLD.tutar,OLD.yontem,OLD.istek)
          OR (OLD.durum<>'BEKLIYOR' AND (NEW.durum,NEW.dogrulama) IS DISTINCT FROM (OLD.durum,OLD.dogrulama))
        THEN RAISE EXCEPTION 'Geçersiz ödeme değişikliği'; END IF;
        IF NEW.durum=OLD.durum THEN RETURN NEW; END IF;
    END IF;
    IF NEW.durum='DOGRULANDI' THEN
        SELECT tutar INTO STRICT bedel FROM sirket_fatura
            WHERE sirket_id=NEW.sirket_id AND numara=NEW.fatura_no FOR UPDATE;
        IF NEW.tutar+(SELECT coalesce(sum(tutar),0) FROM sirket_tahsilat
            WHERE sirket_id=NEW.sirket_id AND fatura_no=NEW.fatura_no AND durum='DOGRULANDI')>bedel
        THEN RAISE EXCEPTION 'Fatura tutarı aşılamaz' USING ERRCODE='23514'; END IF;
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER finans_odeme_koru BEFORE INSERT OR UPDATE OR DELETE ON sirket_tahsilat
    FOR EACH ROW EXECUTE FUNCTION finans_odeme_koru();
CREATE TRIGGER finans_fatura_koru BEFORE UPDATE OR DELETE OR TRUNCATE ON sirket_fatura
    FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
