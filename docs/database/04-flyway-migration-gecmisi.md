# Flyway migration geçmişi

| Kaynak | Şema değişikliği |
|---|---|
| [V1__kullanici_ve_sirket_tablolari.sql](../../backend/src/main/resources/db/migration/V1__kullanici_ve_sirket_tablolari.sql) | Şirket ve kullanıcılar, rol bağlantıları ve dört başlangıç rolü. |
| [V2__asansor_yonetimi_tablolari.sql](../../backend/src/main/resources/db/migration/V2__asansor_yonetimi_tablolari.sql) | Asansör, fotoğraf ve belge tabloları ile şirket bazlı tekillik. |
| [V3__asansor_islem_gecmisi.sql](../../backend/src/main/resources/db/migration/V3__asansor_islem_gecmisi.sql) | İşlem geçmişi ve tarih, tür, kullanıcı indeksleri. |
| [V4__asansor_duzenleme.sql](../../backend/src/main/resources/db/migration/V4__asansor_duzenleme.sql) | Asansöre surum, guncelleyen_id ve teknisyen_id alanları ile ilişki indeksleri. |

Uygulama zamanları ve canlı Flyway geçmişi doğrulanmadı.
