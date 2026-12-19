# PDD-032 – Yeni Bakım Planlama Unit Testleri

## 1. Amaç ve çalışma kuralları

C:\YDG\LiftSafe projesinde PDD-031 kapsamında geliştirilen Yeni Bakım Planlama modülünün gerekli backend Unit Testlerini oluştur.

AGENTS.md dosyasını oku ve bütün kurallarına uy.

Codex kullanım hakkı sınırlıdır. Minimum token tüketimiyle çalış. Yalnızca ilgili production sınıflarını, mevcut testleri ve PDD-031 raporunu incele.

Gereksiz analiz, refactoring veya kapsam dışı geliştirme yapma.

## 2. PDD yaklaşımı

Göreve başlamadan önce bu promptun tamamını özgün haliyle kaydet:

docs/prompts/032-yeni-bakim-planlama-unit-testleri.md

Görev sonunda raporu oluştur:

docs/reports/032-yeni-bakim-planlama-unit-testleri-raporu.md

PDD indekslerini güncelle.

Stitch promptlarını ve görsellerini arşivleme. docs/designs/ klasörüne müdahale etme. Önceki PDD promptlarını değiştirme.

## 3. Mevcut durum

PDD-031 tamamlandı.

- Mevcut 217 test çalıştırması başarılı.
- V7 migration izole PostgreSQL ortamında doğrulandı.
- Bakım planlama API üzerinden çalışıyor.
- Asansör ve personel zaman çakışmaları kontrol ediliyor.
- Eşzamanlı çakışan isteklerden biri 201, diğeri 409 alıyor.
- Tekrarlanan istek ikinci bakım kaydı oluşturmuyor.
- Geçersiz belge yüklemesinde transaction geri alınıyor.
- Şirket izolasyonu uygulanıyor.
- Altı örnek kontrol listesi şablonu bulunuyor.
- Null şirket kimliği güvenlik kontrolü düzeltildi.

Bu bilgiler PDD-031 raporuna dayanmaktadır. Gerçek production kodunu inceleyerek testleri mevcut uygulamaya uygun oluştur.

Mevcut 217 testin tamamını koru.

## 4. Test standartları

JUnit 5 ve Mockito kullan.

Mevcut test mimarisini koru.

Arrange, Act, Assert yaklaşımını uygula.

Türkçe karakter içermeyen Türkçe metot isimleri ve kısa Türkçe açıklamalar kullan.

Tarih ve saat testlerinde sabit Clock kullan.

Anlamlı olduğunda parametreli testlerden yararlan.

Test edilen sınıfın kendisini mocklama.

Belirli bir test sayısı hedefleme.

Getter, setter, constructor, enum sabiti ve basit DTO alanları için gereksiz test yazma.

Mevcut testlerde doğrulanan ortak davranışları tekrar test etme.

## 5. Başarılı bakım planlama

Geçerli bir bakım planının oluşturulmasını doğrula.

Tek bir kapsamlı başarılı senaryoda aşağıdaki önemli davranışları kontrol et:

- Bakım numarasının sistem tarafından oluşturulması.
- Doğru şirket, asansör ve personel ilişkisinin kurulması.
- Başlangıç durumunun PLANLANDI olması.
- Tahmini sürenin doğru hesaplanması.
- Bakım sonucunun boş olması.
- Gerçek başlangıç ve tamamlanma tarihlerinin boş olması.
- Kontrol listesi şablonunun doğru ilişkilendirilmesi.
- Oluşturan kullanıcının kaydedilmesi.
- Başarılı işlem geçmişinin oluşturulması.
- Asansörün son bakım tarihinin ve kullanım uygunluğunun değiştirilmemesi.

Her alan için ayrı test oluşturma.

## 6. Şirket izolasyonu ve yetkilendirme

Kritik güvenlik senaryolarını doğrula:

- Başka şirkete ait asansörle bakım planlanamaması.
- Başka şirkete ait teknik personelin atanamaması.
- Pasif veya teknik görev almaya yetkili olmayan personelin reddedilmesi.
- Arşivlenmiş asansöre bakım planlanamaması.
- Pasif asansörler için mevcut iş kuralının uygulanması.
- Kullanıma uygun olmayan aktif asansöre düzeltici bakım planlanabilmesi.
- Şirket kimliği null olduğunda NullPointerException yerine yetkisiz erişim hatası oluşması.
- Yetkisiz işlemlerde bakım kaydı ve başarılı işlem geçmişi oluşturulmaması.

