# PDD-057-C3 · 29.12.2026

[Özgün prompt](../prompts/057-C3-selenium.md) · [Senaryolar 31–40](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-057-c3) · [Çalıştırma](../../README.md)

DenetimKullaniciE2E mevcut E2EDestek ve GirisPage altyapısını kullanır. İki koşuda da yalnız C3 çalıştı. Gerçek Chrome, React/Vite, Spring Boot ve her koşuya özel PostgreSQL 17 kullanıldı. 44 migration uygulandı. Ürün kodu değişmedi.

Kullanıcının kapsam seçimi doğrultusunda tamamlanmış denetimler ve teknik bulgular test verisi olarak hazırlandı. Selenium planı ve kontrol listesi seçimini kaydetti, açık kritik uyarıları ve tamamlanmış sonuç filtresini doğruladı. Bulgu girişi, denetimi tamamlama ve rapor oluşturma arayüzleri mevcut değil. Atama ekranı teknisyenleri kullanıyor.

Şirket yöneticisinin profil düzenleme düğmesi devre dışı olduğundan teknisyen hesabını pasifleştirme sınandı. Merkezi yönetimde şirket ve numara filtresi, son kontenjan, rol değişiminden sonra yeni oturumda kullanıcı yönetimine erişim ve son yöneticinin korunması doğrulandı. Engellenen işlemin kaydı platform_hesap_audit tablosundan denetlendi.

| Koşu | Spring Boot PID | Vite PID | Sonuç |
|---|---|---|---|
| 1 | 33748 | 36324 | 6/10. Alt çubuk üç tıklamayı engelledi. E-posta filtresi beklenen satırı süresinde vermedi. |
| 2 | 15888 | 4032 | 10/10. Öncelik düğmesi ortalandı ve merkezi filtre şirket ile kullanıcı numarası üzerinden sınandı. E-posta araması doğrulanmadı. |

[JUnit XML](../../backend/target/surefire-reports/TEST-com.liftsafe.e2e.DenetimKullaniciE2E.xml) son koşuda sıfır hata, başarısızlık ve atlama gösteriyor. [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html) 655 test içeriyor. Önceki 487 birim, 128 entegrasyon ve 30 Selenium sonucu korundu. Kaynağı olmayan eski Pdd044MigrationTest XML'i toplam dışında.

İki koşunun sunucuları ve geçici PostgreSQL kümeleri kapandı. İzlenen alt süreç, geçici dizin ve Vite komut kilidi kalmadı. 8085 ve 5175 boş.
