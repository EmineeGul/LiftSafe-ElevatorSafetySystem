PDD-065-H: Sistem Ayarları modülünün gerekli testlerini ve kalite doğrulamasını tamamla.

- Mevcut testleri incele, yaklaşık 12–15 yeni anlamlı birim ve entegrasyon testi yaz. Gereksiz veya mükerrer test oluşturma.
- SUPER_ADMIN yetkilendirmesi, şirket izolasyonu ve değiştirilemez güvenlik politikalarını doğrula.
- Ayar doğrulama, kalıcılık, sürüm çakışması, atomik kayıt, yeniden kimlik doğrulama ve Audit Log işlemlerini test et.
- Parola, JWT, hesap kilitleme, abonelik, finans, operasyon, bildirim ve dosya politikalarının ilgili servislerde gerçekten uygulandığını doğrula.
- Bakım modu, kritik kayıtların korunması, varsayılan ayarlara dönüş ve hassas bilgi maskelemesini test et.
- V38/V39 migration'larını izole PostgreSQL ortamında doğrula. Ana DB'ye dokunma.
- Mevcut 479 birim ve 96 entegrasyon testini koru. Tüm birim ve entegrasyon testlerini çalıştır, hataları gider.
- Birleşik JaCoCo HTML/XML ve Quality Dashboard'u güncelle. Önceki %81,86 satır ve %64,74 dal kapsamıyla karşılaştır.
- PDD-H prompt, rapor, README, indeks ve izlenebilirlik kayıtlarını güncelle.

Manuel tarayıcı, Stitch ve canlı Jenkins doğrulamasını kullanıcıya bırak. Doğrulanmamış işlemleri PASS gösterme. Yeni Selenium testi, ana DB değişikliği, uygulama sunucusu, Jenkins, AI Agent, deploy ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
