PDD-075-G1: Jenkins #68 SUCCESS ve Quality Gate PASS sonuçlarını esas al.

- Docker, deploy credential ve SYSTEM erişimini doğrula.
- C:\LiftSafeRelease dağıtım dizinini ve izole PostgreSQL ortamını hazırla.
- \#68 arşivindeki doğrulanmış SHA ve paketleri kullanarak ilk yerel dağıtımı hazırla.
- Flyway, kalıcı volume, frontend, API, sağlık ve SHA kontrollerini doğrula.
- SQLite kalıcılığını SYSTEM hesabıyla doğrula.
- Eski yerel test XML kalıntılarını arşivleyerek Dashboard uyarılarını gider. Güncel Jenkins kanıtlarını koru.
- Gerçek dağıtımı başlatmadan önce gerekli onayı iste.
- PDD, README, Dashboard, rapor ve izlenebilirliği güncelle.

Geliştirme DB'sine dokunma. Yeni Jenkins build, Groq, Git veya gereksiz test çalıştırma. Minimum token kullan.
