# PDD-010 – Jenkins CI/CD Pipeline Altyapısı

- PDD numarası: PDD-010
- Başlık: Jenkins CI/CD Pipeline Altyapısı
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesi için Jenkins tabanlı otomatik build altyapısını oluştur.

Proje dizini:

C:\YDG\LiftSafe

GitHub repository:

https://github.com/EmineeGul/LiftSafe-ElevatorSafetySystem

Jenkins Windows ortamında çalışmaktadır.

Jenkins adresi:

http://localhost:8080/

Jenkins job adı:

LiftSafe-CI-CD

Pipeline kaynak kodunu GitHub repository üzerinden alacaktır.

Branch:

main

Script Path:

Jenkinsfile

Jenkins içerisinde yapılandırılan araçları kullan:

- JDK17
- Maven3
- Git
- Node.js
- npm

Projenin kök dizininde declarative Jenkins Pipeline yapısına uygun Jenkinsfile oluştur.

Windows ortamına uygun bat komutları kullan.

Pipeline aşamaları:

1. Kaynak kodların SCM üzerinden alınması.
2. Java, Maven, Git, Node.js ve npm sürümlerinin kontrol edilmesi.
3. Java 17 kullanıldığının doğrulanması.
4. Backend build işlemi.
5. Frontend bağımlılıklarının kurulması.
6. Frontend build işlemi.

Backend build komutu:

mvn -B -DskipTests clean package

Frontend bağımlılık kurulumu:

npm ci --include=dev

Frontend build komutu:

npm run build

Frontend package-lock.json dosyasının mevcut olduğunu kontrol et.

Herhangi bir komut başarısız olduğunda pipeline başarısız olmalıdır.

GitHub üzerinde yapılan değişikliklerin Jenkins tarafından otomatik algılanabilmesi için SCM polling yaklaşımı kullanılacaktır.

Polling yapılandırması:

H/2 * * * *

Pipeline aşamalarında anlaşılır Türkçe isimler ve kısa Türkçe açıklama yorumları kullan.

Gizli bilgileri Jenkinsfile içerisinde saklama.

Bu aşamada yalnızca otomatik build altyapısını oluştur.

Henüz aşağıdaki işlemleri ekleme:

- Otomatik Unit Test aşaması.
- Integration Test.
- Selenium E2E Test.
- Excel parametreli testler.
- Otomatik deployment.
- Yapay zekâ test ajanı.

Bu özellikler sonraki geliştirme aşamalarında eklenecektir.
