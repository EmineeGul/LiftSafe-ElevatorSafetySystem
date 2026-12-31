PDD-075-G2: G1 başarılı dağıtımını ve kullanıcı manuel kontrolünü esas al.

- Mevcut çalışan blue sürümünü ve PostgreSQL volume'unu koru.
- Jenkins deploy credential, dağıtım denetleyicisi ve SYSTEM erişimini doğrula.
- LIFTSAFE_DEPLOY_ENABLED=true yapılandırması için gerekli adımları hazırla.
- Bootstrap kapalı kalsın; mevcut dağıtım üzerinden blue-green güncelleme gerçekleştirilecek.
- Quality Gate PASS olmadan deploy yapılmadığını doğrula.
- Otomatik dağıtımda SHA, Flyway, frontend, API ve sağlık kontrollerini zorunlu tut.
- Canlı AI test üretimi ve Docker mutasyon doğrulamasının Jenkins içinde çalışması için gerekli ayarları kontrol et.
- Dashboard ve dağıtım geçmişini güncelle.
- PDD, README, rapor, indeks ve izlenebilirliği güncelle.

Git push ve yeni Jenkins build öncesinde READY/BLOCKED sonucu ver. Mevcut yayını kesme, geliştirme DB'sine dokunma. Minimum token kullan.
