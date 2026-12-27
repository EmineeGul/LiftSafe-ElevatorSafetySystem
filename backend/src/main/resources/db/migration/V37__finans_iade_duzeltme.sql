ALTER TABLE sirket_fatura ADD UNIQUE (sirket_id,fatura_id);

CREATE TABLE finans_fatura_iptal (
    sirket_id bigint NOT NULL,
    fatura_id bigint NOT NULL,
    yerine bigint UNIQUE,
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (sirket_id,fatura_id),
    FOREIGN KEY (sirket_id,fatura_id) REFERENCES sirket_fatura(sirket_id,fatura_id),
    FOREIGN KEY (sirket_id,yerine) REFERENCES sirket_fatura(sirket_id,fatura_id),
    CHECK (fatura_id<>yerine)
);
CREATE TRIGGER finans_iptal_koru BEFORE UPDATE OR DELETE OR TRUNCATE ON finans_fatura_iptal
    FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE FUNCTION finans_iptal_kontrol() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE belge sirket_fatura%ROWTYPE;
BEGIN
    IF TG_TABLE_NAME='finans_fatura_iptal' THEN
        SELECT * INTO STRICT belge FROM sirket_fatura
            WHERE sirket_id=NEW.sirket_id AND fatura_id=NEW.fatura_id FOR UPDATE;
        IF EXISTS (SELECT 1 FROM sirket_tahsilat WHERE sirket_id=belge.sirket_id
            AND fatura_no=belge.numara AND durum IN ('BEKLIYOR','DOGRULANDI')) THEN
            RAISE EXCEPTION 'Ödeme bağlı' USING ERRCODE='23514';
        END IF;
    ELSIF NEW.durum IN ('BEKLIYOR','DOGRULANDI') THEN
        SELECT * INTO STRICT belge FROM sirket_fatura
            WHERE sirket_id=NEW.sirket_id AND numara=NEW.fatura_no FOR UPDATE;
        IF EXISTS (SELECT 1 FROM finans_fatura_iptal WHERE sirket_id=belge.sirket_id
            AND fatura_id=belge.fatura_id) THEN
            RAISE EXCEPTION 'İptal edilmiş fatura' USING ERRCODE='23514';
        END IF;
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER finans_iptal_kontrol BEFORE INSERT ON finans_fatura_iptal
    FOR EACH ROW EXECUTE FUNCTION finans_iptal_kontrol();
CREATE TRIGGER finans_iptal_odeme BEFORE INSERT OR UPDATE OF durum ON sirket_tahsilat
    FOR EACH ROW EXECUTE FUNCTION finans_iptal_kontrol();
CREATE VIEW finans_fatura_gecmisi AS
    SELECT f.*, (i.zaman AT TIME ZONE 'Europe/Istanbul')::date iptal, i.yerine
    FROM sirket_fatura f LEFT JOIN finans_fatura_iptal i USING(sirket_id,fatura_id);

CREATE TABLE finans_iade_talebi (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    odeme_id bigint NOT NULL,
    tutar numeric(16,2) NOT NULL CHECK (tutar>0 AND tutar<>'NaN'::numeric),
    durum varchar(20) NOT NULL DEFAULT 'TALEP' CHECK (durum IN ('TALEP','ONAY','ISLEM','RET','TAMAM')),
    zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
    guncelleme timestamptz NOT NULL DEFAULT clock_timestamp(),
    iade_ref varchar(120),
    UNIQUE(sirket_id,iade_ref),
    FOREIGN KEY(sirket_id,odeme_id) REFERENCES sirket_tahsilat(sirket_id,odeme_id),
    FOREIGN KEY(sirket_id,iade_ref) REFERENCES sirket_iade(sirket_id,referans),
    CHECK ((durum='TAMAM')=(iade_ref IS NOT NULL))
);
CREATE UNIQUE INDEX finans_tek_acik_iade ON finans_iade_talebi(sirket_id,odeme_id)
    WHERE durum IN ('TALEP','ONAY','ISLEM');
CREATE TRIGGER finans_talep_koru BEFORE DELETE OR TRUNCATE ON finans_iade_talebi
    FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();

CREATE FUNCTION finans_talep_kontrol() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE odeme sirket_tahsilat%ROWTYPE;
BEGIN
    SELECT * INTO STRICT odeme FROM sirket_tahsilat
        WHERE sirket_id=NEW.sirket_id AND odeme_id=NEW.odeme_id FOR UPDATE;
    IF TG_OP='INSERT' THEN
        IF NEW.durum<>'TALEP' THEN RAISE EXCEPTION 'Talep gerekli'; END IF;
    ELSIF (OLD.id,OLD.sirket_id,OLD.odeme_id,OLD.tutar,OLD.zaman) IS DISTINCT FROM
          (NEW.id,NEW.sirket_id,NEW.odeme_id,NEW.tutar,NEW.zaman)
        OR NOT ((OLD.durum='TALEP' AND NEW.durum IN ('ONAY','RET')) OR
                (OLD.durum='ONAY' AND NEW.durum IN ('ISLEM','RET')) OR
                (OLD.durum='ISLEM' AND NEW.durum IN ('TAMAM','RET'))) THEN
        RAISE EXCEPTION 'Geçersiz iade geçişi';
    END IF;
    IF odeme.durum<>'DOGRULANDI' OR odeme.dogrulama>clock_timestamp()
       OR (NEW.durum IN ('TALEP','ONAY','ISLEM') AND NEW.tutar>odeme.tutar-odeme.iade_toplam)
       OR (NEW.durum='TAMAM' AND NOT EXISTS (
           SELECT 1 FROM sirket_iade i WHERE i.sirket_id=NEW.sirket_id AND i.referans=NEW.iade_ref
             AND i.odeme_ref=odeme.referans AND i.tutar=NEW.tutar AND i.zaman>=NEW.zaman)) THEN
        RAISE EXCEPTION 'İade tutarı veya gerçekleşme kaydı geçersiz' USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER finans_talep_kontrol BEFORE INSERT OR UPDATE ON finans_iade_talebi
    FOR EACH ROW EXECUTE FUNCTION finans_talep_kontrol();
