# PDD-075-F3 · 31.12.2026 · CI/CD ve deploy BLOCKED

[İstek](../prompts/075-F3-jenkins.md) · [F2](075-F2-on-kontrol.md) · [Dağıtım](../../deploy/README.md)

Son başarılı #66 JaCoCo XML ölçümü LINE %87,05047 ve BRANCH %65,91297. #67 referansı #66. Gate için üç oturum, birleşik kapsam, aynı iş ve build ile eşleşen PASS karşılaştırması ve kritik bulgu olmaması gerekiyor. SQLite yeniden okunmadı.

Compose v5.1.3 örnek değerlerle config -q geçti. Docker Desktop Linux kanalı yok. Nginx, PostgreSQL 17 ve Java 17 imajları, birimler ve hedef sağlığı yeniden doğrulanamadı. Windows PostgreSQL 17 çalışıyor. Ayrı deploy DB'sine bağlanılmadı.

## Son build

Önceden başlayan #67 FAILURE. 665 testte 3 hata, tamamı 50 Selenium testinin BakimArizaE2E sınıfında. personelCakismasi sırasında tarayıcı kapanınca oturum kayboldu. kritikAriza ve planGecmisi sırasında Selenium Manager googlechromelabs.github.io isteği başarısız oldu ve ChromeDriver edinilemedi. Jenkins hizmet hesabının sürücü önbelleği, ağ erişimi ve Chrome kapanma kayıtları incelenmeli. Coverage, AI Agent, Quality Dashboard, Quality Gate ve Deploy atlandı. #67 çalıştırma betiği yerel Jenkinsfile ile eşleşti. Yeni build veya sunucu başlatılmadı. 8085, 5175 ve 8185 boş.

## Jenkins işlemleri

1. Profil → Security → API Token → Add new Token → ad LiftSafe-F3 → Generate. Proje kökünde `python -I -B deploy/validate_jenkins.py` çalıştırın. Kullanıcı adını ve gizli istemde tokenı girin. PASS 200 bekleyin. Geçici tokenı iptal edin. Anonim API 403 döndü. Token bulunmadığı için yetkili POST bekliyor.
2. Proje dışında kullanıcıya özel oluşturulan `%LOCALAPPDATA%\LiftSafe-F3\config.json` dosyasında iş LiftSafe-CI-CD, ref origin/main, site http://127.0.0.1:8185 ve önerilen storage C:/LiftSafeRelease. Dizin henüz yok. Onayla oluşturup Jenkins yazma ve Docker paylaşım erişimini doğrulayın. bootstrap false kaldı. Yalnız doğrulanmış boş ilk hedef için true yapın.
3. Manage Jenkins → Credentials → System → Global credentials (unrestricted) → Add Credentials. Güvenilir işe özel depo varsa onu tercih edin. Kind **Secret file**, Scope **Global**, File **config.json**, ID **liftsafe-deploy-config**, Description **LiftSafe local compose** → Create. Sırları güvenli kasaya alın ve geçici kopyayı kaldırın. İlk başarılı kurulumdan sonra aynı sırlarla bootstrap false olarak güncelleyin.
4. İşe özel ortamda LIFTSAFE_DEPLOY_REF=origin/main ve LIFTSAFE_DEPLOY_ENABLED=false tutun. Yayın onayı ve kontroller gelmeden etkinleştirmeyin.
