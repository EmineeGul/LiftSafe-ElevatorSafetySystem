# PDD-064-H · Sistem İzleme · PARTIAL

2026-12-28 · [Özgün prompt](../prompts/064-H-sistem-izleme-dogrulama.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-064-h)

| Test grubu | Önceki | Eklenen | Geçen |
|---|---:|---:|---:|
| Birim | 467 | 12 | 479 |
| Entegrasyon | 93 | 3 | 96 |
| Toplam | 560 | 15 | 575 |

SLF4J düzeltmesi Maven compile ile doğrulandı. İlk birim koşusunda webhook taklidinin adresi çift eğik çizgi içeriyordu. Adres düzeltildi ve birim paketi baştan çalıştırıldı. Son koşularda hata, başarısızlık veya atlama yok. Entegrasyon betiğinin alt sınırı 96 teste yükseltildi.

Jenkins ve GitHub bağlantıları HTTP bağlantı taklitleriyle sınandı. Entegrasyon testlerinde dış bağlantılar kapatıldı. MockMvc ve geçici PostgreSQL kullanıldı. FinansIT 8, LiftSafeIT 86, Pdd044MigrationIT 2 test geçirdi. Test kümesi kapatıldı. Ana veritabanına dokunulmadı.

| Birleşik JaCoCo | Önceki | Güncel | Değişim |
|---|---:|---:|---:|
| Satır | %80,41 | %81,86 (4396/5370) | +1,45 yüzde puanı |
| Dal | %65,34 | %64,74 (2374/3667) | −0,60 yüzde puanı |

Kapsanan dal sayısı 2028’den 2374’e, toplam dal sayısı 3104’ten 3667’ye çıktı. İki oturumun [JaCoCo HTML](../../backend/target/site/jacoco/index.html), [XML](../../backend/target/site/jacoco/jacoco.xml) ve [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html) sayaçları eşleşti. Panodaki 585 sonucun 10’u eski Selenium kayıtlarıdır. Kaynağı olmayan eski Pdd044MigrationTest XML’i toplama alınmadı.

Manuel tarayıcı, Stitch ve canlı Jenkins doğrulaması kullanıcıya bırakıldı.
