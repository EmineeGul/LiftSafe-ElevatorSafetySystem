# PDD-008 – Spring Security ve JWT Kimlik Doğrulama

- PDD numarası: PDD-008
- Başlık: Spring Security ve JWT Kimlik Doğrulama
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin backend kimlik doğrulama ve yetkilendirme altyapısını geliştir.

Mevcut teknolojiler:

- Java 17
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Flyway

Mevcut Entity, Repository ve Service katmanlarını kullan.

Spring Security ile JWT tabanlı kimlik doğrulama sistemi oluştur.

Parolaları BCrypt kullanarak güvenli şekilde sakla ve doğrula.

JWT imzalama anahtarını kaynak kod içerisinde sabit olarak tanımlama. Ortam değişkenleri üzerinden yönet.

Oturum yönetimi stateless olmalıdır.

Giriş endpointi:

POST /api/auth/giris

Giriş isteğinde e-posta adresi ve parola alınmalıdır.

Kimlik doğrulama sırasında:

- Kullanıcının kayıtlı olup olmadığını kontrol et.
- Parolayı doğrula.
- Kullanıcının aktif olduğunu doğrula.
- Kullanıcının bağlı olduğu şirketin aktif olduğunu doğrula.
- Kullanıcının geçerli bir role sahip olduğunu doğrula.

Desteklenen roller:

- SUPER_ADMIN
- SIRKET_ADMIN
- DENETCI
- TEKNISYEN

Şirkete bağlı olmayan kullanıcıların girişine yalnızca SUPER_ADMIN rolü kapsamında izin ver.

Başarılı giriş sonucunda JWT ve gerekli kullanıcı oturum bilgilerini döndür.

Parola veya parola hash bilgisini API yanıtına dahil etme.

Başarısız girişlerde kullanıcı hesabının mevcut olup olmadığını açığa çıkaran farklı hata mesajları oluşturma.

Geçersiz kimlik doğrulama için uygun 401 yanıtı kullan.

Yetkisiz erişimlerde uygun 403 yanıtı kullan.

JWT ile korunan isteklerde kullanıcının güncel aktiflik, şirket ve yetki durumunu dikkate al.

Frontend için localhost:5175 adresine uygun CORS yapılandırmasını oluştur.

Entity nesnelerini doğrudan API yanıtı olarak döndürme.

Gerekli DTO, Controller, Service ve Security yapılandırmalarını mevcut katmanlı mimariye uygun şekilde oluştur.

Constructor injection kullan.

Lombok kullanma.

Önemli güvenlik işlemlerini kısa Türkçe yorumlarla açıkla.

Mevcut PostgreSQL verilerini koru.

Bu aşamada herkese açık kullanıcı kayıt sistemi oluşturma.
