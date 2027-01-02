# LiftSafe AI Agent

[PDD-094-B](../docs/reports/094-B-agent.md) · #92 altındaki yerel 1798878748598787000 kaydı, onaylı assertion ve kalıcı DosyaBicimiTest metodunu gösterir. Yerel envanter 464 çalıştırmadır.

[PDD-094-A](../docs/reports/094-A-agent.md) · #92 envanteri 310 birim, 103 entegrasyon, 50 Selenium ve 82 Python. Panel üretimde 50 Selenium arar. FULL Gate alt sınırı 34 olarak korundu. [Sabit metot listesi](../docs/testing/094-A.csv) doğrulanmış sonuçlarla güncellenir.

## Türkçe kontrol paneli

Proje kökünde `.\ai-agent\panel.cmd` ile [yerel paneli](http://localhost:8501) başlatın. İlk çalıştırma Streamlit’i ayrı bir sanal ortama kurar. Jenkins arşivini seçip **Ajanı çalıştır → Çevrimdışı analiz** ile başlayın. Manuel üretim için başlatmadan önce GROQ_API_KEY ortam değişkeni sağlanmalı ve panelden çağrı onaylanmalıdır. [İşletim ve doğrulama](../docs/reports/078-A-panel.md).

[PDD-067 A–K kapanışı](../docs/reports/067-K-ai-agent.md) · Jenkins #61’de ajan 63,593 saniyede tamamlandı. Beş senaryo geçti, Quality Gate PASS. SQLite kayıt adımı rapordan doğrulandı. Hizmet hesabındaki dosya bağımsız okunamadı.

## Hata hafızası ve raporlama

ai-agent içinden `.\.venv\Scripts\python.exe reporting.py` mevcut execution-results.json verisini işler. Uygulamayı veya Groq'u çağırmaz. [Dashboard](reports/index.html) ve [JSON](reports/results.json) yerel çıktılardır. Yeni çalışmalarda runner.py aynı işlemi otomatik çağırır. Eski PDD-067-F kaydı sabit kimlikle bir kez alınır. Yeni çalışmalarda ayrı UUID kullanılır.

SQLite varsayılan olarak `%LOCALAPPDATA%\LiftSafe\agent\history.sqlite3` konumundadır. LIFTSAFE_AGENT_DB ile hizmet hesabına özel, erişimi Windows izinleriyle sınırlı mutlak dosya yolu seçilebilir. Proje ve WORKSPACE altı reddedilir. Veritabanını artifact olarak paylaşmayın.

Gereksinim, işlem, rol ve kural aynıysa FAIL aynı kaydın sayacını artırır. Aynı ön koşul, veri ve beklentiyle daha sonraki bir PASS gerekir. Çözülen kritik hatalar regresyon seçiminde kalır. Zorunlu regresyon eksikse geçiş engellenir. FALSE_POSITIVE kararı için yükseltilmiş Windows yönetici oturumunda `.\.venv\Scripts\python.exe memory.py --false-positive PARMAK_IZI` çalıştırılır ve tam parmak izi elle doğrulanır. Karar veren ve zaman kaydedilir. Bu işlem gerçek FAIL sonucunu PASS yapmaz.

memory.diagnose yalnız açıkça çağrıldığında izinli HTTP sinyallerini ve kural etiketlerini Provider üzerinden iletir. Ham gövdeler gönderilmez. Öneriler yalnız metin olarak saklanır. Gösterilen API ölçümleri senaryo üretimine aittir.

Python 3.12, yalnızca standart kütüphane. PowerShell ile ai-agent dizininde çalıştırın.

```powershell
python -m venv --without-pip .venv
.\.venv\Scripts\python.exe -m unittest
.\.venv\Scripts\python.exe agent.py
```

Son komut tek gerçek Groq isteği gönderir. GROQ_API_KEY süreç ortamında bulunmalıdır. Windows kullanıcı değişkenini yeni tanımladıysanız yeni terminal açın. Anahtarı dosyaya koymayın. İsteğe bağlı config.toml için config.example.toml örneğini kullanın. Yalnızca openai/gpt-oss-20b etkin.

Provider.generate sözleşmesini uygulayan yeni adaptörler eklenebilir. Çalışma boyunca aynı Groq örneğini paylaşın. Toplam üç deneme içinde bağlantı veya 5xx için bir tekrar hakkı bulunur. Tek istek doğrulamasında tekrar kapalıdır. Ağ işlemi zaman aşımı 30 saniyedir.

Kök nesne ve tüm alt nesneler kapalı, tüm alanlar zorunludur. Desteklenen türler object, array, boolean, string, integer ve number. Girdi için UTF-8 bayt sayısı ve 256 token pay ayrılır. Kalan bütçe çıktı sınırıdır. Sağlayıcının kesin toplamı yanıtla öğrenilir, 2.500 üzeri BLOCKED olur.

reports/metrics.jsonl her doğrulamanın çağrı sayısını, bildirilen toplam tokenı, kullanım bilgisi alınamayan deneme sayısını ve süreyi tutar. PASS (0) yalnızca adaptör doğrulamasını ifade eder. BLOCKED (2) durumunda reason alanını inceleyin.

## Çevrimdışı analiz

ai-agent dizininde çalıştırın.

```powershell
.\.venv\Scripts\python.exe analysis.py
.\.venv\Scripts\python.exe analysis.py --changes yollar.txt --regression FR-08
```

UTF-8 dosyası her satırda Git değişiklik listesinden bir proje yolu içerir. Komut Git veya ağ kullanmaz. Liste yoksa ya da bir yol tanınmazsa tüm modüller seçilir. P0, PDD-041-K, geçmeyen doğrudan testler ve tekrarlanabilir --regression kimlikleri her zaman seçilir. Modül ve risk etiketleri anahtar kelime tahminidir.

reports/requirements.json kaynakları ve kuralları, inventory.json XML yürütmelerini, gaps.json kanıtları ve seçimi içerir. verified için kayıtlı tüm metotların tüm mevcut parametreleri geçmeli ve belirtilmişse yürütme sayısı tutmalıdır. Sınıf ve üst kapsam bağlantıları en fazla partial olur. Kanıt yoksa missing yazılır. Bu değerlendirme mevcut raporlarla sınırlıdır. Raporların güncelliği garanti edilmez.

İleride suggest işlevine agent.Groq örneği verilebilir. Yalnız seçili açıkların modül, öncelik, durum ve konu etiketleri gönderilebilir. Çevrimdışı komut bu işlevi çağırmaz.

## İzole HTTP senaryoları

Proje kökünden PowerShell ile `.\backend\integration.ps1 -AiAgent` çalıştırın. PostgreSQL 17 (veya PG_BIN), pgcrypto, JDK 17, çevrimdışı Maven önbelleği ve Windows süreç bilgilerine erişim gerekir. 8085 doluysa başlatma durur. Vite gerekmez.

Çalıştırıcı reports/scenarios.json içindeki 067-E.1 sürümlü on şablondan seçilen beş senaryoyu destekler. Sabit HTTP yollarını ve geçici küme kimliği denetlenen SQL işlemlerini kullanır. Sonuçlar reports/execution-results.json dosyasındadır. Başlatma başarısızsa önceki çalışmanın dosyasını güncel sonuç olarak kullanmayın.

## PDD-067-H2 · İzole demonstrasyon

Proje kökünde PowerShell ile çalıştırın. Mevcut Python sanal ortamı, Node, kurulu frontend bağımlılıkları, 665 XML test kaydı, beş kayıtlı senaryo ve GROQ_API_KEY gerekir.

```powershell
.\ai-agent\.venv\Scripts\python.exe -X utf8 ai-agent\demo_h2.py
```

Ajan eksik eşlemeleri tarar. Desteklenen iş kuralı şirket panelindeki uyarı tarihidir. Kaynakta mükerrerlik işareti varsa durur. Groq girdisi bağımsız takvim hesabından geçer. Node geçici React tablosunu sunucusuz render eder. Başarı için sırasıyla PASS, FAIL, FAIL, PASS ve tek RESOLVED kaydı gerekir. İki Groq isteği, istek başına en çok 2500 token. Geçici SQLite silinir. Son demo [HTML](demo-h2/index.html), [JSON](demo-h2/results.json) ve [envanter](demo-h2/inventory.json) dosyalarına yazılır.
## PDD-067-I

Jenkins için güvenilir, kalıcı bir Windows düğümü ve ayrı workspace kullanın. Başlangıçta yalnızca bu workspace içindeki `backend/target` ve `ai-agent/reports` temizlenir. Jenkins GitHub, Credentials Binding, JUnit ve Pipeline eklentileri gerekir. Secret Text kimliği `groq-api-key` yalnızca üretim komutunda `GROQ_API_KEY` olarak bağlanır. Anahtarı global ortam değişkeni yapmayın.

SQLite varsayılan olarak Jenkins hizmet hesabının `%LOCALAPPDATA%\LiftSafe\agent\history.sqlite3` dosyasında kalır. Alternatif olarak `LIFTSAFE_AGENT_DB` için workspace dışında, hizmet hesabına özel kalıcı mutlak yol tanımlayın. Workspace içi yol reddedilir.

[PDD-067-J](../docs/reports/067-J-ai-agent.md) ile Jenkins, standart kütüphane kullanan betikleri sanal ortam gerektirmeden çalıştırır. `ci-python.ps1` önce düğümde tanımlı `LIFTSAFE_PYTHON` tam yolunu kullanır. Tanımsızsa PATH içinde python.exe arar. Bulamazsa PostgreSQL 17 ile gelen `%ProgramFiles%\PostgreSQL\17\pgAdmin 4\python\python.exe` yolunu dener. Checkout sırasında `check` ile Python 3.12+ kontrol edilir.

Selenium sonrasında Jenkins proje kökünde beş dakikalık ortak süre içinde aşağıdaki komutları çalıştırır. Yalnızca `generate` için Secret Text bağlanır.

```powershell
.\ai-agent\ci-python.ps1 analysis
.\ai-agent\ci-python.ps1 tests
.\ai-agent\ci-python.ps1 generate
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1 -AiAgent
```

## PDD-070

Jenkins mevcut değişiklik listesindeki yolları geçici `reports/changes.txt` dosyasına yazar. Analiz yerelde yapılır. Groq yalnız izinli kural seçeneklerini, risk, durum, değişiklik etkisi, başarısız test ve zorunluluk etiketlerini alır. `ci.py generate` beş farklı gereksinim seçtirir. Eksik veya kısmi adaylara SQLite ve `--regression` zorunlulukları eklenir. Beşi aşan veya desteklenmeyen regresyonlar çalışmayı durdurur.

İlk beş şablon korunur. BR-01 pasif hesap veya şirket kullanır. [Yeni beş kontrol](../docs/reports/070-dinamik-ajan.md) bakım detayı, arıza listesi, denetim şablonu, oturum ve finans erişimini sınar. S1–S5 yalnız çalışma sırasını belirtir. SQLite hata kimliği gereksinim, işlem, rol ve kuraldan oluşur.

 En fazla üç istek, istek başına toplam 2500 token. Desteklenmeyen seçim geçişi engeller. H2 çalışmaz.

Kök dizinde `.\ai-agent\ci-python.ps1 dashboard` ve `.\ai-agent\ci-python.ps1 gate` rapor ve kontrol adımlarıdır. FULL alt sınırları 310 birim, 103 entegrasyon, 34 Selenium, 376 gereksinim ve 82 Python testidir. FAST aynı birim ve entegrasyon alt sınırlarını, [selenium.json](selenium.json) içindeki 19 yöntemin tam eşleşmesini arar. unit, integration, selenium ve selenium-b JaCoCo oturumları ve pozitif satır kapsamı aranır. Zorunlu regresyon eksiği, FAIL veya BLOCKED geçişi engeller.


## PDD-071

Coverage aşaması aynı Jenkins işindeki son SUCCESS numarasını ve aradaki başarısız çalışmalar dahil değişen yolları mevcut Jenkins kayıtlarından alır. Git komutu çalıştırmaz. Kalıcı SQLite dosyası aynı işin referans ve güncel build özetlerini saklar. Son SUCCESS varsa karşılaştırma PASS olmalıdır. Kayıt eksikse NO_BASELINE Gate'i durdurur. Aynı düğümü ve hizmet hesabını kullanın veya doğrulanmış SQLite yedeğini geri yükleyin. XML tek başına kaynak satır özetlerini içermez. Önceki SUCCESS bulunmayan yeni işte ilk tam başarılı çalışma referansı oluşturur. Dağıtımı kapalı tutup sonraki çalışmada gerçek karşılaştırmayı doğrulayın. [#66 kanıtı](../docs/reports/075-F2-on-kontrol.md)

[coverage.toml](coverage.toml) varsayılan olarak satır ve dal kapsamlarında ayrı ayrı en fazla 1 yüzde puan düşüşe, değişen çalıştırılabilir Java satırlarında en az %80 kapsama ve sıfır eksik teste izin verir. Sınırın aşılması Quality Gate’i engeller. Önceki JUnit kimliği kaybolduğunda kaynak sınıf veya yöntem bulunamazsa silinmiş, aksi halde sonucu eksik olarak işaretlenir. Yeniden adlandırma da kayıp sayılabilir.

`backend/src/main/java` altındaki kaynak satırlarının kenar boşlukları kırpılmış özetleri karşılaştırılır. Yeni ve değişmiş satırlarda JaCoCo'nun en az bir komutu yürütülen satırı kapsanmış sayılır. Çalıştırılabilir satır yoksa oran gösterilmez. JaCoCo ile eşleşmeyen dosya uyarı üretir. Dosya taşıma yeni dosya olarak değerlendirilebilir. Bulgular SQLite'ta iş, bulgu türü ve hedefe göre tekilleştirilir. `reports/coverage-diff.json` ve `reports/index.html` Jenkins arşivine girer.

Hedefli kontrol için ai-agent dizininde `python -B -m unittest test_coverage_diff` çalıştırın.

## PDD-072

Jenkins’te `REVIEW_TESTS` varsayılan olarak açıktır. Webhook bu seçeneği etkin tutar. Beş HTTP senaryosundan sonra model yalnız izinli `value` ve `expected` değerlerini seçer. Beklenen sonuç yerel kuralla eşleşirse Java gövdesi sabit şablondan oluşturulur. Biçim veya seçim hatasında bütçe kalırsa bir kez daha istenir. Ortak sınır üç istek ve istek başına 2500 tokendır. `verify` kimlik bilgisi bağlamı dışında çalışır.

[PDD-076-B](../docs/reports/076-B-optimizasyon.md) kapsamında AI çalıştırıcısı aynı build’in tek JAR dosyasını geçici dizine kopyalar. Jenkins paketleme aşamasında hesaplanan `LIFTSAFE_PACKAGE_SHA256` olmadan veya kopya eşleşmeden Java başlatılmaz. Yerel çalışmada güvenilir paketleme adımının özetini aynı değişkende sağlayın.

Dört izinli davranış [raporda](../docs/reports/072-test-onerileri.md) listelenmiştir. Eksik veya kısmi gereksinim önceliği, PDD-071 kapsam dışı değişen satırları, JaCoCo yöntem açıkları, değişiklik etkisi ve geçmeyen testler puanlanır. Java testlerinde benzer çağrı kalıpları ve SQLite’ta daha önce kabul edilmiş davranışlar elenir. Bu eleme tüm anlamsal eşdeğerlikleri garanti etmez.

Yerel doğrulayıcı yalnız izinli girdiler ve önceden belirlenmiş assertion ile eşleşen gövdeyi yeniden oluşturur. [Sabit bağımlılıklar](review_box.py) hizmet hesabının .m2/repository önbelleğinde bulunmalıdır. PDD-075-C için Docker Desktop Linux Engine, cgroup v2 ve önceden sağlanmış güvenilir `eclipse-temurin:17-jdk-jammy` imajı gerekir. Jenkins hesabının Linux Engine kanalına erişimi olmalıdır. Otomatik imaj indirme ve yerel JVM yedeği yoktur.

Yalnız izinli kaynak ve bağımlılık kopyaları /input altında salt okunur bağlanır. Derleme ve test /work üzerinde yapılır. Her deneme 1 CPU, 512 MiB RAM, 64 PID, 128 MiB tmpfs ve 30 saniye ile sınırlıdır. Docker istemci sınırı 45 saniyedir. Kapsayıcı kontrolleri veya JVM izin denetimleri başarısız olursa Gate BLOCKED kalır. Serbest Java desteklenmez.

[PDD-075-D3](../docs/reports/075-D3-groq.md) · [Dashboard](review/PDD-075-D3/index.html). anonymous_review.py --retry-failed yalnız Java ve onarım ister. --retry-repair tek ek onarım hakkını kullanır. Kayıtlar yeni çağrıları engeller. verify_anonymous.py kayıtlı yanıtları Docker ile doğrular.

[PDD-075-D2](../docs/reports/075-D2-groq.md) · [Anonim Groq sonuçları](review/PDD-075-D2/index.html). anonymous_review.py yalnız sabit sentetik girdileri kullanır. usage.jsonl mevcutken yeni çağrı başlatmaz.

[PDD-075-D](../docs/reports/075-D-dogrulama.md) · [Yerel doğrulama paneli](review/PDD-075-D/index.html) üretim kaynağını, risk seçimini, mutasyon ve Gate sonuçlarını gösterir.

[PDD-075-C2 canlı kanıtı](../docs/reports/075-C2-docker.md) · Beş senaryo geçti. Jenkins LocalSystem hesabıyla Docker Engine sürüm sorgusu geçti.

ai-agent içinde `python -m unittest test_review_box test_review test_failures` çevrimdışı çalışır. `python -m unittest live_review_box` dört test türünü ve onarım akışını Docker ile sınar.

Kabul için tek test özgün davranışta geçmeli, kontrollü mutasyonda assertion hatası vermelidir. Selenium kontrolü gerçek JSX alanından alınan değeri çevrimdışı WebDriver test çiftiyle sınar. Entegrasyon kontrolü Spring dosya bileşeniyle uygulama doğrulayıcısını birleştirir.

`reports/proposals.json`, SQLite ve Dashboard sonuç ve gerekçe içerir. Reddedilen öneri veya bütçenin tükenmesi geçişi engeller. Benzersiz aday bulunmazsa üretim atlanır. Kabul edilen `reports/review/ReviewTest.java` arşivlenir ve özeti Gate tarafından kontrol edilir. İnsan onayına kadar test kaynaklarına aktarılmaz. [Çevrimdışı örnekler](review/PDD-072/) ayrı ayrı incelenmelidir.

## PDD-073

Jenkins checkout sonrasında son SUCCESS numarasını ve değişiklik yollarını kaydeder. `post always` içindeki `diagnose`, Surefire ve Failsafe XML’lerini, iç içe istisnaları, testin stdout/stderr çıktısını ve target ile target/logs altındaki günlüklerin son 512000 baytında sınıf ve yöntemle eşleşen satırları tarar. PDD-071 kaydı varsa test kimliğini, kaynak özetlerini ve değişen uygulama çerçevelerini karşılaştırır. Önceki kayıt yoksa referans bilgisi boş kalır.

Selenium aşamasında observe.ps1, JUnit gözlemcisini geçici test çıktısına derler. Chrome kapanmadan alınabilen görüntü bellekte dört piksel aralıkla örneklenir. Yalnız UNIFORM veya NON_UNIFORM saklanır. Görüntü yoksa UNAVAILABLE kullanılır. Tek renk veya zaman aşımı tek başına hata kaynağını kanıtlamaz.

APPLICATION, TEST ve ENVIRONMENT tanıları izinli istisna ve kaynak verilerine dayanır. FLAKY için aynı yürütmede başarısız denemeden sonra geçiş bildiren XML gerekir. Belirsiz durum UNKNOWN kalır. SQLite test_incidents aynı iş ve test için build başına bir kez sayar. OPEN → KNOWN → RESOLVED → REOPENED akışında yalnız hatasız ve atlanmamış aynı test çözüm kanıtıdır.

`FAILURE_ADVICE` varsayılan olarak açıktır. Webhook bu seçeneği etkin tutar. Etkinleştirildiğinde normal üretim başlamadan kesilen build için en fazla bir Groq isteği yapılır. Her sınıftan bir örneğin sınırlı kanıt etiketleri gönderilir. Ham metin, yol, kod veya piksel gönderilmez. Model kapalı öneri listesinden seçim yapar. Üç çağrı ve istek başına 2500 token sınırı korunur.

Çalıştırılabilir tek onarım kalıbı DosyaBicimiTest.uyumsuzUzantiReddedilmeli için bozulmuş 30 karakterlik girdinin 300’e dönüşüdür. Tam test dosyasının başarılı referans özetiyle eşleşmesi ve uygulama sınıfının değişmemesi gerekir. Model kodu çalıştırılmaz. Kısıtlı JDK 17 ortamı önce hatayı üretir, sonra düzeltmeyi ve mutasyonu sınar. Başarılı öneri `reports/repairs/ReviewTest.java` altında kalır. `reports/failures.json` ve Dashboard sonucu BLOCKED tutar. Otomatik kaynak değişikliği yoktur.

## PDD-074

[PDD-075-E yerel Docker denetleyicisi](../deploy/README.md) için Secret File içinde `mode=local-compose` kullanılır. Aşağıdaki HTTPS sözleşmesi yalnız uzak hedefe aittir. Dağıtım varsayılan olarak kapalıdır.

Jenkins önce Quality Gate sonucunu iş, build ve checkout SHA ile eşleştirir. Unit, Integration, Selenium ve AI Agent zorunludur. Başarısız, eksik veya kararsız sonuç yayını engeller. Vite üretim derlemesi `VITE_LIFTSAFE_API_URL=/` kullanır. Hedef aynı kökenden statik dosyaları sunmalı ve `/api` isteklerini Spring Boot’a iletmelidir. ZIP içinde backend/liftsafe.jar, frontend, frontend/release.json ve manifest.json bulunur. Dosya adı build numarası ve SHA’nın ilk 12 karakterini içerir.

Yalnız güvenilir Jenkins işinde yönetici tarafından tanımlanan `LIFTSAFE_DEPLOY_ENABLED=true` ve checkout dalıyla birebir eşleşen `LIFTSAFE_DEPLOY_REF` otomatik geçişi açar. Değişiklik isteklerinde geçiş kapalıdır. Jenkins Secret File kimliği `liftsafe-deploy-config` yalnız Deploy aşamasında bağlanır. JSON alanları `job`, `ref`, `control`, `site`, `token` olmalıdır. Kontrol ve yayın adresleri farklı HTTPS kökenleridir. Kimlik dosyası proje dışında kalır. İstemci yönlendirme izlemez. Bearer yalnız kontrol servisine gider. DB ve JWT sırlarını bu dosyaya koymayın.

Hedefteki sır yöneticisi `LIFTSAFE_DB_URL`, `LIFTSAFE_DB_USER`, `LIFTSAFE_DB_PASSWORD` ve `LIFTSAFE_JWT_SECRET` sağlamalıdır. Test yöneticisi kapalı, Hibernate validate, uygulama rolü DDL yetkisiz ve çalışma anında `SPRING_FLYWAY_ENABLED=false` olmalıdır. Denetleyici Flyway geçmişini ayrı doğrular. Bekleyen veya uyuşmayan migration geçişi engeller. Şema değişiklikleri yedek ve önceki sürümle uyumluluk doğrulanarak ayrı onaylı işlemle yönetilir. Geri dönüş DB’yi silmez veya eski yedeği otomatik yüklemez.

### Hedef servis sözleşmesi

Kontrol kökeninde `/v1/liftsafe/` altında HTTP 200 ve JSON yanıtı beklenir. Hedefte ilk kurulum ve önceki doğrulanmış sürüm ayrıca gereklidir.

| İstek | Hedefin sorumluluğu |
|---|---|
| POST preflight | Manifest ve ZIP özetini alır. active içinde version, commit, backend ve index özetlerini verir. validatedMigrations eşleşmeli, pending sıfır olmalıdır. backupVerified, runtimeValidated, rollbackLease, schemaCompatible ve flywayValid doğrulanmalıdır. |
| PUT releases/{version} | ZIP’i etkin sürümden ayrı ve değiştirilemez olarak saklar. Dosya bütünlüğünü ve Flyway geçmişini denetler. archive, ready, validatedMigrations ve migrationDisabled döndürür. |
| POST activate | previous hâlâ aktifse version ve archive ile eşleşen çifti birlikte devreye alır. active döndürür. Eski sürümü korur. Onay zaman aşımında kendiliğinden geri döner. |
| GET health | Gerçek çalışan JAR ve DB sağlığından status ve database için UP, çalışan version, commit ve backend SHA-256 döndürür. Genel Actuator erişimi açılmaz. |
| POST confirm veya rollback | Sadece aynı sürüm işlemini koşullu ve tekrarlanabilir biçimde tamamlar. confirmed veya önceki active sürümünü döndürür. Daha yeni sürümün üzerine yazmaz. |

İstemci geçişten önce, sonra ve geri dönüşte sağlık, ana sayfa özeti, boş gövdeli giriş isteğinin HTTP 400 ile reddi ve release.json SHA eşleşmesini denetler. API kontrolü başarılı oturum açmayı sınamaz. Başarısız geçiş geri alınsa bile sonuç FAIL kalır. UNVERIFIED durumunda otomatik tekrar yerine operatör doğrulaması gerekir. Eksik hedefte Deploy aşaması çalıştırılmamış olarak işaretlenir, CI sonucu ayrı kalır. `reports/deployment.json` ve Dashboard bu ayrımı gösterir.

Çevrimdışı kontrol için ai-agent dizininde `python -B -m unittest test_deployment` çalıştırın.

[PDD-078-C](../docs/reports/078-C-panel.md) · Docker istemcisi hazırlanan girdileri geçici anonim birime kopyalar. Çalıştırıcı /input bağlantısının salt okunur olduğunu denetler. Canlı sınama için ai-agent dizininde `python -B -m unittest live_review_box` çalıştırılır.


## PDD-089-A/B

1. Yalnızca güvenilir origin/main işinde, ayrı Jenkins ajanında çalıştırın. PR ve ai/* dallarına credential vermeyin. Ana dalda zorunlu insan incelemesi ve durum kontrolleri tanımlayın. Botun korumaları atlamasına izin vermeyin.
2. Yalnızca LiftSafe deposu için süreli fine-grained token kullanın. Contents ve Pull requests için Read and write, Metadata için Read yeterli olacak şekilde sınırlandırın. Jenkins’te ilgili iş klasöründe Secret text kimliğini `liftsafe-test-pr` olarak kaydedin. Değeri parametreye veya dosyaya koymayın.
3. Güvenilir iş ortamında `LS_PR_REPO=owner/repo` ve çalışma alanı dışında kalıcı, panelin de okuyabildiği aynı `LIFTSAFE_AGENT_DB` yolunu ayarlayın. İlk gerçek PR için açık onay alıncaya dek `LS_PR_ENABLED` tanımsız kalsın. Onaydan sonra `true` yapıldığında sonraki uygun FULL çalışmaları otomatik yayın yapar. FAST yayın yapmaz.
4. Panelde Bellek → Ajan geçmişi → GitHub PR tablosu son yayın sonucunu ve bağlantıyı gösterir. Sonraki kapanış ve merge durumları sorgulanmaz. Aynı depoda değişiklik veya ana dal revizyonu başına tek deneme vardır. reserved, failed veya unauthorized durumunda otomatik tekrar yoktur. Yeniden deneme öncesi uzak dalı, PR’ı ve SQLite kaydını birlikte inceleyin. Kısmi hatada dal kalabilir.

[Doğrulama kapsamı ve sınırlamalar](../docs/reports/089-AB-pr.md)
