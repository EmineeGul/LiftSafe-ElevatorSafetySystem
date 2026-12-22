# PostgreSQL veri modeli

PDD-002, 015, 018 ve 020 ve 027 · Flyway V1–V5 statik incelemesi. Canlı şema doğrulanmadı. Şirket kayıtları ortak tablolarda sirket_id ile ayrılır. Fotoğraf ve belgelerin icerik alanı PostgreSQL BYTEA kullanır. Boyut, octet_length ile karşılaştırılır. V5 ile iki ek tablosunun asansör bağlantıları ON DELETE RESTRICT kullanır. Geçmişin yabancı anahtarında bu seçenek yoktur.

Birincil ve benzersiz anahtarlar ile CHECK koşulları [veri sözlüğünde](03-veri-sozlugu.md) yer alır. Aşağıdakiler ayrıca tanımlanan indekslerdir.

```sql
CREATE UNIQUE INDEX kullanicilar_eposta_benzersiz ON kullanicilar (LOWER(eposta));
CREATE INDEX kullanicilar_sirket_id_idx ON kullanicilar (sirket_id);
CREATE INDEX kullanici_rolleri_rol_id_idx ON kullanici_rolleri (rol_id);
CREATE UNIQUE INDEX asansorler_sirket_kod_uk ON asansorler (sirket_id, lower(kod));
CREATE INDEX asansorler_sirket_kod_idx ON asansorler (sirket_id, kod);
CREATE INDEX asansorler_sirket_konum_idx ON asansorler (sirket_id, il, ilce);
CREATE INDEX asansorler_sirket_bakim_idx ON asansorler (sirket_id, sonraki_bakim);
CREATE INDEX asansorler_olusturan_idx ON asansorler (olusturan_id);
CREATE UNIQUE INDEX asansor_tek_ana_fotograf ON asansor_fotograflari (asansor_id) WHERE ana;
CREATE INDEX asansor_gecmis_tarih_idx ON asansor_islem_gecmisi(asansor_id, islem_tarihi DESC, id DESC);
CREATE INDEX asansor_gecmis_tur_idx ON asansor_islem_gecmisi(asansor_id, islem_turu, islem_tarihi DESC, id DESC);
CREATE INDEX asansor_gecmis_kullanici_idx ON asansor_islem_gecmisi(kullanici_id);
CREATE INDEX asansorler_guncelleyen_idx ON asansorler(guncelleyen_id);
CREATE INDEX asansorler_teknisyen_idx ON asansorler(teknisyen_id);
```

## PDD-029 · V6

DR-05 bakım ve işlem geçmişini aynı şirketin asansörüne ve kullanıcılarına bağlar. Şirketle başlayan indeksler plan tarihi, durum, tür, asansör, personel ve geçmiş erişimini destekler. V6 açık planı asansör satırını kilitleyerek denetler. [Migration kaydı](04-flyway-migration-gecmisi.md)

## PDD-037-E1 · V9

Bakım satırının UPDATE kilidi başlatma ve şablon değişikliğini sıraya alır. V8 tetikleyicisi eski ve yeni durumun PLANLANDI olmasını, başlangıç tarihi ve başlatma geçmişi bulunmamasını denetler. Değerlendirme satırlarını kilitler ve yalnızca boş maddeleri aynı işlemde yeniden oluşturur. [Migration geçmişi](04-flyway-migration-gecmisi.md)
