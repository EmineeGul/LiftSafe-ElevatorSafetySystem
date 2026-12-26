PDD-055-F: Yeni Kullanıcı Ekle ekranının A–E aşamalarını doğrula ve eksik testlerini tamamla.

- V23–V24 migration'larını önce izole PostgreSQL üzerinde doğrula, başarılıysa mevcut geliştirme DB'sine veri kaybı olmadan uygula.
- Chrome üzerinden Stitch görsel uyumunu, responsive düzeni ve gerçek kullanıcı oluşturma akışını doğrula.
- Otomatik e-posta, Türkçe karakter dönüşümü, e-posta çakışması, kullanıcı numarası, rol atama, fotoğraf/belge yükleme ve form doğrulamalarını kontrol et.
- Oluşturulan kullanıcıyla giriş yap; zorunlu parola değişikliği, pasif hesap engeli, şirket izolasyonu ve yetkileri doğrula.
- Eksik anlamlı JUnit ve entegrasyon testlerini yaz. Yetkisiz kayıt, SUPER_ADMIN atama engeli, eşzamanlı kayıt, benzersizlik, BCrypt, dosya güvenliği ve ilk giriş kurallarını kapsa.
- Mevcut 435 birim ve 32 entegrasyon testini koru. Mükerrer test yazma.
- Tüm JUnit ve entegrasyon testlerini çalıştır, JaCoCo raporunu güncelle.
- Bulunan hataları gider; testleri gevşetme. Test verilerini güvenli temizle.
- PDD, README ve izlenebilirliği güncelle. Tüm kontroller başarılıysa PDD-055'i kapat; eksik varsa PARTIAL bırak.
- Yalnızca başlattığın geçici süreçleri kapat.

Selenium, AI Agent, deploy ve Git işlemi yapma. Minimum token kullan. Önceki/sonraki test sayıları, PASS/FAIL, JaCoCo oranları, migration ve canlı doğrulama sonuçlarını kısa raporla.
