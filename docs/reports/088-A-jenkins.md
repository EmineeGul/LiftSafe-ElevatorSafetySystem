# PDD-088-A · 01.01.2027

[İstek](../prompts/088-A-jenkins.md) · [Konsol](http://127.0.0.1:8080/job/LiftSafe-CI-CD/79/console) · [Aşamalar](http://127.0.0.1:8080/job/LiftSafe-CI-CD/79/)

| Arşiv | Jenkins | Uygulama derleme, test, AI Agent senaryoları ve Gate | Deployment | Süre |
| --- | --- | --- | --- | --- |
| [#76](http://127.0.0.1:8080/job/LiftSafe-CI-CD/76/artifact/ai-agent/reports/) | PASS | PASS | PASS confirmed | 25145 ms |
| [#77](http://127.0.0.1:8080/job/LiftSafe-CI-CD/77/artifact/ai-agent/reports/) | PASS | PASS | PASS confirmed | 24593 ms |
| [#78](http://127.0.0.1:8080/job/LiftSafe-CI-CD/78/artifact/ai-agent/reports/) | FAIL | PASS | BLOCKED compose_exec | 772 ms |
| [#79](http://127.0.0.1:8080/job/LiftSafe-CI-CD/79/artifact/ai-agent/reports/) | FAIL | PASS | BLOCKED compose_exec | 860 ms |

LiftSafe-CI-CD builds dizinindeki log kayıtlarında her çalışmada 488 unit + 128 integration + 50 Selenium + 72 Python = 738. execution-results.json PASS. Her build içinde quality-gate.json ile deployment.json paket özetleri eşleşiyor.

## Hata zinciri

Jenkins Deploy aşaması yetkili komut yoluna girdi. [Denetleyici](../../ai-agent/local_deploy.py) bootstrap kapalıyken önce frontend içinde sh /tmp/route active çalıştırıyor. #78 ve #79 için compose_exec, boş checks ve previous alanının yokluğu hatayı aktif sürüm veya sonraki Flyway geçmişi sorgusuna sınırlar. [Deployment](../../ai-agent/deployment.py) BLOCKED kaydedip 1 döndürdü. #79 konsolu post işlemleri ardından script returned exit code 1 ile bitti. Jenkins yapılandırması veya uygulama hatasına kanıt yok. Yeni sürümlerin canlı kontrolleri BLOCKED.

Docker Desktop host/com.docker.backend.exe.log son motor olayı 31.12.2026 20.02.55 TSİ engine stopping. #77 bitişi 19.42.59, #78 bitişi 21.52.09, #79 bitişi 01.01 09.51.03. Güncel salt okunur docker ps FAIL, dockerDesktopLinuxEngine kanalı bulunamadı. Motor erişimsizliği güçlü olasılık. Geçmiş stderr saklanmadığı için kesin alt neden ve hangi exec çağrısı olduğu doğrulanamadı.

## Yerel doğrulama

Önce genel compose_exec, şimdi motor bağlantısı, durmuş frontend ve aktif rota hataları için ayrı sabit kodlar. Ham hata metni kaydedilmez. Diğer hatalar eski kodla engellenir. ai-agent içinde python -B -m unittest test_local_deploy test_deployment PASS 17/17. Mevcut test genişletildi. 738 testin tamamı yeniden çalıştırılmadı. Gate eşikleri değişmedi.

Dağıtım BLOCKED. Son onaylı sürüm 77-18b532b245e4. #78 ve #79 rollback NOT_RUN. PostgreSQL ve dağıtıma müdahale edilmedi. Güncel canlı durum doğrulanamadı.
