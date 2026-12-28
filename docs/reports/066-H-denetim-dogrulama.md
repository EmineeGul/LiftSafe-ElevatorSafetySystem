# PDD-066-H · Merkezi Audit Log · PARTIAL

2026-12-28 · [Özgün prompt](../prompts/066-H-denetim-dogrulama.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-066-h)

| Paket | Önceki | Eklenen | Geçen |
|---|---:|---:|---:|
| Birim | 483 | 4 | 487 |
| Entegrasyon | 107 | 11 | 118 |
| Toplam | 590 | 15 | 605 |

Son koşuda hata, başarısızlık veya atlama yok. LiftSafeIT 108, FinansIT 8, Pdd044MigrationIT 2 test geçirdi. Entegrasyon alt sınırı 118 oldu. Flyway V40–V42 dahil 42 migration geçici PostgreSQL 17 kümesinde uygulandı. MockMvc kullanıldı. İki geçici küme de kaldırıldı.

V42 korumaları nedeniyle kalıcı test verileri küme ile temizleniyor. İlk koşuda notYazariVeGecmis testindeki bağımsız giriş işlemi kullanıcıyı göremedi. Test kullanıcısı girişten önce kaydedildi ve yalnız entegrasyon paketi tekrar çalıştırıldı. Üretim kodu değişmedi.

Geçerli ve değiştirilmiş kayıtların SHA-256 denetimi, hata kaydının geri alma sonrası kalıcılığı, şirket ve yetki sınırları, KPI, maskeleme, üç rapor biçimi ve tekil aktarım kaydı doğrulandı. 1.000 ve 1.001 satır sınırları ortak aktarım yolunda CSV ile ölçüldü.

[JaCoCo HTML](../../backend/target/site/jacoco/index.html) · [XML](../../backend/target/site/jacoco/jacoco.xml) · [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html)

Birleşik kapsam birim koşusunu ve iki entegrasyon koşusunu içerir. Satır kapsamı %81,82’den %82,37’ye (4.879/5.923), dal kapsamı %63,04’ten %63,69’a (2.763/4.338) yükseldi. Eski 10 Selenium sonucu güncel toplama dahil edilmedi. Manuel tarayıcı ve Stitch doğrulaması kullanıcıda.
