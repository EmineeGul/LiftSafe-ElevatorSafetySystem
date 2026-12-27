# PDD-062-H · Abonelik ve Paket Yönetimi · PARTIAL

2026-12-27 · [Özgün prompt](../prompts/062-H-abonelik-dogrulama.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-062-h)

| Grup | Önceki | Yeni | Geçen |
|---|---:|---:|---:|
| Birim | 461 | 3 | 464 |
| Entegrasyon | 69 | 12 | 81 |
| Toplam | 530 | 15 | 545 |

Son koşuda hata, başarısızlık ve atlama yok. İlk koşuda sekiz olumsuz senaryoda API istisnası HTTP yanıtına çevrilmedi. AbonelikController ortak AsansorHataYonetimi kapsamına alındı. V32 fiyat geçmişi nedeniyle eski geri alma testinin izole paket temizliği pasifleştirme olarak değiştirildi. İki grup yeniden çalıştırıldı.

Geçici PostgreSQL üzerinde boş şemaya V1–V34, mevcut sözleşmeli ayrı V31 şemasına V32–V34 uygulandı. Flyway doğrulaması ve ikinci geçişte sıfır migration kontrolü geçti. Aynı sürüme eşzamanlı iki fiyat yazımından biri kabul edildi, diğeri 409 ile reddedildi. İzole küme kapatıldı. Ana veritabanına dokunulmadı.

Birleşik JaCoCo iki oturumda 3258/4188 satır (%77,79), 1760/2727 dal (%64,54) ve %70,81 metot kapsamı ölçtü. Satır kapsamı %76,22'ye göre 1,57 yüzde puanı arttı. Yerel çıktılar backend/target/site altında jacoco/index.html, jacoco/jacoco.xml ve quality-dashboard/index.html dosyalarıdır. Önceki 10 Selenium sonucu ayrı etiketlidir. Kaynağı olmayan eski Pdd044MigrationTest XML'i toplam dışıdır.

Manuel tarayıcı ve Stitch doğrulaması kullanıcıya bırakıldı.
