CREATE TABLE arizalar (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL REFERENCES sirketler(id),
    asansor_id bigint NOT NULL,
    ariza_numarasi varchar(60) NOT NULL UNIQUE CHECK (ariza_numarasi ~ '\S' AND ariza_numarasi=btrim(ariza_numarasi)),
    baslik varchar(255) NOT NULL CHECK (baslik ~ '\S'),
    aciklama text NOT NULL CHECK (aciklama ~ '\S'),
    ariza_turu varchar(40) NOT NULL CHECK (ariza_turu IN ('KAPI_VE_KABIN_SISTEMLERI','ELEKTRIK_VE_KONTROL_SISTEMLERI','MEKANIK_SISTEMLER','TAHRIK_VE_FREN_SISTEMLERI','ACIL_DURUM_SISTEMLERI','DIGER')),
    bildirim_kaynagi varchar(80) NOT NULL CHECK (bildirim_kaynagi ~ '\S'),
    oncelik varchar(10) NOT NULL CHECK (oncelik IN ('DUSUK','NORMAL','YUKSEK','KRITIK')),
    durum varchar(24) NOT NULL DEFAULT 'MUDAHALE_BEKLIYOR' CHECK (durum IN ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR','COZUMLENDI','IPTAL_EDILDI')),
    sorumlu_personel_id bigint,
    bildirim_zamani timestamptz NOT NULL DEFAULT now(),
    mudahale_baslangici timestamptz,
    cozum_zamani timestamptz,
    cozum_aciklamasi text CHECK (cozum_aciklamasi ~ '\S'),
    iptal_gerekcesi text CHECK (iptal_gerekcesi ~ '\S'),
    olusturan_kullanici_id bigint NOT NULL,
    guncelleyen_kullanici_id bigint,
    olusturma_tarihi timestamptz NOT NULL DEFAULT now(),
    guncelleme_tarihi timestamptz,
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    UNIQUE (sirket_id,id),
    FOREIGN KEY (sirket_id,asansor_id) REFERENCES asansorler(sirket_id,id),
    FOREIGN KEY (sirket_id,sorumlu_personel_id) REFERENCES kullanicilar(sirket_id,id),
    FOREIGN KEY (sirket_id,olusturan_kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    FOREIGN KEY (sirket_id,guncelleyen_kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    CHECK ((guncelleyen_kullanici_id IS NULL) = (guncelleme_tarihi IS NULL)),
    CHECK (guncelleme_tarihi >= olusturma_tarihi),
    CHECK (mudahale_baslangici >= bildirim_zamani AND cozum_zamani >= mudahale_baslangici),
    CHECK (durum='IPTAL_EDILDI' OR (durum='MUDAHALE_BEKLIYOR') = (mudahale_baslangici IS NULL)),
    CHECK ((durum='COZUMLENDI') = (cozum_zamani IS NOT NULL)),
    CHECK ((durum='COZUMLENDI') = (cozum_aciklamasi IS NOT NULL)),
    CHECK ((durum='IPTAL_EDILDI') = (iptal_gerekcesi IS NOT NULL))
);

CREATE INDEX ariza_tarih ON arizalar(sirket_id,bildirim_zamani,id);
CREATE INDEX ariza_durum ON arizalar(sirket_id,durum,bildirim_zamani,id);
CREATE INDEX ariza_asansor ON arizalar(sirket_id,asansor_id,bildirim_zamani);
CREATE INDEX ariza_personel ON arizalar(sirket_id,sorumlu_personel_id,durum);
CREATE INDEX ariza_tur ON arizalar(sirket_id,ariza_turu);
CREATE INDEX ariza_oncelik ON arizalar(sirket_id,oncelik,durum);
CREATE INDEX ariza_cozum ON arizalar(sirket_id,cozum_zamani) WHERE cozum_zamani IS NOT NULL;

CREATE TABLE ariza_islem_gecmisi (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    ariza_id bigint NOT NULL,
    kullanici_id bigint NOT NULL,
    islem_turu varchar(32) NOT NULL CHECK (islem_turu IN ('OLUSTURMA','DURUM_DEGISIKLIGI','PERSONEL_DEGISIKLIGI','GUNCELLEME')),
    onceki_durum varchar(24) CHECK (onceki_durum IN ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR','COZUMLENDI','IPTAL_EDILDI')),
    yeni_durum varchar(24) NOT NULL CHECK (yeni_durum IN ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR','COZUMLENDI','IPTAL_EDILDI')),
    onceki_personel_id bigint,
    yeni_personel_id bigint,
    aciklama text,
    islem_tarihi timestamptz NOT NULL DEFAULT clock_timestamp(),
    FOREIGN KEY (sirket_id,ariza_id) REFERENCES arizalar(sirket_id,id),
    FOREIGN KEY (sirket_id,kullanici_id) REFERENCES kullanicilar(sirket_id,id),
    FOREIGN KEY (sirket_id,onceki_personel_id) REFERENCES kullanicilar(sirket_id,id),
    FOREIGN KEY (sirket_id,yeni_personel_id) REFERENCES kullanicilar(sirket_id,id)
);
CREATE INDEX ariza_gecmisi ON ariza_islem_gecmisi(sirket_id,ariza_id,islem_tarihi,id);

CREATE FUNCTION ariza_islemini_kaydet() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.sorumlu_personel_id IS NOT NULL AND
       (TG_OP='INSERT' OR NEW.sorumlu_personel_id IS DISTINCT FROM OLD.sorumlu_personel_id) THEN
        PERFORM 1 FROM kullanici_rolleri kr JOIN roller r ON r.id=kr.rol_id
        WHERE kr.kullanici_id=NEW.sorumlu_personel_id AND r.ad='TEKNISYEN' FOR SHARE;
        IF NOT FOUND THEN RAISE EXCEPTION 'Sorumlu personel teknisyen olmalıdır.'; END IF;
    END IF;
    IF TG_OP='UPDATE' AND NEW.guncelleyen_kullanici_id IS NULL THEN
        RAISE EXCEPTION 'Güncelleyen kullanıcı gereklidir.';
    END IF;
    INSERT INTO ariza_islem_gecmisi
        (sirket_id,ariza_id,kullanici_id,islem_turu,onceki_durum,yeni_durum,onceki_personel_id,yeni_personel_id,aciklama)
    VALUES (NEW.sirket_id,NEW.id,
        CASE WHEN TG_OP='INSERT' THEN NEW.olusturan_kullanici_id ELSE NEW.guncelleyen_kullanici_id END,
        CASE WHEN TG_OP='INSERT' THEN 'OLUSTURMA'
             WHEN OLD.durum<>NEW.durum THEN 'DURUM_DEGISIKLIGI'
             WHEN OLD.sorumlu_personel_id IS DISTINCT FROM NEW.sorumlu_personel_id THEN 'PERSONEL_DEGISIKLIGI'
             ELSE 'GUNCELLEME' END,
        OLD.durum,NEW.durum,OLD.sorumlu_personel_id,NEW.sorumlu_personel_id,
        COALESCE(NEW.cozum_aciklamasi,NEW.iptal_gerekcesi,NEW.aciklama));
    RETURN NEW;
END;
$$;
CREATE TRIGGER ariza_kaydet AFTER INSERT OR UPDATE ON arizalar
FOR EACH ROW EXECUTE FUNCTION ariza_islemini_kaydet();

CREATE FUNCTION ariza_kayitlarini_koru() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Arıza kayıtları silinemez ve işlem geçmişi değiştirilemez.';
END;
$$;
CREATE TRIGGER ariza_koruma BEFORE DELETE OR TRUNCATE ON arizalar
FOR EACH STATEMENT EXECUTE FUNCTION ariza_kayitlarini_koru();
CREATE TRIGGER ariza_gecmisi_koruma BEFORE UPDATE OR DELETE OR TRUNCATE ON ariza_islem_gecmisi
FOR EACH STATEMENT EXECUTE FUNCTION ariza_kayitlarini_koru();