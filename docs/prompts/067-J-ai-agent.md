PDD-067-J: Jenkins ve AI Agent canlı pipeline doğrulamasını gerçekleştir.

- Son GitHub push ile otomatik tetiklenen Jenkins build'ini incele. Çalışıyorsa ikinci build başlatma.
- groq-api-key credential erişimini anahtarı göstermeden doğrula. Eksikse bildir.
- Eski migration XML temizliğini ve güncel test envanterini doğrula.
- Unit, Integration, JaCoCo, Build, Selenium, AI Agent, Quality Dashboard ve Quality Gate aşamalarını kontrol et.
- AI Agent'ın gerçek Groq çağrılarını, dinamik test yürütmesini, token tüketimini ve kalıcı SQLite kayıtlarını doğrula.
- Jenkins rapor arşivlerini, aşama sürelerini ve toplam pipeline süresini kontrol et.
- Hata varsa kök nedeni belirle ve minimum kapsamda düzelt. Gereksiz tekrar build başlatma.
- Deploy altyapısı bulunmadığını açıkça raporla.
- PDD-J raporu, README, indeks ve izlenebilirlik kayıtlarını güncelle.

Yeni test ekleme, gerçek DB'yi değiştirme, Git commit/push veya deploy yapma. Doğrulanmayan işlemleri PASS gösterme. Minimum token kullan, kısa sonuç raporu ver.
