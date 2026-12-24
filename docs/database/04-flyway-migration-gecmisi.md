# Flyway migration geçmişi

| Kaynak | Şema değişikliği |
|---|---|
| [V1__kullanici_ve_sirket_tablolari.sql](../../backend/src/main/resources/db/migration/V1__kullanici_ve_sirket_tablolari.sql) | Şirket ve kullanıcılar, rol bağlantıları ve dört başlangıç rolü. |
| [V2__asansor_yonetimi_tablolari.sql](../../backend/src/main/resources/db/migration/V2__asansor_yonetimi_tablolari.sql) | Asansör, fotoğraf ve belge tabloları ile şirket bazlı tekillik. |
| [V3__asansor_islem_gecmisi.sql](../../backend/src/main/resources/db/migration/V3__asansor_islem_gecmisi.sql) | İşlem geçmişi ve tarih, tür, kullanıcı indeksleri. |
| [V4__asansor_duzenleme.sql](../../backend/src/main/resources/db/migration/V4__asansor_duzenleme.sql) | Asansöre surum, guncelleyen_id ve teknisyen_id alanları ile ilişki indeksleri. |
| [V5__asansor_arsivi.sql](../../backend/src/main/resources/db/migration/V5__asansor_arsivi.sql) | PDD-027 · Arşiv bütünlüğü, kullanıcı FK, şirket/tarih ve kullanıcı indeksleri, eklerde RESTRICT ve bağımsız denetim tablosu. |
| [V6__bakim_yonetimi_tablolari.sql](../../backend/src/main/resources/db/migration/V6__bakim_yonetimi_tablolari.sql) | PDD-029 · Bakımlar, işlem geçmişi, şirket anahtarları, indeksler ve koruma tetikleyicileri. |
| [V7__yeni_bakim_planlama_altyapisi.sql](../../backend/src/main/resources/db/migration/V7__yeni_bakim_planlama_altyapisi.sql) | PDD-031 · Saat, süre, istek kimliği, şablonlar, kopya, numara sırası ve bakım belgeleri. |

V1–V6 SQL dosyaları izole PostgreSQL 17.9 üzerinde doğrudan çalıştırıldı.

PDD-031 sırasında izole PostgreSQL 17.9 üzerinde Flyway ile boş şemaya V1–V7 ve yapay kayıt içeren ayrı V6 şemasına V7 başarıyla uygulandı. Canlı veritabanında işlem yapılmadı.

## V8__bakim_gerceklestirme.sql

[PDD-035-B/C](../reports/035-BC-veritabani-ve-bakim-baslatma-raporu.md) kapsamında dört tablo ve plan kopyasını koruyan tetikleyiciler eklendi. V1–V8 doğrudan izole PostgreSQL 17 üzerinde doğrulandı.

## V9__bakim_sablonu_korumasi.sql

[V9__bakim_sablonu_korumasi.sql](../../backend/src/main/resources/db/migration/V9__bakim_sablonu_korumasi.sql) ile bakim_kopyasini_koru() güncellendi. V1–V9 izole PostgreSQL 17.9 üzerinde psql ile doğrulandı. [PDD-037-E1 raporu](../reports/037-E1-bakim-sablonu-migration-raporu.md)

## V10__ariza_yonetimi_tablolari.sql

[V10](../../backend/src/main/resources/db/migration/V10__ariza_yonetimi_tablolari.sql) arizalar ve ariza_islem_gecmisi tablolarını ekledi. V6 bileşik anahtarlarını kullanır. İzole PostgreSQL 17 üzerinde Flyway V1–V10 uygulama ve doğrulama başarılı. [PDD-039-B raporu](../reports/039-B-ariza-veritabani-altyapisi-raporu.md)

## V11__yeni_ariza_kaydi.sql

[V11](../../backend/src/main/resources/db/migration/V11__yeni_ariza_kaydi.sql) arıza bildirim alanlarını, Kuyu ve Makine Dairesi kategorisini, bakım ilişkisini ve bildirim dosyalarını ekledi. İzole PostgreSQL 17 üzerinde Flyway V1–V11 uygulama ve doğrulama başarılı. [PDD-041-D raporu](../reports/041-D-yeni-ariza-kaydi-veritabani-raporu.md)
