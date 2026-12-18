# PDD-001 – Proje Başlangıcı ve Katmanlı Mimari

- PDD numarası: PDD-001
- Başlık: Proje Başlangıcı ve Katmanlı Mimari
- Geliştirme tarihi: 12.12.2026
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme

---

LiftSafe – Asansör Güvenlik ve Bakım Uygunluk Denetim Sistemi isimli bir web uygulaması geliştireceğiz.

Proje dizini: C:\YDG\LiftSafe

Bu proje Yazılımda Doğrulama ve Güvence dersi kapsamında geliştirilecektir.

Teknolojiler:

- Java 17
- Spring Boot
- React
- Vite
- PostgreSQL
- Maven

Bu aşamada yalnızca projenin temel altyapısını ve katmanlı mimarisini oluştur.

Backend ve frontend birbirinden ayrı klasörlerde bulunmalıdır.

Backend katmanları:

- config
- controller
- dto
- entity
- exception
- repository
- service

Frontend katmanları:

- assets
- components
- context
- hooks
- layouts
- pages
- routes
- services
- styles
- utils

Backend ve frontend bağımsız şekilde geliştirilebilir olmalıdır.

İlerleyen aşamalarda JUnit, Mockito, Integration Test, Selenium E2E, Jenkins CI/CD ve yapay zekâ destekli test ajanı geliştirilecektir.

Anlaşılır Türkçe isimlendirme ve kısa Türkçe kod yorumları kullan. Java sınıf ve metot isimlerinde Türkçe karakter kullanma.

Bu aşamada iş modüllerini, veritabanı tablolarını veya kapsamlı kullanıcı arayüzlerini geliştirme.

Yalnızca temel proje altyapısını oluştur.
