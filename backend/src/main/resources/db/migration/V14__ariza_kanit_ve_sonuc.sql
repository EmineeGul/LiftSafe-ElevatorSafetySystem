-- Teknik karar taslaktır, arızanın kapanış durumundan bağımsızdır.
ALTER TABLE ariza_mudahaleleri
    ADD UNIQUE (sirket_id,ariza_id,id),
    ADD COLUMN teknik_sonuc varchar(32) CHECK (teknik_sonuc IN ('COZUMLENDI','EK_MUDAHALE_GEREKLI','COZUMLENEMEDI')),
    ADD COLUMN cozum_aciklamasi text,
    ADD COLUMN gerekce text,
    ADD CONSTRAINT ariza_teknik_gerekce CHECK (teknik_sonuc IS NULL OR
        CASE WHEN teknik_sonuc='COZUMLENDI' THEN coalesce(cozum_aciklamasi,'') ~ '\S'
             ELSE coalesce(gerekce,'') ~ '\S' END);

ALTER TABLE ariza_teknik_islemleri ADD UNIQUE (sirket_id,mudahale_id,id);
ALTER TABLE ariza_teknik_bulgulari ADD UNIQUE (sirket_id,mudahale_id,id);
ALTER TABLE ariza_bildirim_dosyalari
    ADD COLUMN mudahale_id bigint,
    ADD COLUMN islem_id bigint,
    ADD COLUMN bulgu_id bigint,
    ADD COLUMN kategori varchar(32) CHECK (kategori IN ('ONCESI','MUDAHALE','SONRASI','TEST','DIGER')),
    ADD CHECK ((mudahale_id IS NULL) = (kategori IS NULL)),
    ADD CHECK (mudahale_id IS NOT NULL OR (islem_id IS NULL AND bulgu_id IS NULL)),
    ADD FOREIGN KEY (sirket_id,ariza_id,mudahale_id) REFERENCES ariza_mudahaleleri(sirket_id,ariza_id,id),
    ADD FOREIGN KEY (sirket_id,mudahale_id,islem_id) REFERENCES ariza_teknik_islemleri(sirket_id,mudahale_id,id),
    ADD FOREIGN KEY (sirket_id,mudahale_id,bulgu_id) REFERENCES ariza_teknik_bulgulari(sirket_id,mudahale_id,id);
