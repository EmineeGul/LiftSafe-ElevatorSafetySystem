PDD-067-J5: Groq json_validate_failed düzeltmesini canlı doğrula.

- J4 düzeltmesini ve JSON şema uyumluluğunu kontrol et.
- Geçersiz model çıktısında maksimum bir kontrollü yeniden deneme uygula.
- Toplam 3 çağrı ve çağrı başına 2500 token sınırını koru.
- Jenkins ile aynı senaryo üretim akışını izole çalıştır.
- Geçerli senaryo üretimi, gerçek yürütme, SQLite kaydı ve Quality Gate sonucunu doğrula.
- Tekrar başarısızlıkta güvenli hata raporu ve BLOCKED üret. Sahte PASS veya şema doğrulamasını atlama.
- PDD-J5 raporu ve izlenebilirlik kayıtlarını güncelle.

Tüm uygulama testlerini tekrar çalıştırma. Jenkins build, Git, deploy ve ana uygulama değişikliği yapma. Minimum token kullan. Kısa READY/BLOCKED raporu ver.
