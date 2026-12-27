PDD-063-H: Ödeme ve Finans Yönetimi için gerekli birim ve entegrasyon testlerini yaz.

- Mevcut testleri incele, yaklaşık 15 yeni anlamlı test ekle.
- SUPER_ADMIN yetkisi, şirket izolasyonu, BigDecimal hesaplamaları, MRR/tahsilat ayrımı, kısmi ödeme, mükerrer ödeme, fazla tahsilat, vade ve alacak yaşlandırmayı doğrula.
- Dekont doğrulama/ret, kısmi/tam iade, iade tutarı sınırı, harici gerçekleşme teyidi, fatura iptali, eşzamanlı işlem ve Audit Log kurallarını test et.
- PDF fatura ve Excel/PDF/CSV rapor çıktılarının geçerliliğini doğrula.
- V35–V37 migration'larını bağımlılıklarıyla birlikte izole PostgreSQL'de doğrula. Ana veritabanına dokunma.
- Mevcut 464 birim ve 81 entegrasyon testini koru. Tüm birim ve entegrasyon testlerini çalıştır, hataları düzelt.
- Birleşik JaCoCo HTML/XML ve Quality Dashboard'u güncelle. Önceki %77,79 satır ve %64,54 dal kapsamıyla karşılaştır.
- PDD-H prompt, rapor, README, indeks ve izlenebilirliği güncelle.
- Manuel tarayıcı ve Stitch doğrulamasını kullanıcıya bırak. Genel durumu PARTIAL olarak raporla.

Yeni Selenium testi, Chrome, uygulama sunucusu, Jenkins, AI Agent, deploy ve Git işlemi yapma. Gereksiz test yazma. Minimum token kullan, kısa sonuç raporu ver.
