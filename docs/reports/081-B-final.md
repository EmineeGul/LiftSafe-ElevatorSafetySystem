# PDD-081-B · Final teslim ve demo · 31.12.2026

## Güncel teslim · 02.01.2027

[PDD-096-A gereksinim tablosu ve negatif deney planı](096-A-final.md) · Jenkins #96 SUCCESS, 546/546, Quality Gate PASS, 8185 üzerinde 96-7c285bfa2ed2 doğrulandı. Genel sonuç PARTIAL.

## Tarihsel kayıt · PDD-081-E

**#76 SUCCESS · Genel PARTIAL** · [CI/CD](081-D-jenkins.md) · [Canlı kontrol](081-E-demo.md) · 280 doğrulanmış, 50 kısmi, 46 eksik.

Proje kökünde sunumdan önce ve uykudan dönüşte çalıştırın.

```powershell
python -I -B deploy/demo.py --start-docker
```

Komut çalışan Jenkins’i kontrol eder. Gerekirse Docker Desktop’ı açar, mevcut konteynerleri bekler ve sürümü doğrular. Ardından kurulu paneli gerekirse başlatır. Docker açma izni vermek istemiyorsanız bayrağı kaldırın. Yalnızca dağıtımı okumak için `python -I -B deploy/check_74.py` kullanın. BLOCKED durumunda arşive geçin. SYSTEM erişimi ayrıca UAC gerektirir.

