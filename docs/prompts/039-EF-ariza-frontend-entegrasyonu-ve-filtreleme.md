# PDD-039-E/F – Frontend Entegrasyonu ve Filtreleme

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-039-A/B/C/D tamamlandı. Mevcut arıza API'lerini ve Stitch referansına göre hazırlanan ekranı kullan.

## E – Gerçek veri entegrasyonu

- Arıza tablosunu gerçek listeleme API'sine bağla.
- Altı istatistik kartını gerçek verilerle doldur.
- Aylık arıza ve çözüm grafiğini bağla.
- Son 3, 6 ve 12 ay seçeneklerini çalışır hale getir.
- Arıza türü dağılım grafiğini bağla.
- Müdahale ve çözüm süresi göstergelerini bağla.
- Personel atanmamış kayıtları uygun şekilde göster.
- Yükleniyor, boş veri, yetkisiz erişim ve API hata durumlarını yönet.
- Politika eksikliği nedeniyle null dönen göstergelerde "Tanımlanmadı" göster. Sıfır veya sahte değer kullanma.
- Mevcut Stitch tasarımını koru.

## F – Arama ve gelişmiş filtreleme

Mevcut listeleme API'sini ve frontend filtre bileşenlerini geliştir.



Arama alanları:

- Arıza numarası.
- Asansör kodu.
- Bina adı.
- Arıza başlığı ve açıklaması.

Filtreler:

- Asansör.
- Arıza türü.
- Öncelik.
- Arıza durumu.
- Teknik personel.
- Bildirim kaynağı.
- Tarih aralığı.
- Kritik arızalar.
- Personel atanmamış arızalar.

Durum sekmelerini gerçek filtrelerle bağla.

- Aktif filtre etiketlerini ve filtreleri temizleme işlemini çalıştır.
- Backend tarafında filtreleme, sıralama ve sayfalama uygula.
- Sayfa başına 10, 25 ve 50 kayıt seçeneklerini destekle.
- Filtre değiştiğinde ilk sayfaya dön.
- Aramada debounce kullan.
- Eski API yanıtlarının güncel sonuçları ezmesini engelle.
- Şirket izolasyonunu bütün sorgularda koru.
- Sıralama alanlarını güvenli bir izin listesiyle sınırla.
- Politika tanımlanmamış gecikme ve tekrarlayan arıza filtrelerini pasif bırak.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Tüm projeyi tarama.
- Mevcut ortak bileşenleri tekrar kullan.
- Gereksiz refactoring yapma.
- Yeni migration oluşturma.
- Dışa aktarma ve kritik uyarı panelini G aşamasına bırak.
- Yeni arıza oluşturma, detay, düzenleme ve müdahale ekranlarını geliştirme.
- Yeni Unit Test yazma, mevcut 326 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına dokunma.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt:



docs/prompts/039-EF-ariza-frontend-entegrasyonu-ve-filtreleme.md



Rapor:



docs/reports/039-EF-ariza-frontend-entegrasyonu-ve-filtreleme-raporu.md



İlgili indeksleri güncelle. E ve F sonuçlarını ayrı raporla.



PDD-039 açık kalsın. Kısa sonuç raporu ver ve dur. G aşamasına geçme.
