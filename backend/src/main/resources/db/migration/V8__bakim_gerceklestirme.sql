CREATE TABLE bakim_degerlendirmeleri (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    bakim_id bigint NOT NULL,
    kategori_no integer NOT NULL CHECK (kategori_no > 0),
    madde_no integer NOT NULL CHECK (madde_no > 0),
    sonuc varchar(24) NOT NULL DEFAULT 'DEGERLENDIRILMEDI'
        CHECK (sonuc IN ('DEGERLENDIRILMEDI','UYGUN','UYGUN_DEGIL','UYGULANAMAZ')),
    aciklama text,
    kullanici_id bigint NOT NULL,
    islem_tarihi timestamptz NOT NULL DEFAULT now(),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    UNIQUE (sirket_id,bakim_id,kategori_no,madde_no),
    UNIQUE (sirket_id,bakim_id,id),
    FOREIGN KEY (sirket_id,bakim_id) REFERENCES bakimlar(sirket_id,id)
);

CREATE TABLE bakim_bulgulari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    bakim_id bigint NOT NULL,
    madde_id bigint NOT NULL,
    baslik varchar(160) NOT NULL CHECK (btrim(baslik)<>''),
    aciklama text NOT NULL CHECK (btrim(aciklama)<>''),
    oncelik varchar(10) NOT NULL CHECK (oncelik IN ('DUSUK','NORMAL','YUKSEK','KRITIK')),
    kullanici_id bigint NOT NULL,
    islem_tarihi timestamptz NOT NULL DEFAULT now(),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    FOREIGN KEY (sirket_id,bakim_id,madde_id) REFERENCES bakim_degerlendirmeleri(sirket_id,bakim_id,id)
);
CREATE INDEX bakim_bulgu_madde ON bakim_bulgulari(sirket_id,bakim_id,madde_id);

CREATE TABLE bakim_kanitlari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    bakim_id bigint NOT NULL,
    madde_id bigint NOT NULL,
    ad varchar(255) NOT NULL CHECK (btrim(ad)<>''),
    mime varchar(32) NOT NULL CHECK (mime IN ('image/jpeg','image/png','application/pdf')),
    icerik bytea NOT NULL CHECK (octet_length(icerik) BETWEEN 1 AND 10485760),
    kullanici_id bigint NOT NULL,
    islem_tarihi timestamptz NOT NULL DEFAULT now(),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    FOREIGN KEY (sirket_id,bakim_id,madde_id) REFERENCES bakim_degerlendirmeleri(sirket_id,bakim_id,id)
);
CREATE INDEX bakim_kanit_madde ON bakim_kanitlari(sirket_id,bakim_id,madde_id);

CREATE TABLE bakim_taslaklari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    bakim_id bigint NOT NULL,
    genel_aciklama text,
    yapilan_islemler text,
    oneriler text,
    sonuc varchar(40) CHECK (sonuc IN ('SORUN_TESPIT_EDILMEDI','DUZELTICI_ISLEM_GEREKLI','KRITIK_BULGU_TESPIT_EDILDI')),
    kullanici_id bigint NOT NULL,
    islem_tarihi timestamptz NOT NULL DEFAULT now(),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    UNIQUE (sirket_id,bakim_id),
    FOREIGN KEY (sirket_id,bakim_id) REFERENCES bakimlar(sirket_id,id)
);

CREATE FUNCTION bakim_maddesini_dogrula() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP='UPDATE' AND (OLD.sirket_id,OLD.bakim_id,OLD.kategori_no,OLD.madde_no)
        IS DISTINCT FROM (NEW.sirket_id,NEW.bakim_id,NEW.kategori_no,NEW.madde_no) THEN
        RAISE EXCEPTION 'Kontrol maddesi taşınamaz.';
    END IF;
    IF NOT EXISTS (
        SELECT 1 FROM bakimlar b WHERE b.sirket_id=NEW.sirket_id AND b.id=NEW.bakim_id
          AND b.sablon_kopyasi->'kategoriler'->(NEW.kategori_no-1)->'maddeler'->(NEW.madde_no-1) IS NOT NULL
    ) THEN
        RAISE EXCEPTION 'Plan kopyasında kontrol maddesi bulunamadı.' USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER bakim_madde_konumu BEFORE INSERT OR UPDATE OF sirket_id,bakim_id,kategori_no,madde_no
ON bakim_degerlendirmeleri FOR EACH ROW EXECUTE FUNCTION bakim_maddesini_dogrula();

-- Sıra numaraları yalnızca planın değişmez JSON kopyasına aittir.
CREATE FUNCTION bakim_maddelerini_olustur(b bakimlar) RETURNS void LANGUAGE sql AS $$
    INSERT INTO bakim_degerlendirmeleri
        (sirket_id,bakim_id,kategori_no,madde_no,kullanici_id,islem_tarihi)
    SELECT b.sirket_id,b.id,k.no,m.no,b.olusturan_kullanici_id,b.olusturma_tarihi
    FROM jsonb_array_elements(b.sablon_kopyasi->'kategoriler') WITH ORDINALITY k(kategori,no)
    CROSS JOIN LATERAL jsonb_array_elements(k.kategori->'maddeler') WITH ORDINALITY m(madde,no);
$$;

SELECT bakim_maddelerini_olustur(b) FROM bakimlar b WHERE b.sablon_kopyasi IS NOT NULL;

CREATE FUNCTION bakim_kopyasini_koru() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP='INSERT' THEN
        PERFORM bakim_maddelerini_olustur(NEW::bakimlar);
    ELSIF NEW.sablon_kopyasi IS DISTINCT FROM OLD.sablon_kopyasi OR NEW.sablon_id IS DISTINCT FROM OLD.sablon_id THEN
        RAISE EXCEPTION 'Planın kontrol listesi değiştirilemez.';
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER bakim_kopyasi AFTER INSERT OR UPDATE OF sablon_kopyasi,sablon_id
ON bakimlar FOR EACH ROW EXECUTE FUNCTION bakim_kopyasini_koru();
