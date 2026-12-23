# PDD-040 – Arıza Yönetimi ve Listeleme Unit Testleri

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-039 tamamlandı. Mevcut 326 Unit Test başarılı.

## Görev

PDD-039 kapsamında geliştirilen arıza yönetimi backend kodları için JUnit 5 ve Mockito kullanarak anlamlı Unit Testler yaz.



Aşağıdaki iş kurallarını kapsa:

- Şirket izolasyonu ve yetkilendirme.
- Arıza listeleme, arama ve filtreleme.
- Sayfalama ve güvenli sıralama.
- Durum bazlı istatistik hesaplamaları.
- Açık ve kritik açık arıza hesaplamaları.
- Aylık grafik ve tür dağılımı hesaplamaları.
- İlk müdahale ve çözüm süreleri.
- Personel atamasının müdahale başlangıcı sayılmaması.
- Tanımlanmamış şirket politikalarının null dönmesi.
- Boş veri ve sınır durumları.
- Dışa aktarma yetkilendirmesi ve filtrelerin korunması.
- Excel ve CSV formül enjeksiyonu koruması.

Uygun senaryolarda ParameterizedTest kullan.

## Kurallar

- Yalnızca PDD-039 ile ilgili backend sınıflarını incele.
- Tüm projeyi tarama.
- Test sayısı hedefleme; iş kurallarına odaklan.
- Getter, setter ve anlamsız mock testleri yazma.
- Gerçek SQL doğrulamasını Unit Test başarısı olarak gösterme.
- Production kodunu değiştirme. Hata bulursan raporla.
- Mevcut 326 testi koru.
- Frontend ve migration dosyalarını değiştirme.
- Gerçek veritabanına dokunma.
- Sunucu başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.

## Doğrulama

Tüm yeni testler hazırlandıktan sonra mvn.cmd test komutunu bir kez çalıştır.



Surefire üzerinden önceki ve yeni test sayılarını, başarısız, hatalı ve atlanan testleri doğrula.

## PDD arşivi

Prompt:



docs/prompts/040-ariza-yonetimi-ve-listeleme-unit-testleri.md



Rapor:



docs/reports/040-ariza-yonetimi-ve-listeleme-unit-testleri-raporu.md



İlgili PDD indekslerini, Unit Test envanterini, test sonuçlarını ve gereksinim-test izlenebilirlik matrisini güncelle.



Başarılıysa PDD-040'ı kapat.



Önceki test sayısını, yeni test sayısını, toplam test sayısını ve varsa doğrulanamayan senaryoları kısa raporla.



Sonraki PDD'ye geçme.
