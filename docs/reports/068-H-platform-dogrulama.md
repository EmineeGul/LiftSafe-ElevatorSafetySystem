# PDD-068-H · Super Admin kullanıcı yönetimi

29.12.2026 · [Prompt](../prompts/068-H-platform-dogrulama.md) · [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-068-h)

**Otomatik doğrulama geçti.** İlk koşuda altı iş kuralı istisnası HTTP yanıtına dönüşmedi. PlatformKullaniciController mevcut AsansorHataYonetimi kapsamına eklendi. Beklenen 403 ve 409 kontrolleri korunarak paketler tekrar çalıştırıldı. Doğrudan integration.ps1 -Coverage çıkış kodu 0.

- 487 birim ve 128 entegrasyon testi geçti. Hata, başarısız ve atlanan test yok. 10 yeni entegrasyon testi dahil.
- Önceki 20 Selenium sonucu korundu. XML dosyasının SHA-256 özeti değişmedi. [Dashboard](../../backend/target/site/quality-dashboard/index.html) toplamı 635. Kaynak dosyası bulunmayan eski Pdd044MigrationTest raporu toplama dahil edilmedi. Güncel Pdd044MigrationIT paketinin iki testi geçti.
- [JaCoCo HTML](../../backend/target/site/jacoco/index.html) ve [XML](../../backend/target/site/jacoco/jacoco.xml) birleşik satır 5105/6363 (%80,23), dal 2879/4688 (%61,41).
- PostgreSQL 17 geçici kümelerinde Flyway V43 ve V44 uygulandı, 44 geçiş doğrulandı. Gerçek veritabanına dokunulmadı. Geçici PostgreSQL PID’leri 5352, 25940 ve 10112 kapandı. Dizinler temizlendi. 65077, 55240, 51906, 8085 ve 5175 dinleyicisiz.
- Chrome ve Stitch karşılaştırması kullanıcıda. Yeni merkezi ekranların tarayıcı akışları ve eşzamanlı yük altında yarış koşulları doğrulanmadı. Eski sürüm reddi ardışık isteklerle sınandı.
