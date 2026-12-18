ALTER TABLE asansorler ADD UNIQUE (sirket_id,id);
ALTER TABLE kullanicilar ADD UNIQUE (sirket_id,id);
CREATE TABLE bakimlar (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL REFERENCES sirketler(id),
    asansor_id bigint NOT NULL,
    bakim_numarasi varchar(60) NOT NULL CHECK (btrim(bakim_numarasi) <> ''),
    bakim_turu varchar(32) NOT NULL CHECK (bakim_turu IN ('PERIYODIK','ONLEYICI','DUZELTICI','ARIZA_SONRASI')),
    bakim_durumu varchar(20) NOT NULL CHECK (bakim_durumu IN ('PLANLANDI','DEVAM_EDIYOR','TAMAMLANDI','IPTAL_EDILDI')),
    oncelik varchar(10) NOT NULL CHECK (oncelik IN ('DUSUK','NORMAL','YUKSEK','KRITIK')),
    planlanan_tarih date NOT NULL,
    baslama_tarihi date,
    tamamlanma_tarihi date,
    sorumlu_personel_id bigint,
    bakim_sonucu varchar(40) CHECK (bakim_sonucu IN ('SORUN_TESPIT_EDILMEDI','DUZELTICI_ISLEM_GEREKLI','KRITIK_BULGU_TESPIT_EDILDI')),
    aciklama text,
    iptal_nedeni text,
    iptal_tarihi date,
    olusturan_kullanici_id bigint NOT NULL,
    olusturma_tarihi timestamptz NOT NULL DEFAULT now(),
    guncelleyen_kullanici_id bigint,
    guncelleme_tarihi timestamptz,
    version bigint NOT NULL DEFAULT 0,
    UNIQUE (sirket_id,id),
    UNIQUE (sirket_id,bakim_numarasi),
    FOREIGN KEY (sirket_id,asansor_id) REFERENCES asansorler(sirket_id,id),
    FOREIGN KEY (sirket_id,sorumlu_personel_id) REFERENCES kullanicilar(sirket_id,id),
    FOREIGN KEY (sirket_id,olusturan_kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    FOREIGN KEY (sirket_id,guncelleyen_kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    CHECK ((bakim_durumu='TAMAMLANDI') = (tamamlanma_tarihi IS NOT NULL)),
    CHECK ((bakim_durumu='TAMAMLANDI') = (bakim_sonucu IS NOT NULL)),
    CHECK ((bakim_durumu='IPTAL_EDILDI') = (iptal_tarihi IS NOT NULL)),
    CHECK (bakim_durumu='IPTAL_EDILDI' OR (bakim_durumu='PLANLANDI') = (baslama_tarihi IS NULL)),
    CHECK (tamamlanma_tarihi >= baslama_tarihi AND iptal_tarihi >= baslama_tarihi)
);
CREATE INDEX bakim_tarih ON bakimlar(sirket_id,planlanan_tarih,id);
CREATE INDEX bakim_durum ON bakimlar(sirket_id,bakim_durumu,planlanan_tarih);
CREATE INDEX bakim_asansor ON bakimlar(sirket_id,asansor_id);
CREATE INDEX bakim_personel ON bakimlar(sirket_id,sorumlu_personel_id);
CREATE INDEX bakim_tur ON bakimlar(sirket_id,bakim_turu);

CREATE TABLE bakim_islem_gecmisi (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    bakim_id bigint NOT NULL,
    islem_turu varchar(80) NOT NULL,
    kullanici_id bigint NOT NULL,
    onceki_durum varchar(20),
    yeni_durum varchar(20),
    aciklama text,
    islem_tarihi timestamptz NOT NULL DEFAULT now(),
    FOREIGN KEY (sirket_id,bakim_id) REFERENCES bakimlar(sirket_id,id),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id)
);
CREATE INDEX bakim_gecmisi ON bakim_islem_gecmisi(sirket_id,bakim_id,islem_tarihi);

CREATE FUNCTION bakim_gecmisini_koru() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Bakım işlem geçmişi değiştirilemez.';
END;
$$;
CREATE TRIGGER bakim_gecmisi_koruma BEFORE UPDATE OR DELETE OR TRUNCATE ON bakim_islem_gecmisi
FOR EACH STATEMENT EXECUTE FUNCTION bakim_gecmisini_koru();

CREATE FUNCTION bakim_planini_dogrula() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.bakim_durumu IN ('PLANLANDI','DEVAM_EDIYOR') THEN
        PERFORM 1 FROM asansorler WHERE id=NEW.asansor_id AND sirket_id=NEW.sirket_id
            AND (kayit_durumu='AKTIF' OR (NEW.bakim_durumu='DEVAM_EDIYOR' AND kayit_durumu='PASIF')) FOR UPDATE;
        IF NOT FOUND THEN RAISE EXCEPTION 'Asansör bakım planına uygun değil.'; END IF;
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER bakim_plani BEFORE INSERT OR UPDATE OF asansor_id,sirket_id,bakim_durumu,planlanan_tarih
ON bakimlar FOR EACH ROW EXECUTE FUNCTION bakim_planini_dogrula();
