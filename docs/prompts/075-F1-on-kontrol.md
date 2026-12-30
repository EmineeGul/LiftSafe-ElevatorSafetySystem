PDD-075-F1: AGENTS.md, Jenkinsfile ve deploy/README.md dosyalarını incele.

- Docker Desktop'ı başlat ve Jenkins LocalSystem erişimini doğrula.
- Jenkins groq-api-key ve liftsafe-deploy-config credential yapılandırmalarını kontrol et.
- Eksik credential varsa güvenli oluşturma adımlarını bildir; gizli değerleri gösterme.
- Yerel Compose dağıtım hedefini, portları, kalıcı volume ve ayrı PostgreSQL yapılandırmasını doğrula.
- Jenkinsfile'ı canlı Declarative Pipeline doğrulayıcısıyla kontrol et.
- Birleşik JaCoCo, 665 test, AI Agent, kapsam regresyonu ve Quality Gate aşamalarının bağlantılarını denetle.
- Son başarılı Jenkins referans raporunun kullanılabilirliğini kontrol et.
- Gerçek dağıtım öncesi bütün ön koşulları PASS/BLOCKED olarak raporla.
- PDD ve izlenebilirliği güncelle.

Docker açık kalabilir. Git, Jenkins build, Groq, gerçek deploy ve geliştirme DB işlemi yapma. Minimum token kullan.