PDD-030 kapsamında zaten doğrulanan güvenlik davranışlarını gereksiz yere tekrar etme.

## 7. Tarih, saat ve süre doğrulaması

Aşağıdaki kritik sınır değerlerini mümkün olduğunca parametreli testlerle doğrula:

- Geçmiş tarihe bakım planlanamaması.
- Bugün için geçmiş başlangıç saatinin reddedilmesi.
- Bitiş saatinin başlangıçtan önce olması.
- Başlangıç ve bitiş saatinin eşit olması.
- Geçerli başlangıç ve bitiş saatlerinden doğru süre hesaplanması.

Frontend tarafından gönderilen hesaplanmış süreye güvenilmediğini doğrula.

## 8. Asansör ve personel zaman çakışmaları

Mevcut müsaitlik ve planlama servislerinin gerçek iş mantığını test et.

Gerekli senaryolar:

- Aynı asansör için çakışan bakımın reddedilmesi.
- Aynı personel için çakışan bakımın reddedilmesi.
- Bitişik zaman aralıklarının kabul edilmesi.
- Bir zaman aralığının diğerini tamamen kapsaması.
- Çakışma bulunduğunda bakım kaydı oluşturulmaması.
- Müsaitlik sorgularında doğru şirket kapsamının kullanılması.

Zaman çakışması tamamen SQL sorgusunda hesaplanıyorsa sahte Mockito hesaplamaları oluşturma.

Gerçek PostgreSQL sorgu davranışı ve eşzamanlı transaction garantilerini Integration Test kapsamına bırak.

## 9. Tekrarlanan istek ve bakım numarası

Mevcut uygulamadaki tekrar gönderim güvenliği ve numara üretim mantığını incele.

Java seviyesinde doğrulanabilen gerekli davranışları test et:

- Aynı isteğin ikinci bakım kaydı oluşturmaması.
- Tekrarlanan istekte başarılı işlem geçmişinin tekrar oluşturulmaması.
- Bakım numarasının istemci tarafından belirlenmemesi.

Veritabanı UNIQUE kısıtlarını ve eşzamanlı numara üretimini Mockito ile doğrulanmış gibi raporlama.

## 10. Kontrol listesi doğrulaması

Aşağıdaki anlamlı senaryoları doğrula:

- Geçerli kontrol listesi şablonunun seçilebilmesi.
- Geçersiz veya erişilemeyen şablonun reddedilmesi.
- Bakım türü veya asansör türüyle uyumsuz şablonun reddedilmesi.
- Planlama sırasında kontrol maddelerinin tamamlanmış olarak işaretlenmemesi.
- Şablon sürümü veya planlama anındaki kontrol listesi kopyasının korunması.

Altı örnek şablonun her biri için aynı davranışı tekrar eden testler yazma.

## 11. Dosya ve belge yönetimi

Mevcut Asansör Dosya Yönetimi testlerini incele.

Ortak dosya doğrulama altyapısında daha önce test edilmiş dosya imzası, MIME türü ve uzantı kontrollerini gereksiz yere tekrar etme.

Yalnızca bakım modülüne özgü gerekli davranışları doğrula:

- Geçerli belgelerin bakım kaydıyla ilişkilendirilmesi.
- Geçersiz belgenin reddedilmesi.
- Bakım modülüne özgü dosya boyutu, toplam boyut veya adet sınırları.
- Belgelerin bakım öncesi referans belgesi olarak saklanması.
- Belge doğrulaması başarısız olduğunda başarılı işlem geçmişi oluşturulmaması.

Gerçek transaction rollback davranışını Unit Test ile kanıtlanmış gibi raporlama.

## 12. Asansör bakım tarihi entegrasyonu

PDD-031 kapsamında geliştirilen tarih hesaplama mantığını doğrula:

- Yeni bakım planının asansörün son bakım tarihini değiştirmemesi.
- Periyodik bakım yükümlülüğü tarihinin korunması.
- En erken açık bakım görevinin doğru belirlenmesi.
- Daha ileri tarihli yeni bakımın mevcut daha erken görevi yanlışlıkla değiştirmemesi.
- Asansörün kullanım uygunluğu sonucunun korunması.

