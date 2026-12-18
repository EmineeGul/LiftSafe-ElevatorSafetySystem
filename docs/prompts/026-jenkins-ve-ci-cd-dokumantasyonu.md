# PDD-026 – Jenkins ve CI/CD Dokümantasyonu

- PDD numarası: PDD-026
- Başlık: Jenkins ve CI/CD Dokümantasyonu
- Arşivleme türü: Yeni dokümantasyon görevi.
- Durum: Dokümantasyon tamamlandı
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin mevcut Jenkins CI/CD altyapısını dokümante et.

Oluşturulacak dosyalar:

- docs/devops/01-jenkins-kurulumu-ve-yapilandirma.md
- docs/devops/02-pipeline-mimarisi.md
- docs/devops/03-otomatik-test-entegrasyonu.md
- docs/devops/04-gelecek-ci-cd-asamalari.md

## Mevcut ortam

- Jenkins: Windows ortamı.
- Jenkins adresi: http://localhost:8080/
- Job adı: LiftSafe-CI-CD
- GitHub repository: https://github.com/EmineeGul/LiftSafe-ElevatorSafetySystem
- Branch: main
- Pipeline Script Path: Jenkinsfile
- Backend portu: 8085
- Frontend portu: 5175
- JDK aracı: JDK17
- Maven aracı: Maven3

Kullanıcı tarafından geçmişte belirtilen SCM polling yapılandırması:

H/2 * * * *

Jenkins sunucusuna bağlanmadan bu yapılandırmayı kullanıcı tarafından sağlanan geçmiş bilgi olarak belirt.

## Pipeline mimarisi

Mevcut Jenkinsfile dosyasını esas al.

Pipeline aşamalarını gerçek sıralarıyla dokümante et.

Beklenen mevcut aşamalar:

1. SCM Checkout.
2. Araç sürümü doğrulama.
3. Backend Unit Test.
4. Backend Package.
5. Frontend bağımlılık kurulumu.
6. Frontend Build.

Mermaid pipeline akış diyagramı oluştur.

Unit Test başarısız olduğunda sonraki aşamaların çalışmaması gerektiğini mevcut Jenkinsfile davranışına göre açıkla.

## Otomatik test raporları

Maven Surefire ve Jenkins JUnit raporlama mekanizmasını dokümante et.

Test raporlarının hangi dosyalardan alındığını mevcut Jenkinsfile üzerinden doğrula.

Başarılı ve başarısız pipeline davranışlarını açıkla.

Yerel ortamda 113 testin başarılı olduğuna ilişkin geçmiş Codex raporu bulunmaktadır.

Ancak Jenkins üzerinde 113 testin başarılı olduğu ayrıca doğrulanmadıysa bunu kesinleşmiş Jenkins sonucu olarak gösterme.

## Gelecek aşamalar

- Integration Test entegrasyonu.
- Selenium E2E entegrasyonu.
- Excel tabanlı testler.
- JaCoCo kod kapsamı.
- Güvenlik kontrolleri.
- Bütün testler başarılı olduğunda otomatik deployment.
- Yapay zekâ destekli test ajanı.

Bu aşamaları planlanan çalışmalar olarak kaydet.

Jenkinsfile dosyasını değiştirme.

Jenkins job yapılandırmasına müdahale etme.
