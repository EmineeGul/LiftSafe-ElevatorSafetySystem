# Kimlik doğrulama

Hesap bilgilerini doğrular, JWT üretir ve güncel oturum bilgisini sağlar.

| Alan | Karşılık |
|---|---|
| Frontend | GirisSayfasi, GirisFormu, OturumDogrulamaSayfasi, KimlikDogrulamaServisi.js |
| Backend | KimlikDogrulamaController, KimlikDogrulamaServisi, KullaniciServisi, GuvenlikYapilandirmasi |
| [Veri modeli](../../database/02-erd.md) | kullanicilar → sirketler ve kullanici_rolleri → roller |
| Yetki | Aktif hesap, geçerli rol ve varsa aktif şirket gerekir. |
| [Promptlar](../../prompts/README.md) | PDD-005, PDD-006, PDD-008, PDD-009, PDD-013 |
| [Testler](../../testing/02-unit-test-envanteri.md) | GuvenlikYapilandirmasiTest, KimlikDogrulamaServisiTest, KullaniciServisiTest |
| Sınırlama | Parola sıfırlama endpointi saptanmadı. |

## API

POST /api/auth/giris açık, GET /api/auth/oturum kimlik doğrulamalıdır.
