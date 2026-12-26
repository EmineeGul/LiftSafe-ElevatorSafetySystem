ALTER TABLE kullanicilar
    DROP CONSTRAINT profil_fotografi_gecerli,
    ADD CONSTRAINT profil_fotografi_gecerli CHECK (
        (profil_fotografi IS NULL AND profil_mime IS NULL) OR
        (profil_fotografi IS NOT NULL AND profil_mime IS NOT NULL AND
         profil_mime IN ('image/jpeg','image/png') AND octet_length(profil_fotografi) BETWEEN 1 AND 5242880)),
    ADD COLUMN kayit_istegi uuid,
    ADD COLUMN kaydeden_id bigint,
    ADD CHECK (kayit_istegi IS NULL OR (sirket_id IS NOT NULL AND kaydeden_id IS NOT NULL)),
    ADD UNIQUE (sirket_id,kaydeden_id,kayit_istegi);

CREATE TABLE teknik_yeterlilik_belgeleri (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    kullanici_id bigint NOT NULL REFERENCES teknik_personel_bilgileri(kullanici_id) ON DELETE CASCADE,
    tur varchar(32) NOT NULL CHECK (tur IN ('YETERLILIK','SERTIFIKA','DIPLOMA')),
    gecerlilik date,
    ad varchar(255) NOT NULL,
    mime varchar(32) NOT NULL CHECK (mime IN ('image/jpeg','image/png','application/pdf')),
    icerik bytea NOT NULL CHECK (octet_length(icerik) BETWEEN 1 AND 5242880),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id) ON DELETE CASCADE
);
