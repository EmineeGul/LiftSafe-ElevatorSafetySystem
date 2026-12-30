# PDD-075-C2 · 30.12.2026 · Canlı izolasyon 5/5

[İstek](../prompts/075-C2-docker.md) · [Önceki durum](075-C-docker.md) · [Canlı test](../../ai-agent/live_review_box.py)

Docker Desktop WSL2 Linux Engine 29.4.2 ile Docker Hub resmi docker.io/library/eclipse-temurin:17-jdk-jammy imajı kullanıldı. JDK 17.0.21.1+2, özet sha256:163b4478e9f04b27dfa6e0c598fe27727b7bf79b75acd2638cff9d264c258735.

Jenkins hizmet hesabı LocalSystem. dockerDesktopLinuxEngine kanalının erişim listesinde SYSTEM için tam erişim (A;;FA;;;SY) doğrulandı. Canlı testler kullanıcı hesabında çalıştı. Jenkins işlemi içinden API çağrısı ve LocalSystem Maven önbelleği sınanmadı. Kalıcı yetki değişmedi.

ai-agent içinde python -m unittest live_review_box 42,006 saniyede tamamlandı. Aşağıdaki geçici container adlarının ls-review- sonrasındaki ilk sekiz karakteri çalışma sırasındadır. ASSERTION, JUnit AssertionFailedError sonucudur.

| Senaryo | Bozuk girdi | Referans PASS | Mutasyon ASSERTION |
|---|---|---|---|
| JUnit | — | 086d835d | 3ecb0e0f |
| Mockito | — | aac890c9 | 90d0b526 |
| Integration | — | d1b133ef | 8cdd2299 |
| Selenium test çifti | — | 02b91df3 | 50d6b152 |
| Onarım | ef5c8cad ASSERTION | 80ccd84d | 12bca75b |

Her çalıştırmada yalnız loopback, UID/GID 65534, sıfır etkin yetenek, seccomp, NoNewPrivs, Docker socket ve sır değişkenlerinin yokluğu doğrulandı. Kök ve girdi yazma girişimleri engellendi. JVM dosya, ortam, süreç ve bağlantı izinlerini reddetti. Ana proje bağlanmadı. Cgroup değerleri 1 CPU, 512 MiB, sıfır swap ve 64 PID olarak okundu. /work tmpfs 128 MiB. Ayrı 60 saniyelik uyku denemesi 30,5 saniyede kod 124 ve BLOCKED döndürdü. 12 çevrimdışı test geçti.

Geçici container kalmadı. Desktop kapanınca backend PID 19064 ve 31256 sonlandı, WSL2 dağıtımları durdu. İmaj önbellekte kaldı. Desktop mevcut dashboard-postgres container’ını otomatik başlattı. Veritabanına bağlanılmadı. Git, Groq, Jenkins build ve deploy çalıştırılmadı. Engine kapalıyken doğrulama BLOCKED kalır.

## 30.12.2026 · Tekrar doğrulaması

Jenkins hizmeti LocalSystem hesabında çalışıyordu (PID 6644). İlk geçici görev kaydı 0x80070005 ile reddedildi. Yönetici yetkisiyle oluşturulan tek seferlik SYSTEM görevi, Docker CLI ile dockerDesktopLinuxEngine kanalından sunucu sürümünü sorguladı. Görevin son çalışma zamanı ve çıkış kodu 0 doğrulandı. Görev kaldırıldı. Kalıcı izin değişmedi. Bu kontrol hizmet hesabı erişimini kapsar. Jenkins build çalıştırılmadı.

Engine 29.4.2 ve yukarıdaki aynı resmi imaj ile 48,207 saniyede 5/5 senaryo geçti. Kullanıcı hesabında değişmeyen izolasyon kontrolleriyle çalışan container kimlik önekleri aşağıdadır.

| Senaryo | Bozuk girdi | PASS | Mutasyon ASSERTION |
|---|---|---|---|
| JUnit | — | 49a0931f | 0dbbf82c |
| Mockito | — | ff9cedf4 | abb264db |
| Integration | — | e761a8a8 | 8f10fcdb |
| Selenium test çifti | — | 475925f6 | 5818b029 |
| Onarım | 21be191f ASSERTION | 91c5a42e | 377ace7c |

Kalan ls-review container sayısı 0. Desktop kapatıldı, backend PID 9696 ve 11700 sonlandı. Otomatik başlayan dashboard-postgres ile işlem yapılmadı. Spring Boot veya Vite başlatılmadı. 8085 ve 5175 boş.
