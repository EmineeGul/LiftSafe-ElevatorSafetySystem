CREATE TABLE denetim_belgeleri (
    id bigserial PRIMARY KEY,
    sirket_id bigint NOT NULL,
    denetim_id bigint NOT NULL,
    ad varchar(255) NOT NULL,
    mime varchar(32) NOT NULL CHECK (mime IN ('application/pdf','image/jpeg','image/png')),
    icerik bytea NOT NULL CHECK (octet_length(icerik) BETWEEN 1 AND 10485760),
    FOREIGN KEY (sirket_id,denetim_id) REFERENCES guvenlik_denetimleri(sirket_id,id)
);
CREATE INDEX denetim_referans ON denetim_belgeleri(sirket_id,denetim_id);
