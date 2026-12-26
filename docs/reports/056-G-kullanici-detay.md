# [PDD-056-G](../prompts/056-G-kullanici-detay.md) · A–G doğrulaması · CLOSED

26.12.2026 · [İşlemler](056-F-kullanici-detay.md) · [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-056)

| JUnit | Önce | Son PASS | FAIL / ERROR / SKIP |
|---|---:|---:|---:|
| Birim | 444 | 447 | 0 / 0 / 0 |
| Entegrasyon | 41 | 46 | 0 / 0 / 0 |
| Toplam | 485 | 493 | 0 / 0 / 0 |

İlk koşuda JWT alan sözleşmesi ve arıza test verisindeki güncelleyen kullanıcı kontrolü başarısız oldu. Oturum sürümü imzalı başlığa taşındı. Test verisine güncelleyen ve zaman eklendi. Mevcut beklentiler korundu. Flyway sürüm beklentisi 25 oldu, 24 geçişi de ayrı doğrulandı. Son birleşik Maven koşusu tüm Test ve IT sınıflarını kapsadı.

| JaCoCo 0.8.13 | PDD-055 birleşik | PDD-056 birleşik |
|---|---:|---:|
| Satır | %72,25 | %73,06 |
| Dal | %62,43 | %62,78 |
| Komut | %71,94 | %72,90 |

Yerel rapor `backend/target/site/jacoco/index.html`. Frontend build geçti. Vite 570,80 kB ana paket uyarısı verdi.

## V25

PostgreSQL 17 üzerinde boş kurulum, V24 → V25 ve tekrar migrate kontrolü geçti. Ardından liftsafe_db için pg_dump alındı ve pg_restore --list ile dizin okundu. Yedek `%LOCALAPPDATA%/LiftSafe/Backups/pdd056-v24-ce061b0f-a27d-4d3a-83c4-24f452d861fd.dump` konumunda. Flyway yalnız V25’i uyguladı, 25 sürümü doğruladı. Önceden var olan 31 iş tablosunun satır sayıları ve üç kullanıcı korundu.

## Chrome

Geçici PostgreSQL, gerçek backend ve Vite ile başsız Chrome kullanıldı. Stitch görselindeki navigasyon, kimlik, altı kart, sekmeler ve iki panelin sırası incelendi. 1440 px genişlikte 796/341 px, 390 px genişlikte tek 358 px sütun ölçüldü. İlk incelemede aylık etiketler bölünüyordu. Dikey sütunlarla tekrar doğrulandı. İki genişlikte sekiz sekme açıldı, menü ve grafik sınırları kontrol edildi. Sayfa yatay taşmadı.

Dört görevden biri bekleyen, biri geciken ve ikisi tamamlanandı. Hedefi olan tek tamamlanmış iş zamanındaydı. Tarih ve tür filtreleri, bakım ve arıza detayları, çözüm raporu, denetim satırı, PDF ön izleme ve indirme, not ekleme, bakım planında personel ön seçimi geçti. Pasifleştirme, etkinleştirme, zorunlu değişiklik, sıfırlama, geçmiş kaydı ve ilk girişte 409 ardından yeni parola ile oturum açma geçti. Düzenleme ve rol yönetimi kapsam gereği pasif. Kilit bilgisi mevcut altyapıda izlenmiyor.

Spring Boot 75684 ve 42912, Vite 58144 ve 10300, Chrome 67656 ve 62736 kapandı. Geçici veritabanları ve Chrome profilleri temizlendi. Vite kilidi kalmadı. 8085 ve 5175 başlangıçta ve sonunda boştu.
