PDD-065-F/G: Sistem Ayarları ekranının kalan 10–14. kategorilerini ve yapılandırma işlemlerini tamamla.

- Yedekleme sıklığı, saklama süresi, bütünlük ve geri yükleme testi durumlarını mevcut altyapıya bağla.
- Sistem İzleme metrik sıklığı, CPU/RAM/disk eşikleri, API performans eşikleri ve log politikalarını PDD-064 servislerine bağla.
- Jenkins, GitHub, PostgreSQL, Actuator ve JaCoCo entegrasyon durumlarını gerçek verilerden göster. Güvenli bağlantı kontrolü ekle; build veya deploy tetikleme.
- Veri saklama ve gizlilik politikalarını bağla. Yasal, finansal, teknik ve Audit Log kayıtlarını koru. Otomatik veri silme ekleme.
- Bakım modu, planlanan bakım ve sistem duyurularını bağla. Kritik asansör güvenliği kayıtlarına erişimi koru.
- Kategori varsayılanlarına dönme, oturum sonlandırma ve entegrasyon devre dışı bırakma işlemlerini yalnızca mevcut altyapı destekliyorsa etkinleştir.
- Kritik işlemlerde etki özeti, açık onay, yeniden kimlik doğrulama ve Audit Log zorunlu olsun.
- Ayarları dışa aktarma, değişiklik geçmişi, vazgeçme, eski/yeni değer karşılaştırması ve kaydedilmemiş değişiklik uyarılarını tamamla.
- Hassas bilgileri maskele. Desteklenmeyen özellikleri pasif bırak. Şirket izolasyonu ve zorunlu güvenlik politikalarını koru.
- Mevcut V38/V39 altyapısını kullan. Gerekirse V40 migration hazırla, uygulama.

Stitch tasarımını koru. Ayrı ekran oluşturma. Backend compile ve frontend build çalıştır; hata varsa düzeltip doğrula. PDD-F/G prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
