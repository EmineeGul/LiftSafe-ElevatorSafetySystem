# PDD-081-C · 31.12.2026 · Final PARTIAL

[İstek](../prompts/081-C-docker.md) · [Demo](081-B-final.md) · [Başlangıç kontrolü](../../deploy/check_74.py) · [#75 konsol](http://localhost:8080/job/LiftSafe-CI-CD/75/console) · [Arşiv](http://localhost:8080/job/LiftSafe-CI-CD/75/artifact/ai-agent/reports/)

**#74 canlı erişim PASS · #75 build FAIL · dağıtımı engelleme PASS.** Son build başarısız kaldı. [376 maddelik değerlendirme](081-B-matris.md) değişmedi. 280 doğrulanmış, 50 kısmi, 46 eksik. Docker toparlanması bu maddeleri kapatmaz.

## Kök neden ve zaman çizelgesi

31 Aralık, Türkiye saati. #75 build.xml başlangıcı 15:36:34. Yerel Docker host günlüklerinde com.docker.backend.exe.log 15:36:47 Linux/WSL kapanış isteği ve running → stopping, Docker Desktop.exe.log 15:36:52 backend çıkışı 0x40010004 gösteriyor. Windows System günlüğünde 15:36:54 olay 187 winlogon.exe, 15:36:55 olay 42 uyku ve 16:54:02 Power-Troubleshooter olay 1 uyanma kaydı var. 16:58:51 results.json engelli. İlk kontrolde Docker Desktop çalışmıyordu ve dockerDesktopLinuxEngine borusu kullanıcı oturumunda bulunamadı.

Doğrudan neden motorun kullanılamaması. [review_box.py](../../ai-agent/review_box.py) imaj inceleme hatalarını docker_or_image olarak birleştiriyor. Yeniden başlatınca imaj indirmeden aynı sorgu geçti. Kapanış uykudan önce başladı. İlk WSL kapanışını hangi işlemin tetiklediği ve #75 anındaki özgün Docker stderr kaydı kesinleşmedi. [#69 benzer olay](075-G2.3-jenkins.md).

## Geri kazanım ve kanıt

Yalnız Docker Desktop başlatıldı. Mevcut konteynerler yeniden başlama politikalarıyla döndü. Compose up/down, yeni sürüm, veri geri yükleme, migration ve eşik değişikliği yapılmadı.

| Kontrol | Sonuç |
|---|---|
| Engine ve Jenkins | Linux Engine 29.4.2. Jenkins hizmeti Running, LocalSystem. İlk görev kaydı erişim reddi aldı. UAC sonrası aynı hesapta geçici görevle açık Linux borusunda eclipse-temurin:17-jdk-jammy image inspect çıkışı 0. Görev kaldırıldı ve yokluğu kontrol edildi. Jenkins işi başlatılmadı. |
| Rota | frontend c5d6dac7de7c → /sites/74-7712a678c3c3, blue ee5794b1eb4a healthy, green durmuş. [release.json](http://127.0.0.1:8185/release.json) SHA `7712a678c3c3f57c06b7e28b2765a87d0f7006ef`. |
| Paket | [#74](081-A-jenkins.md) ZIP SHA-256 `9165e4bd5e991ef0d42b4a4622733f7e6a437ad1750182bcec2fc30688477c72`. Arşiv, manifest, çalışan /app.jar ve HTTP index özetleri eşleşti. |
| PostgreSQL | 7fed1f8b2ace healthy. liftsafe-release_data → /var/lib/postgresql/data, oluşturulma 06:18:44 UTC. Salt okunur sorguda 44 başarılı Flyway satırı. Script adları JAR ile, sıralı script/checksum/success özeti #74 manifest.history ile aynı. İş verilerinin satır bazında önce/sonra karşılaştırması yok. |
| HTTP | [8185](http://127.0.0.1:8185/) 200, /api/auth/oturum 401 Bearer. [Jenkins giriş](http://127.0.0.1:8080/login) 200. [Panel](http://127.0.0.1:8501/) ve /_stcore/health 200, sağlık yanıtı ok. Panel yerel sanal ortamda başlatıldı ve açık bırakıldı. Ekran işlevleri yeniden çalıştırılmadı. |

## #75 neden dağıtılmadı?

1. inventory.json 488 + 128 + 50 = 666 geçiş. FR-08 Selenium önerisi proposals.json içinde rejected, BLOCKED:docker_or_image. results.json içinde aynı öneri ve gate=BLOCKED.
2. [ci.py](../../ai-agent/ci.py) gate denetimi BLOCKED sonucunda durdu. Konsolda Quality Gate altında `BLOCKED: AI Agent incomplete execution` ve çıkış 1 var. PASS belgesi quality-gate.json ve #75 yayın paketi yok.
3. [Jenkinsfile](../../Jenkinsfile) Deploy aşaması için konsol `Stage "Deploy" skipped due to earlier failure(s)` kaydetti. deployment.json BLOCKED, gate_not_passed, rollback NOT_RUN. Etkin rota ve canlı dosya özetleri #74 ile eşleşti. #75 SHA `48e737e38dc8c6c1f6a05e3a784b445fb392be88` etkinleşmedi.

## Sunum ve uykudan dönüş kontrolü

1. Proje kökünde PowerShell ile `python -I -B deploy/check_74.py` çalıştırın. Python 3, Docker Desktop Linux ve yerel #74 arşivi gerekir. Denetim mevcut kullanıcıyla çalışır. LocalSystem yetkisini ayrıca doğrulamak gerekir.
2. Motor kapalıysa kullanıcı oturumunda `docker desktop start` çalıştırın. DB ve blue sağlıklı olana kadar bekleyip komutu yineleyin. Sıfır dışı çıkışta sunumu arşivle sürdürün. Otomatik kurulum, volume silme, güvenlik ayarı değiştirme veya yeni dağıtım yapmayın. Kontrol #74’e sabitlenmiştir.
3. 8080/login ve 8501/_stcore/health yanıtlarını kontrol edin. Panel kapalıysa `.\ai-agent\panel.cmd` kullanın. Uyku veya oturum değişiminden sonra kontrolleri tekrarlayın. Bu yordam Jenkins yapılandırmasını değiştirmez.
