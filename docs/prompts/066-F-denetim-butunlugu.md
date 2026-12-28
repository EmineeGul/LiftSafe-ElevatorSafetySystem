# PDD-066-F — Denetim güvenliği ve bütünlüğü

PDD-066-F/G: Merkezi Audit Log ekranının kalan güvenlik, bütünlük ve raporlama işlemlerini tamamla.

- V40/V41 altyapısını tekrar kullan. Kayıtları yetkisiz değiştirme ve silme işlemlerine karşı koru.
- Audit Log bütünlük doğrulama mekanizmasını tamamla. Gerçek doğrulama yapılmadan kayıtları Doğrulandı gösterme.
- Toplam kayıt, en eski/yeni kayıt, saklama politikası, arşivleme ve son bütünlük kontrolü bilgilerini bağla.
- Parola, JWT, erişim anahtarı, hassas finansal bilgiler ve kişisel verilerin maskelemesini backend, detay paneli ve dışa aktarma işlemlerinde uygula.
- Excel, CSV ve PDF denetim raporlarını mevcut raporlama altyapısını kullanarak oluştur.
- Dışa aktarmada aktif filtreleri, tarih aralığını, şirketi, kategoriyi ve önem derecesini koru.
- Rapor numarası, oluşturulma zamanı, yönetici, filtreler ve toplam kayıt sayısını ekle.
- Dışa aktarma işlemlerini backend tarafında yetkilendir ve Audit Log'a kaydet. Mükerrer kayıt ve sınırsız veri aktarımını önle.
- Şirket izolasyonunu ve salt okunur yapıyı koru. Otomatik kayıt silme, düzenleme veya ayrı ekran ekleme.
- Desteklenmeyen özellikleri pasif bırak. Gerekirse V42 migration hazırla, uygulama.

Stitch tasarımını koru. Backend compile ve frontend build çalıştır; hata varsa düzeltip doğrula. PDD-F/G prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
