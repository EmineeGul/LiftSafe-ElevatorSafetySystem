PDD-065-B/C: Sistem Ayarları backend altyapısını ve ilk dört kategorinin gerçek entegrasyonunu tamamla.

- SUPER_ADMIN korumalı ayar okuma, doğrulama ve güncelleme API'lerini oluştur.
- V38 migration ile tip güvenli, sürümlü ve kalıcı platform ayarları altyapısını hazırla. Mevcut varsayılan davranışları koru.
- Genel platform, şirket/multi-tenant, kimlik doğrulama, güvenlik ve rol politikalarını bağla.
- Şifre, JWT süreleri, hesap kilitleme ve ilk giriş politikalarını desteklenen mevcut servislerde gerçekten uygula.
- Platform ve şirket ayarlarını birbirinden ayır. Şirket izolasyonu, Audit Log, zorunlu güvenlik kuralları ve SUPER_ADMIN yetkileri değiştirilemez olsun.
- Desteklenmeyen 2FA, oturum yönetimi ve özel rol özelliklerini pasif bırak.
- Backend doğrulaması, değer sınırları, eşzamanlı güncelleme kontrolü ve atomik kayıt sağla.
- Kritik değişikliklerde yeniden kimlik doğrulama zorunlu olsun.
- Audit Log'a eski/yeni değer, yönetici, tarih ve değişiklik gerekçesini kaydet. Hassas bilgileri kaydetme veya gösterme.
- Sağ özet panelini, değişiklik karşılaştırmasını, doğrulama durumunu ve desteklenen alanların kaydetme işlemini gerçek API'ye bağla.

Stitch tasarımını koru. Mevcut servisleri tekrar kullan. Backend compile ve frontend build birer kez çalıştır. PDD-B/C prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
