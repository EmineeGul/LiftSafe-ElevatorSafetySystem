# PDD-035-G/H – Teknik Kanıtlar ve Taslak Kaydetme

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan. PDD-035-A–F tamamlandı.

## G – Fotoğraf ve belge kanıtları

Mevcut V8 altyapısını ve dosya servislerini kullan.

- Kontrol maddesine bağlı fotoğraf ve belge yükleme, listeleme, ön izleme, indirme ve kaldırma işlemlerini geliştir.
- JPG, JPEG, PNG ve PDF destekle. Dosya başına maksimum 10 MB.
- Dosya uzantısı, gerçek içerik, boyut ve güvenli dosya adı doğrulaması yap.
- Şirket, bakım, kontrol maddesi ve atanmış teknisyen ilişkisini backend tarafında doğrula.
- Yükleme ve kaldırma yalnızca devam eden bakımda yapılabilsin.
- Dosya açıklaması, yükleyen kullanıcı ve sunucu kayıt zamanını sakla.
- Önemli işlemleri işlem geçmişine kaydet.
- Sağ paneldeki kanıt sayılarını ve Bakım Detay ekranındaki ilgili belge bölümünü gerçek verilere bağla.
- Referans belgeleri ile teknik kanıtları birbirinden ayır.

## H – Taslak kaydetme

Mevcut değerlendirme, teknik bulgu ve kanıt kayıtlarını kullanarak Taslağı Kaydet işlemini geliştir.

- Geçerli kaydedilmemiş kontrol değişikliklerini kalıcı olarak kaydet.
- Başarısız kayıtları koru ve kullanıcıya bildir.
- Sürüm çakışmalarında mevcut kayıtların üzerine kontrolsüz yazma.
- Başarılı kayıt doğrulanmadan başarı bildirimi gösterme.
- Son kayıt zamanını sunucu verisinden göster.
- Sayfa yenilendiğinde ve tekrar açıldığında kayıtlı çalışmayı geri yükle.
- Bakım başlangıç zamanını koru.
- Taslak kaydetme bakım durumunu değiştirmesin.
- Yinelenen istekler mükerrer kayıt oluşturmasın.

Mevcut Stitch tasarımını koru. Sahte veri kullanma.

## Sınırlar

- Tüm projeyi tarama, yalnızca ilgili dosyaları incele.
- Mevcut V8 altyapısını tekrar kullan.
- Yeni migration gerekirse gerekçesini bildir ve dur.
- Genel bakım açıklaması, sonuç hesaplama ve bakım tamamlama işlemlerini geliştirme.
- Yeni Unit Test yazma, 256 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına müdahale etme.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt ve kısa raporu kaydet:



docs/prompts/035-GH-teknik-kanitlar-ve-taslak-kaydetme.md



docs/reports/035-GH-teknik-kanitlar-ve-taslak-kaydetme-raporu.md



İlgili indeksleri güncelle. G ve H sonuçlarını ayrı belirt. PDD-035 açık kalsın.



Görev tamamlandığında dur. I aşamasına geçme.
