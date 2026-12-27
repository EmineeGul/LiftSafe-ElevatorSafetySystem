PDD-063-D/E: Ödeme ve Finans Yönetimi ekranının tahsilat ve alacak yönetimini tamamla.

- Yedi yönetim sekmesini, fatura/ödeme tablolarını, filtreleri, sıralama ve sayfalamayı gerçek API'lere bağla.
- Fatura oluşturma, belge indirme, ödeme kaydetme ve ödeme geçmişi altyapısını tamamla.
- Kısmi ödeme, kalan borç, vade ve gecikme hesaplamalarını BigDecimal ile gerçekleştir.
- Gecikmiş alacaklar, alacak yaşlandırma ve yaklaşan 7/15/30 günlük tahsilatları bağla.
- Manuel ödeme ve dekont inceleme, doğrulama ve reddetme işlemlerini tamamla. Dekont yüklenmesini ödeme doğrulaması sayma.
- Mükerrer ödeme, fazla tahsilat ve eşzamanlı işlem kontrollerini uygula.
- Başarısız ödeme kayıtlarını ve mevcut altyapı destekliyorsa ödeme hatırlatmalarını bağla.
- SUPER_ADMIN yetkisini, şirket izolasyonunu, finansal kayıt bütünlüğünü ve Audit Log'u koru.
- Gerçek ödeme sağlayıcısı yoksa işlem gerçekleşmiş gibi gösterme.
- Yeni ekran veya modal oluşturma. İade ve kapsamlı raporlama işlemlerini F/G aşamasına bırak.
- Mevcut servisleri tekrar kullan. Gerekirse V36 migration hazırla, uygulama.

Stitch tasarımını koru. Backend compile ve frontend build birer kez çalıştır. PDD-D/E prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
