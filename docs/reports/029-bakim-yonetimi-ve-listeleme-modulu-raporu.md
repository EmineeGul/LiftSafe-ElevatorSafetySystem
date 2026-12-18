# PDD-029 · Bakım Yönetimi ve Listeleme

2026-12-19 · [Özgün prompt](../prompts/029-bakim-yonetimi-ve-listeleme-modulu.md) · [Modül ve API sözleşmesi](../modules/bakim-yonetimi/README.md)

Şirket yöneticisinin gerçek bakım kayıtlarını incelemesi için salt okunur listeleme, istatistik ve Dashboard bağlantısı geliştirildi.

## Dosyalar

- Yeni frontend dosyaları (frontend/src) — pages/BakimYonetimiSayfasi.jsx, components/bakim/BakimFiltreleri.jsx, BakimPerformansGrafigi.jsx ve BakimTablosu.jsx, hooks/useBakimListeleme.js, services/BakimServisi.js, styles/bakim-yonetimi.css.
- Güncellenen frontend — layouts/SirketAdminLayout.jsx, pages/DashboardSayfasi.jsx, components/asansor/Sayfalama.jsx, components/dashboard altında BakimDenetimGrafigi.jsx, YaklasanIslemlerTablosu.jsx ve HizliIslemler.jsx.
- Yeni backend dosyaları (com.liftsafe) — controller/BakimController.java, dto/Bakim.java, service/BakimServisi.java ve repository/BakimRepository.java. Listeleme için JDBC ve DTO kullanıldı. Geçmişin yalnızca şeması hazırlandı.
- Güncellenen backend — config/GuvenlikYapilandirmasi.java, exception/AsansorHataYonetimi.java, repository/AsansorRepository.java, service/AsansorServisi.java ve unit/service/AsansorArsivServisiTest.java.
- [V6__bakim_yonetimi_tablolari.sql](../../backend/src/main/resources/db/migration/V6__bakim_yonetimi_tablolari.sql) bakimlar ve bakim_islem_gecmisi tablolarını ekler. Önceki migration dosyaları korunmuştur.
- Prompt, rapor ve modül indeksleri, mimari, gereksinimler, izlenebilirlik, veri modeli, ER diyagramı, sözlük, migration geçmişi ve test belgeleri güncellendi. FR-07 kısmen karşılandı. FR-15, NFR-07, BR-07 ve DR-05 eklendi.

## Davranış

GET /api/bakimlar ve aynı kökün /istatistikler, /performans, /yaklasan, /filtre-secenekleri uçları şirketi SIRKET_ADMIN oturumundan alır. Birleşik yabancı anahtarlar şirketler arası bağlantıları reddeder.

İstanbul gününden önce planlanmış ve başlamamış işler GECIKTI sayılır. Başlamış işin gecikmesi ayrı gösterilir. Her kayıt tek durum kartına girer. Uyarı farklı asansör sayısını verir. Dashboard yaklaşan ve geciken bakım kartlarını, yaklaşan işlemler tablosunu ve performans grafiğini bakım servisinden alır. Grafik plan ve bitiş aylarını ayrı sayar. Plan günü sonunda başlamamış ve o güne kadar iptal edilmemiş işler plan ayının gecikmesidir. Geçmiş plan revizyonları bilinmez.

AsansorServisi kilitli asansörde açık iş varsa arşivlemeyi HTTP 409 ile reddeder. Kalıcı silme engeli korunur. Arşivdeki tamamlanmış kayıtlar geçmişte kalır. Yeni planlar yalnız aktif asansörler içindir. Asansör tarihleri ve uygunluk bilgileri değiştirilmez.

## Doğrulama

- İlk sandbox denemesi Maven bağımlılığına erişemedi. Sonraki çalıştırmada iki parametrik arşiv senaryosunda Mockito beklenmeyen çağrı bildirdi. Başarılı arşivlemede şirket ve asansör kimlikleriyle acikBakimVar çağrısının doğrulaması eklendi. Assertion kaldırılmadı.
- mvn.cmd test ve mvn.cmd package sonuçlarının her biri 199 test, 0 başarısızlık, 0 hata, 0 atlama, BUILD SUCCESS. Spring Boot JAR üretildi. npm.cmd run build başarılı.
- PostgreSQL 17.9 geçici tek kullanıcı ortamında V1–V6 SQL doğrudan çalıştırıldı. Yeni iki tablo boştu. Ayrı geçici çalıştırmada iki yapay şirketin birer bakımından ilk şirket için aralık ayı grafiği bir plan ve bir gecikme, asansör seçeneği yalnız T1 döndürdü. Ortamlar kaldırıldı. Mevcut veritabanına bağlanılmadı. Flyway çalıştırıcısı doğrulanmadı.
- Başsız Chrome, 1440×900, yapay yanıtlar ve yerel paket ile gecikme etiketi, tablo genişliği (1133/1133), durum sekmesi, tarih sıralaması, ikinci sayfa, arama ile ilk sayfaya dönüş ve sonuçsuz arama mesajı doğrulandı. Görsel piksel karşılaştırması yapılmadı.
- HTTP/JWT, gerçek API ile tarayıcı, Selenium, açık işte arşiv reddi, arşivli geçmiş, tüm boş ve hata senaryoları uçtan uca doğrulanmadı. Spring Boot ve Vite sunucusu açılmadı.
- Yeni birim testleri PDD-030'a bırakıldı. Ortak dışa aktarma altyapısı bulunmadığından dışa aktarma pasiftir. Planlama, düzenleme, atama, başlatma, gerçekleştirme, detay, kontrol listesi, iptal, takvim ve rapor sonraki aşamalardadır.
