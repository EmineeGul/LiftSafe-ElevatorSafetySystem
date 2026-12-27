# PDD-061-H · Şirket detayı A–G · PARTIAL

27.12.2026 · [Özgün prompt](../prompts/061-H-sirket-detayi-dogrulama.md) · [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-061-h)

## PASS

- JUnit XML ve Maven sonuçlarında 461 birim (+3), 69 entegrasyon (+11), toplam 530 başarılı, 0 hata, 0 atlama. Önceki 10 Selenium sonucu ve kaynağı kaldırılmış Pdd044MigrationTest toplam dışında.
- İzole PostgreSQL ve Pdd044MigrationIT ile V29 → V31 geçişi geçti. Geliştirme ortamında h-migrate.log V30/V31 uygulamasını ve 31 migration doğrulamasını gösteriyor. Tekrar uygulanmadı.
- Chrome canlı API, şirket yöneticisine 403, seçilen şirket detayına 200, finans, belge, dahili not ve audit, yönetici ekleme, parola ve oturum, pasifleştirme, etkinleştirme, kota, abonelik, askıya alma ve XLSX geçti. Şirketler arası veri izolasyonu entegrasyon testlerinde doğrulandı.
- 1440, 768 ve 390 px genişlikte yatay taşma yok. Genel Bakış sırasıyla iki, bir ve bir sütun. 27.docx Stitch görseliyle koyu tema, kimlik kartı, sekiz KPI, sekmeler ve sağ özet sütunu uyumlu. Pilot verisinde operasyon grafikleri boş durumda. Finans tabloları referanstan daha uzun ve sağ sütunun mor geçişi farklı.
- backend/target/site altında jacoco/index.html ve jacoco/jacoco.xml iki oturumu birleştiriyor. Satır 2965/3890 (%76,22), önceki %75,48’e göre +0,74 puan. Dal 1525/2429 (%62,78). quality-dashboard/index.html eski Selenium sonuçlarını ayrı gösteriyor.
- browser061.log önceki Java 23896 ve Vite 75896 süreçlerinin kapandığını, kilit kalmadığını ve geçici PostgreSQL’in durduğunu gösteriyor. Test verileri izole ortamdaydı. Devam aşamasında sunucu başlatılmadı.

## Açık doğrulama

Geliştirme veritabanının V30 öncesi yedeğine ait dosya veya kayıt bulunamadı. Sonradan alınacak V31 yedeği bu adımı doğrulayamaz.
