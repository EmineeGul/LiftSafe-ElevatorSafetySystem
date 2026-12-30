# PDD-075-F2 · 30.12.2026 · Dağıtım BLOCKED

[İstek](../prompts/075-F2-on-kontrol.md) · [F1](075-F1-on-kontrol.md) · [Manuel Jenkins işlemleri](../../deploy/README.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-075-f2)

| Kontrol | Durum | Kanıt |
|---|---|---|
| LocalSystem ve Docker | PASS | Jenkins LocalSystem PID 6644. Denetleyici kullanıcıya özel bağlam yerine doğrudan dockerDesktopLinuxEngine kanalını kullanıyor. Geçici SYSTEM görevinde Engine, Compose listeleme ve üç imaj kontrolü geçti. Görev kaldırıldı. |
| Resmi Nginx | PASS | docker.io/library/nginx:alpine indirildi. SYSTEM aynı sha256:25a0ee122bb000ec1286aa01f6dd34c8e01fb1a2c730e723398c513093cdc2c8 kimliğini gördü. postgres:17-alpine ve eclipse-temurin:17-jdk-jammy erişilebilir. |
| Compose ve izolasyon | PASS | config çıkışı 0. 127.0.0.1:8185, özel ağda db:5432/release, data, backups, routing tanımlı. 8085, 5175, 8185 boş. |
| groq-api-key | PASS | Secret text dolu. Sağlayıcı çağrılmadı. |
| liftsafe-deploy-config | BLOCKED | Secret file bulunmadı. [Şablon](../../deploy/credential.example.json) hazır. İş, global ve makine ayarlarında yayın değişkenleri görülmedi. Hedef dizin ve erişimi henüz doğrulanmadı. |
| Canlı Jenkinsfile | BLOCKED | whoAmI anonim. Gerçek Jenkinsfile POST ve crumb isteği 403, X-Required-Permission hudson.model.Hudson.Read. Anonim Overall/Read engeli doğrulandı. Yetkili doğrulama için [yerel araç](../../deploy/validate_jenkins.py) hazır. Güvenlik ayarları değişmedi. |
| #66 JaCoCo ve AI Agent | PASS | Üç oturum. 487 birim, 128 entegrasyon, 50 Selenium başarılı. Agent ve Gate PASS. LINE %87,05047 ve BRANCH %65,91297 arşiv XML ile eşleşti. |
| Sonraki karşılaştırma referansı | PASS | SYSTEM salt okunur SQLite kontrolünde #66 kaynak özetleri mevcut. 665 test kimliği, kapsam ve commit arşivle eşleşti. |
| Yeni regresyon sonucu ve paket | BLOCKED | Yeni build çalıştırılmadı. Güncel SHA ve ZIP için Gate kanıtı yok. |
| Canlı hedef | BLOCKED | Proje konteynerleri ve birimleri yok. Flyway, yedek, frontend, API, DB, SHA ve rollback canlı doğrulama bekliyor. |

## NO_BASELINE nedeni

#66 kendi referansı olamaz. #63–65 başarısız olduğu için Jenkins #62'yi seçti. #62 arşivinde JaCoCo XML var, coverage-diff.json yok. #66 raporundaki reference=62 ve NO_BASELINE, hesaplama sırasında aynı işin #62 SQLite kaydının bulunamadığını gösteriyor. Eksikliğin daha eski nedeni arşivden belirlenemiyor.

[Jenkinsfile](../../Jenkinsfile) son SUCCESS numarasını LIFTSAFE_BASELINE ile [karşılaştırıcıya](../../ai-agent/coverage_diff.py) zaten aktarıyor. Aynı iş ve profilde yeni bir başarı araya girmezse sonraki referans #66. [Gate](../../ai-agent/ci.py) artık seçili referans kayıpsa NO_BASELINE kabul etmiyor. Eşikler ve geçmiş kayıtlar korunuyor. [İlk referans prosedürü](../../ai-agent/README.md).

20 hedefli çevrimdışı test geçti. Doğrulayıcı için 403, yönlendirme, geçersiz 200 ve başarılı 200 yanıtları test çiftleriyle sınandı. Git, Jenkins build, Groq, gerçek deploy ve geliştirme DB işlemi yapılmadı. Kalıcı yetki değişmedi. Docker Desktop açık bırakıldı.
