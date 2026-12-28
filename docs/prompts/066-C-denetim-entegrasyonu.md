PDD-066-B/C: Super Admin İşlem Geçmişi ekranının merkezi backend altyapısını ve gerçek veri entegrasyonunu tamamla.

- Mevcut Audit Log ve işlem geçmişi kaynaklarını incele, mükerrer kayıt sistemi oluşturma.
- SUPER_ADMIN korumalı, salt okunur merkezi Audit Log API'lerini oluştur.
- Gerekirse V40 migration ile ortak kayıt altyapısını hazırla. Mevcut geçmiş kayıtlarını koru.
- İşlem numarası, kullanıcı, rol, şirket, modül, kategori, sonuç, önem derecesi, kaynak, zaman ve correlation ID alanlarını destekle.
- Sekiz KPI, dönem karşılaştırmaları, işlem yoğunluğu ve kategori dağılımı grafiklerini gerçek verilere bağla.
- Dokuz kategori sekmesi, kayıt sayıları, gelişmiş arama, filtreleme, sıralama ve backend sayfalamasını tamamla.
- Sağ detay panelini, eski/yeni değer karşılaştırmasını, değişiklik gerekçesini ve kayıt referanslarını API'ye bağla.
- Başarılı, başarısız, engellenen ve iptal edilen işlemleri ayrı değerlendir. Sistem işlemleriyle kullanıcı işlemlerini ayır.
- Şirket izolasyonunu koru. Parola, JWT, erişim anahtarı ve hassas finansal bilgileri kaydetme veya gösterme. IP adreslerini maskele.
- Düzenleme ve silme API'si oluşturma. Teknik logları Audit Log ile karıştırma. Eksik geçmiş kayıtlarını uydurma.
- Sorgu performansı için gerekli indeksleri ve güvenli filtre sınırlarını oluştur.

Stitch tasarımını koru. Backend compile ve frontend build çalıştır; hata varsa düzeltip doğrula. PDD-B/C prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
