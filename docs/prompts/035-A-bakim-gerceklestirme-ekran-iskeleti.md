# PDD-035-A – Bakım Gerçekleştirme Ekranı İskeleti

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



Verilen Stitch görselini referans alarak Bakım Gerçekleştirme ekranının yalnızca frontend iskeletini oluştur.

- Mevcut SirketAdminLayout bileşenini kullan.
- `#/bakimlar/:id/gerceklestir` route altyapısını oluştur.
- Bakım Yönetimi menüsü aktif kalsın.
- Breadcrumb, başlık ve Bakım Detayına Dön bağlantısını oluştur.
- Kompakt bakım kimlik kartı ve aktif bakım süreci alanını hazırla.
- Altı istatistik kartı ve ilerleme çubuğu için yerleşim oluştur.
- Üç sütunlu çalışma alanını hazırla:
  - Sol: Kontrol kategorileri (%20).
  - Orta: Aktif kontrol listesi (%55).
  - Sağ: Bakım özeti ve doğrulamalar (%25).
- Genel bakım açıklaması ve bakım sonucu alanlarının yerleşimini hazırla.
- Alt sabit işlem çubuğunu oluştur.

Mevcut tasarım dilini koru.



Sahte veri oluşturma. Kaydetme, bakım başlatma ve tamamlama işlemlerini geliştirme. Henüz hazır olmayan butonları pasif bırak. Mevcut bakım detayındaki işlem yetkilerini değiştirme.

## PDD arşivleme

Prompt:



docs/prompts/035-A-bakim-gerceklestirme-ekran-iskeleti.md



Rapor:



docs/reports/035-A-bakim-gerceklestirme-ekran-iskeleti-raporu.md



İlgili indeksleri güncelle. PDD-035 ana modülünü açık bırak.

## Sınırlar

- Tüm projeyi tarama.
- Yalnızca ilgili frontend dosyalarını incele.
- Backend ve veritabanına dokunma.
- Gereksiz refactoring yapma.
- Mevcut 256 testi çalıştırma.
- Yalnızca frontend build ile doğrula.
- Sunucu başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.
- Stitch belgelerini değiştirme.
- Kısa sonuç raporu ver.

Görev tamamlandığında dur. PDD-035-B aşamasına geçme.
