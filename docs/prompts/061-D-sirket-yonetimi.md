PDD-061-D/E: Super Admin Şirket Detayı ekranının yönetim ve finans bölümlerini gerçek API'lere bağla.

- Önce B/C durumunu kontrol et. Eksik veya başarısız işlemler varsa tamamla.
- Şirket yöneticileri tablosunu rol, hesap durumu, aktivasyon ve son giriş bilgileriyle bağla.
- Abonelik paketi, başlangıç/bitiş tarihi, yenileme süresi ve otomatik yenileme bilgilerini getir.
- Kullanıcı, asansör ve depolama kotalarını gerçek kullanım, kalan kapasite ve yüzde göstergeleriyle bağla.
- Kota renkleri: %80 altı yeşil, %80–89 sarı, %90–99 turuncu, %100 ve üzeri kırmızı.
- Paket kapsamındaki etkin modülleri salt okunur göster. Kaldırılan menüleri geri getirme.
- Son altı aylık finansal performansı, faturaları, tahsilatları, bekleyen ve gecikmiş ödemeleri gerçek kayıtlarla bağla.
- Şirket belgelerini tür, geçerlilik tarihi, doğrulama durumu, güvenli ön izleme ve indirme işlemleriyle bağla.
- Sağ paneldeki abonelik ve finans özetlerini güncelle.
- SUPER_ADMIN yetkilendirmesini ve şirket izolasyonunu koru. Hassas kimlik doğrulama bilgilerini gösterme.
- Mevcut servisleri tekrar kullan. Örnek fiyat, paket, ödeme veya istatistik üretme. Eksik verileri açıkça belirt.
- Gerekirse sıradaki Flyway migration'ını hazırla, uygulama.
- Stitch tasarımını koru. Yönetim işlemlerini F/G aşamasına bırak.

Backend compile ve frontend build birer kez çalıştır. PDD-D/E prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
