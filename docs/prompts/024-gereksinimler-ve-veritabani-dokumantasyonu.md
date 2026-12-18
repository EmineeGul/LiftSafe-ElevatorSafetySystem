# PDD-024 – Gereksinimler, Veritabanı ve Modül Dokümantasyonu

- PDD numarası: PDD-024
- Başlık: Gereksinimler, Veritabanı ve Modül Dokümantasyonu
- Arşivleme türü: Yeni dokümantasyon görevi.
- Durum: Dokümantasyon tamamlandı
- Geliştirme tarihi: Belirtilmemiş

---

Mevcut proje gereksinimlerini, veritabanı yapısını ve geliştirilen modülleri dokümante et.

## Gereksinimler

Oluşturulacak dosyalar:

- docs/requirements/01-proje-amaci-ve-kapsami.md
- docs/requirements/02-fonksiyonel-gereksinimler.md
- docs/requirements/03-fonksiyonel-olmayan-gereksinimler.md
- docs/requirements/04-is-kurallari.md
- docs/requirements/05-izlenebilirlik-matrisi.md

Gereksinimleri uygun benzersiz numaralarla tanımla:

- FR: Fonksiyonel gereksinimler.
- NFR: Fonksiyonel olmayan gereksinimler.
- BR: İş kuralları.
- DR: Veri gereksinimleri.

Her gereksinim için mevcut durum belirt:

- Geliştirildi.
- Kısmen geliştirildi.
- Planlandı.
- Doğrulanmadı.

Gereksinimleri ilgili PDD numaralarıyla ilişkilendir.

Henüz geliştirilmemiş bakım, arıza, güvenlik denetimi ve uygunluk değerlendirme modüllerini tamamlanmış gösterme.

## Veritabanı

Oluşturulacak dosyalar:

- docs/database/01-veritabani-mimarisi.md
- docs/database/02-erd.md
- docs/database/03-veri-sozlugu.md
- docs/database/04-flyway-migration-gecmisi.md

Mevcut Flyway migration dosyalarını esas al.

Gerçek tablo ve sütun isimlerini kullan.

Primary Key, Foreign Key, Unique constraint, Check constraint ve indeksleri mevcut migration dosyalarına göre dokümante et.

Mermaid ER diyagramı oluştur.

Veri sözlüğünde:

- Tablo adı.
- Sütun adı.
- Veri tipi.
- Null durumu.
- Varsayılan değer.
- İlgili constraint.
- Alanın amacı.

bilgileri bulunmalıdır.

Dosyaların mevcut PostgreSQL depolama yöntemini doğru şekilde açıkla.

Tablo veya sütun sayılarını tahmin etme.

Veritabanına bağlanma veya migration çalıştırma.

## Modül dokümantasyonu

Aşağıdaki geliştirilmiş modüller için ayrı README dosyaları oluştur:

- docs/modules/kimlik-dogrulama/README.md
- docs/modules/sirket-admin/README.md
- docs/modules/asansor-yonetimi/README.md

Her modülde:

- Amaç.
- Mevcut özellikler.
- İlgili frontend bileşenleri.
- İlgili backend sınıfları.
- Mevcut API endpointleri.
- Veritabanı ilişkileri.
- Yetkilendirme kuralları.
- İlgili PDD kayıtları.
- İlgili test sınıfları.
- Bilinen eksiklikler.

bulunmalıdır.

Mevcut kaynak kodunda bulunmayan endpointleri oluşturulmuş gibi gösterme.
