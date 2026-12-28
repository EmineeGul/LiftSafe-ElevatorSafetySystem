# PDD-064-C — Sistem İzleme metrik entegrasyonu

[Özgün ortak prompt](../prompts/064-C-sistem-izleme-metrik.md) · 2026-12-28

Mevcut ekran [PDD-064-B](064-B-sistem-izleme-api.md) verilerine bağlandı. Sekiz KPI, altı grafik, JVM, HikariCP, servisler, HTTP dağılımı ve modül yüzdelikleri gösterilir. Grafik başına en çok 120 nokta döner. Sistem değerleri her dilimin son örneğidir. API süreleri dilim boyunca toplanır. Hata oranı 5xx yanıtlarını esas alır.

Dönem, mevcut ortam, elle ve otomatik yenileme, ilk ve son ölçüm zamanı bağlandı. Diğer ortamlar pasif. Dış servislerin ölçümleri mevcut değil.

npm.cmd run build bir kez başarılı. Vite 500 kB uyarısı verdi. Test ve sunucu çalıştırılmadı. Canlı veri ve Stitch karşılaştırması doğrulanmadı.
