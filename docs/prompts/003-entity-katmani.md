# PDD-003 – Entity Katmanının Oluşturulması

- PDD numarası: PDD-003
- Başlık: Entity Katmanının Oluşturulması
- Geliştirme tarihi: 12.12.2026
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme

---

LiftSafe projesinin mevcut PostgreSQL ve Flyway tablolarına uygun Entity sınıflarını oluştur.

Oluşturulacak sınıflar:

- Sirket.java
- Kullanici.java
- Rol.java

Entity sınıfları mevcut entity paketi altında bulunmalıdır.

JPA ve Jakarta Persistence anotasyonlarını kullan.

Mevcut veritabanı şemasıyla uyumlu alan eşleştirmeleri oluştur.

Kullanici ile Sirket arasında ManyToOne ilişkisi kur.

Kullanici ile Rol arasında ManyToMany ilişkisi kur.

kullanici_rolleri tablosunu ilişki tablosu olarak kullan.

Gereksiz eager yüklemelerden kaçın.

Kimlik alanlarında mevcut PostgreSQL IDENTITY yapısını kullan.

Oluşturulma tarihlerini uygun yaşam döngüsü mekanizmasıyla yönet.

Parola bilgisinin JSON yanıtlarına dahil edilmesini engelle.

Lombok kullanma.

Anlaşılır getter, setter ve gerekli constructor metotlarını oluştur.

Önemli JPA anotasyonlarının amaçlarını kısa Türkçe yorumlarla açıkla.

Mevcut Flyway migration dosyasını gereksiz yere değiştirme.

Hibernate şema doğrulamasını gerçekleştir.

Bu aşamada Repository, Service veya Controller geliştirme.
