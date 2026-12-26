-- Kullanıcı numarası mevcut kullanicilar.id kimliğidir.
ALTER TABLE kullanicilar
    ADD COLUMN dogum_tarihi date,
    ADD COLUMN calisma_bolgesi varchar(100),
    ADD COLUMN ise_baslama_tarihi date,
    ADD COLUMN aciklama varchar(500);

CREATE TABLE teknik_personel_bilgileri (
    kullanici_id bigint PRIMARY KEY,
    sirket_id bigint NOT NULL,
    uzmanliklar text[] NOT NULL DEFAULT '{}',
    deneyim_yil integer CHECK (deneyim_yil >= 0),
    yeterlilik varchar(160),
    sertifika_no varchar(100),
    sertifika_gecerlilik date,
    FOREIGN KEY (sirket_id, kullanici_id) REFERENCES kullanicilar(sirket_id,id) ON DELETE CASCADE
);
