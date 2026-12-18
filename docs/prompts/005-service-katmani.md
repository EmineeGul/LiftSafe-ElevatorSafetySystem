# PDD-005 – Service Katmanının Oluşturulması

- PDD numarası: PDD-005
- Başlık: Service Katmanının Oluşturulması
- Geliştirme tarihi: 12.12.2026
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme

---

LiftSafe projesinin mevcut Entity ve Repository katmanlarını kullanarak temel Service katmanını oluştur.

Oluşturulacak sınıflar:

- SirketServisi.java
- KullaniciServisi.java
- RolServisi.java

SirketServisi içerisinde:

- Kimlik numarasına göre şirket bulma.
- Vergi numarasına göre şirket bulma.
- Vergi numarasının kayıtlı olup olmadığını kontrol etme.
- Aktif şirketleri listeleme.
- Pasif şirketleri listeleme.
- Şirketin aktiflik durumunu kontrol etme.

KullaniciServisi içerisinde:

- Kimlik numarasına göre kullanıcı bulma.
- E-posta adresine göre kullanıcı bulma.
- E-posta adresinin kayıtlı olup olmadığını kontrol etme.
- Kullanıcının aktiflik durumunu kontrol etme.
- Kullanıcının belirli bir role sahip olup olmadığını kontrol etme.
- Kullanıcının ilgili şirkete ait olup olmadığını kontrol etme.
- Giriş işlemi için kullanıcı ve rol bilgilerini getirme.
- Kullanıcının giriş yapmaya uygun olup olmadığını doğrulama.

RolServisi içerisinde:

- Rol adına göre rol bulma.
- Rolün mevcut olup olmadığını kontrol etme.

Temel iş kuralları:

- Pasif kullanıcılar giriş yapamamalıdır.
- Pasif şirkete bağlı kullanıcılar giriş yapamamalıdır.
- Şirkete bağlı olmayan kullanıcı yalnızca SUPER_ADMIN rolüne sahip olması halinde giriş yapabilmelidir.
- Bulunmayan kayıtlar uygun exception sınıflarıyla yönetilmelidir.

KayitBulunamadiException ve IsKuraliException sınıflarını oluştur.

Constructor injection kullan.

Lombok kullanma.

Okuma işlemlerinde uygun readOnly transaction yaklaşımını kullan.

Service katmanındaki önemli iş kurallarını kısa Türkçe yorumlarla açıkla.

Bu aşamada JWT, Spring Security ve Controller geliştirme.
