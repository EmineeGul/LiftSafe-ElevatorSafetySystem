# PDD-068-D · Kullanıcı oluşturma

PDD-068-D/E: Super Admin Yeni Kullanıcı Ekle ve Kullanıcı Detayı ekranlarının backend/frontend entegrasyonunu tamamla.



D — Yeni kullanıcı oluşturma:

- Mevcut kullanıcı oluşturma, şirket, abonelik, kota ve güvenlik servislerini tekrar kullan.
- Şirket kullanıcısı ve platform yöneticisi hesap türlerini ayır.
- Gerçek şirket seçimi, abonelik, kullanıcı kotası ve kalan kapasiteyi bağla.
- Kişisel/kurumsal bilgiler, profil fotoğrafı, rol seçimi, salt okunur yetki matrisi, teknik bilgiler, belgeler, bildirimler ve yönetici notlarını bağla.
- Mevcut otomatik e-posta, kullanıcı numarası ve benzersizlik kurallarını koru.
- Güvenli geçici şifre, BCrypt ve zorunlu ilk giriş şifre değişikliğini uygula.
- SUPER_ADMIN oluşturma işlemi ek yetkilendirme ve yeniden kimlik doğrulama gerektirsin.
- Şirket kullanıcısına SUPER_ADMIN rolü atanmasını engelle.
- Kota ve şirket durumu backend tarafında eşzamanlılık güvenli doğrulansın.
- Dinamik sağ özet, form doğrulama ve gerçek kayıt işlemini tamamla. Kayıt atomik olsun ve Audit Log'a işlensin.

E — Kullanıcı detayı:

- SUPER_ADMIN yetkili kullanıcı detay API'sini geliştir.
- Profil kartı, role uygun 6 KPI ve 7 sekmeyi gerçek verilerle bağla.
- Kişisel/kurumsal bilgiler, rol/yetki matrisi, görev performansı, aktif ve tamamlanan görevler, oturum geçmişi, hesap güvenliği, teknik belgeler ve Audit Log entegrasyonunu tamamla.
- Şirket ve görev detay bağlantıları, güvenli belge ön izleme/indirme ve sağ yönetim panelini bağla.
- Şifre, JWT ve oturum anahtarlarını gösterme. Hassas verileri maskele.
- Desteklenmeyen özellikleri pasif bırak; sahte veri üretme.

Ortak:

- Stitch tasarımını, mevcut dört rolü, şirket izolasyonunu ve Şirket Admini işlevlerini koru.
- Migration gerekirse V43 veya sıradaki uygun sürümü hazırla; gerçek DB'ye uygulama.
- Backend compile ve frontend build doğrulaması yap.
- PDD-068-D/E prompt, rapor, indeks ve izlenebilirlik kayıtlarını ayrı güncelle.

Kullanıcı düzenleme, rol değiştirme, hesap pasifleştirme, şifre sıfırlama ve oturum sonlandırma işlemlerini F/G aşamasına bırak. Yeni test, sunucu, Jenkins, Git ve AI Agent işlemi yapma. Minimum token kullan, kısa rapor ver.
