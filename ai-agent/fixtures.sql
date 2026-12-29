CREATE EXTENSION pgcrypto;
INSERT INTO sirketler(ad,vergi_no) VALUES ('Alpha','1'),('Beta','2');
INSERT INTO kullanicilar(sirket_id,ad,soyad,eposta,parola,parola_degistirilmeli)
SELECT s,n,'Test',n||'@example.org',crypt(:'pw',gen_salt('bf',10)),false
FROM (VALUES (1,'a'),(2,'b'),(1,'t'),(2,'u')) v(s,n) ORDER BY n;
INSERT INTO kullanici_rolleri
SELECT k.id,r.id FROM kullanicilar k JOIN roller r
ON r.ad=CASE WHEN k.id<3 THEN 'SIRKET_ADMIN' ELSE 'TEKNISYEN' END;
INSERT INTO asansorler(sirket_id,olusturan_id,istek_id,kod,ad,marka,model,bina,adres)
SELECT id,id,gen_random_uuid(),ad,ad,ad,ad,ad,ad FROM sirketler ORDER BY id;
INSERT INTO bakimlar(sirket_id,asansor_id,bakim_numarasi,bakim_turu,bakim_durumu,oncelik,
planlanan_tarih,sorumlu_personel_id,olusturan_kullanici_id,istek_id,bakim_basligi,
planlanan_baslangic_saati,tahmini_bitis_saati,tahmini_sure_dakika,sablon_id,sablon_kopyasi)
SELECT c.id,c.id,'BK-'||c.id,s.tur,'PLANLANDI','NORMAL',current_date,c.id+2,c.id,
gen_random_uuid(),'Bakim','10:00','11:00',60,s.id,to_jsonb(s)
FROM sirketler c CROSS JOIN bakim_sablonlari s WHERE s.id=1;
SELECT count(*) FROM bakimlar;
