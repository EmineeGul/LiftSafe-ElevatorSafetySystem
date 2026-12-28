PDD-065-D/E: Sistem Ayarları ekranının 5–9. kategorilerinin gerçek entegrasyonunu tamamla.

- Önce B/C aşamasındaki değişken adı çakışması düzeltmesini kontrol et.
- Abonelik deneme süresi, yenileme, ek süre, paket değişikliği, fiyat ve kota politikalarını mevcut abonelik servislerine bağla.
- Finans ayarlarını; vergi, vade, numaralandırma, kısmi ödeme, ödeme doğrulama ve iade politikalarına bağla. Geçmiş finansal kayıtları değiştirme.
- Asansör, bakım, arıza ve güvenlik denetimi politikalarını ilgili servislere bağla. Zorunlu teknik güvenlik kuralları kapatılamasın. Uygunluk değerlendirme kuralları salt okunur kalsın.
- Bildirim türü ve kanal matrisini mevcut bildirim altyapısına bağla. Yapılandırılmamış e-posta/SMS servislerini pasif bırak.
- Dosya boyutu, uzantı, depolama kotası ve erişim politikalarını backend tarafında uygula. Şirket izolasyonu ve zorunlu dosya doğrulamaları kapatılamasın.
- Ayar değişikliklerinde mevcut kayıtları koru. Sürüm kontrolü, atomik kayıt, yeniden kimlik doğrulama ve Audit Log altyapısını tekrar kullan.
- Desteklenmeyen özellikleri çalışıyor gibi gösterme. Gerekirse V39 migration hazırla, uygulama.

Stitch tasarımını koru. Backend compile ve frontend build çalıştır. Derleme hatası varsa düzelt ve yeniden doğrula. PDD-D/E prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
