PDD-060-D/E: Yeni Şirket Oluştur ekranının kalan yapılandırma bölümlerini gerçek backend API'lerine bağla.

- Abonelik paketleri, başlangıç/bitiş tarihi, faturalandırma dönemi, deneme süresi, indirim ve yenileme tercihlerini tamamla.
- Kullanıcı, asansör ve depolama kotalarını paketlere bağla. Özel kota değişikliğinde gerekçe zorunlu olsun.
- Modül yetkilerini backend tarafında uygula. Kritik güvenlik ve Audit Log özellikleri kapatılamasın. Kaldırılan modülleri geri getirme.
- Fatura bilgileri, ödeme yöntemi, ödeme durumu ve finansal hesaplamaları bağla. Doğrulanmamış ödemeyi başarılı gösterme.
- Şirket logosu ve belgeler için güvenli yükleme, sürükle-bırak, ön izleme, kaldırma, dosya türü ve boyut kontrollerini tamamla.
- Başlangıç ayarları, varsayılan roller, kontrol listeleri ve Super Admin notlarını bağla.
- Sağ panelde abonelik, kota, finans ve kayıt kontrollerini dinamik güncelle.
- Mevcut servisleri tekrar kullan. Örnek fiyatları gerçek veri olarak kaydetme. Şirket, abonelik ve ödeme durumlarını ayrı tut.
- SUPER_ADMIN yetkilendirmesini, şirket izolasyonunu ve atomik kayıt altyapısını koru.
- Gerekirse V29 migration hazırla, uygulama. Nihai şirket oluşturma işlemini F aşamasına bırak.

Backend compile ve frontend build birer kez çalıştır. PDD-D/E kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
