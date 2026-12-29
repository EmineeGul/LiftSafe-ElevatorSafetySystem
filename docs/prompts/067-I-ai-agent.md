PDD-067-I: AI Agent'ı mevcut Jenkins CI/CD pipeline'ına entegre et.

- Mevcut Jenkinsfile ve AI Agent çalıştırma komutunu incele, mevcut işlevleri koru.
- Pipeline sırası: Checkout → Unit Test → Integration Test → Coverage → Backend Package → Frontend Build → Selenium E2E → AI Agent → Quality Dashboard → Quality Gate → Deploy.
- Mevcut 635 test kaydını, 342 gereksinimi ve 29 Python testini koru.
- AI Agent güncel test sonuçlarını analiz etsin, eksik gereksinimleri belirlesin, dinamik senaryo üretip çalıştırsın.
- Groq anahtarını Jenkins Secret Text credential `groq-api-key` üzerinden güvenli aktar. Anahtarı loglama.
- Maksimum 3 Groq çağrısı, çağrı başına 2500 token ve 5 dakika Agent timeout uygula.
- SQLite hata hafızasını Jenkins workspace dışında kalıcı tut.
- JUnit, Selenium, JaCoCo, AI Agent HTML/JSON ve Quality Dashboard raporlarını başarısız build dahil arşivle.
- FAIL/BLOCKED veya zorunlu kalite kontrolü başarısızlığında deploy engellensin.
- H2 kontrollü hata demonstrasyonunu normal pipeline'da çalıştırma.
- GitHub webhook tetiklemesini koru; gereksiz polling ekleme.
- Mevcut deploy altyapısı yoksa sahte deploy oluşturma.
- Jenkinsfile statik doğrulaması yap. PDD-I raporu, README, indeks ve izlenebilirlik kayıtlarını güncelle.

Yeni uygulama testi ekleme, tüm testleri yeniden çalıştırma, Jenkins build tetikleme, Git push veya gerçek deploy yapma. Minimum token kullan, kısa sonuç raporu ver.
