# PDD-057-C4 · 29.12.2026

[Özgün prompt](../prompts/057-C4-selenium.md) · [Senaryolar 41–50](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-057-c4) · [Çalıştırma](../../README.md)

PlatformE2E mevcut E2EDestek altyapısını kullanır. PlatformPage, GirisPage sınıfını genişletir. Chrome, React/Vite ve Spring Boot üzerinden gerçek HTTP istekleri gönderdi. Her koşuda yeni PostgreSQL 17 kümesine 44 migration uygulandı. Testler ekran koşullarını explicit wait ile bekledi ve kalıcı kayıtları JDBC ile doğruladı. Ürün kodu değişmedi.

| Koşu | Spring Boot PID | Vite PID | Sonuç |
|---|---|---|---|
| 1 | 18312 | 2540 | 10/10 |
| 2 | 27912 | 26440 | 10/10. Merkezi Audit Log filtresinin başka şirkete ait kaydı dışladığı da doğrulandı. |

Yalnız C4 çalıştı. Ödeme testi bekleyen kaydın tüm borcu ayırdığı durumda mükerrer tahsilatın bakiye kontrolüyle engellenmesini sınar. Referans benzersizliğini ayrı olarak sınamaz. Güvenlik testi geçersiz parola politikasının reddini doğrular.

[JUnit XML](../../backend/target/surefire-reports/TEST-com.liftsafe.e2e.PlatformE2E.xml) son koşuda 10 test, 0 hata, 0 başarısızlık ve 0 atlama gösteriyor. [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html) toplamı 665 oldu. Önceki 487 birim, 128 entegrasyon ve 40 Selenium sonucu korundu. Kaynağı bulunmayan eski Pdd044MigrationTest XML'i toplam dışında kaldı.

İki koşunun sunucuları ve geçici PostgreSQL kümeleri kapandı. İzlenen alt süreç, geçici küme dizini ve Vite komut kilidi kalmadı. 8085 ve 5175 boş.
