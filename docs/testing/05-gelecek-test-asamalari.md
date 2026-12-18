# Gelecek test aşamaları

Tüm maddeler planlandı. Birim testleri gerçek altyapının davranışını doğrulamaz.

- PostgreSQL entegrasyonunda migration, sorgu, FK, UNIQUE ve CHECK ihlallerini sınamak.
- Hatalarda transaction rollback ve eşzamanlı güncellemede sürüm çakışmasını doğrulamak.
- Gerçek HTTP ve Spring Security zincirinde kimlik ve şirket sınırlarını sınamak.
- Selenium E2E ile girişten düzenlemeye tarayıcı akışını çalıştırmak.
- Excel satırlarını parametreli senaryolara dönüştürmek.
- JaCoCo ile satır ve dal kapsamını ölçmek.
- Security Check ile bağımlılık ve yapılandırma risklerini değerlendirmek.
- Yapay zekâ test ajanıyla eksik sınır durumları önermek ve insan incelemesine sunmak.

## [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) sonrası FR-11–14

PostgreSQL üzerinde V5, FK, CHECK ve şirket bazlı UNIQUE kuralları, arşivli kodun tekrar kullanımı, gerçek sayfalama ve şirket izolasyonu sınanmalı. Arşivleme ve geri yükleme sonrası aktif, pasif, gecikmiş ve yaklaşan bakım sayaçları SQL sonuçlarıyla karşılaştırılmalı. Dosya baytlarının kalıcılığı, geçmişin veritabanında üretilen zamanı, transaction geri alma, gerçek sürüm çakışmaları ve satır kilitleri ayrıca doğrulanmalı. HTTP, DTO bağlama, yapılandırma dönüşümü ve Spring Security filtre zinciri entegrasyon testi gerektirir.
