# PDD-075-F4 · 31.12.2026 · Hedefli regresyon PASS

[İstek](../prompts/075-F4-selenium.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-075-f4) · [F3](075-F3-jenkins.md)

## #67 incelemesi

48 oturumda SYSTEM önbelleğindeki Chrome ve ChromeDriver 159.0.8154.112 kullanıldı. kritikAriza ve planGecmisi kurulurken otomatik keşif googlechromelabs.github.io isteğinde başarısız oldu. Sürücü mevcutken Selenium Manager ağ bağımlılığı NoSuchDriverException üretti. personelCakismasi testinde plan içindeki centeredClick sırasında Chrome bağlantıyı kapattı ve oturum silindi. Kapanmayı tetikleyen olay kayıtlardan belirlenemedi. İncelenen zaman aralığında Chrome uygulama hata olayı bulunmadı.

## Değişiklik ve kanıt

[Başlatıcı](../../backend/integration.ps1) izole DB öncesinde portları ve yerel sürücü sürümünü denetler. Chrome 159.0.8154.113 ile ChromeDriver 159.0.8154.112 aynı derleme ailesinde. Geçici SYSTEM görevi aynı SHA-256 değerine sahip sürücüyü --version ile çalıştırdı ve Chrome derlemesini doğruladı. Görev kaldırıldı.

Her test ayrı geçici profil ve yerel servis kullanır. İkili dosyalar açıkça seçilir. DevTools bağlantısı pipe üzerinden yapılır. JUnit temizliğinde quit hata verse bile servis finally içinde durdurulur. Test gövdeleri, süreler, assertion ve güvenlik kontrolleri korundu.

Üç ayrı -Regression67 çalıştırmasında gerçek headless Chrome ve her turda yeni PostgreSQL 17 kümesi kullanıldı. personelCakismasi, kritikAriza ve planGecmisi üçer kez geçti. Hata veya atlama yok.

| Tur | Spring Boot PID | Vite PID | Sonuç |
|---|---:|---:|---|
| 1 | 7560 | 18188 | 3/3 |
| 2 | 20464 | 30784 | 3/3 |
| 3 | 27948 | 41648 | 3/3 |

Üç süreç zinciri kapandı. 27948 daha sonra vmmemWSL tarafından kullanıldı, müdahale edilmedi. Test profiline bağlı Chrome, ChromeDriver ve Vite kilidi kalmadı. 8085 ve 5175 boş.

## CI/CD ve deploy BLOCKED

Docker Linux 29.4.2, nginx:alpine, postgres:17-alpine ve eclipse-temurin:17-jdk-jammy mevcut. Jenkins liftsafe-deploy-config dolu Secret file olarak kayıtlı. İçerik açılmadı. Jenkinsfile PASS 200 kullanıcı beyanı. Deploy etkinleştirilmedi.

#66 ve #67 arşivlerinde 665 test var. Son SUCCESS #66, JaCoCo unit, integration ve selenium oturumları, LINE %87,05047 ve BRANCH %65,91297 doğrulandı. [F2](075-F2-on-kontrol.md) SQLite kaydını doğrulamıştı. Yeni okuma için UAC iptal edildi. AI Agent test_coverage_diff, test_local_deploy ve test_deployment toplam 20/20 geçti. Tam 665 test ve güncel Quality Gate yeniden çalıştırılmadı. Git, Jenkins build, Groq, gerçek deploy ve geliştirme DB işlemi yapılmadı.
