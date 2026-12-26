# PDD-055-F · Yeni Kullanıcı Ekle · CLOSED

26.12.2026 · [İstek](../prompts/055-F-dogrulama.md) · [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-055)

| JUnit | PDD-054 | F başlangıcı | Son PASS | FAIL / ERROR / SKIP |
|---|---:|---:|---:|---:|
| Birim | 435 | 435 | 444 | 0 / 0 / 0 |
| Entegrasyon | 32 | 34 | 41 | 0 / 0 / 0 |

D/E aşamasındaki iki ek entegrasyon testi korundu. İlk çalışmada eski parola 401 yerine 409 döndürdü. Native parola güncellemesi ardından JPA bağlamı temizlenerek bayat kullanıcı kaydının tekrar okunması önlendi. Eski parola reddi ve yeni parola ile giriş doğrulandı. Dört eşzamanlı isteğin ikisi aynı anahtarı kullandı. Üç ayrı adres ve tekrar için aynı kullanıcı döndü.

| JaCoCo 0.8.13 | İlk birim | Son birim | Birim + entegrasyon |
|---|---:|---:|---:|
| Satır | %59,25 | %60,52 | %72,25 (2317/3207) |
| Dal | %55,36 | %57,23 | %62,43 (1200/1922) |
| Komut | %59,46 | %61,03 | %71,94 (17836/24794) |

Yerel rapor `backend/target/site/jacoco/index.html`. Son birim koşusunun JaCoCo verisine izole entegrasyon oturumu eklendi.

## Veritabanı

Geçici PostgreSQL 17 üzerinde boş şema ve mevcut fotoğrafı koruyan V22 → V24 geçişi geçti. Ardından geliştirme DB’si liftsafe_db için pg_dump yedeği alındı ve pg_restore --list ile dizini okundu. Flyway V23 ve V24’ü tek işlemde uyguladı ve 24 migration doğrulandı. Önceden var olan 29 iş tablosunun satır sayıları ve üç kullanıcı korundu. Yedek yerel kullanıcı profilinde `%LOCALAPPDATA%/LiftSafe/Backups/pdd055-v22-a45a2322-0f8e-46d1-9866-7975f9d4c9c4.dump` konumunda tutuldu.

## Chrome

Gerçek Spring Boot, Vite ve ayrı geçici PostgreSQL ile başsız Chrome kullanıldı. Stitch referansındaki bölüm sırası, kartlar, rol seçimi, yetki tablosu ve özet paneli görsel olarak incelendi. 1440 px genişlikte 796/341 px sütunlar, 390 px genişlikte 343 px tek sütun görüldü. Sayfa yatay taşmadı. Mobil yetki tablosu kendi içinde kayıyor.

Emine Gül ve Yazılım için eg.yazilim@gmail.com ile eg.yazilim2@gmail.com üretildi. Kullanıcı numaraları 3 ve 5 oldu. Eksik alan ve eşleşmeyen parola gönderimi engellendi. Fotoğraf ve belge ekleme, kaldırma, sürükle-bırak, sertifika tarihi, açıklama, bildirim tercihi, listeye dönüş ve veritabanına yazma doğrulandı. Pasif hesap 401 aldı. Aktif teknisyen ilk parola değişikliğinin ardından giriş yaptı. Yönetim menüsü gizlendi. İkinci şirket bu hesapları görmedi.

İlk tarayıcı denemesinde kontrol betiğindeki DOM serileştirmesi düzeltildi. Spring Boot 11776 ve 51508, Vite 74780 ve 69868 kapatıldı. İlk denemenin eski Vite kilidi süreç kaydıyla eşleştirilerek kaldırıldı. Geçici kümeler ve Chrome profilleri temizlendi. Son kontrolde 8085 ve 5175 boştu. Geliştirme PostgreSQL sürecine müdahale edilmedi.
