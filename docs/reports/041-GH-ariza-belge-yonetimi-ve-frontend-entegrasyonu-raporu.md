# PDD-041-G/H – Belge Yönetimi ve Frontend API Entegrasyonu

[Prompt](../prompts/041-GH-ariza-belge-yonetimi-ve-frontend-entegrasyonu.md) · 2026-12-24 · PDD-041 açık

## G – Belge yönetimi

POST /api/arizalar JSON desteğini korur. Multipart istekte istek JSON nesnesi, dosyalar adlı dosya parçaları ve isteğe bağlı aciklamalar JSON dizisi dosya sırasıyla gönderilir. JPG, JPEG, PNG ve PDF için uzantı, imza, MIME, okunabilirlik ve dosya başına 10 MB sınırı kontrol edilir. Mevcut toplam istek sınırı 51 MB.

V11 ariza_bildirim_dosyalari dosya adını, türünü, boyutunu, yükleyeni ve depolama anahtarını tutar. Açıklama sütunu bulunmadığından PostgreSQL büyük nesnesinde UTF-8 açıklamayı ham dosya izler. pg1:OID:uzunluk anahtarında uzunluk açıklamanın bayt sayısıdır. Yedekleme büyük nesneleri içermelidir. Arıza, işlem geçmişi, ekler ve büyük nesneler aynı işlemde yazılır. Müdahale kanıtları ayrı kalır.

GET /api/arizalar/{id}/belgeler listeyi, GET /api/arizalar/{id}/belgeler/{dosya}/icerik ön izlemeyi döndürür. İndirme için ?indir=true kullanılır. Şirket yöneticisi, şirket, arıza ve dosya kapsamı kontrol edilir.

## H – Frontend entegrasyonu

Mevcut kartlar ve sağ panel korundu. Asansör araması, asansör özeti, kayıtlı uygunluk, son üç arıza, teknisyen listesi ve bakım/arıza çakışmaları API verilerini kullanır. Ortak useVeri sorgu değişince isteği iptal eder ve eski yanıtı yok sayar. Kategoriler backend enumundan, kaynak ve kanal önerileri şirket kayıtlarından gelir. Serbest giriş desteklenir. Tanımsız hedef ve tekrar politikaları belirtilir.

Açıklama ve talimat sayaçları, yükleme ve hata durumları, sürükle-bırak, yerel ön izleme, açıklama ve kaldırma eklendi. İki kayıt düğmesi pasif. Form dosyaları sunucuya göndermez.

## Doğrulama

mvn.cmd -o compile ve npm.cmd run build başarılı. Birim testi, canlı API, tarayıcı veya veritabanı doğrulaması yapılmadı. Geri alma ve erişim kontrolleri çalışma zamanında sınanmadı. Yeni migration yok. Sunucu başlatılmadı. 8085 ve 5175 boş.