1. [Jenkins #76](http://127.0.0.1:8080/job/LiftSafe-CI-CD/76/) üzerinden push nedenini, SHA’yı ve süreyi gösterin. [Raporları](http://127.0.0.1:8080/job/LiftSafe-CI-CD/76/artifact/ai-agent/reports/) açın.
2. inventory.json ve coverage-diff.json ile 666 geçişi ve #74 karşılaştırmasını gösterin. results.json ve execution-results.json üzerinden 869 token ile S1–S5 sonuçlarını inceleyin.
3. proposals.json içindeki FR-08 mutasyonunu #75 engeliyle karşılaştırın. quality-gate.json ve deployment.json üzerinden aynı SHA, Flyway ve #74 blue → #76 green geçişini gösterin.
4. [Sürüm](http://127.0.0.1:8185/release.json) ile dağıtım SHA’sını karşılaştırın. [Uygulamayı](http://127.0.0.1:8185/) ve [paneli](http://127.0.0.1:8501/) açın. Jenkins arşivinden #76 sonuçlarını gösterin. Yeni çalışma başlatmayın.
5. [SYSTEM SQLite özetindeki](081-E-sqlite.json) run değerini execution-results.json içindeki run_id ile eşleştirin. Beş PASS, quick_check ok ve sıfır FK ihlalini gösterin.

## Tarihsel kayıt · #75 ve #74

[İstek](../prompts/081-B-final.md) · [376 satır](081-B-matris.md) · [#75 konsol](http://localhost:8080/job/LiftSafe-CI-CD/75/console) · [#75 arşiv](http://localhost:8080/job/LiftSafe-CI-CD/75/artifact/ai-agent/reports/) · [#74 başarılı akış](081-A-jenkins.md)

[081-C güncellemesi](081-C-docker.md) · 8185 geri geldi, panel ve Jenkins erişilebilir. Aşağıdaki durum ilk kontroldür.

**Canlı gösterim doğrulanamadı.** Son kayıt #75 FAILURE. 8185 dinleyicisi yok, 127.0.0.1:8185/release.json bağlantısı kurulamadı. Docker motoruna da erişilemedi. Son teyitli dağıtım #74 blue, SHA `7712a678c3c3f57c06b7e28b2765a87d0f7006ef`. Bugünkü aktif sürüm bilinmiyor. Sunumda arşivi kullanın.

## Jenkins kanıt zinciri

Yerel kaynak `C:\ProgramData\Jenkins\.jenkins\jobs\LiftSafe-CI-CD\builds\75`. JSON dosyaları `archive/ai-agent/reports` altında.

| Adım | #75 bulgusu | Kayıt |
|---|---|---|
| GitHub → Jenkins | GitHubPushCause, checkout 48e737e38dc8c6c1f6a05e3a784b445fb392be88 | build.xml ve log |
| Unit → Integration → Selenium | 488 + 128 + 50 = 666 geçiş. Ayrıca 72 Python testi geçti | inventory.json, python-tests.json |
| JaCoCo | Satır %86,9716. Dal #74 %65,8276 → #75 %65,8063, −0,0213 yüzde puan. PASS | coverage-diff.json |
| AI Agent | Groq openai/gpt-oss-20b, 2 çağrı, 725 token. 5 senaryo kabul, S1–S5 PASS, 2,381 sn | results.json, scenarios.json, execution-results.json |
| Öneri → Quality Gate | FR-08 Selenium önerisi reddedildi, BLOCKED:docker_or_image. Gate BLOCKED. Motor ve imaj nedenleri ayrıştırılamadı | proposals.json, results.json. Ayrı quality-gate.json yok |
| Deploy | Konsolda aşama atlandı, gate_not_passed, rollback NOT_RUN | log, deployment.json |

Başarılı yolu [#74 arşivinde](http://localhost:8080/job/LiftSafe-CI-CD/74/artifact/ai-agent/reports/) gösterin. 666/666, 3 çağrı ve 1049 token, 5/5 AI, quality-gate.json PASS → deployment.json confirmed, green #73 → blue #74. Token sayıları ilgili çalışmanın raporladığı tüketimdir.

**Süre** · [Aşama ölçümleri](081-A-jenkins.md) build.xml ve flowNodeStore.xml kaynaklıdır. #73 → #74 toplam 548,742 → 433,627 sn. 115,115 / 548,742 = %20,98 kısalma. Integration ve Selenium birlikte 355,509 → 278,503 sn (%21,7). Tek çift nedensellik göstermez. #75 build.xml süresi 4.945,192 sn ve sonuç başarısız. %21 kalıcı kazanç olarak sunulamaz.

## Gereksinim değerlendirmesi

#75 gaps.json sayıları #74 ile aynı. 280 verified, 50 partial, 46 missing ajan eşleme durumudur. [Döküm](081-B-matris.md) özgün durumları korur.

- **İşlev sınırı** · FR-02 için frontend/src/components/dashboard/BakimDenetimGrafigi.jsx denetim verisini kullanıma kapalı gösteriyor. FR-14 için AsansorServisi.kaliciSil onaydan sonra da işlemi engelliyor. Bu koruma amaçlı olabilir. İki gözlem de kaynak düzeyinde.
- **Kanıt açığı** · 46 eksik içinde C2/C3/C4 tablolarından 30 senaryo ve üç “No” başlığı var. inventory.json içinde BakimArizaE2E, DenetimKullaniciE2E ve PlatformE2E onar geçiş içeriyor. Bire bir eşleme yapılmadan doğrulanmış sayısı artırılmaz.
- **Kalan 13 eksik** · Altı PDD tasarım/arayüz ve davranış kaydı için kabul kanıtı gerekli. V-Yazılım doğrulama ve NFR-04 için CI kanıtı mevcut, paketleme sırası ayrıca incelenmeli. DR-05 matriste geliştirilmiş, doğrudan eşleme eksik. FR-02 yukarıda. FR-10 uygunluk değerlendirmesi ve NFR-05 eşzamanlı geri alma açık. NFR-06 süreç denetimi kısmi.
- **50 kısmi** · FR-08 eski matriste planlı görünse de ArizaController ve BakimArizaE2E mevcut. #75 öneri engeli işlev hatası kanıtlamıyor. FR-17 için geçmiş izolasyon bulgusu güncel çalışmada yeniden doğrulanmadı. Diğer kısmi maddelerde eksik kabul koşulu ayrı gösterilmeden ürün kusuru sayısı verilemez.

## Önceki sunum sırası · #75

1. Proje kökünde PowerShell ile `.\ai-agent\panel.cmd` çalıştırın. Python ve Streamlit gerekir, ilk kurulum bağımlılık indirebilir. [Panel](http://127.0.0.1:8501) → Jenkins arşivi → #75 → Genel bakış. Erişim yoksa yukarıdaki arşiv dosyalarını açın.
2. **Eksik test analizi** ekranında FR-08 ile FR-02 kanıtlarını karşılaştırın. Ajanı çalıştır → Çevrimdışı analiz seçeneğini gösterin. Yeni çalışma başlatmayın.
3. **Yeni test üretimi** ekranında #75 senaryolarından S1 için beklenen kuralı ve gerçekleşen sonucu karşılaştırın. Manuel akış Ajanı çalıştır → Analiz, üretim ve mutasyon → çağrı onayı gerektirir. GROQ_API_KEY ortamdan sağlanır. Bu demoda onay vermeyin.
4. **Mutasyon doğrulaması** için #74 NFR-03 JUnit önerisini açın. Özgün kod geçti, değiştirilmiş kodda test başarısız oldu. baseline_pass_mutation_killed sonucunu #75 Docker engeliyle karşılaştırın.
5. **Onaylı ekleme** için kabul edilmiş önerinin review/ReviewTest.java içeriğini, hedefi ve özetini inceleyin. Yetkili ekleme sırası onay kutusu → Test dosyasını ekle → oluşan dosyayı inceleme. Demoda kutuyu boş bırakın. Kabul edilen öneri 666’ya dahil edilmedi.
6. **Hata analizi** ekranında [080-A](080-A-jenkins.md) izole FR-17 S4 örneğini gösterin. Beklenen 200/404, alınan 200/200. OPEN → KNOWN → RESOLVED → REOPENED geçmişini açıklayın. #75 engeli farklıdır.
7. **SQLite hafızası** → Ajan geçmişi → çalışma → senaryolar. Panel geçmişini ayrı gösterin. SYSTEM kaydı görünmezse [#74 SQL özeti](081-A-sqlite.json) üzerinden run_id, beş PASS, quick_check ok ve sıfır FK ihlalini okuyun.
8. **Dağıtım ve rollback** → #75 BLOCKED → #74 confirmed → 080-A izole blue 503 → green 200 VERIFIED. Gerçek geri dönüş başlatmayın. Tam Compose ve DB geri yüklemesi kanıtlanmadı.

## Servisler ve komutlar

Jenkins 8080, canlı HTTP 8185 ve Docker Desktop mevcut ortamdan kullanılır. Salt okunur kontrol için `curl.exe -fsS http://127.0.0.1:8185/release.json` ve `curl.exe -fsS http://127.0.0.1:8185/` kullanın. Sürümü deployment.json ile karşılaştırın. Servisleri yeniden başlatmayın.

Yerel geliştirme için Java 17, Maven, PostgreSQL 17 (varsayılan localhost:5432/liftsafe_db), DB ve JWT ortam ayarları, Node.js ve kurulu frontend bağımlılıkları gerekir. Chrome Selenium içindir. Ayrı terminallerde backend dizininde `mvn.cmd spring-boot:run` (8085), frontend dizininde `npm.cmd run dev -- --port 5175`. Arşiv sunumu için gerekmez. Başlatmadan önce [süreç sahipliği ve temizlik kurallarını](../../AGENTS.md) uygulayın.

## Hocanın sorabileceği sorular

- **666 geçtiği halde neden kırmızı?** Öneri doğrulaması engellendiği için dağıtım izni çıkmadı.
- **Kapsam gereksinim başarısı mı?** JaCoCo çalıştırılan satır ve dalları ölçer. Gereksinim kanıtı ayrı tutulur.
- **AI testi güvenilir mi?** Beklenen sonucu kontrol ederiz, mutasyonla duyarlılığı sınarız ve kaynak değişikliği için insan onayı isteriz.
- **SQLite neden var?** Çalışmaları ve tekrar eden bulguları ilişkilendirir. Uygulama verisi PostgreSQL’dedir.
- **Rollback veri kaybını önler mi?** Trafiği önceki sürüme almak veritabanını geri yüklemez. Şema uyumu ve yedek ayrıca doğrulanmalıdır.

## #75 teslim kontrol listesi · tarihsel

- [x] #75 sonuçları ve #74 başarı kanıtları ayrıldı.
- [x] Prompt, indeks, README, izlenebilirlik ve demo adımları kaydedildi.
- [ ] Paneli sunum hesabından açıp arşiv erişimini doğrula.
- [ ] 8185 HTTP yanıtını ve sürüm eşleşmesini doğrula.
- [ ] Docker doğrulama engelinin giderildiğini ve yeni bir başarılı zinciri ayrıca kanıtla.
- [ ] Açık kabul maddelerini ve öğretim görevlisinin özgün rubriğini teyit et.

Bu hazırlıkta panel, test, build, model çağrısı, deploy veya rollback başlatılmadı.
