PDD-088-B:

- Devam eden #80 Jenkins build'ine müdahale etme; tamamlanmasını bekle.
- \#76–#80 aşama sürelerini karşılaştır, beklemeleri ve darboğazları belirle.
- Docker Engine ve Jenkins SYSTEM erişimini doğrula.
- Docker kapanmalarını, Compose timeout ve retry sürelerini incele.
- Gereksiz Docker başlangıcı, image kontrolü, Maven derlemesi, Selenium beklemesi ve Spring context tekrarlarını tespit et.
- 16 CPU ve 15,28 GiB Docker RAM kapasitesini dikkate alarak güvenli paralel çalıştırma olanaklarını değerlendir.
- Test izolasyonunu bozmadan Selenium ve integration paralelleştirme planı hazırla.
- Yalnızca düşük riskli optimizasyonları uygula; önce/sonra hedefli ölçüm yap.
- Docker erişimi kesildiğinde gereksiz uzun beklemeyi engelle; güvenli fail-fast davranışı sağla.
- 738 testi, assertion'ları, güvenlik eşiklerini, aktif dağıtımı ve verileri koru.
- Diğer projelerin Docker container ve volume'larına dokunma.
- PDD raporunu ve izlenebilirliği güncelle.

Yeni tam Jenkins build, Groq, gerçek deploy, commit ve push yapma. Minimum token kullan.
