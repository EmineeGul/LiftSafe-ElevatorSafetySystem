ALTER TABLE ariza_mudahaleleri
    ADD COLUMN olasi_neden text,
    ADD COLUMN dogrulanan_neden text;

ALTER TABLE ariza_teknik_bulgulari ADD COLUMN tespit_zamani timestamptz;
UPDATE ariza_teknik_bulgulari b SET tespit_zamani=m.kayit_zamani
FROM ariza_mudahaleleri m WHERE m.sirket_id=b.sirket_id AND m.id=b.mudahale_id;
ALTER TABLE ariza_teknik_bulgulari ALTER COLUMN tespit_zamani SET NOT NULL,
    ALTER COLUMN tespit_zamani SET DEFAULT clock_timestamp();

-- Bir müdahale taslağı birden çok saha işlemi içerebilir.
CREATE TABLE ariza_teknik_islemleri (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    mudahale_id bigint NOT NULL,
    islem_zamani timestamptz NOT NULL,
    aciklama text NOT NULL CHECK (btrim(aciklama)<>''),
    sonuc_notu text NOT NULL CHECK (btrim(sonuc_notu)<>''),
    FOREIGN KEY (sirket_id,mudahale_id) REFERENCES ariza_mudahaleleri(sirket_id,id)
);
CREATE INDEX ariza_teknik_islem_sirasi ON ariza_teknik_islemleri(sirket_id,mudahale_id,islem_zamani);
