PDD-056-B/C: Kullanıcı Detay Sayfası için mevcut backend altyapısını kullanarak gerçek API ve frontend entegrasyonunu geliştir.

- Yalnızca SIRKET_ADMIN kendi şirketindeki kullanıcıları görüntüleyebilsin. Backend şirket izolasyonu zorunlu olsun.
- Kimlik kartı, profil fotoğrafı, kişisel/kurumsal bilgiler ve 6 istatistik kartını gerçek verilere bağla.
- Bakım, arıza ve güvenlik denetimi görevlerini mevcut kayıtlarla ilişkilendir.
- Aktif, bekleyen, geciken ve tamamlanan görevleri doğru sınıflandır. Mükerrer sayımı engelle.
- Son 6 aylık görev performansı, görev türü dağılımı ve zamanında tamamlama oranını gerçek kayıtlardan hesapla.
- Genel Bakış, Kişisel Bilgiler, Atanmış Görevler ve Operasyonel Performans sekmelerini tamamla.
- Tarih filtrelerini, görev detay bağlantılarını ve mevcut rapor bağlantılarını bağla.
- Personel müsaitliğini gerçek görev kayıtlarından göster. Hesap durumu ile görev durumunu ayrı tut.
- Eksik verileri uydurma. Performans göstergelerini teknik güvenlik veya yeterlilik puanı olarak kullanma.
- Parola, hash ve token bilgilerini API yanıtlarına dahil etme.

Mevcut mimariyi ve Stitch tasarımını koru. Gerekirse V25 migration hazırla, uygulama. Backend compile ve frontend build birer kez çalıştır. PDD-B/C kayıtlarını ayrı güncelle. Test, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
