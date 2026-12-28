# PDD-065-H · Sistem Ayarları · PARTIAL

2026-12-28 · [Özgün prompt](../prompts/065-H-sistem-ayarlari-dogrulama.md) · [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-065-h)

| Paket | Önceki | Yeni | Geçen |
|---|---:|---:|---:|
| Birim | 479 | 4 | 483 |
| Entegrasyon | 96 | 11 | 107 |
| Toplam | 575 | 15 | 590 |

Son koşuda hata, başarısızlık ve atlama yok. LiftSafeIT 97, FinansIT 8 ve Pdd044MigrationIT 2 test geçirdi. Entegrasyon betiğinin alt sınırı 107 oldu. MockMvc ile dış bağlantılar kapalı çalışıldı. Geçici PostgreSQL 17 kümesinde Flyway V38/V39 dahil 39 migration uygulandı ve doğrulandı. V39 için on kota tetikleyicisinin varlığı kontrol edildi. Kota sınırını aşan gerçek veri hacmi denenmedi. Geçici kümeler kapatıldı. Ana veritabanına dokunulmadı.

Profil testinin kurucu çağrısı ve V37 beklentisi güncellendi. İlk entegrasyon koşusundaki dosya testi için gerçek profil alan adı kullanıldı. Dosya politikası artık sarmalanmış multipart isteklerini de okuyor. İki paket yeniden çalıştırıldı. Audit satırı çakışması oluşturulduğunda ayar ve sürümün birlikte geri alındığı doğrulandı.

| Birleşik JaCoCo | Önceki | Güncel | Fark (yüzde puanı) |
|---|---:|---:|---:|
| Satır | %81,86 | %81,82 (4680/5720) | −0,04 |
| Dal | %64,74 | %63,04 (2644/4194) | −1,70 |

Önceki koşuya göre kapsanan satır sayısı 284, dal sayısı 270 arttı. Toplam satır sayısı 350, dal sayısı 527 arttı. İki oturumun [HTML](../../backend/target/site/jacoco/index.html), [XML](../../backend/target/site/jacoco/jacoco.xml) ve [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html) sayaçları eşleşti. Panodaki 600 kaydın 10’u eski Selenium sonuçlarıdır ve bu koşuya dahil edilmedi. Kaynağı bulunmayan eski Pdd044MigrationTest XML’i hariç tutuldu.

Manuel tarayıcı, Stitch ve canlı Jenkins kontrolleri kullanıcıda. Arayüzden dışa aktarma ve maskeleme manuel doğrulama bekliyor.
