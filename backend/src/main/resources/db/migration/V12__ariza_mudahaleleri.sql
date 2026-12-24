CREATE TABLE ariza_mudahaleleri (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    ariza_id bigint NOT NULL,
    kullanici_id bigint NOT NULL,
    teknik_inceleme text,
    teshis text,
    yapilan_islem text,
    sonuc varchar(16) NOT NULL CHECK (sonuc IN ('TASLAK','BASARISIZ','COZULDU')),
    sonuc_notu text,
    kayit_zamani timestamptz NOT NULL DEFAULT clock_timestamp(),
    UNIQUE (sirket_id,id),
    FOREIGN KEY (sirket_id,ariza_id) REFERENCES arizalar(sirket_id,id),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    CHECK (sonuc='TASLAK' OR (nullif(btrim(yapilan_islem),'') IS NOT NULL
        AND nullif(btrim(sonuc_notu),'') IS NOT NULL))
);
CREATE INDEX ariza_mudahale_sirasi ON ariza_mudahaleleri(sirket_id,ariza_id,id);
CREATE UNIQUE INDEX ariza_tek_taslak ON ariza_mudahaleleri(sirket_id,ariza_id) WHERE sonuc='TASLAK';

-- Bulgunun yaşam döngüsü arızanın çözümünden bağımsızdır.
CREATE TABLE ariza_teknik_bulgulari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    mudahale_id bigint NOT NULL,
    aciklama text NOT NULL CHECK (btrim(aciklama)<>''),
    oncelik varchar(16) NOT NULL CHECK (oncelik IN ('DUSUK','NORMAL','YUKSEK','KRITIK')),
    kapanis_zamani timestamptz,
    FOREIGN KEY (sirket_id,mudahale_id) REFERENCES ariza_mudahaleleri(sirket_id,id)
);
CREATE INDEX ariza_bulgu_mudahale ON ariza_teknik_bulgulari(sirket_id,mudahale_id);

CREATE TABLE ariza_mudahale_kontrolleri (
    sirket_id bigint NOT NULL,
    mudahale_id bigint NOT NULL,
    sira integer NOT NULL,
    madde text NOT NULL CHECK (btrim(madde)<>''),
    uygun boolean,
    aciklama text,
    PRIMARY KEY (sirket_id,mudahale_id,sira),
    FOREIGN KEY (sirket_id,mudahale_id) REFERENCES ariza_mudahaleleri(sirket_id,id)
);
