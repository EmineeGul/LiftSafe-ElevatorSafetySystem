PDD-075-F3: AGENTS.md, F2 raporu ve deploy/README.md dosyalarını incele.

- Son Jenkins build sonucunu ve varsa başarısızlık nedenlerini kontrol et.
- liftsafe-deploy-config credential oluşturmak için gerekli gerçek yapılandırmayı güvenli şekilde hazırla.
- Jenkins arayüzünde hangi alanlara ne girileceğini adım adım bildir.
- Gizli bilgileri terminal çıktısına, raporlara veya Git'e yazma.
- Kimlik doğrulamalı Jenkinsfile canlı doğrulamasını tamamla.
- Docker, Nginx, PostgreSQL, JaCoCo baseline ve Quality Gate ön koşullarını kontrol et.
- Tam CI/CD ve gerçek deploy için READY/BLOCKED sonucu ver.

Onaysız Jenkins build, Git, Groq, deploy veya gerçek DB işlemi yapma. Minimum token kullan.
