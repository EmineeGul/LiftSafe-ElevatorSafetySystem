PDD-056-F/G: Kullanıcı Detay Sayfasının kalan işlemlerini tamamla ve A–G doğrulamasını gerçekleştir.

- Üç noktalı işlem menüsünü mevcut yetkili API ve ekranlara bağla. Parola sıfırlama, zorunlu parola değişikliği, aktifleştirme/pasifleştirme ve işlem geçmişini tamamla.
- Kullanıcı düzenleme, rol yönetimi ve görev atama için mevcut altyapıyı kullan. Altyapısı olmayan işlemleri pasif bırak ve raporla. Yeni ekran oluşturma.
- Kendi yönetici yetkisini kaldırma, son aktif yöneticiyi pasifleştirme, açık görev ve şirket izolasyonu kurallarını koru.
- V25 migration'ını önce izole PostgreSQL'de doğrula. Başarılıysa geliştirme DB'sine yedek alarak uygula.
- Chrome üzerinden Stitch görsel uyumu, masaüstü/mobil düzen, 8 sekme, grafikler, görev bağlantıları, belge işlemleri, yönetici notları ve güvenlik işlemlerini doğrula.
- Eksik anlamlı JUnit ve entegrasyon testlerini yaz. Şirket izolasyonu, yetkilendirme, istatistik hesaplamaları, belge güvenliği, yönetici notları ve hesap işlemlerini kapsa.
- Mevcut 444 birim ve 41 entegrasyon testini koru. Mükerrer test yazma.
- Tüm birim ve entegrasyon testlerini çalıştır. JaCoCo raporunu güncelle. Bulunan hataları gider, testleri gevşetme.
- PDD-F/G, README ve izlenebilirliği güncelle. Tüm kapsam içi kontroller başarılıysa PDD-056'yı kapat; eksik varsa PARTIAL bırak.
- Test verilerini temizle ve yalnızca başlattığın geçici süreçleri kapat.

Selenium, AI Agent, deploy ve Git işlemi yapma. Minimum token kullan. Önceki/sonraki test sayıları, PASS/FAIL, JaCoCo oranları, migration, canlı doğrulama ve port durumunu kısa raporla.
