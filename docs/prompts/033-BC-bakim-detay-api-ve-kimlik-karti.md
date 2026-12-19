# PDD-033-B/C – Bakım Detay API ve Kimlik Kartı Entegrasyonu

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token tüketimiyle çalış.



PDD-033-A tamamlandı. Mevcut ekran iskeletini koru.

## Adım B – Backend

Mevcut bakım entity, repository, service ve controller altyapısını kullanarak salt okunur bakım detay API'sini geliştir:



GET /api/bakimlar/{id}



Yanıtta mevcut gerçek verilerden aşağıdaki bilgileri döndür:

- Bakım numarası, başlığı, türü, önceliği, durumu ve sonucu.
- Planlanan tarih, başlangıç, bitiş ve tahmini süre.
- Gerçek başlangıç ve tamamlanma bilgileri.
- Asansör kimliği, kodu, fotoğraf bilgisi, bina ve konum.
- Sorumlu teknik personel.
- Süreç göstergesi için mevcut gerçek işlem bilgileri.
- Varsa iptal bilgileri ve gecikme durumu.

DTO kullan. Entity nesnelerini doğrudan döndürme.



Mevcut şirket izolasyonu ve yetkilendirme kurallarını uygula. Başka şirkete ait bakım kayıtlarının erişimini engelle.



Mevcut gecikme hesaplama mantığını tekrar kullan. Bilinmeyen veya henüz oluşmamış bilgileri uydurma.



Yeni migration oluşturma.

## Adım C – Frontend entegrasyonu

PDD-033-A kapsamında hazırlanan bakım detay ekranını yeni API'ye bağla.



Stitch görseline uygun olarak yalnızca şu alanları tamamla:

- Dinamik breadcrumb ve bakım numarası.
- Bakım kimlik ve özet kartı.
- Asansör fotoğrafı ve detay bağlantısı.
- Personel, planlanan tarih, saat ve süre bilgileri.
- Durum, öncelik ve sonuç rozetleri.
- Dört aşamalı bakım süreç göstergesi.
- Varsa gecikme ve iptal bilgileri.

Süreç aşamalarını yalnızca gerçek durum ve işlem geçmişinden belirle. Gerçekleşmemiş teknik kontrolleri tamamlandı gösterme.



Yükleniyor, bulunamadı, yetkisiz erişim ve API hata durumlarını yönet.



Mevcut altı sekmenin navigasyonunu koru. Sekme içeriklerini henüz geliştirme.



Bakımı başlatma, düzenleme, iptal ve tamamlama işlemlerini geliştirme.

## PDD arşivleme

Birleştirilmiş özgün promptu kaydet:



docs/prompts/033-BC-bakim-detay-api-ve-kimlik-karti.md



Kısa sonuç raporunu oluştur:



docs/reports/033-BC-bakim-detay-api-ve-kimlik-karti-raporu.md



Raporda B ve C adımlarının sonuçlarını ayrı belirt. İlgili indeksleri güncelle. PDD-033 ana modülünü açık bırak.

## Çalışma sınırları

- Tüm projeyi tarama.
- Yalnızca ilgili bakım backend sınıflarını ve PDD-033-A frontend dosyalarını incele.
- Mevcut çalışan kodları gereksiz yere değiştirme.
- Yeni Unit Test yazma.
- Mevcut 241 testi bu aşamada tekrar çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına müdahale etme.
- Stitch belgelerine dokunma.
- Git, GitHub ve Jenkins işlemleri yapma.
- 8085 ve 5175 portlarını değiştirme.
- Kısa ve somut sonuç raporu ver.

B ve C tamamlandığında dur. PDD-033-D aşamasına geçme.
