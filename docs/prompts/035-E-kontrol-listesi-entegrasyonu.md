# PDD-035-E – Hata Kontrolü ve Kontrol Listesi Entegrasyonu

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Token hakkı sınırlı.

## 1. Mevcut hata kontrolü

BakimPlanlamaServisiTest.java dosyasında VS Code 4 problem gösteriyor.



Yalnızca bu dosyayı ve doğrudan ilgili bağımlılıklarını incele.



`mvn.cmd test-compile` ile gerçek derleme hatası olup olmadığını doğrula.



Gerçek hata varsa minimum değişiklikle düzelt. Testleri silme, devre dışı bırakma veya doğrulamalarını zayıflatma.



IDE kaynaklıysa gereksiz kod değişikliği yapma.

## 2. PDD-035-E

PDD-035-D kapsamında geliştirilen kontrol değerlendirme API'lerini mevcut Bakım Gerçekleştirme ekranına bağla.

- Gerçek kontrol kategorilerini ve maddelerini listele.
- Kategoriler arasında geçişi sağla.
- Dört kontrol sonucu seçeneğini bağla.
- Teknik açıklama ve 1000 karakter sayacını ekle.
- Backend doğrulama kurallarını arayüzde uygula.
- Kaydet ve Kaydet ve Sonraki Kontrol işlemlerini bağla.
- Kaydedilmemiş değişiklikleri koru.
- İstatistikleri ve ilerleme çubuğunu güncelle.
- API hatalarını ve sürüm çakışmalarını yönet.
- Başarılı API yanıtı olmadan kaydedildi bildirimi gösterme.

Mevcut Stitch tasarımını koru. Sahte veri kullanma.



Teknik bulgu, dosya yükleme, genel taslak kaydetme ve bakım tamamlama işlemlerini geliştirme.

## Sınırlar

- Tüm projeyi tarama.
- Yalnızca ilgili dosyaları incele.
- Gereksiz refactoring yapma.
- Yeni Unit Test yazma.
- 256 testi tekrar çalıştırma.
- Frontend build ile doğrula.
- Sunucu başlatma.
- Migration oluşturma.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt ve kısa raporu kaydet:



docs/prompts/035-E-kontrol-listesi-entegrasyonu.md



docs/reports/035-E-kontrol-listesi-entegrasyonu-raporu.md



İlgili indeksleri güncelle. Tespit edilen hataları ve yapılan düzeltmeleri raporda belirt.



Görev tamamlandığında dur. PDD-035-F aşamasına geçme.
