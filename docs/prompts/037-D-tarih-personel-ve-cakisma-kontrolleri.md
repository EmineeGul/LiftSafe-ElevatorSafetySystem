# PDD-037-D – Tarih, Personel ve Çakışma Kontrolleri

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-037-A/B/C tamamlandı. Mevcut bakım planlama servislerini ve güncelleme API'sini tekrar kullan.

## Görev

Bakım düzenleme ekranında tarih, saat ve teknik personel değişikliklerini destekle.

- Mevcut tarih, saat ve personel bilgilerini koruyarak düzenlenebilir hale getir.
- Yalnızca aynı şirkete bağlı, aktif ve yetkili teknisyenleri listele.
- Tahmini bakım süresini otomatik hesapla.
- Geçmiş tarihe veya geçmiş saate yeniden planlama yapılmasını engelle.
- Bitiş saatinin başlangıç saatinden sonra olmasını doğrula.
- Personel ve asansör zaman çakışmalarını kontrol et.
- Çakışma kontrolünde düzenlenen bakım kaydının kendisini hariç tut.
- Sağ panelde gerçek personel müsaitliğini göster.
- Tarih, saat veya personel değiştiğinde maksimum 500 karakterlik değişiklik gerekçesini backend tarafında zorunlu tut.
- Güncelleme sırasında çakışmaları transaction içinde yeniden doğrula ve eşzamanlı işlemlere karşı mevcut kilitleme mekanizmasını kullan.
- Eski ve yeni değerleri işlem geçmişine kaydet.
- Mevcut yetki, şirket izolasyonu, durum ve sürüm kontrollerini koru.

Asansörün son gerçekleşen bakım tarihini ve kullanım uygunluğunu değiştirme.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Tüm projeyi tarama.
- Mevcut kodları gereksiz yere yeniden yazma.
- Yeni migration oluşturma. Gerekirse gerekçesini bildir ve dur.
- Kontrol listesi ve belge düzenleme işlemlerini geliştirme.
- Nihai frontend kaydetme entegrasyonunu G aşamasına bırak.
- Yeni Unit Test yazma, 294 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına müdahale etme.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt:



docs/prompts/037-D-tarih-personel-ve-cakisma-kontrolleri.md



Rapor:



docs/reports/037-D-tarih-personel-ve-cakisma-kontrolleri-raporu.md



İlgili indeksleri güncelle. PDD-037 açık kalsın.



Kısa sonuç raporu ver ve dur. E aşamasına geçme.
