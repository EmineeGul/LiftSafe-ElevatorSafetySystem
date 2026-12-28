PDD-064-H: Sistem İzleme modülünün gerekli birim ve entegrasyon testlerini tamamla.

- Önce SLF4J düzeltmesini doğrula, backend derleme hatalarını gider.
- Mevcut testleri incele, yaklaşık 12–15 yeni anlamlı test yaz. Sayıyı gereksiz artırma, kritik senaryoları atlama.
- SUPER_ADMIN yetkilendirmesi, şirket izolasyonu, sistem sağlığı, JVM/API metrikleri, PostgreSQL ve Flyway verilerini doğrula.
- Jenkins/GitHub bağlantı hataları, timeout, XML rapor okuma, mükerrer test sayımı ve build/test/deploy ayrımını test et. Harici servisleri mock kullanarak doğrula.
- Güvenlik olayları, hassas log maskeleme, uyarı eşikleri, mükerrer uyarı önleme, eksik metrik ve yedekleme durumlarını test et.
- Mevcut 467 birim ve 93 entegrasyon testini koru. Tüm birim ve entegrasyon testlerini çalıştır, hataları düzelt.
- Birleşik JaCoCo HTML/XML ve Quality Dashboard'u güncelle. Önceki %80,41 satır ve %65,34 dal kapsamıyla karşılaştır.
- PDD-H prompt, rapor, README, indeks ve izlenebilirliği güncelle.

Manuel tarayıcı, Stitch ve canlı Jenkins doğrulamasını kullanıcıya bırak. Genel durumu PARTIAL olarak raporla. Yeni Selenium testi, ana DB değişikliği, uygulama sunucusu, Jenkins, AI Agent, deploy ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
