PDD-075-E: AGENTS.md, Jenkinsfile ve PDD-074 deploy altyapısını incele.

- Mevcut Docker altyapısıyla geliştirme ortamından bağımsız yerel dağıtım ortamı hazırla.
- Backend, frontend ve ayrı PostgreSQL veritabanını Docker Compose ile yapılandır.
- Dağıtım denetleyicisini ve liftsafe-deploy-config credential entegrasyonunu tamamla.
- Commit SHA ile sürümlü paketleme, Flyway, sağlık kontrolü ve güvenli rollback mekanizmasını bağla.
- Jenkins Quality Gate PASS olmadan dağıtıma izin verme.
- Dağıtılan sürümün frontend, API, DB ve commit SHA doğrulamasını sağla.
- Önceki çalışan sürümü ve kalıcı verileri koru.
- Dashboard'da gerçek dağıtım adresi, sürüm, süre ve sağlık durumunu göster.
- 665 uygulama testini ve AI Agent altyapısını koru.
- Yapılandırmayı hedefli doğrula. PDD, README, rapor, indeks ve izlenebilirliği güncelle.

Gerçek geliştirme DB'sine dokunma. Gizli bilgileri Git'e ekleme. Kalıcı sistem değişikliği gerekiyorsa onay iste. Şimdilik Git, Jenkins build, Groq ve gerçek deploy çalıştırma. Minimum token kullan.
