# PDD-033-A – Bakım Detay Ekranı İskeleti

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku.

## Görev

Kullanıcının verdiği Stitch görselini referans alarak yalnızca Bakım Detay ekranının frontend iskeletini oluştur.

- Mevcut SirketAdminLayout bileşenini kullan.
- `#/bakimlar/:id` route bağlantısını oluştur.
- Bakım listesindeki Detayı Görüntüle işlemini ilgili bakım kimliğiyle bu sayfaya bağla.
- Sol menüde Bakım Yönetimi aktif kalsın.
- Breadcrumb, sayfa başlığı ve Bakım Listesine Dön butonunu oluştur.
- Bakım kimlik kartı ve süreç göstergesi için temel yerleşimi hazırla.
- Aşağıdaki altı sekmenin navigasyonunu oluştur:
  1. Genel Bakış
  2. Kontrol Listesi
  3. Teknik Bulgular
  4. Fotoğraflar ve Belgeler
  5. Bakım Raporu
  6. İşlem Geçmişi
- Varsayılan sekme Genel Bakış olsun.
- Sekme geçişleri çalışsın.
- Sekme içeriklerini henüz geliştirme.
- Mevcut renkleri ve ortak bileşenleri koru.
- Sahte bakım verileri oluşturma.
- Henüz geliştirilmeyen işlem butonlarını çalışır gösterme.

## PDD arşivleme

Bu promptu özgün haliyle kaydet:



docs/prompts/033-A-bakim-detay-ekran-iskeleti.md



Kısa sonuç raporu oluştur:



docs/reports/033-A-bakim-detay-ekran-iskeleti-raporu.md



İlgili PDD indekslerini güncelle. PDD-033 ana modülünü tamamlandı olarak işaretleme.

## Token tasarrufu ve sınırlar

- Tüm projeyi tarama.
- Yalnızca route, bakım listesi, ortak layout ve ilgili frontend dosyalarını incele.
- Backend ve veritabanına dokunma.
- Gereksiz refactoring yapma.
- Unit Test yazma veya mevcut 241 testi tekrar çalıştırma.
- Yalnızca frontend build ile doğrula.
- Sunucu başlatma.
- Stitch belgelerine müdahale etme.
- Git, GitHub ve Jenkins işlemleri yapma.
- 8085 ve 5175 portlarını değiştirme.
- Sonuç raporunu kısa tut.

Görev tamamlandığında dur. PDD-033-B aşamasına geçme.
