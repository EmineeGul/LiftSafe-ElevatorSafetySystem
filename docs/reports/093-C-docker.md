# PDD-093-C · Docker ve kalite kontrolleri

2027-01-02 · [Özgün istek](../prompts/093-BC-integration-docker.md) · [Entegrasyon](093-B-integration.md)

Docker Engine 29.4.2 ve Compose v5.1.3 kullanıcı oturumunda yanıt verdi. Dağıtımın kullandığı `dockerDesktopLinuxEngine` kanalında `docker version` ve `docker compose -p liftsafe-release ps` başarılıydı. db, frontend ve green çalışıyordu.

Jenkins hizmeti LocalSystem ile çalışıyordu (PID 6644). Docker CLI dizini makine PATH değerinde mevcut. Hem docker_engine hem dockerDesktopLinuxEngine kanalı SYSTEM hesabına açıkça izin veriyor. SYSTEM kimliğiyle canlı CLI çağrısı yapılmadı. Jenkins build, dağıtım, volume, rollback ve Docker yaşam döngüsüne müdahale edilmedi.

[CI](../../ai-agent/ci.py), [panel](../../ai-agent/panel/worker.py) ve [entegrasyon betiği](../../backend/integration.ps1) eşikleri güncellendi. Birim 310, entegrasyon 103, Python 82, Selenium FULL 34 ve FAST 19. Agent üretim akışı değişmedi.

- Yerel Surefire 310/310 birim ve 103/103 entegrasyon, Python unittest 82/82 geçti.
- [JaCoCo](../../backend/target/site/jacoco/index.html) unit ve integration oturumları birleştirildi. Satır 3617/6385 (%56,68), dal 1818/4712 (%38,58).
- [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html) ve CI envanteri 447 başarılı JUnit kaydı gösterdi. 34 Selenium kaydı önceki XML dosyalarından geldi. Selenium yeniden çalıştırılmadı ve bu kapsam ölçümüne katılmadı. [Panel üreticisi](../../backend/quality.py) bu ayrımı gösteriyor. FULL kapısı çalıştırılmadı.
- MockMvc harici Spring Boot veya Vite sunucusu başlatmadı. 8085 ve 5175 boştu.