Başarılı planlama testinde doğrulanan davranışları tekrar etme.

Dashboard ve Bakım Yönetimi yalnızca mevcut API verilerini kullanıyorsa gereksiz ayrı Unit Test oluşturma.

## 13. Test organizasyonu

Mevcut production sınıflarına göre gerekli test sınıflarını oluştur.

Önerilen isimler:

- BakimPlanlamaServisiTest.java
- BakimMusaitlikServisiTest.java
- BakimPlanlamaIstegiTest.java
- BakimBelgeServisiTest.java

Bunlar yalnızca öneridir. Gerçek sınıf yapısına uygun hareket et.

Gereksiz test sınıfı veya yardımcı sınıf oluşturma.

Birbiriyle ilişkili senaryoları aynı test sınıfında tut.

## 14. Kapsam dışı işlemler

Aşağıdaki işlemleri gerçekleştirme:

- Production kodu değişikliği.
- Yeni ekran geliştirmesi.
- Frontend değişikliği.
- Integration Test.
- Selenium Test.
- Excel tabanlı test.
- JaCoCo kurulumu.
- Gerçek PostgreSQL bağlantısı.
- Flyway migration çalıştırılması.
- Spring Boot context başlatılması.
- Jenkinsfile değişikliği.

Production kodunda hata tespit edersen raporla. Testleri geçirmek için iş kurallarını değiştirme.

Mevcut testleri silme, devre dışı bırakma veya assertion kaldırma.

## 15. Testlerin çalıştırılması

Backend dizininde çalıştır:

mvn.cmd test

Surefire sonuçlarından gerçek test sayılarını doğrula.

Raporlanacak bilgiler:

- Önceki test çalıştırması: 217.
- Yeni test metodu sayısı.
- Parametreli test metodu sayısı.
- Yeni test çalıştırması sayısı.
- Toplam başarılı test sayısı.
- Failures.
- Errors.
- Skipped.
- Maven build sonucu.

Mevcut 217 testin korunduğunu doğrula.

Test sayısını kod kapsamı yüzdesi olarak gösterme.

Gerekli davranışlar doğrulandığında yeni test eklemeyi bırak.

## 16. PDD dokümantasyonu

PDD-032 raporunu oluştur ve yalnızca gerekli dokümantasyon bölümlerini güncelle:

- docs/README.md
- docs/prompts/README.md
- docs/reports/README.md
- docs/testing/02-unit-test-envanteri.md
- docs/testing/03-test-sonuclari.md
- docs/testing/04-gereksinim-test-izlenebilirligi.md
- docs/testing/05-gelecek-test-asamalari.md
- docs/requirements/05-izlenebilirlik-matrisi.md
- İlgili bakım modülü dokümantasyonu.

Yeni testleri mevcut gereksinimlerle ilişkilendir.

Tespit edilen hataları ve Integration Test aşamasına bırakılan kontrolleri raporla.

Gereksiz dokümantasyon tekrarı oluşturma.

## 17. Zorunlu kurallar

AGENTS.md kurallarına uy.

Backend 8085 ve frontend 5175 portlarını değiştirme.

Unit Test için sunucu başlatma.

İşlem sonunda port durumlarını kontrol et.

Kullanıcıya, Jenkins'e, PostgreSQL'e veya başka projelere ait süreçleri kapatma.

Hiçbir Git veya GitHub işlemi gerçekleştirme.

Git add, commit, push, pull, fetch, branch işlemleri, GitHub API ve CLI kullanımı yasaktır.

Jenkinsfile dosyasını değiştirme.

Tüm değişiklikleri yerel bilgisayarda bırak.

## 18. Sonuç raporu

Kısa ve doğrulanabilir bir sonuç raporu ver.

Test sınıflarını, yeni test sayılarını, toplam test sonucunu, Maven sonucunu, tespit edilen eksiklikleri ve doğrulama sınırlarını belirt.

PDD-032 prompt ve rapor dosyalarının bağlantılarını ver.

8085 ve 5175 port durumlarını belirt.

Git ve GitHub işlemi yapılmadığını belirt.

Kullanım limiti nedeniyle görev yarıda kalırsa tamamlanmamış işlemleri başarılı gösterme. Devam edilecek noktayı mümkünse PDD raporuna kaydet.

Görev tamamlandıktan sonra dur.

PDD-033 Bakım Detay geliştirmesine başlama.