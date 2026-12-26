ALTER TABLE kullanicilar
    ADD COLUMN telefon varchar(32),
    ADD COLUMN unvan varchar(100),
    ADD COLUMN departman varchar(100),
    ADD COLUMN profil_fotografi bytea,
    ADD COLUMN profil_mime varchar(20),
    ADD CONSTRAINT profil_fotografi_gecerli CHECK (
        (profil_fotografi IS NULL AND profil_mime IS NULL) OR
        (profil_fotografi IS NOT NULL AND profil_mime IS NOT NULL
         AND profil_mime IN ('image/jpeg', 'image/png')
         AND octet_length(profil_fotografi) BETWEEN 1 AND 2097152)
    );
