# PDD-025 – Test Dokümantasyonu

- PDD numarası: PDD-025
- Başlık: Test Dokümantasyonu
- Arşivleme türü: Yeni dokümantasyon görevi.
- Durum: Dokümantasyon tamamlandı
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin mevcut test mimarisini ve geçmiş test sonuçlarını dokümante et.

Oluşturulacak dosyalar:

- docs/testing/01-test-stratejisi.md
- docs/testing/02-unit-test-envanteri.md
- docs/testing/03-test-sonuclari.md
- docs/testing/04-gereksinim-test-izlenebilirligi.md
- docs/testing/05-gelecek-test-asamalari.md

## Test stratejisi

Aşağıdaki test seviyelerinin amaçlarını açıkla:

- Unit Test.
- Integration Test.
- Selenium E2E Test.
- Excel tabanlı parametreli test.
- Güvenlik testi.
- Kod kapsamı analizi.
- Yapay zekâ destekli test senaryosu üretimi.

Mevcut durumda hangilerinin geliştirildiğini ve hangilerinin planlandığını belirt.

## Unit Test envanteri

Mevcut yedi test sınıfını incele.

Her test sınıfı için:

- Sınıf adı.
- Test edilen production sınıfı.
- Test metot adı.
- Test amacı.
- Beklenen davranış.
- İlgili gereksinim.
- İlgili PDD numarası.

bilgilerini kaydet.

Parametreli test metotları ile Maven tarafından sayılan ayrı test çalıştırmalarını birbirine karıştırma.

## Geçmiş test sonuçları

Kullanıcı tarafından sağlanan geçmiş sonuçlar:

- Aşama 1: 26/26 başarılı.
- Aşama 2: 35/35 başarılı.
- Aşama 3: 113/113 başarılı.

Son aşamada:

- Failures: 0
- Errors: 0
- Skipped: 0
- BUILD SUCCESS

Bu sonuçları geçmiş raporlanan test sonuçları olarak kaydet.

Testleri yeniden çalıştırma.

Yüzde 100 test başarısının yüzde 100 kod kapsamı anlamına gelmediğini belirt.

JaCoCo ölçümü yapılmamışsa kod kapsamı yüzdesi oluşturma.

## Gelecek test aşamaları

Aşağıdaki işlemleri henüz tamamlanmamış geliştirme görevleri olarak dokümante et:

- PostgreSQL Integration Testleri.
- Gerçek HTTP ve Spring Security testleri.
- Veritabanı constraint testleri.
- Transaction rollback testleri.
- Eşzamanlı işlem testleri.
- Selenium E2E Testleri.
- Excel parametreli testler.
- JaCoCo.
- Security Check.
- Yapay zekâ test ajanı.

Mevcut Unit Testlerin bu test seviyelerinin yerine geçmediğini açıkla.
