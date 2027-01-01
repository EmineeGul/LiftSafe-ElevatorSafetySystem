# PDD-075-E · Yerel dağıtım

## PDD-091 · FULL öncesi

Windows oturumunda Docker Desktop’ı elle başlatın. Jenkins LocalSystem hesabı kullanıcı oturumunu başlatmaz. Proje kökünde aşağıdaki iki komutun da 0 döndürdüğünü doğrulayın.

```powershell
docker --host npipe:////./pipe/dockerDesktopLinuxEngine info --format '{{.ServerVersion}}'
docker --host npipe:////./pipe/dockerDesktopLinuxEngine exec liftsafe-release-frontend-1 sh /tmp/route active
```

Rota mevcut bir /sites/ sürümünü göstermeli. Motoru dağıtım bitene kadar açık tutun. Bağlantı hatasında birimleri silmeyin veya ilk kurulum yapmayın. Jenkins raporunda Compose hataları için compose_exit_code alanına bakın.

[Jenkinsfile](../Jenkinsfile) içindeki Deploy aşaması yalnız LiftSafe-CI-CD işi ve origin/main için otomatik güncellemeye ayarlandı. Compose dosyasını tek başına başlatmayın. Hedef Windows üzerinde Docker Desktop Linux, proje adı liftsafe-release, yayın adresi http://127.0.0.1:8185. Yalnız Nginx port yayımlar. Java 17, PostgreSQL 17 ve Nginx imajları gerekir. Geliştirme DB ayarları kullanılmaz.

## PDD-075-G2 · Mevcut blue üzerinden güncelleme

1. [Geçmişi](history.md) ve çalışan rotayı doğrulayın. #68 blue etkin. Aynı `C:\LiftSafeRelease` dizinini ve `liftsafe-release_data` birimini koruyun. Jenkins güncellemeleri yalnız JSON boolean `bootstrap=false` kabul eder. Aşağıdaki F2 ilk kurulum adımları mevcut hedef için geçersizdir.
2. Manage Jenkins → Credentials → ilgili depo → `liftsafe-deploy-config` → Update ekranında kayıtlı dosya doğrulanamıyorsa G1 ile aynı korumalı dosyayı kullanın. Kind Secret file, job LiftSafe-CI-CD, ref origin/main, mode local-compose, site http://127.0.0.1:8185, storage C:/LiftSafeRelease. Sırları değiştirmeyin. Groq için `groq-api-key` Secret text olmalı.
3. PDD-075-G2.1 kapsamında aşağıdaki değerler Deploy aşamasında tanımlandı. Jenkins arayüzüne parametre veya global değişken eklemeyin.

```groovy
environment {
    LIFTSAFE_DEPLOY_REF = 'origin/main'
    LIFTSAFE_DEPLOY_ENABLED = 'true'
}
```

4. PR ve güvenilmeyen tetikleyicileri dışlayın. Değişen Jenkinsfile için yetkili doğrulayıcıdan PASS 200 alın. Önceki build veya G1 onayı yeni yayını yetkilendirmez.
5. Jenkinsfile içinde REVIEW_TESTS ve FAILURE_ADVICE varsayılanı true. GitHubPushCause ile gelen webhook iki seçeneği eski iş varsayılanlarında da açar. Manuel çalışmada seçimler korunur.
6. Gate PASS, arşiv özeti, etkin rota, aynı sırlar, Flyway geçmişi ve geri yüklenebilen yedek zorunlu. Green sağlıklı olduğunda geçici rotada API, frontend, JAR ve release.json kontrol edilir. Başarıda geçiş onaylanır ve eski yuva durur. Otomasyonu kapatmak için Deploy aşamasında LIFTSAFE_DEPLOY_ENABLED değerini 'false' yapın.

## Etkinleştirme öncesi

Kalıcı kurulum için önce onay alın. Güvenilir Jenkins işi ve korumalı dal kullanın. Denetleyici doğrudan `npipe:////./pipe/dockerDesktopLinuxEngine` kanalını seçer. Docker yetkisini güvenilmeyen işlerle paylaşmayın. Aynı hedef için tek iş ve tek dizin kullanın.

### PDD-075-F2 · Manuel Jenkins adımları

