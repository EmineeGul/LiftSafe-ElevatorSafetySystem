PDD-062-H: Abonelik ve Paket Yönetimi için gerekli JUnit ve entegrasyon testlerini yaz.

- Mevcut testleri incele, yalnızca eksik senaryoları kapsa.
- SUPER_ADMIN yetkilendirmesi, şirket izolasyonu, MRR/ARR hesaplamaları, ücretsiz denemelerin hariç tutulması, sözleşme fiyatı koruması, paket sürümleri, kota kontrolleri, abonelik durum geçişleri, yenileme, talep onay/uygulama, eşzamanlı işlem ve Audit Log kurallarını test et.
- Paket yükseltme/düşürme kararında farklı faturalandırma dönemlerinin hatalı karşılaştırılmadığını doğrula.
- Yaklaşık 10–15 yeni anlamlı test hedefle. Kritik senaryoları atlama, mükerrer test yazma.
- V32–V34 migration'larını izole PostgreSQL'de doğrula. Ana veritabanına uygulama.
- Mevcut 461 birim ve 69 entegrasyon testini koru. Tüm birim ve entegrasyon testlerini çalıştır, hataları düzelt.
- Birleşik JaCoCo HTML/XML ve Quality Dashboard'u güncelle. Önceki %76,22 satır kapsamıyla karşılaştır.
- PDD-H, README, indeks ve izlenebilirliği güncelle.
- Manuel tarayıcı ve Stitch doğrulamasını kullanıcıya bırak. Bu nedenle genel durumu PARTIAL olarak raporla.

Chrome, yeni Selenium testi, uygulama sunucusu, Jenkins, AI Agent, deploy ve Git işlemi yapma. Minimum token kullan. Test sayıları, kapsam oranları ve kalan eksikleri kısa raporla.
