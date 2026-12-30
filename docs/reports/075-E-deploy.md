# PDD-075-E · 30.12.2026 · Canlı dağıtım yapılmadı

[İstek](../prompts/075-E-deploy.md) · [Kurulum ve kurtarma](../../deploy/README.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-075-e)

PDD-074 HTTPS yoluna yerel Compose seçeneği eklendi. Gate ZIP özetini mühürler. Dağıtım raporu ve AI Agent Dashboard hedefi, sürümü, süreyi, sağlık kanıtlarını ve geri dönüş sonucunu gösterir.

14 çevrimdışı unittest geçti. Compose config ayrıştırıldı, dört servis, özel ağ ve port izolasyonu denetlendi. Docker istemcisinin kullanıcı config.json dosyasına erişim uyarısı vardı. Geliştirme API adresli dist reddedildi. Geçici Vite üretim çıktısı ve mevcut JAR ile sentetik SHA kullanılarak paketleme geçti.

665 uygulama testi korunup yeniden çalıştırılmadı. Git, Jenkins build, Groq, DB bağlantısı, konteyner başlatma ve kalıcı sistem değişikliği yapılmadı. Jenkins credential, Docker çalışma zamanı, Flyway, yedek geri yükleme, canlı sağlık ve otomatik rollback saha doğrulaması bekliyor. Ölçülmüş canlı sürüm veya süre yok.
