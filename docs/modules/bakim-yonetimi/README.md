# Bakım Yönetimi · PDD-029

[Özgün prompt](../../prompts/029-bakim-yonetimi-ve-listeleme-modulu.md) · [Rapor](../../reports/029-bakim-yonetimi-ve-listeleme-modulu-raporu.md) · [Gereksinimler](../../requirements/05-izlenebilirlik-matrisi.md)

Şirket yöneticisi `#/bakimlar` adresinde bakım geçmişini, açık işleri ve yaklaşan görevleri izler. SirketAdminLayout içindeki BakimYonetimiSayfasi, BakimFiltreleri, BakimPerformansGrafigi, YaklasanBakimlar, BakimTablosu ve ortak Sayfalama bileşenlerini kullanır. useBakimListeleme aramayı 350 ms bekletir ve eski istekleri iptal eder. useBakimOzeti Dashboard ile paylaşılır.

## API

Spring Security ve BakimServisi SIRKET_ADMIN ister. Şirket oturumdan gelir. BakimController, BakimServisi ve BakimRepository üzerinden Bakim içindeki DTO kayıtlarını döndürür. Depo salt okunur JDBC sorgularıyla doğrudan DTO üretir. Yazma veya geçmiş değiştirme API'si yoktur.

| GET | İçerik |
|---|---|
| /api/bakimlar | kayitlar, toplam, sayfaSayisi, sayfa, sayfaBoyutu |
| /api/bakimlar/istatistikler | sayilar ve gecikenAsansor |
| /api/bakimlar/performans | İçinde bulunulan ay dahil altı takvim ayı |
| /api/bakimlar/yaklasan | Bugün ile altıncı gün dahil, tarih ve kimlik sırasında |
| /api/bakimlar/filtre-secenekleri | Şirket asansörleri, kayıtlarda atanmış personel ve İstanbul günü |

Liste parametreleri `arama, asansor, tur, durum, personel, oncelik, baslangic, bitis, sayfa, boyut, sira, yon`. Arama numara, kod ve binada küçük harfe dönüştürülmüş metinle yapılır. Tarihler ISO gün formatında ve planlanan gün üzerinden iki uç dahil uygulanır. Hafta pazartesi başlar. Sayfa 1'den başlar. Boyut 10, 25 veya 50'dir. Sıralama numara, tarih, oncelik veya durum için ASC ya da DESC kabul eder. Varsayılan numara DESC, eşitlikte id DESC.

## Sayım ve geçmiş

- Kartlar ve sekmeler şirket genelini, tablo seçili filtrelerin sonucunu sayar. Her iş tek durumdadır. Toplam beş durumun toplamıdır. Açık işlerde arşivler dışlanır. Arşivdeki tamamlanan ve iptal edilen işler geçmişe dahildir.
- Europe/Istanbul gününden eski PLANLANDI satırı GECIKTI görünür. Bugün gecikmez. DEVAM_EDIYOR kendi durumunu korur ve tarih aşıldıysa gün farkını gösterir. Uyarı yalnızca GECIKTI grubundaki farklı asansörleri sayar. Yaklaşanlar başlamamış ve arşiv dışı işlerdir.
- Grafik plan ayına tüm planları, gerçekleşme ayına tamamlananları yazar. Gecikme plan ayına yazılır. Plan günü bitmiş, o gün sonuna kadar başlanmamış ve iptal edilmemiş olmalıdır. Sonradan tamamlananlar da o ay gecikmiş olabilir. Seriler toplanmaz. Yalnızca kayıtlı plan tarihi kullanılabilir. Yeniden planlama geçmişi henüz yoktur.
- bakimlar şirket, asansör, sorumlu ve işlem aktörlerine bağlıdır. bakim_islem_gecmisi bakım ve aktörü şirketle birlikte doğrular. [Veri sözlüğü](../../database/03-veri-sozlugu.md)
- Yeni plan yalnız aktif asansöre açılabilir. Pasif asansörde mevcut işin sürmesine izin verilir. Açık iş arşivlemeyi engeller. Kalıcı silme engeli korunur. Bakım sonucu uygunluk onayı değildir. Listeleme asansör tarihlerini değiştirmez.

PDD-030 için gün sınırları, durum ayrımı, arşiv engeli, şirket izolasyonu, tamamlanma ve iptal tarihleri, sayfalama ve hatalı girdiler test edilmelidir. Planlama, detay, atama, düzenleme, gerçekleştirme, kontrol listesi, iptal, takvim, rapor ve dışa aktarma kapsam dışındadır.
