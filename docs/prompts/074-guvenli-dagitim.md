PDD-074: AGENTS.md, Jenkinsfile ve mevcut dağıtım altyapısını incele.

- Quality Gate PASS sonrasında otomatik deploy aşaması ekle.
- Unit, Integration, Selenium veya AI Agent FAIL/BLOCKED durumunda deploy'u engelle.
- Mevcut altyapıya uygun sürümlü backend/frontend dağıtımı hazırla.
- Çalışan sürümü ve veritabanını koru. Güvenli rollback mekanizması oluştur.
- Flyway migration, ortam değişkenleri ve Jenkins Credentials güvenliğini sağla.
- Deploy sonrasında HTTP sağlık kontrolü, frontend erişimi, API ve commit SHA doğrulaması yap.
- Başarısız dağıtımda güvenli geri dönüş sağla.
- Dashboard'da dağıtım durumu, sürüm, süre ve sağlık sonuçlarını göster.
- Gerçek dağıtım hedefi yoksa sahte deploy oluşturma; eksik altyapıyı BLOCKED olarak raporla.
- Mevcut 665 uygulama testini ve AI Agent özelliklerini koru.
- Hedefli doğrulama yap. PDD, README, rapor, indeks ve izlenebilirliği güncelle.

Onaysız gerçek deploy, Git push, Jenkins build veya gerçek DB değişikliği yapma. Minimum token kullan. Kısa sonuç raporu ver.
