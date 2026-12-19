-- Ortak uygulama örnekleri. Saha kullanımı öncesi teknik uzman incelemesi gerekir.
CREATE TABLE bakim_sablonlari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ad varchar(120) NOT NULL,
    surum integer NOT NULL CHECK (surum > 0),
    tur varchar(32) NOT NULL CHECK (tur IN ('PERIYODIK','ONLEYICI','DUZELTICI','ARIZA_SONRASI')),
    asansor_turu varchar(30) CHECK (asansor_turu IN ('Elektrikli','Hidrolik','Diğer')),
    kategoriler jsonb NOT NULL CHECK (jsonb_typeof(kategoriler)='array' AND jsonb_array_length(kategoriler)>0),
    ortak boolean NOT NULL DEFAULT false,
    UNIQUE(ad,surum)
);

INSERT INTO bakim_sablonlari(ad,surum,tur,asansor_turu,ortak,kategoriler)
SELECT ad,1,tur,tip,true,
    '[{"ad":"Kabin ve Kapı Sistemleri","maddeler":["Kabin içi durum","Kapı hareketi"]},
      {"ad":"Elektrik ve Kontrol Sistemleri","maddeler":["Kumanda panosu","Gösterge ve çağrı düğmeleri"]},
      {"ad":"Mekanik Bileşenler","maddeler":["Kılavuz raylar","Bağlantı elemanları"]},
      {"ad":"Tahrik ve Fren Sistemleri","maddeler":["Tahrik sistemi","Durdurma sistemi"]},
      {"ad":"Kuyu ve Makine Dairesi","maddeler":["Kuyu aydınlatması","Erişim alanları"]},
      {"ad":"Acil Durum Sistemleri","maddeler":["Alarm","Acil haberleşme"]}]'::jsonb ||
    jsonb_build_array(jsonb_build_object('ad','Genel Teknik Kontroller','maddeler',jsonb_build_array(konu,'Bakım kayıtları')))
FROM (VALUES
    ('Standart Periyodik Bakım','PERIYODIK',NULL,'Periyodik kontrol kapsamı'),
    ('Elektrikli Asansör Bakımı','PERIYODIK','Elektrikli','Motor ve sürücü'),
    ('Hidrolik Asansör Bakımı','PERIYODIK','Hidrolik','Hidrolik güç ünitesi'),
    ('Önleyici Bakım','ONLEYICI',NULL,'Aşınma belirtileri'),
    ('Düzeltici Bakım','DUZELTICI',NULL,'Bildirilen uygunsuzluk'),
    ('Arıza Sonrası Teknik Kontrol','ARIZA_SONRASI',NULL,'Arıza ve etkilenen bileşenler')
) AS kaynak(ad,tur,tip,konu);

CREATE SEQUENCE bakim_numara_sirasi;
-- Önceki kayıtların bilinmeyen alanları boş kalır. Yeni kayıtlar tam plan gerektirir.
ALTER TABLE bakimlar
    ADD COLUMN istek_id uuid,
    ADD COLUMN bakim_basligi varchar(160),
    ADD COLUMN planlanan_baslangic_saati time,
    ADD COLUMN tahmini_bitis_saati time,
    ADD COLUMN tahmini_sure_dakika integer,
    ADD COLUMN ozel_talimatlar varchar(1000),
    ADD COLUMN sablon_id bigint REFERENCES bakim_sablonlari(id),
    ADD COLUMN sablon_kopyasi jsonb,
    ADD UNIQUE(sirket_id,istek_id),
    ADD CONSTRAINT bakim_plan_butunlugu CHECK (
        (istek_id IS NULL AND num_nonnulls(bakim_basligi,planlanan_baslangic_saati,tahmini_bitis_saati,
            tahmini_sure_dakika,ozel_talimatlar,sablon_id,sablon_kopyasi)=0)
        OR (istek_id IS NOT NULL AND num_nonnulls(bakim_basligi,planlanan_baslangic_saati,tahmini_bitis_saati,
            tahmini_sure_dakika,sablon_id,sablon_kopyasi,sorumlu_personel_id)=7
            AND btrim(bakim_basligi)<>'' AND tahmini_sure_dakika>0
            AND extract(second from planlanan_baslangic_saati)=0 AND extract(second from tahmini_bitis_saati)=0
            AND tahmini_bitis_saati < time '24:00'
            AND tahmini_bitis_saati-planlanan_baslangic_saati=tahmini_sure_dakika * interval '1 minute'
            AND jsonb_typeof(sablon_kopyasi)='object'))
;
CREATE FUNCTION plan_kimligi_gerekli() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.istek_id IS NULL THEN RAISE EXCEPTION 'Plan kimliği zorunludur.'; END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER yeni_plan BEFORE INSERT ON bakimlar FOR EACH ROW EXECUTE FUNCTION plan_kimligi_gerekli();
CREATE INDEX bakim_acik_gun ON bakimlar(sirket_id,planlanan_tarih,asansor_id,sorumlu_personel_id)
    WHERE bakim_durumu IN ('PLANLANDI','DEVAM_EDIYOR');

CREATE TABLE bakim_belgeleri (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    bakim_id bigint NOT NULL,
    kategori varchar(40) NOT NULL CHECK (kategori IN ('OncekiRapor','TeknikTalimat','ArizaFotografi','GuvenlikBulgusu','Diger')),
    ad varchar(255) NOT NULL CHECK (btrim(ad)<>''),
    mime varchar(32) NOT NULL CHECK (mime IN ('image/jpeg','image/png','application/pdf')),
    icerik bytea NOT NULL CHECK (octet_length(icerik) BETWEEN 1 AND 10485760),
    FOREIGN KEY(sirket_id,bakim_id) REFERENCES bakimlar(sirket_id,id)
);
CREATE INDEX bakim_referans ON bakim_belgeleri(sirket_id,bakim_id);
