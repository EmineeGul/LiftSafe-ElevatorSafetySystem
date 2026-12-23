# PDD-039-C/D – Arıza listeleme ve istatistik API’leri

[Özgün prompt](../prompts/039-CD-ariza-listeleme-ve-istatistik-api.md) · 2026-12-23 · PDD-039 açık

## C – Listeleme ve yetkilendirme

GET /api/arizalar?sayfa=1&boyut=10 bildirim zamanı ve kimliğe göre yeniden eskiye sıralar. Boyut 10, 25 veya 50 olabilir. ArizaController ve ArizaServisi mevcut JWT oturumunu ve SIRKET_ADMIN rolünü kullanır. ArizaRepository tüm sorguları oturum şirketiyle sınırlar. Toplam ve sayfa iki sorguyla okunur. Asansör, bina ve varsa personel aynı sorguda gelir. ArizaYaniti satırında ilkMudahaleSaniye gerçek başlangıç yoksa null döner.

## D – İstatistikler ve grafikler

- GET /api/arizalar/istatistikler toplam, açık, bekleyen, müdahale edilen, çözümlenen ve kritik açık sayılarını verir. Açıklar bekleyen ve müdahale edilenlerin toplamıdır. Kritik açıklar bu toplamın alt kümesidir.
- İlk müdahale ve çözüm ortalamaları bildirimden gerçek başlangıca ve çözüme kadar geçen saniyelerden ayrı hesaplanır. Atama dikkate alınmaz. Ölçüm yoksa ortalama null olur.
- Şirket modeli ve ilgili migration dosyalarında müdahale hedefi ve tekrar politikası bulunamadı. hedefSuresiniAsanAcik ve buAyTekrarlayan null döner. eksikPolitikalar iki eksikliği bildirir.
- GET /api/arizalar/aylik?ay=6 İstanbul saatinde güncel ay dahil 3, 6 veya 12 ayı kapsar. Bildirim ve çözüm kendi aylarında sayılır.
- GET /api/arizalar/tur-dagilimi şirketin kayıtlarını türe göre sayar.

## Doğrulama

Backend dizininde mvn.cmd -o compile başarılı. Test ve sunucu çalıştırılmadı. SQL ve HTTP davranışı çalışma zamanında doğrulanmadı. Gerçek veritabanına erişilmedi. E aşamasına geçilmedi.
