# PDD-075-G1 · 31.12.2026 · İlk yerel yayın PASS

[İstek](../prompts/075-G1-yerel.md) · [#68 denetimi](075-F5-denetim.md) · [Yerel yayın](http://127.0.0.1:8185/) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-075-g1)

Kullanıcı tek seferlik #68 yerel dağıtımını onayladı. #68 Jenkins SUCCESS, Gate PASS ve kendi deployment.json sonucu BLOCKED olarak korundu. Yerel dağıtımın ayrı kaydı `C:\LiftSafeRelease\staging\68\local-deployment.json` içinde PASS / confirmed. Jenkins otomatik dağıtımı kapalı.

- Revizyon `eb808dc81f19dac0cbc06d888a7ab7cc986f72b9`. Gate ve kopyalanan ZIP SHA-256 `066e35f6d355b9ad12cbc722a201ff5ff85f62b28a5ffe2f14433aaf652b918c`.
- Docker Linux 29.4.2. Geçici SYSTEM görevi üç imajı, Compose erişimini, dizin yazma yetkisini, ZIP ve salt okunur SQLite coverage_snapshots #68 kaydını doğruladı. 665 test, revizyon, LINE %86,95584 ve BRANCH %65,82765 eşleşti. Görev kaldırıldı.
- Jenkins Secret file mevcut ve dolu. İçerik eşitliği doğrulanmadı. Onaylı kullanıcıya özel F3 kopyası kullanıldı. Boş hedef kontrolünden sonra bootstrap yalnız ilk çağrıda bellekte açıldı. Kopya false kaldı.
- PostgreSQL 17 release DB iç ağda, ana makineye DB portu açılmadı. data, backups ve routing volume bağlantıları doğrulandı. Flyway 44/44 başarılı. JAR migration listesi, paket özeti ve uygulama yeniden oluşturulduktan sonra DB geçmişi doğrulandı.
- İlk aday boş giriş isteğinde 400 yerine 401 aldığı için sağlık kontrolünden geçmedi. Trafik açılmadan durdu. [Compose](../../deploy/compose.yaml) artık kimliksiz oturum sorgusunda 401 ve Bearer başlığını denetliyor. [Denetleyici](../../ai-agent/local_deploy.py) boş JSON girişinde 401, uygulamaya özgü hata gövdesi ve doğru yuva başlığını arıyor. Test verisi güncellendi. Paket ve DB korunarak yalnız blue yeniden oluşturuldu.
- Kalıcı yönlendirme /sites/68-eb808dc81f19. Java ve DB healthy. Altı HTTP dosyası ZIP ile aynı. API, çalışan JAR SHA-256 ve release.json doğrulandı. İlk yayında geri dönülecek önceki sürüm yok.
- Docker Linux Java PID 16072, üst PID 16048, başlangıç 06:21:16 UTC, java -jar /app.jar. Onaylı yayın açık kaldı. Nginx 127.0.0.1:8185, Windows dinleyici PID 21800. Geliştirme sunucusu başlatılmadı. 8085 ve 5175 boş.

42 eski XML, önceki HTML ve JaCoCo yerel olarak `%LOCALAPPDATA%\LiftSafe-G1\pre-68` altına taşındı. Yerel Dashboard ve bağlantılı JaCoCo #68 arşivinden alındı. 665 kayıt, sıfır eski sınıf ve sıfır uyarı doğrulandı. Yerel başlık yayın anındaki durumu gösterir. Yeni test, Jenkins build, Git, Groq veya geliştirme DB işlemi yapılmadı.
