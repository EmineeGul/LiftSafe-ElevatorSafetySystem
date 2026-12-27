# PDD-063-H · Ödeme ve Finans Yönetimi · PARTIAL

2026-12-27 · [Özgün prompt](../prompts/063-H-finans-dogrulama.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-063-h)

| Grup | Önceki | Yeni | Geçen |
|---|---:|---:|---:|
| Birim | 464 | 3 | 467 |
| Entegrasyon | 81 | 12 | 93 |
| Toplam | 545 | 15 | 560 |

Son koşuda hata, başarısızlık veya atlama yok. FinansController ortak HTTP hata yönetimine eklendi. Önceki kısmi tahsilat testinde kesinleşmiş kayıtlar V35 ile uyumlu olarak açıkça doğrulandı. İlk koşuda yeni dekont testinin reddedilmiş referansı yeniden kullanması benzersizlik kuralına takıldı. İkinci ödeme ayrı referansla kaydedildi ve her iki grup baştan çalıştırıldı.

Geçici PostgreSQL 17 kümesinde boş şemaya V1–V37 uygulandı. Ayrı V34 şemasındaki tahsilat V35–V37 sonrasında korundu. Flyway doğrulandı ve ikinci geçişte sıfır migration uygulandı. Eşzamanlı iki ödeme isteğinden biri kabul edildi, diğeri 409 aldı. Audit kaydı çakışınca doğrulama geri alındı. Kümeler kapatıldı. Ana veritabanına dokunulmadı.

PDFBox fatura metnini ve rapor PDF’lerini okudu. Sekiz raporun 24 çıktısında PDF metni, Excel hücreleri ve UTF-8 CSV içeriği kontrol edildi.

| Birleşik JaCoCo | Önceki | Güncel | Değişim |
|---|---:|---:|---:|
| Satır | %77,79 | %80,41 (3777/4697) | +2,62 yüzde puanı |
| Dal | %64,54 | %65,34 (2028/3104) | +0,80 yüzde puanı |

İki oturumun [JaCoCo HTML](../../backend/target/site/jacoco/index.html), [XML](../../backend/target/site/jacoco/jacoco.xml) ve [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html) sonuçları eşleşti. Panodaki 570 sonucun 10'u eski Selenium kayıtlarıdır. Kaynağı bulunmayan eski Pdd044MigrationTest XML'i sayılmadı. Manuel tarayıcı ve Stitch doğrulaması kullanıcıya bırakıldı.
