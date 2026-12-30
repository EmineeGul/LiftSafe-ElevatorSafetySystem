# PDD-075-F1 · 30.12.2026 · Dağıtım BLOCKED

[İstek](../prompts/075-F1-on-kontrol.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-075-f1) · [Hedef sözleşmesi](../../deploy/README.md)

| Ön koşul | Durum | Kanıt |
|---|---|---|
| Docker Desktop ve Jenkins | PASS | Linux Engine 29.4.2 açık. Jenkins hizmeti LocalSystem PID 6644, HTTP 8080 PID 8540. |
| LocalSystem Engine ve Compose | PASS | Geçici SYSTEM görevi dockerDesktopLinuxEngine kanalından sürüm okudu, Compose CLI çalıştı. Görev kaldırıldı. |
| Denetleyici bağlantısı | BLOCKED | [Denetleyicideki](../../ai-agent/local_deploy.py) desktop-linux bağlamı kullanıcıda çalıştı, SYSTEM hesabında başarısız oldu. Onay sonrası SYSTEM bağlamını yapılandırın veya denetleyiciyi doğrulanan yerel kanala bağlayın. |
| groq-api-key | PASS | Global Secret text mevcut ve dolu. Anahtar geçerliliği sınanmadı. |
| liftsafe-deploy-config ve izinler | BLOCKED | Yerel Jenkins deposunda Secret file bulunamadı. İş, global ve makine ayarlarında LIFTSAFE_DEPLOY_ENABLED ve LIFTSAFE_DEPLOY_REF görülmedi. Depolama yolu ve yazma izni doğrulanamadı. |
| Compose tanımı ve portlar | PASS | liftsafe-release, yalnız 127.0.0.1:8185 yayımlanıyor. 8185, 8085 ve 5175 boş. Spring Boot ve Vite başlatılmadı. |
| İzolasyon ve kalıcılık tanımı | PASS | Özel ağ, PostgreSQL 17 db:5432/release, dış DB portu yok. data, backups ve routing sırasıyla PGDATA, /backups ve /state için tanımlı. |
| Çalışma zamanı | BLOCKED | Temurin 17 ve postgres:17-alpine yerel. nginx:alpine eksik. Proje konteynerleri ve birimleri henüz yok. İlk kurulum, Flyway, kalıcılık, yedek, SHA, sağlık ve rollback canlı sınanmadı. |
| Canlı Declarative doğrulama | BLOCKED | /pipeline-model-converter/validate POST HTTP 403. Yetkili oturum veya API token ile doğrulama gerekli. Sözdizimi sonucu alınmadı. |
| Pipeline bağlantıları | PASS | [Jenkinsfile](../../Jenkinsfile) üç exec dosyasını combined ile birleştiriyor. Coverage → AI Agent analiz, test, üretim, isteğe bağlı inceleme ve yürütme → Dashboard → [Gate](../../ai-agent/ci.py) → Deploy. Gate test sayıları, kapsam bulguları ve ajan sonuçlarını denetliyor. |
| Son başarılı referans | PASS | [LiftSafe-CI-CD #66](http://localhost:8080/job/LiftSafe-CI-CD/66/) arşivinde 487 birim, 128 entegrasyon, 50 Selenium geçti. JaCoCo XML üç oturum, iki HTML raporu dolu. AI Agent PASS, 5 yürütme. Quality Gate PASS, deploy BLOCKED (hedef yok). SYSTEM SQLite #66 kaydında 665 test, dosyalar, metrikler ve revizyon okundu. |
| Gerçek regresyon karşılaştırması | BLOCKED | #66 NO_BASELINE. Sonraki çalışma #66 kaydını kullanabilir. Gate NO_BASELINE kabul ediyor. |
| Güncel paket onayı | BLOCKED | #66 Gate kaydında PDD-075-E ZIP özeti yok. Güncel build ve SHA için yeni PASS gerekli. |

## Eksik credential

1. Yetkili yönetici [JSON alanlarına](../../deploy/README.md) göre dosyayı çalışma alanı dışında, yalnız yetkili hesabın okuyabildiği konumda hazırlamalı. Ayrı DB parolası ve JWT sırrını parola yöneticisinde üretin. job alanı LiftSafe-CI-CD, ref onaylı dal olmalı. bootstrap yalnız ilk boş kurulumda true olmalı.
2. Jenkins → Manage Jenkins → Credentials → System → Global credentials → Add Credentials yolunda Secret file seçin. Güvenilir işle sınırlı depo varsa onu kullanın. ID olarak liftsafe-deploy-config verin. Dosyayı yükleyip korumasız geçici kopya bırakmayın. İçeriği konsola veya rapora yazmayın.
3. Onaydan sonra kalıcı dizin izinlerini, Nginx imajını ve SYSTEM bağlantısını doğrulayın. İşte LIFTSAFE_DEPLOY_REF ile ref eşleşmeli. Engeller kapanana kadar LIFTSAFE_DEPLOY_ENABLED kapalı kalmalı.

Git, Jenkins build, Groq, gerçek deploy ve geliştirme DB işlemi yapılmadı. Credential veya kalıcı sistem ayarı değiştirilmedi.
