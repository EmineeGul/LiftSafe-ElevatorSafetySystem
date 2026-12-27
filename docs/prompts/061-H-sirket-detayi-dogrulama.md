PDD-061-H: Şirket Detayı A–G geliştirmelerini doğrula ve gerekli testleri tamamla.

- V30/V31 migration'larını izole PostgreSQL'de doğrula. Başarılıysa yedek alarak geliştirme DB'sine uygula.
- Mevcut testleri incele. Yalnızca eksik, anlamlı JUnit ve entegrasyon testlerini yaz.
- SUPER_ADMIN yetkilendirmesi, şirket izolasyonu, detay API, KPI hesaplamaları, tarih filtreleri, yönetici işlemleri, son aktif yönetici koruması, parola sıfırlama, abonelik, kota, finans, belge güvenliği, dahili notlar, Audit Log ve XLSX dışa aktarmayı kapsa.
- Başarılı, hatalı ve kritik sınır senaryolarını doğrula. Parametreli testleri tercih et. Mükerrer veya basit getter/setter testleri yazma.
- Yaklaşık 10–15 yeni anlamlı test hedefle. Kritik kapsam eksikse gerekçeli artır.
- Mevcut 458 birim, 58 entegrasyon ve 10 Selenium testini koru.
- Tüm birim ve entegrasyon testlerini çalıştır. Başarısızlıkları düzelt.
- Chrome üzerinden gerçek API, şirket detay ekranı, yönetim işlemleri, responsive düzen ve Stitch uyumunu doğrula.
- JaCoCo birleşik HTML/XML ve Quality Dashboard'u güncelle. Önceki %75,48 satır kapsamıyla karşılaştır. Eski Selenium sonuçlarını ayrı etiketle.
- PDD-H, README, indeks ve izlenebilirliği güncelle. Eksik doğrulama varsa PARTIAL, tamamı başarılıysa CLOSED bırak.
- Geçici verileri temizle, gerçek kayıtları koru. Başlattığın süreçleri kapat.

Yeni Selenium testi, Jenkins, AI Agent, deploy ve Git işlemi yapma. Gereksiz refactoring yapma. Minimum token kullan. Yalnızca test sayıları, kapsam oranları, PASS/FAIL ve kalan eksikleri raporla.
