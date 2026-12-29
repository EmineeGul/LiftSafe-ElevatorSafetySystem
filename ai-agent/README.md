# LiftSafe AI Agent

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

Çalıştırıcı reports/scenarios.json içindeki 067-E.1 sürümlü beş veri şablonunu destekler. Sabit HTTP yollarını ve geçici küme kimliği denetlenen SQL işlemlerini kullanır. Sonuçlar reports/execution-results.json dosyasındadır. Başlatma başarısızsa önceki çalışmanın dosyasını güncel sonuç olarak kullanmayın.

## PDD-067-H2 · İzole demonstrasyon

Proje kökünde PowerShell ile çalıştırın. Mevcut Python sanal ortamı, Node, kurulu frontend bağımlılıkları, 635 XML test kaydı, beş kayıtlı senaryo ve GROQ_API_KEY gerekir.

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

Güncel XML analizi ve 29 çevrimdışı Python testi sonrası Groq beş izinli senaryoyu üretir. BR-01 giriş kontrolünde pasif hesap veya şirket seçilebilir. Diğer dört kontrol tek desteklenen veri şablonunu kullanır. En fazla üç istek, istek başına toplam 2500 token. Desteklenmeyen seçim geçişi engeller. H2 çalışmaz.

Kök dizinde `.\ai-agent\ci-python.ps1 dashboard` ve `.\ai-agent\ci-python.ps1 gate` rapor ve kontrol adımlarıdır. Alt sınırlar 487 birim, 128 entegrasyon, 20 Selenium, 342 gereksinim ve 29 Python testidir. İki JaCoCo oturumu ve pozitif satır kapsamı aranır. Zorunlu regresyon eksiği, FAIL veya BLOCKED geçişi engeller.

