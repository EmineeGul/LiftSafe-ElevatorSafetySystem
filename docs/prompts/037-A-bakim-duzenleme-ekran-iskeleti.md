# PDD-037-A – Bakım Düzenleme Ekran İskeleti

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-036 tamamlandı. Mevcut 294 Unit Testi koru.



Verdiğim Stitch ekran görüntüsünü referans alarak Bakım Bilgilerini Düzenleme ekranının frontend iskeletini oluştur.



Mevcut Yeni Bakım Planlama ekranındaki bileşenleri tekrar kullan.

## Ekran içeriği

- Bakım kimlik kartı.
- Salt okunur asansör bilgileri.
- Bakım genel bilgileri.
- Tarih ve saat planlaması.
- Teknik personel atama.
- Bakım kapsamı ve kontrol listesi.
- Özel bakım talimatları.
- Referans belgeleri.
- Değişiklik gerekçesi.

Sağ panel:

- Mevcut bakım planı.
- Personel müsaitliği.
- Yapılan değişiklikler.
- Güncelleme kontrolleri.
- Kayıt bilgileri.

Alt sabit işlem çubuğu:

- Vazgeç.
- Değişiklikleri Geri Al.
- Değişiklikleri Kaydet.

## Kurallar

- Mevcut layout, menü, renkler ve kurumsal tasarımı koru.
- Bakım Yönetimi menüsü aktif kalsın.
- Mevcut route yapısına uygun düzenleme rotasını ekle.
- Bakım Detay ekranından mevcut yetki ve durum kurallarına uygun bağlantı oluştur.
- Bakım numarası, asansör, şirket ve bakım durumu değiştirilemesin.
- Henüz bağlanmayan işlemleri pasif bırak.
- Sahte bakım, personel veya müsaitlik verisi kullanma.

## Sınırlar

- Yalnızca frontend ekran iskeletini oluştur.
- Backend ve veritabanını değiştirme.
- API entegrasyonu yapma.
- Tüm projeyi tarama.
- Yalnızca ilgili dosyaları incele.
- Unit Test yazma veya çalıştırma.
- Sadece frontend build ile doğrula.
- Sunucu başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.
- Stitch belgelerini değiştirme.

Promptu kaydet:



docs/prompts/037-A-bakim-duzenleme-ekran-iskeleti.md



Kısa raporu kaydet:



docs/reports/037-A-bakim-duzenleme-ekran-iskeleti-raporu.md



İlgili indeksleri güncelle. PDD-037 açık kalsın.



Kısa sonuç raporu ver ve dur. B aşamasına geçme.
