PDD-064-F/G: Sistem İzleme ekranının kalan entegrasyonlarını tamamla.

- Başarısız giriş, yetkisiz erişim, geçersiz JWT ve şirket izolasyonu güvenlik olaylarını gerçek kayıtlara bağla.
- Şirket bazlı API kullanımı, yanıt süresi, hata oranı ve depolama metriklerini göster.
- Teknik loglarda filtreleme, sayfalama ve tekrarlanan hata gruplandırmasını tamamla. Hassas bilgileri backend tarafında maskele.
- Teknik logları Audit Log kayıtlarından ayrı tut.
- Gerçek metrik ve yapılandırılmış eşiklerden sistem uyarıları üret. Mükerrer uyarıları engelle.
- Kesinti geçmişi, erişilebilirlik grafiği ve teknik sistem hareketlerini bağla. Ölçüm olmayan süreleri sağlıklı sayma.
- Yedekleme geçmişi, bütünlük kontrolü ve geri yükleme testi durumunu ayrı göster.
- İzleme yapılandırma özeti ve Sistem Raporu Al işlemini gerçek verilere bağla.
- SUPER_ADMIN yetkilendirmesini, şirket izolasyonunu ve salt okunur yapıyı koru.
- Sahte veri üretme. Veri silme, geri yükleme, terminal veya deploy işlemi ekleme.
- Mevcut servisleri tekrar kullan. Gerekirse V38 migration hazırla, uygulama.

Stitch tasarımını koru. Backend compile ve frontend build birer kez çalıştır. PDD-F/G prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
