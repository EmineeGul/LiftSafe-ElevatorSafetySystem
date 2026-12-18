# PDD-017 – Jenkins Otomatik Unit Test Entegrasyonu

- PDD numarası: PDD-017
- Başlık: Jenkins Otomatik Unit Test Entegrasyonu
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin mevcut Jenkins CI/CD pipeline yapısına otomatik backend Unit Test aşaması ekle.

Mevcut Jenkinsfile dosyasını incele.

Proje Java 17, Spring Boot, Maven ve React kullanmaktadır.

Mevcut Jenkins job adı:

LiftSafe-CI-CD

Projede JUnit 5 ve Mockito kullanılarak oluşturulmuş toplam 35 Unit Test bulunmaktadır.

Jenkins pipeline her GitHub değişikliği algılandığında bu testleri otomatik çalıştırmalıdır.

## Pipeline sıralaması

1. Kaynak kodların SCM üzerinden alınması.
2. Kullanılan geliştirme araçlarının doğrulanması.
3. Backend Unit Test.
4. Backend Package.
5. Frontend bağımlılıklarının kurulması.
6. Frontend Build.

Backend Unit Test aşamasında backend klasöründe aşağıdaki Maven komutunu çalıştır:

call mvn -B test

Windows Jenkins ortamına uygun bat komutlarını kullan.

Unit Testlerden herhangi biri başarısız olursa pipeline başarısız olmalıdır.

Başarısız Unit Test sonrasında backend package ve frontend build aşamaları devam etmemelidir.

## Test raporları

Maven Surefire tarafından oluşturulan JUnit XML raporlarını Jenkins üzerinde yayımla.

Test raporları başarılı veya başarısız çalıştırmalardan sonra erişilebilir olmalıdır.

Bunun için uygun post always yaklaşımını kullan.

Jenkins arayüzünde aşağıdaki bilgiler görülebilmelidir:

- Toplam test sayısı.
- Başarılı test sayısı.
- Başarısız test sayısı.
- Test hata detayları.
- Test sonuçlarının geçmiş çalıştırmalarla karşılaştırılması.

Backend package aşamasında testleri ikinci kez çalıştırma.

Mevcut paketleme komutunu koru:

mvn -B -DskipTests clean package

Frontend bağımlılık kurulumu ve build aşamalarını değiştirme.

Mevcut SCM polling yapılandırmasını koru.

Pipeline aşamalarında anlaşılır Türkçe isimler ve kısa Türkçe yorumlar kullan.

Bu aşamada yalnızca Jenkinsfile dosyasını değiştir.

Yeni Unit Test oluşturma.

Integration Test, Selenium E2E Test, Excel testleri, deployment veya yapay zekâ test ajanı ekleme.

Gerçekleştirilen değişiklikleri kısa şekilde raporla.

Jenkins üzerinde gerçekten çalıştırılmamış pipeline sonucunu başarılı olarak raporlama.
