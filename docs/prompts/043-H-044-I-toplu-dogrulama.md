# PDD-043-H ve PDD-044-I

[Rapor](../reports/043-H-044-I-toplu-dogrulama-raporu.md)

```text
PDD-043-H ve PDD-044-I: Toplu doğrulama ve kapanış.

AGENTS.md ve ilgili PDD raporlarını oku.
Minimum token kullan. Yalnızca ilgili dosyaları incele.

1. V12-V14 migration'larını izole PostgreSQL ortamında doğrula.
   Gerçek veritabanını ve mevcut kayıtları değiştirme.

2. Arıza detay ekranının 6 sekmesini ve müdahale ekranını
   çalışma zamanında doğrula.

3. Şu senaryoları kontrol et:
   - Şirket izolasyonu ve rol yetkileri
   - Teknik inceleme, teşhis, müdahale ve bulgular
   - Belge yükleme, ön izleme ve indirme
   - Taslak kayıt ve veri kaybı önleme
   - Zorunlu alanlar ve tamamlama kontrolleri
   - Başarılı ve başarısız müdahale
   - Mükerrer kayıt ve eşzamanlı güncelleme
   - Bulguların ve kullanım uygunluğunun korunması
   - İşlem geçmişi ve çözüm raporu

4. Yalnızca gerekli unit ve integration testlerini ekle.
   Mevcut testleri tekrarlama. Backend test paketini
   ve frontend build işlemini birer kez çalıştır.
   Hata varsa düzelt, yalnızca gerekli doğrulamayı tekrarla.

5. Görsel doğrulama yap. Stitch referansı bulunamazsa
   birebir tasarım uyumu doğrulandı deme.

6. Geçici sunucuları ve test süreçlerini kapat.
   8085 ve 5175 portlarının boş olduğunu doğrula.

7. Prompt, rapor, indeks ve izlenebilirlik kayıtlarını güncelle.
   Tüm zorunlu kontroller başarılıysa PDD'leri kapat.
   Eksik doğrulama varsa PARTIAL bırak.

Git, commit, push ve Jenkins işlemleri yapma.
Yeni PDD başlatma.
PASS/PARTIAL/FAIL, test sayıları, migration sonuçları,
görsel doğrulama ve kalan eksikleri kısa raporla.
```
