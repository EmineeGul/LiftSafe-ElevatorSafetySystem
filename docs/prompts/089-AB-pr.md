PDD-089-A/B: Mevcut LiftSafe AI Agent altyapısına otomatik GitHub Pull Request mekanizması ekle.

- Mevcut test üretimi, hata analizi, Docker izolasyonu, mutasyon ve SQLite altyapısını yeniden kullan.
- Eksik test tespit edildiğinde üretilen ve doğrulanan test için otomatik branch ve PR oluştur.
- Hatalı testlerde kök neden analizi yap; yalnızca doğrulanmış test onarımları için ayrı PR oluştur. Gerçek uygulama hatalarını test değiştirerek gizleme.
- PR öncesinde derleme, hedefli test, assertion, mükerrerlik, güvenlik ve uygun olduğunda mutasyon doğrulaması yap.
- PR açıklamasında gereksinim ID, hata nedeni, değişiklik, test kanıtı, Jenkins build ve token tüketimi bulunsun.
- SQLite üzerinden mükerrer PR ve sonsuz CI tetikleme döngülerini engelle.
- AI Agent paneline PR durumu, GitHub bağlantısı ve doğrulama sonuçlarını ekle.
- GitHub erişimini minimum yetkili Jenkins credential ile sağla. Tokenları kaynak koda veya loglara yazma. Credential oluşturmak gerekirse beni yönlendir.
- PR otomatik açılsın ancak merge insan onayına bağlı olsun. Main dalına doğrudan yazma.
- Başarısız Quality Gate durumunda deploy engeli korunsun.
- Başarılı, başarısız, mükerrer ve yetkisiz PR senaryolarını hedefli testlerle doğrula.
- Gerçek GitHub PR açmadan önce onay iste.
- PDD raporu, README, modüler prompts/ ve izlenebilirlik kayıtlarını güncelle.

738 mevcut testi, güvenlik eşiklerini, paralel Selenium, FAST/FULL modlarını ve aktif dağıtımı koru. Gereksiz Groq çağrısı, tam Jenkins build, gerçek deploy, commit ve push yapma. Minimum token kullan.
