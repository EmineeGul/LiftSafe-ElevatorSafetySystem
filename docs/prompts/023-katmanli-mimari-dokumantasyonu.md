# PDD-023 – Katmanlı Mimari Dokümantasyonu

- PDD numarası: PDD-023
- Başlık: Katmanlı Mimari Dokümantasyonu
- Arşivleme türü: Yeni dokümantasyon görevi.
- Durum: Dokümantasyon tamamlandı
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin mevcut teknik mimarisini kısa ve düzenli Markdown belgeleriyle dokümante et.

Oluşturulacak dosyalar:

- docs/architecture/01-genel-sistem-mimarisi.md
- docs/architecture/02-backend-katmanli-mimari.md
- docs/architecture/03-frontend-katmanli-mimari.md
- docs/architecture/04-kimlik-dogrulama-ve-guvenlik.md
- docs/architecture/05-sirket-izolasyonu.md

## Genel sistem mimarisi

Aşağıdaki bileşenleri mevcut kaynak koduna göre açıkla:

- React frontend.
- Spring Boot backend.
- PostgreSQL.
- Flyway.
- JWT.
- GitHub.
- Jenkins.
- JUnit 5 ve Mockito.

Frontend, backend ve veritabanı arasındaki iletişimi gösteren kısa Mermaid diyagramı oluştur.

## Backend mimarisi

Mevcut paketleri ve sorumluluklarını açıkla:

- config
- controller
- dto
- entity
- exception
- repository
- service

Controller, Service, Repository ve PostgreSQL arasındaki veri akışını göster.

## Frontend mimarisi

Mevcut klasör yapısını ve sorumluluklarını açıkla.

Ortak layout, component, hook, service, context ve route mekanizmalarını mevcut kod üzerinden dokümante et.

## Güvenlik mimarisi

- BCrypt.
- JWT.
- Spring Security.
- Stateless oturum yönetimi.
- Rol tabanlı yetkilendirme.
- Kullanıcı ve şirket aktiflik kontrolü.
- Ortam değişkenleri.
- Dosya erişim güvenliği.

## Şirket izolasyonu

- Şirket kapsamının belirlenmesi.
- Şirkete özel kayıt sorguları.
- Asansör erişim kontrolleri.
- Fotoğraf ve belge erişim kontrolleri.
- İşlem geçmişi erişim kontrolleri.

Gerçekleşmemiş güvenlik garantilerini dokümante etme.

Mevcut kodda tespit edilen güvenlik sınırlamalarını açıkça belirt.

Gizli bilgileri belgelere yazma.
