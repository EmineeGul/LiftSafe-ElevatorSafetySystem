# PDD-013 – Kimlik Doğrulama Modülü Unit Testleri

- PDD numarası: PDD-013
- Başlık: Kimlik Doğrulama Modülü Unit Testleri
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin mevcut kimlik doğrulama modülü için anlamlı backend Unit Testleri oluştur.

Proje Yazılımda Doğrulama ve Güvence dersi kapsamında geliştirilmektedir.

JUnit 5 ve Mockito kullan.

Öncelikle mevcut kimlik doğrulama, kullanıcı servisi ve JWT güvenlik yapılandırmasını incele.

Önerilen test mimarisi:

backend/src/test/java/com/liftsafe/unit/service/

- KimlikDogrulamaServisiTest.java
- KullaniciServisiTest.java

backend/src/test/java/com/liftsafe/config/

- GuvenlikYapilandirmasiTest.java

KimlikDogrulamaServisi için aşağıdaki senaryoları test et:

- Geçerli e-posta ve parola ile başarılı giriş.
- Yanlış parola ile girişin reddedilmesi.
- Kayıtlı olmayan kullanıcının girişinin reddedilmesi.
- Bilinmeyen kullanıcı için parola doğrulama davranışının güvenli olması.
- Pasif veya girişe uygun olmayan hesabın reddedilmesi.
- BCrypt parola uzunluğu sınırının uygulanması.
- Desteklenmeyen rol ile girişin reddedilmesi.
- Başarılı girişte doğru JWT ve kullanıcı bilgilerinin oluşturulması.
- Geçersiz oturum kimliğinin reddedilmesi.
- API yanıtında parola bilgisinin bulunmaması.

Birbiriyle ilişkili davranışları aynı anlamlı test senaryosunda doğrulayabilirsin.

KullaniciServisi için aşağıdaki senaryoları test et:

- Kullanıcının kimlik veya e-posta bilgisiyle bulunması.
- Bulunmayan kullanıcı için uygun exception oluşturulması.
- Aktif kullanıcı kontrolü.
- Pasif kullanıcının reddedilmesi.
- Aktif şirket kontrolü.
- Pasif şirkete ait kullanıcının reddedilmesi.
- Kullanıcının rol kontrolü.
- Kullanıcının şirket aidiyeti kontrolü.
- Şirkete bağlı olmayan SUPER_ADMIN kullanıcısının kabul edilmesi.
- Şirkete bağlı olmayan SIRKET_ADMIN kullanıcısının reddedilmesi.

JWT güvenlik yapılandırması için aşağıdaki senaryoları test et:

- Geçerli JWT imzasının doğrulanması.
- Bozulmuş JWT imzasının reddedilmesi.
- Farklı anahtarla imzalanmış JWT'nin reddedilmesi.
- Süresi dolmuş JWT'nin reddedilmesi.
- Geçersiz issuer bilgisinin reddedilmesi.
- Expiration bilgisi bulunmayan JWT'nin reddedilmesi.
- Subject bilgisi bulunmayan JWT'nin reddedilmesi.

Testlerde yapay JWT anahtarları kullan.

Gerçek uygulama anahtarlarını veya kullanıcı parolalarını kullanma.

Repository ve kapsam dışındaki bağımlılıkları Mockito ile mockla.

Test edilen sınıfın kendisini mocklama.

Arrange, Act, Assert yaklaşımını uygula.

Test metot isimlerini Türkçe ve Türkçe karakter içermeyen şekilde oluştur.

@DisplayName açıklamalarını Türkçe yaz.

Önemli when, verify, assertThrows ve ArgumentCaptor işlemlerini kısa Türkçe yorumlarla açıkla.

Gerçek PostgreSQL bağlantısı kurma.

Spring Boot uygulama context'ini başlatma.

Gerçek HTTP isteği gönderme.

Mevcut production kodlarını testleri geçirmek amacıyla değiştirme.

Backend dizininde mvn.cmd test komutunu çalıştır.

Başarılı, başarısız, hatalı ve atlanan test sayılarını raporla.

Bu aşamada Integration Test, Selenium E2E Test ve Jenkins test aşaması geliştirme.
