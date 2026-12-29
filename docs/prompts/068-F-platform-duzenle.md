# PDD-068-F · Kullanıcı bilgilerini düzenleme

PDD-068-F/G: Super Admin kullanıcı düzenleme ve kritik hesap yönetimi işlemlerini tamamla.



F — Kullanıcı bilgilerini düzenleme:

- SUPER_ADMIN yetkili kullanıcı güncelleme API'sini geliştir.
- Mevcut kişisel, kurumsal, teknik bilgiler, profil fotoğrafı, belgeler ve bildirim tercihlerini forma bağla.
- Kullanıcı numarası ve şirket bilgisi salt okunur olsun. Şirketler arası aktarım yapma.
- Mevcut/yeni rol karşılaştırması, yetki matrisi, değişiklik etki analizi ve dinamik sağ özet panelini çalıştır.
- E-posta benzersizliği, rol uyumluluğu, zorunlu gerekçe ve eşzamanlı güncelleme kontrollerini uygula.
- Kaydedilmemiş değişiklik uyarısı, değişiklik inceleme, vazgeçme ve gerçek güncelleme işlemlerini tamamla.
- Başarılı güncellemede kullanıcı detayına yönlendir.

G — Kritik hesap yönetimi:

- Hesap etkinleştirme/pasifleştirme, kilit kaldırma, şifre sıfırlama ve oturum sonlandırma işlemlerini mevcut güvenlik altyapısıyla geliştir.
- Kritik rol ve hesap değişikliklerinde yeniden kimlik doğrulama ve zorunlu gerekçe iste.
- Son yetkili SUPER_ADMIN ve son şirket yöneticisi hesabını koru.
- Kendi hesabını pasifleştirme, yetki yükseltme ve şirket kullanıcısına SUPER_ADMIN rolü atama işlemlerini engelle.
- Aktif görevleri, geçmiş teknik kayıtları ve şirket izolasyonunu koru.
- Rol, şifre ve hesap durumu değişikliklerinde mevcut oturumları güvenli şekilde geçersiz kıl.
- BCrypt, zorunlu ilk giriş parola değişikliği ve LIFTSAFE_SUPER_ADMIN_CREATORS güvenlik politikasını koru.
- Kritik işlemleri eski/yeni değer, gerekçe, aktör, tarih ve sonuç bilgileriyle Audit Log'a kaydet. Hassas bilgileri maskele.
- Desteklenmeyen işlemleri çalışıyor gibi gösterme.

Ortak:

- Stitch tasarımını ve mevcut Şirket Admini işlevlerini koru.
- V43 migration ile uyumluluğu kontrol et. Gerekirse V44 hazırla; gerçek DB'ye uygulama.
- Backend compile ve frontend build doğrulaması yap.
- PDD-068-F/G prompt, rapor, indeks ve izlenebilirlik kayıtlarını ayrı güncelle.

Yeni test, sunucu, Jenkins, Git ve AI Agent işlemi yapma. Gereksiz refactoring yapma. Minimum token kullan, kısa sonuç raporu ver.
