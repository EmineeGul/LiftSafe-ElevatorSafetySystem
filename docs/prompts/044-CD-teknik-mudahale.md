# PDD-044-C/D

[Rapor](../reports/044-CD-teknik-mudahale-raporu.md)

```text
PDD-044-C/D: Teknik inceleme, teşhis, müdahale ve bulgu entegrasyonu.

AGENTS.md ve PDD-044-B raporunu oku.
Minimum token kullan. Yalnızca ilgili dosyaları incele.

C:
- İlk Teknik İnceleme ve Arıza Teşhisi alanlarını API'ye bağla.
- Bildirilen belirtileri ve doğrulanan gözlemleri ayrı tut.
- Olası ve doğrulanmış arıza nedenlerini ayır.

D:
- Teknik müdahale kayıtlarını ve teknik bulguları API'ye bağla.
- Ekleme, düzenleme ve detay görüntülemeyi etkinleştir.
- İşlemleri kronolojik göster.
- Kritik bulgu uyarılarını göster.
- Tarih, zorunlu alan ve yetki doğrulamalarını uygula.

Ortak kurallar:
- Mevcut Stitch tasarımını ve katmanlı mimariyi koru.
- Mevcut backend altyapısını tekrar kullan.
- Şirket izolasyonunu koru.
- Sahte veri kullanma.
- Türkçe adlandırma ve kısa öğretici yorumlar kullan.
- Nihai tamamlama butonunu pasif bırak.

Backend derleme ve frontend build işlemlerini birer kez doğrula.
V12 migration'ı gerçek veritabanına uygulama.
Unit test yazma veya çalıştırma.
Prompt, rapor ve indeksleri güncelle.
Sunucu başlatma. Git işlemleri yapma.
PDD-044 açık kalsın. E aşamasına geçme.
Kısa sonuç raporu ver.
```
