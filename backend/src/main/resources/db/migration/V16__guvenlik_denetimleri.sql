CREATE TABLE guvenlik_denetimleri (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    asansor_id bigint NOT NULL,
    numara varchar(60) NOT NULL CHECK (btrim(numara) <> ''),
    tur varchar(100) NOT NULL CHECK (btrim(tur) <> ''),
    personel_id bigint,
    planlanan date,
    gerceklesen date,
    durum varchar(24) NOT NULL CHECK (durum IN ('PLANLANDI','DEVAM_EDIYOR','TAMAMLANDI','IPTAL_EDILDI')),
    teknik_sonuc varchar(100) CHECK (btrim(teknik_sonuc) <> ''),
    yeniden_bekliyor boolean NOT NULL DEFAULT false,
    UNIQUE (sirket_id,id),
    UNIQUE (sirket_id,numara),
    FOREIGN KEY (sirket_id,asansor_id) REFERENCES asansorler(sirket_id,id),
    FOREIGN KEY (sirket_id,personel_id) REFERENCES kullanicilar(sirket_id,id),
    CHECK (durum <> 'PLANLANDI' OR planlanan IS NOT NULL),
    CHECK (durum <> 'TAMAMLANDI' OR gerceklesen IS NOT NULL),
    CHECK (teknik_sonuc IS NULL OR durum = 'TAMAMLANDI')
);
CREATE INDEX denetim_asansor_idx ON guvenlik_denetimleri(sirket_id,asansor_id);
CREATE INDEX denetim_plan_idx ON guvenlik_denetimleri(sirket_id,planlanan);

CREATE TABLE denetim_bulgulari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    denetim_id bigint NOT NULL,
    aciklama text NOT NULL CHECK (btrim(aciklama) <> ''),
    kritik boolean NOT NULL,
    kapanis_tarihi date,
    FOREIGN KEY (sirket_id,denetim_id) REFERENCES guvenlik_denetimleri(sirket_id,id)
);
CREATE INDEX denetim_bulgu_idx ON denetim_bulgulari(sirket_id,denetim_id);
