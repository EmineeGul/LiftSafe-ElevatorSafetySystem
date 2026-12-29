# PDD-057-C2 · 29.12.2026

[Özgün prompt](../prompts/057-C2-selenium.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-057-c2) · [Çalıştırma](../../README.md)

BakimArizaE2E beş bakım ve beş arıza senaryosu içerir. GirisE2E içindeki 20 test korundu. İki sınıf E2EDestek ve GirisPage kullanır. Özel talimat ve kritik arıza onayı, önceki standart oluşturma senaryolarını tamamlar. Her test ayrı Chrome oturumu, koşula bağlı bekleme ve PostgreSQL sorgusu kullanır.

Üç koşuda da yalnız C2 çalıştı. Chrome 159, React/Vite ve Spring Boot üzerinden geçici PostgreSQL 17 kümesine bağlandı. Son kümede 44 migration uygulandı.

| Koşu | Spring Boot PID | Vite PID | Sonuç |
|---|---:|---:|---|
| 1 | 23560 | 13128 | 6/10. Sabit alt çubuk üç tıklamayı engelledi. Sayfa yenilenince detay başlığı bulunamadı. |
| 2 | 18808 | 33016 | 10/10. Tıklama öncesi öğe ortalandı. Geçmiş doğrudan detay sekmesinden açıldı. |
| 3 | 10280 | 31672 | 10/10. Farklı asansörlerde aynı teknisyen, geçmiş tablosu, inceleme ve teknik karar ayrıca doğrulandı. |

Sayfa yenileme sonrası oturum davranışı kapsam dışında kaldı. [Son JUnit XML](../../backend/target/surefire-reports/TEST-com.liftsafe.e2e.BakimArizaE2E.xml) hata, başarısızlık ve atlama içermiyor. [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html) önceki 487 birim, 128 entegrasyon, 20 Selenium ve yeni 10 Selenium sonucuyla 645 test gösteriyor. Kaynağı olmayan eski Pdd044MigrationTest XML'i toplam dışında kaldı.

Tüm sunucular kapandı. İzlenen alt süreç, geçici küme ve Vite komut kilidi kalmadı. 8085 ve 5175 boş.
