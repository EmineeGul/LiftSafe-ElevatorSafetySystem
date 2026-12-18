# PDD-007 – Backend ve Frontend Port Yapılandırması

- PDD numarası: PDD-007
- Başlık: Backend ve Frontend Port Yapılandırması
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin yerel geliştirme ortamındaki port yapılandırmasını düzenle.

Bilgisayarda başka projeler de çalıştığı için mevcut servislerle port çakışması oluşmamalıdır.

LiftSafe backend portu: 8085

LiftSafe frontend portu: 5175

Spring Boot yapılandırmasında backend portunu 8085 olarak belirle.

Vite yapılandırmasında frontend portunu 5175 olarak belirle.

Vite strictPort özelliğini kullan. Port dolu olduğunda farklı bir porta otomatik geçiş yapılmamalıdır.

Frontend API bağlantı adresini backend portuyla uyumlu hale getir.

Gerekli CORS yapılandırmasında frontend adresini dikkate al.

Backend çalıştırma komutu:

cd C:\YDG\LiftSafe\backend

mvn.cmd spring-boot:run

Frontend çalıştırma komutu:

cd C:\YDG\LiftSafe\frontend

npm.cmd run dev

Frontend erişim adresi:

http://localhost:5175/

Backend erişim adresi:

http://localhost:8085/

PostgreSQL portunu değiştirme.

Diğer projelerin yapılandırmalarına ve çalışan süreçlerine müdahale etme.

Mevcut proje mimarisini ve uygulama kodlarını gereksiz yere değiştirme.
