CREATE TABLE platform_ayarlari (
    id smallint PRIMARY KEY DEFAULT 1 CHECK (id=1),
    surum bigint NOT NULL DEFAULT 1 CHECK (surum>0),
    ad varchar(60) NOT NULL DEFAULT 'LiftSafe' CHECK (length(trim(ad))>=2),
    bolge text NOT NULL DEFAULT 'Europe/Istanbul' CHECK (bolge IN ('Europe/Istanbul','UTC')),
    tarih text NOT NULL DEFAULT 'GG.AA.YYYY' CHECK (tarih IN ('GG.AA.YYYY','YYYY-AA-GG')),
    saat text NOT NULL DEFAULT '24' CHECK (saat IN ('12','24')),
    sirket_aktif boolean NOT NULL DEFAULT true,
    kullanici_siniri integer NOT NULL DEFAULT 0 CHECK (kullanici_siniri BETWEEN 0 AND 1000000),
    asansor_siniri integer NOT NULL DEFAULT 0 CHECK (asansor_siniri BETWEEN 0 AND 1000000),
    minimum integer NOT NULL DEFAULT 12 CHECK (minimum BETWEEN 12 AND 20),
    jwt integer CHECK (jwt BETWEEN 5 AND 120),
    deneme integer NOT NULL DEFAULT 0 CHECK (deneme=0 OR deneme BETWEEN 3 AND 10),
    kilit integer NOT NULL DEFAULT 0,
    CHECK ((deneme=0 AND kilit=0) OR (deneme>0 AND kilit BETWEEN 1 AND 60)),
    ilk_giris boolean NOT NULL DEFAULT false,
    rol text NOT NULL DEFAULT 'SECIM' CHECK (rol IN ('SECIM','TEKNISYEN','DENETCI')),
    tek_rol boolean NOT NULL DEFAULT false,
    guncelleme timestamptz
);
INSERT INTO platform_ayarlari DEFAULT VALUES;

CREATE TABLE platform_ayar_audit (
    surum bigint PRIMARY KEY,
    yonetici bigint NOT NULL,
    zaman timestamptz NOT NULL,
    gerekce text NOT NULL CHECK (gerekce IN ('Platform düzenlemesi','Güvenlik iyileştirmesi','Operasyon gereksinimi','Uyumluluk')),
    eski jsonb NOT NULL,
    yeni jsonb NOT NULL
);

CREATE TABLE platform_giris_sayaci (
    kullanici_id bigint NOT NULL REFERENCES kullanicilar(id) ON DELETE CASCADE,
    kapsam text NOT NULL CHECK (kapsam IN ('GIRIS','AYAR')),
    adet integer NOT NULL DEFAULT 0 CHECK (adet>=0),
    bitis timestamptz,
    PRIMARY KEY (kullanici_id,kapsam)
);

-- Yalnızca yeni kullanıcıların belirtilmeyen tercihleri için.
CREATE FUNCTION platform_tercihi() RETURNS platform_ayarlari
LANGUAGE sql STABLE AS $$ SELECT * FROM platform_ayarlari WHERE id=1 $$;

ALTER TABLE kullanicilar
    ALTER COLUMN saat_dilimi SET DEFAULT ((platform_tercihi()).bolge),
    ALTER COLUMN tarih_bicimi SET DEFAULT ((platform_tercihi()).tarih),
    ALTER COLUMN saat_bicimi SET DEFAULT ((platform_tercihi()).saat);