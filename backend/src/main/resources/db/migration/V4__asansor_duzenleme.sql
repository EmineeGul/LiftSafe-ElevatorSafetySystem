ALTER TABLE asansorler
    ADD COLUMN surum BIGINT NOT NULL DEFAULT 0 CHECK (surum >= 0),
    ADD COLUMN guncelleyen_id BIGINT REFERENCES kullanicilar(id),
    ADD COLUMN teknisyen_id BIGINT REFERENCES kullanicilar(id);

CREATE INDEX asansorler_guncelleyen_idx ON asansorler(guncelleyen_id);
CREATE INDEX asansorler_teknisyen_idx ON asansorler(teknisyen_id);
