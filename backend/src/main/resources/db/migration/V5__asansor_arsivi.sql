ALTER TABLE asansorler
    DROP CONSTRAINT asansorler_kayit_durumu_check,
    ALTER COLUMN kayit_durumu TYPE varchar(16),
    ADD COLUMN onceki_durum varchar(8) CHECK (onceki_durum IN ('AKTIF','PASIF')),
    ADD COLUMN arsiv_tarihi timestamptz,
    ADD COLUMN arsivleyen_id bigint REFERENCES kullanicilar(id),
    ADD COLUMN arsiv_nedeni varchar(32) CHECK (arsiv_nedeni IN ('SOZLESME','DEVIR','GECICI','HIZMET_DISI','DIGER')),
    ADD COLUMN arsiv_aciklamasi varchar(1000),
    ADD COLUMN silme_tarihi timestamptz,
    ADD CONSTRAINT arsiv_tutarliligi CHECK (
        (kayit_durumu IN ('AKTIF','PASIF') AND num_nonnulls(onceki_durum, arsiv_tarihi,
            arsivleyen_id, arsiv_nedeni, arsiv_aciklamasi, silme_tarihi) = 0)
        OR (kayit_durumu = 'ARSIVLENMIS' AND onceki_durum IS NOT NULL AND arsiv_tarihi IS NOT NULL
            AND arsivleyen_id IS NOT NULL AND arsiv_nedeni IS NOT NULL AND silme_tarihi IS NOT NULL
            AND silme_tarihi >= arsiv_tarihi
            AND (arsiv_nedeni <> 'DIGER' OR btrim(coalesce(arsiv_aciklamasi,'')) <> ''))
    );

CREATE INDEX arsiv_sirket_tarih_idx ON asansorler(sirket_id, arsiv_tarihi DESC, id) WHERE arsiv_tarihi IS NOT NULL;
CREATE INDEX arsiv_sirket_sure_idx ON asansorler(sirket_id, silme_tarihi) WHERE silme_tarihi IS NOT NULL;
CREATE INDEX arsivleyen_idx ON asansorler(arsivleyen_id);

-- Denetim kaydı asansör silinse de korunur.
CREATE TABLE asansor_silme_denetimi (
    asansor_id bigint PRIMARY KEY,
    sirket_id bigint NOT NULL,
    kullanici_id bigint NOT NULL,
    silindi timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE asansor_fotograflari
    DROP CONSTRAINT asansor_fotograflari_asansor_id_fkey,
    ADD FOREIGN KEY (asansor_id) REFERENCES asansorler(id) ON DELETE RESTRICT;

ALTER TABLE asansor_belgeleri
    DROP CONSTRAINT asansor_belgeleri_asansor_id_fkey,
    ADD FOREIGN KEY (asansor_id) REFERENCES asansorler(id) ON DELETE RESTRICT;