1. Jenkins hizmetinin 127.0.0.1:8080 üzerinde çalıştığını doğrulayın. Yerel terminalde proje kökünden `python -I -B deploy/validate_jenkins.py` çalıştırın. Yetkili kullanıcı adını ve kişisel Jenkins API tokenını gizli isteme girin. Tokenı komut satırına veya sohbete yazmayın. Yalnız PASS 200 sonucunu kabul edin. CSRF ve anonim izinleri değiştirmeyin.
2. [Boş şablonu](credential.example.json) proje dışındaki erişimi kısıtlı bir dizine kopyalayın. Yalnız kopyayı düzenleyin. ref için onaylı checkout GIT_BRANCH değerini, storage için hizmetin yazabildiği, Docker ile paylaşılabilen ayrı kalıcı dizinin mutlak yolunu girin. Yeni izin gerekiyorsa önce onay alın.
3. Parola yöneticisiyle password ve jwt için ayrı ayrı 48 rastgele bayt oluşturup aşağıdaki biçimlerde kodlayın. Değerleri yöneticide saklayın. İlk kurulumda yalnız boş hedef için bootstrap true kullanın.
4. Jenkins → Manage Jenkins → Credentials → System → Global credentials → Add Credentials ekranında Secret file seçin. Varsa güvenilir işe özel depoyu tercih edin. UTF-8 kopyayı yükleyin, ID olarak `liftsafe-deploy-config` girin. Kaydettikten sonra geçici kopyayı kaldırın. İlk başarılı kurulumdan sonra aynı sırlarla bootstrap false olacak şekilde güncelleyin.
5. Güncel iş ve dal eşleşmesi için yukarıdaki G2.1 ayarlarını kullanın.

Jenkins Secret File kimliği `liftsafe-deploy-config` için UTF-8 JSON alanları aşağıdadır. Gerçek değerleri çalışma alanına yazmayın.

| Alan | Değer |
|---|---|
| mode | local-compose |
| job, ref | JOB_NAME ve GIT_BRANCH ile birebir aynı iki ayrı alan |
| site | http://127.0.0.1:8185 |
| storage | Önceden oluşturulmuş mutlak dizin yolu |
| password | Ayrı DB için 32–128 karakter rastgele Base64URL, dolgusuz |
| jwt | En az 32 rastgele baytın standart Base64 karşılığı |
| bootstrap | Jenkins güncellemesinde zorunlu false |

PR kapalıdır. Secret File yalnız uygun Deploy sırasında bağlanır. Docker yöneticileri konteyner ortamındaki sırları okuyabilir. Gerçek sırlarla Compose config çıktısı üretmeyin. PostgreSQL rolü ilk kurulumda oluşur, credential değişikliği rol parolasını değiştirmez.

## Geçiş ve kurtarma

Gate iş, build, SHA ve ZIP özetini kaydeder. Denetleyici değişen paketi reddeder. İlk boş DB'de Spring Flyway çalışır. Sonrasında migration dosyaları veya kayıtlı Flyway geçmişi değişirse ayrı inceleme gerekir. Her yükseltmede önce çalışan sürüm sınanır ve pg_dump yedeği geçici DB'ye geri yüklenir. data, backups ve routing birimleri ile storage altındaki packages ve sites korunmalıdır.

Aday diğer Java yuvasında başlar. Nginx geçici yönlendirmesi en fazla yaklaşık 77 saniye sürer. Ana sayfa özeti, API yanıtı ve yuvası, DB, çalışan JAR özeti ve release.json doğrulanınca yönlendirme kalıcılaşır. Eski Java durur, dosyaları saklanır. Hata halinde geçici bağlantı kaldırılır ve önceki sürüm yeniden sınanır. Jenkins kesilirse Nginx süre dolunca veya yeniden başladığında onaysız geçişi bırakır. Arka planda kalan aday süreçleri kontrol edin. Onay yanıtı kaybolursa UNVERIFIED durumunda routing birimindeki current hedefini, release.json ve çalışan yuvayı karşılaştırmadan yeniden yayın yapmayın.

Rollback trafik içindir. İki yuva aynı dağıtım DB'sini kullanır, yazılan veriler geri sarılmaz. İlk kurulumda eski sürüm yoktur. Başarısız ilk migration veya dolu DB ile kayıp yönlendirme durumunda otomatik sıfırlama yapılmaz. Birimleri silmeyin. Yedek ve geçmişi inceleyin. Aynı build dizini tekrar kullanılmaz. Dashboard sonuçları son geçiş anına aittir.
