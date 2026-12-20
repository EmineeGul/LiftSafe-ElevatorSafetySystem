# PDD-035-B/C – Veritabanı Altyapısı ve Bakım Başlatma

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-035-A tamamlandı.

## Adım B – Veritabanı ve Entity

Mevcut bakım şemasını ve kayıtlı kontrol listesi yapısını incele.



Sıradaki Flyway migration ile yalnızca eksik altyapıyı oluştur:

- Kontrol maddesi değerlendirmeleri.
- Teknik bulgular.
- Kontrol maddelerine bağlı fotoğraf ve belge kanıtları.
- Genel bakım açıklamaları ve taslak kayıt bilgileri.

Gerekli entity ve repository sınıflarını oluştur.



Mevcut tabloları gereksiz yere tekrar oluşturma.



Planlama anındaki kontrol listesi içeriğini koru. Her kontrol maddesi başlangıçta değerlendirilmemiş olmalıdır.



Şirket izolasyonu, FK, UNIQUE, CHECK, gerekli indeksler ve eşzamanlı güncelleme korumasını uygula.



İşlemi gerçekleştiren kullanıcı ve işlem zamanı kaydedilebilmelidir.



Mevcut kayıtları ve geçmiş migration dosyalarını koru.

## Adım C – Bakım Başlatma

Mevcut bakım servisini kullanarak bakım başlatma işlemini geliştir.

- Yalnızca yetkili ve göreve atanmış teknik personel bakım gerçekleştirebilsin.
- Şirket izolasyonunu backend tarafında doğrula.
- Mevcut rol kurallarını gevşetme.
- Planlanmış bakımın durumunu DEVAM_EDIYOR olarak güncelle.
- Gecikmiş fakat geçerli planlanmış bakımın başlatılabilmesini sağla.
- Gerçek başlangıç zamanını sunucu belirlesin.
- Tamamlanmış ve iptal edilmiş bakımın başlatılmasını engelle.
- Tekrarlanan veya eşzamanlı istek başlangıç zamanını değiştirmesin.
- Başlatma ve işlem geçmişi kaydı aynı transaction içinde gerçekleşsin.

Bakım Detay ekranındaki yetkili Başlat işlemini API'ye bağla. Başarılı işlemden sonra gerçekleştirme ekranına yönlendir.



Devam eden bakımın yetkili personel tarafından yeniden açılabilmesini sağla.



Gerçekleştirme ekranında mevcut detay API'sinden kimlik bilgilerini, gerçek başlangıç zamanını ve geçen süreyi göster.



Henüz kontrol değerlendirme, bulgu oluşturma, dosya yükleme ve bakım tamamlama API'lerini geliştirme.

## PDD arşivleme

Prompt:



docs/prompts/035-BC-veritabani-ve-bakim-baslatma.md



Rapor:



docs/reports/035-BC-veritabani-ve-bakim-baslatma-raporu.md



İlgili indeksleri, ERD ve veri sözlüğünü gerekli ölçüde güncelle. PDD-035 açık kalsın.

## Sınırlar

- Tüm projeyi tarama.
- Yalnızca ilgili dosyaları incele.
- Gereksiz refactoring yapma.
- Gerçek kullanıcı veritabanına müdahale etme.
- Migration'ı izole PostgreSQL ortamında doğrula.
- Backend derleme ve frontend build gerçekleştir.
- Mevcut 256 testi tekrar çalıştırma.
- Yeni Unit Test yazma.
- Gereksiz sunucu başlatma.
- Başlattığın süreçleri kapat.
- Git, GitHub ve Jenkins işlemleri yapma.
- Portları ve Stitch belgelerini değiştirme.
- Kısa sonuç raporu ver.

B ve C tamamlandığında dur. D aşamasına geçme.
