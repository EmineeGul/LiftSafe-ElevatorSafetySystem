PDD-061-F/G: Super Admin Şirket Detayı ekranının kalan yönetim işlemlerini ve güvenlik entegrasyonunu tamamla.

- Şirket durum özeti, hesap güvenliği ve dikkat gerektiren durumları gerçek verilere bağla.
- Son şirket hareketleri zaman çizelgesini şirket kapsamlı Audit Log kayıtlarından oluştur.
- Super Admin dahili notlarını listeleme ve ekleme işlemlerini tamamla. Şirket kullanıcıları erişemesin.
- Şirket aktifleştirme, pasifleştirme ve askıya alma işlemlerinde PDD-059 altyapısını kullan.
- Yönetici ekleme, hesap durumu yönetimi ve güvenli parola sıfırlama işlemlerini mevcut servislerle bağla. Son aktif yönetici korumasını uygula.
- Abonelik, paket ve kota yönetimi işlemlerini mevcut altyapıyla bağla. Değişiklik gerekçesi ve Audit Log zorunlu olsun.
- Rapor dışa aktarma, belge görüntüleme/indirme ve mevcut ekranlara yönlendirme işlemlerini tamamla.
- Altyapısı bulunmayan işlemleri gerekçesiyle pasif bırak. Yeni bağımsız ekran oluşturma.
- Şirket, abonelik ve ödeme durumlarını ayrı yönet. Teknik güvenlik kararlarına müdahale etme, geçmiş kayıtları silme.
- SUPER_ADMIN yetkilendirmesini ve şirket izolasyonunu backend tarafında koru.
- Gerekirse V31 migration hazırla, uygulama.
- Stitch tasarımını koru. Sahte veri veya doğrulanmamış güvenlik göstergesi kullanma.

Backend compile ve frontend build birer kez çalıştır. PDD-F/G prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
