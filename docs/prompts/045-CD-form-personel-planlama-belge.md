# PDD-045-C/D

[Rapor](../reports/045-CD-form-personel-planlama-belge-raporu.md)

```text
PDD-045-C/D: Form, personel, planlama ve belge entegrasyonu.

AGENTS.md ve PDD-045-A/B raporunu oku.
Minimum token kullan. Yalnızca ilgili dosyaları incele.

C:
- Formu mevcut arıza bilgileriyle doldur.
- Genel bilgiler, teknik gözlemler, öncelik,
  güvenlik ve bildirim alanlarını API'ye bağla.
- Salt okunur alanları ve backend kurallarını koru.
- Öncelik değişikliği gerekçesini zorunlu tut.
- Kritik öncelik uyarısını göster.
- Teknik notları 1000 karakterle sınırla.

D:
- Personel seçimini gerçek API verilerine bağla.
- Mevcut/yeni personeli ve müsaitliği göster.
- Personel değişikliği gerekçesini zorunlu tut.
- Planlanan ve gerçekleşen müdahale zamanlarını ayır.
- Görev çakışması uyarısını göster.
- Belge yükleme, ön izleme ve indirmeyi etkinleştir.
- JPG/JPEG/PNG/PDF, maksimum 10 MB doğrulaması yap.
- Geçmiş teknik kanıtları salt okunur tut.

Mevcut bileşenleri, Stitch tasarımını, yetkileri
ve şirket izolasyonunu koru.
Sahte veri kullanma. Gereksiz migration oluşturma.
Türkçe adlandırma ve kısa öğretici yorumları koru.
Nihai güncelleme butonu pasif kalsın.

Backend compile ve frontend build birer kez çalıştır.
Migration uygulama, unit test çalıştırma.
Sunucu başlatma. Git ve Jenkins işlemleri yapma.
Prompt, rapor ve indeksleri güncelle.
PDD-045 açık kalsın. E aşamasına geçme.
Kısa sonuç raporu ver.
```
