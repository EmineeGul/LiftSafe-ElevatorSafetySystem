PDD-082: LiftSafe PDD dokümantasyonunu konu ve modül tabanlı hiyerarşik yapıya dönüştür.



Mevcut tüm PDD promptlarını, raporları, README, izlenebilirlik kayıtlarını ve gerçek proje mimarisini incele.



Kök dizinde prompts/ altında şu yapıyı oluştur:

- security/: authentication, authorization, tenant-isolation, data-security
- modules/: mevcut tüm iş modülleri; her modülde base.md, requirements.md, authorization.md, business-rules.md, implementation.md ve testing.md
- screens/: mevcut ekranları rol ve modül bazında sınıflandır
- rules/: iş, doğrulama, yetki ve kodlama kuralları
- testing/: unit, integration, Selenium, JaCoCo
- ai-agent/: test üretimi, mutasyon, hata analizi, SQLite hafızası ve panel
- devops/: Jenkins, Docker, Quality Gate, deploy ve rollback
- history/: kronolojik PDD arşivine bağlantılar
- README.md ve traceability.md

Her Markdown dosyasında ilgili gereksinimleri, özgün geliştirme promptlarını veya bağlantılarını, uygulama kurallarını, ilgili PDD numaralarını, kaynak kod bağlantılarını, test kanıtlarını ve doğrulama durumunu belirt.



Prompt → Gereksinim → Kod → Test → Sonuç zincirini izlenebilir yap.



Mevcut docs/prompts ve docs/reports arşivlerini silme, taşıma veya geçmişini değiştirme. Gereksiz içerik tekrarından kaçın; göreli Markdown bağlantıları kullan. Gerçek olmayan geçmiş prompt üretme.



376 gereksinimin 280 doğrulanmış, 50 kısmi ve 46 eksik durumunu koru. Tüm bağlantıları ve modül kapsamını doğrula. PDD-082 raporunu ve ana README'yi güncelle.



Yalnızca dokümantasyon düzenle. Uygulama kodu, testler, Jenkins, Docker, veritabanı ve güvenlik eşiklerini değiştirme. Build, Groq, commit ve push yapma. Minimum token kullan.
