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

## PDD-030 sonrası bakım entegrasyon testleri

PostgreSQL üzerinde iki şirketle yabancı asansör ve personel filtrelerini, arşivli geçmişi, pasif seçenek etiketlerini, Satir eşlemesini ve tamamlanmamış işlerde null sonuç ve gerçekleşme tarihini doğrula. V6 için şirket içi tekillik, birleşik yabancı anahtarlar ve tarih kısıtlarını sına (DR-05).

Dün, bugün ve yarın için PLANLANDI → GECIKTI geçişini, işaretli gün farkını, DEVAM_EDIYOR durumunun korunmasını ve kapalı işlerin gecikme dışında kalmasını denetle. Yaklaşan işlerde 0 ve 6 dahil, −1 ve 7 hariç sınırlarını, boş sonucu, tarih/id sırasını ve arşivli ya da başlamış işlerin dışlanmasını sına. Arşiv engelini planlı, gecikmiş ve devam eden işler ile yalnız tamamlanmış veya iptal edilmiş geçmiş için ayrı ayrı doğrula.

SQL gruplarında tekil durum, arşiv istisnaları ve farklı asansör sayısını kontrol et. Altı ayın boş aylarını, plan, gecikme ve bitiş aylarını ve arşivli geçmişi karşılaştır. HTTP/JWT, Spring Security filtre zinciri, hatalı enum ve sıralama dönüşümleri ayrıca sınanmalı.

## [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [Geliştirme raporu](../reports/031-yeni-bakim-planlama-modulu-raporu.md)

PDD-032 için sabit İstanbul saatiyle dün, bugün, geçmiş dakika, bitiş eşitliği ve gün aşımı sınırlarını, bitişik ve kesişen aralıkları, saatsiz V6 işlerini ve kapalı durumları sına. Şirket nesnesinde null kimlik için 403 ve sıfır repository çağrısı regresyonu ekle. Yabancı şirket, pasif veya arşivli asansör, uygunsuz ama aktif asansör, pasif teknisyen, rol, şablon uyumu, istek kimliği tekrarı, başlık ve talimat sınırları, dosya sayısı, toplam boyut, MIME, imza ve geçmiş yazımını doğrula. Gerçek kilit, arşiv yarışı, rollback ve Flyway kontrollerini entegrasyon düzeyinde ayrıca otomatikleştir.
