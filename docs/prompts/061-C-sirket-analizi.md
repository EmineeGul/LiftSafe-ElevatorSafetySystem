PDD-061-B/C: Super Admin Şirket Detayı ekranının backend altyapısını ve analitik veri entegrasyonunu tamamla.

- PDD-058/059/060 servislerini tekrar kullan. SUPER_ADMIN korumalı, şirket ID bazlı detay API oluştur.
- Şirket kimlik kartı, kurumsal bilgiler, iletişim, faaliyet alanları, kayıt ve güncelleme bilgilerini gerçek verilere bağla.
- Şirket, abonelik ve ödeme durumlarını ayrı göster.
- Sekiz KPI kartını gerçek veritabanı sorgularına bağla.
- Son altı aylık kullanıcı/asansör büyümesi, kullanıcı rol dağılımı, asansör uygunluk dağılımı ve operasyonel performans grafiklerini bağla.
- Tarih aralığı filtresini işlevsel yap.
- Geciken bakım, açık kritik arıza, bekleyen güvenlik denetimi ve kritik teknik bulgu sayılarını hesapla.
- Yalnızca seçilen şirkete ait toplulaştırılmış verileri getir. Super Admin teknik uygunluk kararlarını değiştiremesin.
- Geçmiş veri bulunmuyorsa grafik üretme. Sıfır değer ile veri eksikliğini ayır.
- Gereksiz sorguları, N+1 problemlerini ve mükerrer servisleri önle.
- Mevcut Stitch tasarımını koru. Gerekirse V30 migration hazırla, uygulama.

Backend compile ve frontend build birer kez çalıştır. PDD-B/C prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
