# PDD-009 – Test Şirketi, Kullanıcı ve Giriş Entegrasyonu

- PDD numarası: PDD-009
- Başlık: Test Şirketi, Kullanıcı ve Giriş Entegrasyonu
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinde geliştirilen JWT kimlik doğrulama sisteminin gerçek frontend ile çalışmasını sağla.

Yalnızca LiftSafe geliştirme ortamında kullanılacak bir test şirketi ve SIRKET_ADMIN rolüne sahip test kullanıcısı oluştur.

Test kullanıcısının oluşturulması açıkça etkinleştirilen geliştirme yapılandırmasına bağlı olmalıdır.

Test kullanıcısının parolasını kaynak kod içerisine yazma.

Parola için LIFTSAFE_TEST_ADMIN_PASSWORD ortam değişkenini kullan.

Parolayı BCrypt ile hashleyerek sakla.

Gerçek parolayı loglara veya API yanıtlarına yazma.

Test şirketi ve kullanıcı oluşturma işlemi idempotent olmalıdır. Uygulama yeniden başlatıldığında aynı kayıtlar tekrar oluşturulmamalıdır.

Gerekli şirket, kullanıcı ve rol ilişkilerini PostgreSQL içerisinde oluştur.

Başka projelerin veritabanlarını kullanma.

Mevcut CRM projesinin veritabanına müdahale etme.

Frontend tarafında mevcut giriş ekranını backend ile entegre et.

KimlikDogrulamaServisi.js veya mevcut mimariye uygun API servis katmanını kullan.

Giriş formundan alınan e-posta ve parola bilgilerini POST /api/auth/giris endpointine gönder.

Başarılı giriş sonucunda:

- JWT bilgisini güvenli oturum mekanizmasıyla yönet.
- Kullanıcı bilgilerini oturum durumuna aktar.
- Kullanıcının şirket bilgilerini aktar.
- Rol bilgilerini dikkate al.
- Şirket yöneticisini ilgili yönetim ekranına yönlendir.

Başarısız giriş sonucunda uygun hata mesajını göster.

İstek devam ederken tekrar eden form gönderimlerini engelle.

Çıkış işlemi için oturum bilgilerinin temizlenmesini sağla.

JWT bilgisini gereksiz yere kalıcı tarayıcı depolamasına yazma.

Mevcut giriş ekranının Stitch tasarımını bozma.

Backend ve frontend bağlantısını doğrula.

PostgreSQL içerisinde test şirketinin, kullanıcının ve rol ilişkisinin doğru oluşturulduğunu kontrol et.

Not: Güvenlik nedeniyle geçmişte kullanılan gerçek test parolası ve gizli kimlik doğrulama bilgileri bu arşiv kaydına dahil edilmemiştir.
