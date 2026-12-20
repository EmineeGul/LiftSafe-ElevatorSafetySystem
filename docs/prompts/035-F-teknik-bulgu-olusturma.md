# PDD-035-F – Teknik Bulgu Oluşturma

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-035-E tamamlandı. Mevcut V8 entity ve repository altyapısını kullan.

## Görev

Kontrol maddesinde "Sorun Tespit Edildi" seçildiğinde teknik bulgu formunu aç.



Form alanları:

- Bulgu başlığı.
- Teknik açıklama.
- Önem seviyesi: Düşük, Orta, Yüksek, Kritik.
- Önerilen düzeltici işlem.
- İlişkili kontrol maddesi.

Teknik bulgu kaydetme ve listeleme API'lerini geliştir. Frontend ile bağla.

## İş kuralları

- Şirket, bakım, kontrol maddesi ve teknisyen yetkisini doğrula.
- Yalnızca devam eden bakımda bulgu oluşturulabilsin.
- İlişkili kontrol maddesinde sorun tespit edilmiş olmalı.
- Başlık, açıklama ve önem seviyesi zorunlu olsun.
- Bulgu numarası sunucuda güvenli şekilde oluşturulsun.
- Başlangıç durumu AÇIK olsun.
- Kullanıcı ve kayıt zamanı sunucuda belirlensin.
- Yinelenen isteklerde mükerrer bulgu oluşmasını engelle.
- Kritik bulgularda açıklayıcı uyarı göster.
- Sağ paneldeki bulgu sayılarını gerçek verilerle güncelle.
- Bakım Detay ekranındaki Teknik Bulgular sekmesini gerçek kayıtlara bağla.
- Önemli işlemleri işlem geçmişine kaydet.

Asansörün kullanım uygunluğunu otomatik değiştirme.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Tüm projeyi tarama.
- Yeni migration oluşturma.
- Fotoğraf ve belge yükleme geliştirme.
- Bulgu çözümleme ve bakım tamamlama işlemlerini geliştirme.
- Yeni Unit Test yazma, 256 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt ve kısa raporu kaydet:



docs/prompts/035-F-teknik-bulgu-olusturma.md



docs/reports/035-F-teknik-bulgu-olusturma-raporu.md



İlgili indeksleri güncelle. PDD-035 açık kalsın.



Görev tamamlandığında dur. G aşamasına geçme.
