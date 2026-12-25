CREATE SEQUENCE denetim_numara_sirasi;
ALTER TABLE arizalar ADD UNIQUE (sirket_id, asansor_id, id);

-- V16 kayıtlarına gerçekleşme veya saat bilgisi uydurma.
ALTER TABLE guvenlik_denetimleri
    ADD COLUMN baslik varchar(160),
    ADD COLUMN oncelik varchar(10) CHECK (oncelik IN ('DUSUK','NORMAL','YUKSEK','KRITIK')),
    ADD COLUMN kapsam varchar(2000),
    ADD COLUMN gerekce varchar(2000),
    ADD COLUMN ariza_id bigint,
    ADD COLUMN bakim_id bigint,
    ADD COLUMN planlanan_baslangic time,
    ADD COLUMN planlanan_bitis time,
    ADD COLUMN talimat varchar(2000),
    ADD COLUMN onlemler varchar(2000),
    ADD COLUMN notlar varchar(2000),
    ADD COLUMN planlayan_id bigint,
    ADD FOREIGN KEY (sirket_id,planlayan_id) REFERENCES kullanicilar(sirket_id,id),
    ADD FOREIGN KEY (sirket_id,asansor_id,ariza_id) REFERENCES arizalar(sirket_id,asansor_id,id),
    ADD FOREIGN KEY (sirket_id,asansor_id,bakim_id) REFERENCES bakimlar(sirket_id,asansor_id,id),
    ADD CHECK ((planlanan_baslangic IS NULL AND planlanan_bitis IS NULL) OR
        (planlanan_baslangic IS NOT NULL AND planlanan_bitis IS NOT NULL AND
         planlanan IS NOT NULL AND planlanan_bitis > planlanan_baslangic));
