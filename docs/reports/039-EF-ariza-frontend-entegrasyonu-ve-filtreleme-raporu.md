# PDD-039-E/F – Frontend Entegrasyonu ve Filtreleme

[Özgün prompt](../prompts/039-EF-ariza-frontend-entegrasyonu-ve-filtreleme.md) · 2026-12-23 · PDD-039 açık

## E – Gerçek veri entegrasyonu

Arıza tablosu, altı kart, aylık bildirim ve çözüm grafiği (3/6/12 ay), tür dağılımı ve süreler mevcut API’lere bağlandı. Kartlar ve dağılım şirket genelini gösterir. Liste filtreleri tabloyu etkiler. Atanmayan personel “Atanmadı”, ölçülmemiş süre “—”, politika eksikliği “Tanımlanmadı” olarak gösterilir. Yükleme, boş sonuç, 401/403 ve yeniden deneme durumları eklendi.

## F – Arama ve gelişmiş filtreleme

GET /api/arizalar numara, kod, bina, başlık ve açıklamada arar. Asansör, tür, öncelik, durum, açık kayıtlar, personel, kaynak, bildirim tarihleri, kritik ve atanmamış kayıtlar için parametreli koşullar kullanır. İstanbul saatinde iki sınır günü de dahildir. GET /api/arizalar/filtre-secenekleri oturum şirketinin kayıtlarındaki asansör, personel ve kaynakları döndürür.

Sıralama dokuz izinli alan ve ASC/DESC ile sınırlıdır. Sayfa boyutları 10/25/50’dir. Sekmeler, kaldırılabilir etiketler ve filtre temizleme ilk sayfaya döner. Ortak listeleme kodu 350 ms bekler, eski istekleri iptal eder ve sonuçları API ile sorguya göre ayırır. Gecikme ve tekrar filtreleri politika eksikliği nedeniyle pasiftir.

## Doğrulama

Backend mvn.cmd -o compile ve frontend npm.cmd run build başarılı. Birim testleri çalıştırılmadı. Sunucu başlatılmadı ve gerçek veritabanına erişilmedi. SQL, HTTP ve ekran davranışı çalışma zamanında doğrulanmadı. Dışa aktarma ve kritik uyarı paneli G aşamasına bırakıldı.
