# PDD-041-I/J – Arıza Kaydı ve Nihai Kapanış

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-041-A–H tamamlandı. Mevcut kodları tekrar kullan.

## I – Kayıt işlemleri

- Form doğrulamalarını ve kayıt kontrollerini tamamla.
- Kritik arıza onay penceresini etkinleştir.
- Geçerli formu gerçek oluşturma API'sine bağla.
- Arıza ve belgeleri atomik kaydet.
- Mükerrer kayıtları engelle.
- Başarısız kayıtta form bilgilerini koru.
- Başarılı kayıtta bildirim göster ve listeye dönüşü sağla.
- Geliştirilmemiş detay bağlantısını pasif bırak.

## J – Doğrulama ve kapanış

İzole PostgreSQL, Flyway V1–V11, gerçek API ve Chrome üzerinden doğrula:

- Personelli/personelsiz ve kritik arıza oluşturma.
- Zorunlu alanlar, tarihler ve görev çakışmaları.
- Şirket izolasyonu ve yetkilendirme.
- Arşivlenmiş asansör kontrolü.
- Eş zamanlı ve mükerrer kayıt koruması.
- Dosya güvenliği, ön izleme ve indirme.
- Transaction rollback ve sahipsiz PostgreSQL büyük nesnesi kontrolü.
- Liste, istatistik ve yeni kategori uyumu.
- Bakım ve resmi kullanım uygunluğu durumlarının korunması.
- Personel atamasının müdahale başlangıcı sayılmaması.

Tüm değişiklikler tamamlandıktan sonra mevcut 369 Unit Testi bir kez çalıştır. Surefire, backend derleme ve frontend build sonuçlarını doğrula.

## Kurallar

Yalnızca ilgili dosyaları incele. Yeni Unit Test yazma. Gereksiz refactoring yapma. Migration dosyalarını değiştirme. Gerçek veritabanına dokunma. Kendi geçici süreçlerini kapat. Portları değiştirme.



Git, GitHub, Jenkins, JaCoCo ve AI Agent işlemleri yapma.

## PDD arşivi

docs/prompts/041-IJ-ariza-kaydi-ve-kapanis.md



docs/reports/041-IJ-ariza-kaydi-ve-kapanis-raporu.md



docs/reports/041-yeni-ariza-kaydi-modulu-raporu.md



İlgili indeksleri ve izlenebilirlik matrisini güncelle.



Tüm zorunlu kontroller başarılıysa PDD-041'i kapat. Aksi durumda eksikleri raporla ve açık bırak.



Kısa sonuç raporu ver. PDD-042'ye geçme.
