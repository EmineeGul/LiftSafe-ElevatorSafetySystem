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

[PDD-030](../../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md) şirket kapsamını, gün aktarımını, filtreleri, sayfalama ve özet hesaplarını ve açık bakım engelini sınadı. SQL durum ve tarih kuralları entegrasyon aşamasında. Detay, yeniden atama, düzenleme, gerçekleştirme, kontrol listesi doldurma, iptal, takvim, rapor ve dışa aktarma kapsam dışındadır.

## [Yeni Bakım Planla](../../reports/031-yeni-bakim-planlama-modulu-raporu.md)

Bakım Yönetimi ve Dashboard üzerinden #/bakimlar/yeni açılır. Aynı şirketin aktif asansörünü ve aktif teknisyenini seçin. İstanbul saatinde aynı gün içinde bir aralık girin. Müsaitlik yalnızca açık görevlerden hesaplanır. Saati bilinmeyen eski açık görev tüm günü engeller. Başlık 160, özel talimat 1000 karakterle sınırlıdır. İsteğe bağlı en çok beş PDF, JPEG veya PNG dosyası eklenebilir. Dosya başına ve toplam sınır 10 MiB. Kayıt sonrası yeni bakımın detay ekranı açılır.

Altı başlangıç şablonu uygulama örneğidir. Resmî standart veya uygunluk belgesi değildir. Saha kullanımından önce yetkili teknik uzman doğrulaması gerekir. Plan sırasında sonuç girilmez.

[Planlama birim testleri ve doğrulama sınırları](../../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md)

## [Bakım Detay · PDD-033](../../reports/033-bakim-detay-modulu-raporu.md)

Şirket yöneticisi listeden Detayı Görüntüle ile `#/bakimlar/:id` ekranına ulaşır. Altı sekme salt okunurdur. Kontrol listesi planın kayıtlı kopyasıdır. Plan oluşturucusu ve plan zamanı belge yükleme bilgisi değildir. Teknik bulgu girişi, madde değerlendirmesi ve rapor üretimi kapsam dışındadır.

- `GET /api/bakimlar/{id}` bakım bilgilerini ve referans belge üst verilerini döndürür.
- `GET /api/bakimlar/{id}/belgeler/{belgeId}/icerik` dosyayı şirket ve bakım kapsamında getirir.
- `GET /api/bakimlar/{id}/islem-gecmisi` İstanbul gününe göre iki tarih dahil olmak üzere `baslangic`, `bitis`, `kullanici`, `tur`, `sayfa` ve `boyut` parametrelerini destekler. Sayfalar 1'den başlar. Boyut 10, 25 veya 50 olabilir.

## [Bakım Gerçekleştirme · PDD-035](../../reports/035-bakim-gerceklestirme-modulu-raporu.md)

Atanmış teknisyen `#/bakimlar/:id/gerceklestir` ekranında devam eden görevin değerlendirmelerini ve genel açıklamalarını taslak olarak kaydeder. Bulgu ve kanıtlar ayrıca kaydedilir. Tamamlandıktan sonra detayda gerçek değerlendirmeler, bulgular, kanıtlar ve geçmiş okunabilir.

- `GET /api/bakimlar/{id}/tamamlama` eksikleri, sürümü, süreyi, açık bulguları ve sonuç önerisini verir.
- `POST /api/bakimlar/{id}/tamamla` için `onay`, `version` ve `sonuc` gönderilir. Çakışmada güncel özet tekrar incelenir.

Geliştirme kapalı. Manuel ve canlı entegrasyon doğrulamaları bekliyor.

## Bakım düzenleme

[FR-18 · PDD-037](../../reports/037-bakim-duzenleme-modulu-raporu.md) tamamlandı. Bakım detayından düzenleme açılır. PUT /api/bakimlar/{id} sürüm ve alanları JSON ile alır. Yeni dosyalar varsa multipart içindeki plan JSON parçasına belgeler eklenir. Dosya başına 10 MB, istek başına 51 MB ve en fazla beş yeni dosya kabul edilir. Hatalı gönderimde form korunur. Sürüm çakışmasında güncel kayıt yeniden incelenmelidir.
