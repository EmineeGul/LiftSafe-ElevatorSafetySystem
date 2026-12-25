# PDD-045-A/B

[Rapor](../reports/045-AB-ariza-bilgilerini-duzenleme-raporu.md)

```text
PDD-045-A/B: Arıza Bilgilerini Düzenleme ekranı ve backend altyapısı.

AGENTS.md dosyasını oku.
Verdiğim iki Stitch görselini referans al.
Minimum token kullan. Yalnızca ilgili dosyaları incele.

A - Frontend:
- Düzenleme rotasını ve detay ekranı bağlantısını oluştur.
- Bakım düzenleme bileşenlerini tekrar kullan.
- Kimlik kartı ve %70/%30 responsive yerleşim oluştur.
- Sol panel: asansör, genel bilgiler, teknik gözlemler,
  öncelik, güvenlik, bildirim, personel, planlama,
  belgeler, teknik notlar ve güncelleme gerekçesi.
- Sağ panel: mevcut özet, asansör durumu, personel
  müsaitliği, değişiklikler, kontroller ve kayıt bilgileri.
- Sabit alt işlem çubuğunu oluştur.
- Güncelleme butonunu şimdilik pasif bırak.

B - Backend:
- Mevcut arıza güncelleme altyapısını tekrar kullan.
- Çözümlenen ve iptal edilen arızaları düzenlemeye kapat.
- Müdahale başladıysa asansör değişikliğini engelle.
- Arıza numarası, durum ve gerçek müdahale zamanı değişmesin.
- Öncelik, personel değişikliği ve güncelleme gerekçeleri zorunlu olsun.
- Eski/yeni değerleri işlem geçmişine kaydet.
- Teknik kayıtları, bulguları ve kanıtları koru.
- Kullanım uygunluğunu otomatik değiştirme.
- Şirket izolasyonu, yetki ve eşzamanlı güncelleme kontrolünü koru.

Sahte veri kullanma. Gereksiz migration oluşturma.
Türkçe adlandırma ve kısa öğretici yorumları koru.
Backend compile ve frontend build birer kez çalıştır.
Unit test, Git ve Jenkins işlemleri yapma.
Migration uygulama, sunucu başlatma.
Prompt, rapor ve indeksleri güncelle.
PDD-045 açık kalsın. C aşamasına geçme.
Kısa sonuç raporu ver.
```
