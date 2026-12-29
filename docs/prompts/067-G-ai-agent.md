# PDD-067-G · SQLite hata hafızası

PDD-067-G/H: AI Agent kalıcı hata hafızası ve raporlama altyapısını geliştir.



G — SQLite hata hafızası:

- runs, scenarios, defects ve occurrences tablolarını oluştur.
- Gereksinim, işlem, rol ve ihlal edilen kuraldan kararlı hata parmak izi üret.
- Aynı hatayı tekrar oluşturma; görülme sayısını ve son görülme tarihini güncelle.
- OPEN, KNOWN, RESOLVED, REOPENED ve FALSE_POSITIVE durumlarını yönet. FALSE_POSITIVE yetkili manuel kararla belirlensin.
- Hata yalnızca ilgili regresyon testi gerçekten PASS olduğunda RESOLVED olsun. Çalıştırılmayan test çözülmüş sayılmasın.
- Bilinen kritik hataları sonraki çalışmalarda zorunlu regresyon olarak seç.
- Hata loglarından anonimleştirilmiş kök neden analizi ve çözüm önerisi üretecek Groq entegrasyonunu hazırla. Otomatik uygulama değişikliği yapma.
- SQLite konumu yapılandırılabilir, Jenkins çalışma dizini dışında kalıcı ve güvenli olsun.

H — Raporlama:

- Bağımsız, responsive, koyu temalı Türkçe AI Agent HTML dashboard ve results.json oluştur.
- Sağlayıcı, model, tarih, gereksinim analizi, üretilen/reddedilen/çalıştırılan senaryolar, PASS/FAIL/BLOCKED, beklenen/gerçek sonuç, kanıt, hata geçmişi, AI analizi, API çağrısı, token, maliyet, süre ve Quality Gate kararını göster.
- Bilinmeyen ölçümleri sıfır olarak gösterme.
- Mevcut Quality Dashboard'a AI Agent rapor bağlantısı ekle. AI sonuçlarını 625 Java/Selenium testi ve JaCoCo kapsamına karıştırma.
- Mevcut gerçek 5/5 senaryo sonucuyla raporu oluştur.
- Hata hafızasını sentetik FAIL, tekrar, RESOLVED ve REOPENED örnekleriyle izole test et. Sentetik sonuçları gerçek rapora dahil etme.
- Gerekli Python testlerini çalıştır, HTML raporunu görsel doğrula.
- PDD-G/H prompt, rapor, indeks, README ve izlenebilirlik kayıtlarını güncelle.

Yeni Groq çağrısı veya uygulama testi yapma. Java/React uygulamasını ve mevcut test raporlarını koru. Jenkinsfile, deploy ve Git işlemi yapma. Minimum token kullan, kısa sonuç raporu ver.
