# PDD-041-G/H – Belge Yönetimi ve Frontend API Entegrasyonu

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-041-A/B/C/D/E/F tamamlandı. Mevcut V11 veri modelini, API'leri ve ortak bileşenleri kullan.

## G – Fotoğraf ve belge yönetimi

- V11 arıza bildirim dosyaları tablosunu kullan.
- JPG, JPEG, PNG ve PDF formatlarını destekle.
- Dosya başına maksimum 10 MB sınırı uygula.
- Dosya uzantısı, gerçek içerik türü ve boyutunu doğrula.
- Dosya adı, açıklaması ve yükleyen kullanıcı bilgilerini sakla.
- Yetkili ön izleme ve indirme işlemlerini geliştir.
- Şirket ve arıza bazlı erişim kontrolü uygula.
- Arıza oluşturma ve belge kaydını atomik gerçekleştir.
- Başarısız işlemlerde yarım kayıt veya sahipsiz dosya bırakma.
- Bildirim belgelerini müdahale kanıtlarından ayrı tut.

## H – Frontend API entegrasyonu

Mevcut Yeni Arıza Kaydı ekranını gerçek API'lere bağla.

- Aranabilir asansör ve personel seçimleri.
- Seçilen asansör özeti.
- Mevcut güvenlik durumu.
- Son üç arıza kaydı.
- Personel müsaitliği ve görev çakışmaları.
- Arıza kategorileri ve bildirim seçenekleri.
- Form bilgileriyle güncellenen sağ panel.
- Dosya sürükle-bırak, ön izleme, açıklama ve kaldırma.
- Açıklama ve teknik not karakter sayaçları.
- Yükleniyor, boş veri ve API hata durumları.

Eski API yanıtlarının güncel seçimleri ezmesini engelle.



Sahte veri kullanma. Tanımlanmamış şirket politikalarını açıkça göster. Mevcut Stitch yerleşimini koru.



Nihai kayıt butonu I aşamasına kadar pasif kalsın.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Ortak bileşenleri tekrar kullan.
- Gereksiz refactoring yapma.
- Yeni migration oluşturma.
- Yeni Unit Test yazma, mevcut 369 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına dokunma.
- Git, GitHub, Jenkins, JaCoCo ve AI Agent işlemleri yapma.

Prompt:\
docs/prompts/041-GH-ariza-belge-yonetimi-ve-frontend-entegrasyonu.md



Rapor:\
docs/reports/041-GH-ariza-belge-yonetimi-ve-frontend-entegrasyonu-raporu.md



İlgili PDD indekslerini güncelle. G ve H sonuçlarını ayrı raporla.



PDD-041 açık kalsın. Kısa rapor ver ve dur. I aşamasına geçme.
