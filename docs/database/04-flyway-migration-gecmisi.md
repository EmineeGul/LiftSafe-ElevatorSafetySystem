# Flyway migration geçmişi

| Kaynak | Şema değişikliği |
|---|---|
| [V1__kullanici_ve_sirket_tablolari.sql](../../backend/src/main/resources/db/migration/V1__kullanici_ve_sirket_tablolari.sql) | Şirket ve kullanıcılar, rol bağlantıları ve dört başlangıç rolü. |
| [V2__asansor_yonetimi_tablolari.sql](../../backend/src/main/resources/db/migration/V2__asansor_yonetimi_tablolari.sql) | Asansör, fotoğraf ve belge tabloları ile şirket bazlı tekillik. |
| [V3__asansor_islem_gecmisi.sql](../../backend/src/main/resources/db/migration/V3__asansor_islem_gecmisi.sql) | İşlem geçmişi ve tarih, tür, kullanıcı indeksleri. |
| [V4__asansor_duzenleme.sql](../../backend/src/main/resources/db/migration/V4__asansor_duzenleme.sql) | Asansöre surum, guncelleyen_id ve teknisyen_id alanları ile ilişki indeksleri. |
| [V5__asansor_arsivi.sql](../../backend/src/main/resources/db/migration/V5__asansor_arsivi.sql) | PDD-027 · Arşiv bütünlüğü, kullanıcı FK, şirket/tarih ve kullanıcı indeksleri, eklerde RESTRICT ve bağımsız denetim tablosu. |
| [V6__bakim_yonetimi_tablolari.sql](../../backend/src/main/resources/db/migration/V6__bakim_yonetimi_tablolari.sql) | PDD-029 · Bakımlar, işlem geçmişi, şirket anahtarları, indeksler ve koruma tetikleyicileri. |

V1–V6 SQL dosyaları izole PostgreSQL 17.9 üzerinde doğrudan çalıştırıldı.

Uygulama zamanları ve canlı Flyway geçmişi doğrulanmadı.
