ALTER TABLE kullanicilar
    ADD COLUMN dil text NOT NULL DEFAULT 'tr' CHECK (dil = 'tr'),
    ADD COLUMN saat_dilimi text NOT NULL DEFAULT 'Europe/Istanbul' CHECK (saat_dilimi IN ('Europe/Istanbul','UTC')),
    ADD COLUMN tarih_bicimi text NOT NULL DEFAULT 'GG.AA.YYYY' CHECK (tarih_bicimi IN ('GG.AA.YYYY','YYYY-AA-GG')),
    ADD COLUMN saat_bicimi text NOT NULL DEFAULT '24' CHECK (saat_bicimi IN ('12','24')),
    ADD COLUMN acilis text NOT NULL DEFAULT 'ana-sayfa' CHECK (acilis IN ('ana-sayfa','asansorler','ayarlar')),
    ADD COLUMN boyut int NOT NULL DEFAULT 10 CHECK (boyut IN (5,10,20,50)),
    ADD COLUMN yaklasan_bakim boolean NOT NULL DEFAULT true,
    ADD COLUMN geciken_bakim boolean NOT NULL DEFAULT true,
    ADD COLUMN yeni_ariza boolean NOT NULL DEFAULT true,
    ADD COLUMN kritik_ariza boolean NOT NULL DEFAULT true CHECK (kritik_ariza),
    ADD COLUMN denetim boolean NOT NULL DEFAULT true,
    ADD COLUMN kritik_bulgu boolean NOT NULL DEFAULT true CHECK (kritik_bulgu),
    ADD COLUMN uygunluk boolean NOT NULL DEFAULT true,
    ADD COLUMN sistem boolean NOT NULL DEFAULT false;

CREATE TABLE hesap_hareketleri (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kullanici_id bigint NOT NULL REFERENCES kullanicilar(id) ON DELETE CASCADE,
    sirket_id bigint REFERENCES sirketler(id),
    islem text NOT NULL,
    zaman timestamptz NOT NULL DEFAULT clock_timestamp()
);
CREATE INDEX hesap_hareket_sirasi ON hesap_hareketleri(kullanici_id,sirket_id,zaman DESC,id DESC);

INSERT INTO hesap_hareketleri(kullanici_id,sirket_id,islem,zaman)
SELECT id,sirket_id,'Başarılı giriş',son_basarili_giris FROM kullanicilar WHERE son_basarili_giris IS NOT NULL
UNION ALL
SELECT id,sirket_id,'Parola değiştirildi',son_parola_degisimi FROM kullanicilar WHERE son_parola_degisimi IS NOT NULL;

CREATE FUNCTION hesap_hareketi_kaydet() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO hesap_hareketleri(kullanici_id,sirket_id,islem)
    SELECT NEW.id, NEW.sirket_id, etiket FROM (VALUES
        ('Başarılı giriş', NEW.son_basarili_giris IS DISTINCT FROM OLD.son_basarili_giris),
        ('Parola değiştirildi', NEW.son_parola_degisimi IS DISTINCT FROM OLD.son_parola_degisimi),
        (CASE WHEN NEW.profil_fotografi IS NULL THEN 'Fotoğraf kaldırıldı' ELSE 'Fotoğraf güncellendi' END,
            NEW.profil_fotografi IS DISTINCT FROM OLD.profil_fotografi),
        ('Profil güncellendi', (NEW.ad,NEW.soyad,NEW.eposta,NEW.telefon,NEW.unvan,NEW.departman)
            IS DISTINCT FROM (OLD.ad,OLD.soyad,OLD.eposta,OLD.telefon,OLD.unvan,OLD.departman)),
        ('Kullanıcı tercihleri güncellendi', (NEW.saat_dilimi,NEW.tarih_bicimi,NEW.saat_bicimi,NEW.acilis,NEW.boyut)
            IS DISTINCT FROM (OLD.saat_dilimi,OLD.tarih_bicimi,OLD.saat_bicimi,OLD.acilis,OLD.boyut)),
        ('Bildirim tercihleri güncellendi', (NEW.yaklasan_bakim,NEW.geciken_bakim,NEW.yeni_ariza,NEW.denetim,NEW.uygunluk,NEW.sistem)
            IS DISTINCT FROM (OLD.yaklasan_bakim,OLD.geciken_bakim,OLD.yeni_ariza,OLD.denetim,OLD.uygunluk,OLD.sistem))
    ) AS olay(etiket,degisti) WHERE degisti;
    RETURN NEW;
END;
$$;
CREATE TRIGGER hesap_hareketi AFTER UPDATE ON kullanicilar
    FOR EACH ROW EXECUTE FUNCTION hesap_hareketi_kaydet();
