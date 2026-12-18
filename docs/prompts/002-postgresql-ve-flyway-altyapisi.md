# PDD-002 – PostgreSQL ve Flyway Altyapısı

- PDD numarası: PDD-002
- Başlık: PostgreSQL ve Flyway Altyapısı
- Geliştirme tarihi: 12.12.2026
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme

---

LiftSafe projesinin PostgreSQL veritabanı altyapısını oluştur.

PostgreSQL 17 kullan.

Veritabanı adı: liftsafe_db

Veritabanı kullanıcısı: liftsafe_user

Spring Boot ile PostgreSQL bağlantısını yapılandır.

Veritabanı bağlantı bilgilerini ortam değişkenleri üzerinden yönet:

- LIFTSAFE_DB_URL
- LIFTSAFE_DB_USER
- LIFTSAFE_DB_PASSWORD

Flyway migration altyapısını oluştur.

İlk migration dosyası:

V1__kullanici_ve_sirket_tablolari.sql

Başlangıç tabloları:

- sirketler
- kullanicilar
- roller
- kullanici_rolleri

Sirketler tablosunda şirket adı, vergi numarası, e-posta, telefon, adres, aktiflik ve oluşturulma tarihi bilgileri bulunmalıdır.

Kullanicilar tablosunda şirket ilişkisi, ad, soyad, e-posta, parola, aktiflik, parola değiştirme zorunluluğu ve oluşturulma tarihi bilgileri bulunmalıdır.

Roller:

- SUPER_ADMIN
- SIRKET_ADMIN
- DENETCI
- TEKNISYEN

Bir kullanıcı birden fazla role sahip olabilmelidir.

SUPER_ADMIN kullanıcısı herhangi bir şirkete bağlı olmak zorunda değildir.

Gerekli Primary Key, Foreign Key, Unique constraint ve indeksleri oluştur.

E-posta adreslerinin büyük ve küçük harf farklılığıyla tekrar kaydedilmesini engelle.

Hibernate ddl-auto=validate kullan.

Başka projelerin PostgreSQL veritabanlarına müdahale etme.

Bu aşamada yalnızca veritabanı altyapısını ve başlangıç tablolarını oluştur.
