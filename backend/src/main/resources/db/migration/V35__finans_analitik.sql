-- V30 numara ve referansları şirket kapsamındadır. Platform kimlikleri ayrıca benzersizdir.
ALTER TABLE sirket_fatura
    ADD COLUMN fatura_id bigint GENERATED ALWAYS AS IDENTITY UNIQUE,
    ADD COLUMN vergi numeric(16,2) CHECK (vergi BETWEEN 0 AND tutar),
    ADD COLUMN vergi_orani numeric(8,4) CHECK (vergi_orani BETWEEN 0 AND 100);
CREATE UNIQUE INDEX finans_fatura_no ON sirket_fatura(sirket_id, btrim(numara));

-- V30 kayıtları kesinleşmiş tahsilattır. Yeni kayıtlar açıkça doğrulanmalıdır.
ALTER TABLE sirket_tahsilat
    ADD COLUMN odeme_id bigint GENERATED ALWAYS AS IDENTITY UNIQUE,
    ADD COLUMN durum varchar(16) NOT NULL DEFAULT 'DOGRULANDI'
        CHECK (durum IN ('BEKLIYOR','DOGRULANDI','BASARISIZ','IPTAL')),
    ADD COLUMN dogrulama timestamptz,
    ADD COLUMN istek uuid;
UPDATE sirket_tahsilat SET dogrulama=zaman;
ALTER TABLE sirket_tahsilat
    ALTER COLUMN durum SET DEFAULT 'BEKLIYOR',
    ADD CONSTRAINT finans_dogrulama CHECK (
        (durum='DOGRULANDI' AND dogrulama IS NOT NULL AND dogrulama>=zaman)
        OR (durum<>'DOGRULANDI' AND dogrulama IS NULL)),
    ADD CONSTRAINT finans_istek UNIQUE (sirket_id,istek);
CREATE UNIQUE INDEX finans_odeme_ref ON sirket_tahsilat(sirket_id,btrim(referans));
CREATE INDEX finans_dogrulanan ON sirket_tahsilat(sirket_id,dogrulama) WHERE durum='DOGRULANDI';

-- Yalnız gerçekleşmiş çıkışlar. Bir ödeme için kısmi iadelerin toplamı tutarı aşamaz.
CREATE TABLE sirket_iade (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    referans varchar(120) NOT NULL CHECK (referans=btrim(referans) AND referans<>''),
    odeme_ref varchar(120) NOT NULL,
    zaman timestamptz NOT NULL,
    tutar numeric(16,2) NOT NULL CHECK (tutar>0 AND tutar<>'NaN'::numeric),
    UNIQUE (sirket_id,referans),
    FOREIGN KEY (sirket_id,odeme_ref) REFERENCES sirket_tahsilat(sirket_id,referans)
);
CREATE INDEX finans_iade_odeme ON sirket_iade(sirket_id,odeme_ref);
ALTER TABLE sirket_tahsilat ADD COLUMN iade_toplam numeric(16,2) NOT NULL DEFAULT 0
    CHECK (iade_toplam BETWEEN 0 AND tutar AND (iade_toplam=0 OR durum='DOGRULANDI'));

CREATE FUNCTION finans_iade_kontrol() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP <> 'INSERT' THEN
        RAISE EXCEPTION 'Gerçekleşmiş iade değiştirilemez';
    END IF;
    UPDATE sirket_tahsilat SET iade_toplam=iade_toplam+NEW.tutar
      WHERE sirket_id=NEW.sirket_id AND referans=NEW.odeme_ref
        AND durum='DOGRULANDI' AND dogrulama<=NEW.zaman AND NEW.zaman<=clock_timestamp()
        AND iade_toplam+NEW.tutar<=tutar;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Geçersiz ödeme, iade zamanı veya iade tutarı';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER finans_iade_kontrol AFTER INSERT OR UPDATE OR DELETE ON sirket_iade
    FOR EACH ROW EXECUTE FUNCTION finans_iade_kontrol();
