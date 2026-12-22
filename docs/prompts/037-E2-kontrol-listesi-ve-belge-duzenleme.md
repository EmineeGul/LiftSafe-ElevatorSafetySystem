# PDD-037-E2 – Kontrol Listesi ve Referans Belge Düzenleme

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-037-E1 tamamlandı. V9 migration doğrulandı. Yarım kalan E aşamasını tamamla.

## Görev

Mevcut bakım güncelleme, şablon ve dosya servislerini tekrar kullan.

- Bakım türü ve kontrol listesi şablonunu düzenlenebilir hale getir.
- Gerçek kategori ve kontrol maddesi sayılarını göster.
- Bakım türü ve şablon uyumluluğunu doğrula.
- Yalnızca başlatılmamış ve teknik işlem bulunmayan bakımlarda şablon değişikliğine izin ver.
- Şablon değişikliğinde kullanıcı onayı ve maksimum 500 karakterlik zorunlu gerekçe iste.
- Mevcut referans belgelerini listele, ön izleme ve indirme işlemlerini bağla.
- PDF, JPG, JPEG ve PNG belge ekleme ve onaylı kaldırma işlemlerini hazırla. Dosya başına maksimum 10 MB.
- Belge değişikliklerini nihai kayda kadar beklet.
- Şablon ve belge güncellemelerini atomik transaction kapsamında gerçekleştir.
- Mevcut yetki, şirket izolasyonu, sürüm, kilitleme ve çakışma kontrollerini koru.
- Gerçek değişiklikleri işlem geçmişine kaydet.
- Teknik değerlendirmeleri, kanıtları ve asansör uygunluk durumunu değiştirme.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Tüm projeyi tarama.
- V8 ve V9 migration dosyalarını değiştirme.
- Yeni migration oluşturma.
- Nihai frontend kaydetme entegrasyonunu G aşamasına bırak.
- Yeni Unit Test yazma, mevcut 294 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına müdahale etme.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt:



docs/prompts/037-E2-kontrol-listesi-ve-belge-duzenleme.md



Rapor:



docs/reports/037-E2-kontrol-listesi-ve-belge-duzenleme-raporu.md



İlgili indeksleri güncelle. E1 ve E2 tamamlandığında E aşamasını kapat.



PDD-037 açık kalsın. Kısa sonuç raporu ver ve dur. F aşamasına geçme.
