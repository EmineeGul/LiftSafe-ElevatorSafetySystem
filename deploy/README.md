# PDD-075-E · Yerel dağıtım

Varsayılan durum kapalıdır. [Jenkinsfile](../Jenkinsfile) içindeki Deploy aşaması tek giriş noktasıdır. Compose dosyasını tek başına başlatmayın. Hedef Windows üzerinde Docker Desktop Linux, proje adı liftsafe-release, yayın adresi http://127.0.0.1:8185. Yalnız Nginx port yayımlar. Java 17, PostgreSQL 17 ve Nginx imajları gerekir. Geliştirme DB ayarları kullanılmaz.

## Etkinleştirme öncesi

Kalıcı kurulum için önce onay alın. Güvenilir Jenkins işi ve korumalı dal kullanın. Denetleyici doğrudan `npipe:////./pipe/dockerDesktopLinuxEngine` kanalını seçer. Docker yetkisini güvenilmeyen işlerle paylaşmayın. Aynı hedef için tek iş ve tek dizin kullanın.

### PDD-075-F2 · Manuel Jenkins adımları

1. Jenkins hizmetinin 127.0.0.1:8080 üzerinde çalıştığını doğrulayın. Yerel terminalde proje kökünden `python -I -B deploy/validate_jenkins.py` çalıştırın. Yetkili kullanıcı adını ve kişisel Jenkins API tokenını gizli isteme girin. Tokenı komut satırına veya sohbete yazmayın. Yalnız PASS 200 sonucunu kabul edin. CSRF ve anonim izinleri değiştirmeyin.
2. [Boş şablonu](credential.example.json) proje dışındaki erişimi kısıtlı bir dizine kopyalayın. Yalnız kopyayı düzenleyin. ref için onaylı checkout GIT_BRANCH değerini, storage için hizmetin yazabildiği, Docker ile paylaşılabilen ayrı kalıcı dizinin mutlak yolunu girin. Yeni izin gerekiyorsa önce onay alın.
3. Parola yöneticisiyle password ve jwt için ayrı ayrı 48 rastgele bayt oluşturup aşağıdaki biçimlerde kodlayın. Değerleri yöneticide saklayın. İlk kurulumda yalnız boş hedef için bootstrap true kullanın.
4. Jenkins → Manage Jenkins → Credentials → System → Global credentials → Add Credentials ekranında Secret file seçin. Varsa güvenilir işe özel depoyu tercih edin. UTF-8 kopyayı yükleyin, ID olarak `liftsafe-deploy-config` girin. Kaydettikten sonra geçici kopyayı kaldırın. İlk başarılı kurulumdan sonra aynı sırlarla bootstrap false olacak şekilde güncelleyin.
5. İşin ortamında LIFTSAFE_DEPLOY_REF değerini ref ile eşleştirin. Yayın onayı ve güncel kontroller tamamlanana kadar LIFTSAFE_DEPLOY_ENABLED kapalı kalsın.

Jenkins Secret File kimliği `liftsafe-deploy-config` için UTF-8 JSON alanları aşağıdadır. Gerçek değerleri çalışma alanına yazmayın.

| Alan | Değer |
|---|---|
| mode | local-compose |
| job, ref | JOB_NAME ve GIT_BRANCH ile birebir aynı iki ayrı alan |
| site | http://127.0.0.1:8185 |
| storage | Önceden oluşturulmuş mutlak dizin yolu |
| password | Ayrı DB için 32–128 karakter rastgele Base64URL, dolgusuz |
| jwt | En az 32 rastgele baytın standart Base64 karşılığı |
| bootstrap | Yalnız ilk boş kurulum için true, ardından false |

İş ayarlarında LIFTSAFE_DEPLOY_REF dal ile aynı, LIFTSAFE_DEPLOY_ENABLED true olmalıdır. PR kapalıdır. Secret File yalnız Deploy sırasında bağlanır. Docker yöneticileri konteyner ortamındaki sırları okuyabilir. Gerçek sırlarla Compose config çıktısı üretmeyin. PostgreSQL rolü ilk kurulumda oluşur, credential değişikliği rol parolasını değiştirmez.

## Geçiş ve kurtarma

Gate iş, build, SHA ve ZIP özetini kaydeder. Denetleyici değişen paketi reddeder. İlk boş DB'de Spring Flyway çalışır. Sonrasında migration dosyaları veya kayıtlı Flyway geçmişi değişirse ayrı inceleme gerekir. Her yükseltmede önce çalışan sürüm sınanır ve pg_dump yedeği geçici DB'ye geri yüklenir. data, backups ve routing birimleri ile storage altındaki packages ve sites korunmalıdır.

Aday diğer Java yuvasında başlar. Nginx geçici yönlendirmesi en fazla yaklaşık 77 saniye sürer. Ana sayfa özeti, API yanıtı ve yuvası, DB, çalışan JAR özeti ve release.json doğrulanınca yönlendirme kalıcılaşır. Eski Java durur, dosyaları saklanır. Hata halinde geçici bağlantı kaldırılır ve önceki sürüm yeniden sınanır. Jenkins kesilirse Nginx süre dolunca veya yeniden başladığında onaysız geçişi bırakır. Arka planda kalan aday süreçleri kontrol edin. Onay yanıtı kaybolursa UNVERIFIED durumunda routing birimindeki current hedefini, release.json ve çalışan yuvayı karşılaştırmadan yeniden yayın yapmayın.

Rollback trafik içindir. İki yuva aynı dağıtım DB'sini kullanır, yazılan veriler geri sarılmaz. İlk kurulumda eski sürüm yoktur. Başarısız ilk migration veya dolu DB ile kayıp yönlendirme durumunda otomatik sıfırlama yapılmaz. Birimleri silmeyin. Yedek ve geçmişi inceleyin. Aynı build dizini tekrar kullanılmaz. Dashboard sonuçları son geçiş anına aittir.
