# PDD-057-B1 · 26.12.2026

[Özgün prompt](../prompts/057-B1-selenium.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md) · [Çalıştırma](../../README.md)

Chrome, Vite üzerinden gerçek HTTP ile geçici Spring Boot sunucusuna bağlandı. Her çalıştırma kendi PostgreSQL kümesini kullandı. Vite aynı kökenli istekleri yönlendirdiği için farklı kökenler arası CORS doğrulanmadı.

İlk çalıştırmada kullanıcı detay düğmesi ve bakım sonrası yönlendirme için bekleme koşulları hatalıydı. Düzeltmeden sonra GirisE2E 10/10 geçti. Surefire çıktısı `backend/target/surefire-reports/TEST-com.liftsafe.e2e.GirisE2E.xml` dosyasındadır.

Chrome'da 498 → 503 toplam ve 5 → 10 Selenium doğrulandı. Önceki 447 birim ve 46 entegrasyon sonucu korundu. Bu iki grup yeniden çalıştırılmadı. JaCoCo ölçümü önceki oturuma aittir.

Dashboard üretim anındaki XML verisini HTML içine gömer. Maven yalnız XML yazar. Otomatik üretim veya dosya izleyici yoktur. `python backend/quality.py` çalıştırıldıktan sonra açık sayfa yenilenmelidir. Aynı sınıf için yalnızca en yeni XML sayılır. Kaynağı olmayan Pdd044MigrationTest toplam dışındadır.
