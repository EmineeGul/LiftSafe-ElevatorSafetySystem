# PDD-015 – Asansör Yönetimi Backend ve Veritabanı Entegrasyonu

- PDD numarası: PDD-015
- Başlık: Asansör Yönetimi Backend ve Veritabanı Entegrasyonu
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinde daha önce geliştirilen Asansör Yönetimi ve Yeni Asansör Ekleme ekranlarını gerçek backend ve PostgreSQL veritabanıyla entegre et.

Mevcut teknolojileri ve katmanlı mimariyi koru.

Backend:

- Java 17
- Spring Boot
- Spring Security
- JWT
- Spring Data JPA
- PostgreSQL
- Flyway

Frontend:

- React
- Vite

## Veritabanı

Yeni Flyway migration dosyası oluştur:

V2__asansor_yonetimi_tablolari.sql

Mevcut V1 migration dosyasını değiştirme.

Asansör kayıtları, fotoğraflar ve teknik belgeler için gerekli veritabanı yapısını oluştur.

Her asansör ilgili şirkete bağlı olmalıdır.

Asansör kodu aynı şirket içerisinde benzersiz olmalıdır.

Farklı şirketler aynı asansör kodunu kullanabilmelidir.

Asansör kodu normalizasyonunu ve büyük-küçük harf duyarsız benzersizlik kuralını uygula.

Gerekli Primary Key, Foreign Key, Unique constraint, Check constraint ve indeksleri oluştur.

## Backend

Mevcut mimariye uygun Entity, Repository, DTO, Service ve Controller sınıflarını oluştur.

Asansör genel bilgileri, teknik özellikleri, konum bilgileri, bakım ve denetim tarihleri, fotoğraflar ve teknik belgeler backend üzerinden yönetilebilmelidir.

AsansörServisi içerisinde:

- Yeni asansör oluşturma.
- Asansör listeleme.
- Asansör detay bilgilerini getirme.
- Arama.
- Filtreleme.
- Sıralama.
- Sayfalama.
- Asansör istatistiklerini hesaplama.

işlemlerini gerçekleştir.

Listeleme ve filtreleme işlemlerini gerçek PostgreSQL verileri üzerinde gerçekleştir.

Geçersiz tarih ilişkilerini, gelecekteki üretim yılını ve geçersiz teknik değerleri reddet.

Yeni asansörün uygunluk durumunu değerlendirilmedi olarak belirle.

## Şirket izolasyonu

Asansör yönetimi işlemlerinde mevcut SIRKET_ADMIN yetkilendirmesini kullan.

Şirket kimliğini istemciden güvenilir veri olarak alma.

Şirket kapsamını kimliği doğrulanmış kullanıcının oturum bilgilerinden belirle.

Başka şirkete ait asansör kayıtlarına erişimi engelle.

Fotoğraf ve belge erişimlerinde ilgili asansörün şirket kapsamını doğrula.

## Dosya yönetimi

Fotoğraf ve teknik belge yükleme işlemlerini gerçek backend üzerinden gerçekleştir.

Dosya bilgilerini ilgili asansör kaydıyla ilişkilendir.

Dosya formatı, uzantı, MIME türü, gerçek dosya içeriği, boyut ve adet kontrollerini uygula.

Dosya adlarını güvenli şekilde işle.

Yetkisiz dosya indirme ve görüntüleme işlemlerini engelle.

Başarısız kayıt veya yükleme işlemlerinde veri tutarlılığını koru.

Dosya depolama yöntemini mevcut proje mimarisiyle uyumlu şekilde gerçekleştir.

## Frontend entegrasyonu

AsansorServisi.js üzerinden gerçek backend API bağlantılarını oluştur.

Asansör Yönetimi ekranındaki örnek verileri kaldır.

Yeni Asansör Ekleme formunu gerçek kayıt endpointine bağla.

Arama, filtreleme, sıralama ve sayfalama işlemlerini backend ile uyumlu hale getir.

Form doğrulamalarını frontend ve backend tarafında gerçekleştir.

Başarılı kayıt sonrasında ilgili sayfaya yönlendir.

Başarısız işlemlerde uygun hata mesajlarını göster.

İstek devam ederken tekrar eden form gönderimlerini engelle.

Mevcut Stitch tasarımlarını bozma.

## Dashboard entegrasyonu

Dashboard üzerindeki asansör istatistiklerini gerçek backend verilerine bağla.

Henüz geliştirilmeyen bakım, arıza ve denetim modülleri için sahte veritabanı kayıtları oluşturma.

Geçici örnek veri dosyalarını artık kullanılmıyorsa kaldır.

## Kod standartları

Constructor injection kullan.

Lombok kullanma.

Entity nesnelerini doğrudan API yanıtı olarak döndürme.

Mevcut DTO ve exception yönetimi yaklaşımını koru.

Türkçe ve Türkçe karakter içermeyen sınıf ve metot isimleri kullan.

Önemli iş kurallarını kısa Türkçe yorumlarla açıkla.

## Doğrulama

Flyway migration ve Hibernate şema doğrulamasını kontrol et.

Backend ve frontend build işlemlerini doğrula.

Gerçek asansör kayıt işleminin PostgreSQL ile çalışmasını kontrol et.

Mevcut kimlik doğrulama sistemini bozma.

Bu aşamada yeni Unit Test, Integration Test veya Selenium E2E Test geliştirme.

Testler sonraki geliştirme aşamasında oluşturulacaktır.
