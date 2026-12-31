# PDD-082 · Konu ve modül dizini

2026-12-31 · [Özgün prompt](../prompts/082-pdd-hiyerarsisi.md) · [Dizin](../../prompts/README.md) · [Arşiv](../../prompts/history/README.md)

16 modülün her biri altı belgeye ayrıldı. [28 controller](../../backend/src/main/java/com/liftsafe) ve [31 sayfa](../../frontend/src/pages) için kapsam kontrolü yapıldı. [Ekran dizini](../../prompts/screens/README.md) ayrıca yerleşim içindeki görünümleri içerir. Eski kayıtlar yerinde bırakıldı.

Bağlantı hedefleri, bölüm çapaları, modül dosyaları ve ajan durumları statik olarak kontrol edildi. [376 satır](../../prompts/traceability.md) için #75 ajan dağılımı korundu. #76 geçişleri eksik eşlemeleri kapatmadı. PDD aileleri konuya göre gruplandı. Tekil gereksinimlerin geçmiş kökeni ve işlevsel kabulü yeniden doğrulanmadı. Build, test ve Groq çalıştırılmadı.

[Dizin](../../prompts/README.md) · [PDD-081](../../prompts/history/README.md#pdd-081) · [Gereksinim ve test eşlemeleri](../../prompts/traceability.md) · [#76 test raporu](081-B-final.md) · [#75 kanıtları](081-B-matris.md)

Genel durum PARTIAL · 376 kayıtta 280 doğrulanmış, 50 kısmi, 46 eksik. Modül kabulü için satır kanıtını kontrol edin.

## Arşiv bağlantılarındaki istisnalar

[PDD-057-C2](057-C2-selenium.md) ve [PDD-057-C4](057-C4-selenium.md) raporlarının işaret ettiği Surefire XML çıktıları yerel backend/target dizininde bulunamadı. Arşiv değiştirilmedi. [BakimArizaE2E](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java) · [PlatformE2E](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java) kaynakları incelenebilir. Bunlar geçmiş çalıştırma çıktısının yerini tutmaz.
