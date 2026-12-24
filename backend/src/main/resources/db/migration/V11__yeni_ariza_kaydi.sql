ALTER TABLE bakimlar ADD UNIQUE (sirket_id, asansor_id, id);

ALTER TABLE arizalar
    DROP CONSTRAINT arizalar_ariza_turu_check,
    ADD CONSTRAINT arizalar_ariza_turu_check CHECK (ariza_turu IN (
        'KAPI_VE_KABIN_SISTEMLERI', 'ELEKTRIK_VE_KONTROL_SISTEMLERI',
        'MEKANIK_SISTEMLER', 'TAHRIK_VE_FREN_SISTEMLERI', 'ACIL_DURUM_SISTEMLERI',
        'KUYU_VE_MAKINE_DAIRESI', 'DIGER')),
    ADD COLUMN tespit_zamani timestamptz,
    ADD COLUMN teknik_gozlemler text CHECK (teknik_gozlemler ~ '\S'),
    ADD COLUMN belirtiler text CHECK (belirtiler ~ '\S'),
    ADD COLUMN hata_kodu varchar(100) CHECK (hata_kodu ~ '\S'),
    ADD COLUMN oncelik_gerekcesi text CHECK (oncelik_gerekcesi ~ '\S'),
    ADD COLUMN bildirilen_calisma_durumu varchar(32) CHECK (bildirilen_calisma_durumu IN ('CALISIYOR','CALISMIYOR','KISITLI_CALISIYOR')),
    ADD COLUMN bildirilen_guvenlik_riski varchar(32) CHECK (bildirilen_guvenlik_riski IN ('RISK_BILDIRILDI','RISK_BILDIRILMEDI')),
    ADD COLUMN kabinde_mahsur_kalan_var boolean,
    ADD COLUMN yaralanma_bildirildi boolean,
    ADD COLUMN asansor_devre_disi_birakildi boolean,
    ADD COLUMN guvenlik_onlemleri_alindi boolean,
    ADD COLUMN ek_guvenlik_bildirimi text CHECK (ek_guvenlik_bildirimi ~ '\S'),
    ADD COLUMN bildiren_ad_soyad varchar(160) CHECK (bildiren_ad_soyad ~ '\S'),
    ADD COLUMN bildiren_telefon varchar(40) CHECK (bildiren_telefon ~ '\S'),
    ADD COLUMN bildiren_eposta varchar(254) CHECK (bildiren_eposta ~ '\S'),
    ADD COLUMN bildirim_kanali varchar(80) CHECK (bildirim_kanali ~ '\S'),
    ADD COLUMN planlanan_mudahale_zamani timestamptz,
    ADD COLUMN tahmini_sure_dakika integer CHECK (tahmini_sure_dakika > 0),
    ADD COLUMN ek_teknik_talimatlar text CHECK (ek_teknik_talimatlar ~ '\S'),
    ADD COLUMN bakim_id bigint,
    ADD FOREIGN KEY (sirket_id, asansor_id, bakim_id) REFERENCES bakimlar(sirket_id, asansor_id, id);

CREATE INDEX ariza_bakim ON arizalar(sirket_id, bakim_id) WHERE bakim_id IS NOT NULL;

CREATE TABLE ariza_bildirim_dosyalari (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sirket_id bigint NOT NULL,
    ariza_id bigint NOT NULL,
    dosya_turu varchar(32) NOT NULL CHECK (dosya_turu IN ('FOTOGRAF','BELGE')),
    dosya_adi varchar(255) NOT NULL CHECK (dosya_adi ~ '\S'),
    depolama_anahtari varchar(512) NOT NULL UNIQUE CHECK (depolama_anahtari ~ '\S'),
    mime_turu varchar(127) NOT NULL CHECK (mime_turu ~ '\S'),
    boyut_bayt bigint NOT NULL CHECK (boyut_bayt > 0),
    yukleyen_kullanici_id bigint NOT NULL,
    yukleme_zamani timestamptz NOT NULL DEFAULT now(),
    FOREIGN KEY (sirket_id, ariza_id) REFERENCES arizalar(sirket_id, id),
    FOREIGN KEY (sirket_id, yukleyen_kullanici_id) REFERENCES kullanicilar(sirket_id, id)
);

CREATE INDEX ariza_bildirim_dosya ON ariza_bildirim_dosyalari(sirket_id, ariza_id, id);
