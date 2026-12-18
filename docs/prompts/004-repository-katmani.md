# PDD-004 – Repository Katmanının Oluşturulması

- PDD numarası: PDD-004
- Başlık: Repository Katmanının Oluşturulması
- Geliştirme tarihi: 12.12.2026
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme

---

LiftSafe projesinde oluşturulan Entity sınıfları için Spring Data JPA Repository katmanını geliştir.

Oluşturulacak arayüzler:

- SirketRepository.java
- KullaniciRepository.java
- RolRepository.java

Mevcut repository paketini kullan.

SirketRepository içerisinde:

- Vergi numarasına göre şirket bulma.
- Vergi numarasının kayıtlı olup olmadığını kontrol etme.
- Aktif şirketleri listeleme.
- Pasif şirketleri listeleme.

KullaniciRepository içerisinde:

- E-posta adresine göre kullanıcı bulma.
- Büyük ve küçük harf duyarsız e-posta sorgulama.
- E-posta adresinin kayıtlı olup olmadığını kontrol etme.
- Şirkete ait kullanıcıları listeleme.
- Şirkete ait aktif ve pasif kullanıcıları listeleme.
- Kullanıcı kimliği ve şirket kimliği üzerinden kullanıcı bulma.
- Giriş işlemi için gerekli rol bilgilerinin getirilmesi.

RolRepository içerisinde:

- Rol adına göre rol bulma.
- Rolün mevcut olup olmadığını kontrol etme.

Spring Data JPA metot isimlendirme kurallarına uy.

Giriş işlemlerinde gerekli rol bilgilerinin yüklenmesi için uygun EntityGraph yaklaşımını kullan.

Repository katmanında iş mantığı oluşturma.

Önemli sorguların amaçlarını kısa Türkçe yorumlarla açıkla.

Bu aşamada yalnızca Repository katmanını geliştir.
