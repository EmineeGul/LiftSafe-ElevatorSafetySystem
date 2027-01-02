# LiftSafe – Asansör Güvenlik ve Bakım Uygunluk Denetim Sistemi

[PDD-090-F1 · Yerel üretim ve Chrome komutları](docs/reports/090-F1-dashboard.md) · [Dashboard](backend/target/site/quality-dashboard/index.html) 215/215 · [JaCoCo](backend/target/site/jacoco/index.html) satır %65,45, dal %41,91.

[PDD-090-C · Entegrasyon](docs/reports/090-C-integration.md) **60/60 geçti** · [PDD-090-D · Selenium](docs/reports/090-D-selenium.md) **FULL 30/30, FAST 18/18 geçti**. Güncel sayılar 125 birim, 60 entegrasyon, 30 Selenium ve ayrı 80 Python testidir. Birim ve Python bu aşamada çalıştırılmadı. Entegrasyon betiği testlerden sonra 118 alt sınırında hata verir. CI eşikleri final aşamasına bırakıldı.

[PDD-090-B2 · Güncel YDG birim testleri](docs/reports/090-B2-unit.md) · **125/125 geçti** (451 → 125). Birim kapsamı satırda %40,60 → %24,31, dalda %33,03 → %15,37. FAST/FULL 488 ve panel 487 eşikleri karşılanmıyor. Alttaki ölçümler geçmiş koşulara aittir.

[PDD-090-B · Birim testleri](docs/reports/090-B-unit.md) · **451/451 geçti** (önce 488). JaCoCo birim satır %40,60 ve dal %33,03 değişmedi. Mevcut FAST/FULL 488 ve panel 487 eşikleri karşılanmıyor. Eşik değerlendirmesi final aşamasına bırakıldı. Aşağıdaki CI sayıları önceki tabana aittir.

## Jenkins CI

[#82 FULL SUCCESS](docs/reports/088-D-jenkins.md) · 738 test geçti · 5 dk 6,361 sn · #81’e göre %25,63 kısa. Otomatik dağıtım doğrulandı. Mutasyon uygun hedef bulunamadığı için atlandı. FAST süresi henüz Jenkins’te doğrulanmadı.

GitHub push ve manuel varsayılan **FULL**. Jenkins’te *Build with Parameters → CI_MODE → FAST* seçimi yalnız manuel çalışır.

| Önceki CI tabanı | Unit / integration / Selenium / Python | AI ve dağıtım |
|---|---|---|
| FAST | 488 / 128 / 18 / 72 | Değişiklik ve zorunlu senaryo analizi. Groq ve deploy kapalı. |
| FULL | 488 / 128 / 50 / 72 | AI Agent, mutasyon, Quality Gate ve mevcut dağıtım koşulları korunur. |

[PDD-090-A · Kaynak sayımı](docs/reports/090-A-test-analizi.md) · 488 birim, 128 entegrasyon, 50 Selenium ve ayrı 80 Python testi. Yukarıdaki 72 Python testi önceki CI kaydına aittir. Yeni çalıştırma yapılmadı.

Yalnız kök README veya docs/prompts ve docs/reports altındaki doğrudan Markdown dosyalarını değiştiren push, son başarılı FULL girdileriyle eşleşirse DOCS olarak geçer. Belirsiz kapsam FULL çalıştırır. FAST ve DOCS kapsam karşılaştırmasına temel olmaz.

[Selenium grupları ve ölçüm](docs/reports/088-C-jenkins.md) · [Kritik seçim](ai-agent/selenium.json)

[PDD-083 raporu](docs/reports/083-final-denetim.md) · [31 ekran](prompts/README.md#ekranlar) · [Güvenlik](prompts/README.md#güvenlik) · [PDD konu ve modül dizini](prompts/README.md) · [PDD-085](docs/reports/085-p0-denetimi.md) · [PDD-084](docs/reports/084-denetim.md) · [373 gereksinim](prompts/traceability.md) · [PDD-082 raporu](docs/reports/082-pdd-hiyerarsisi.md)

**[PDD-081-E · #76 green canlı · Proje PARTIAL](docs/reports/081-E-demo.md)** · [Demo rehberi](docs/reports/081-B-final.md) · Hazırlık için proje kökünde `python -I -B deploy/demo.py --start-docker`.

[PDD-075-D3 · Java ve onarım](docs/reports/075-D3-groq.md) · [Dashboard](ai-agent/review/PDD-075-D3/index.html) · 3 çağrı, 1084 token, 2 mutasyon yakalandı.

[PDD-075-D2 · Anonim Groq](docs/reports/075-D2-groq.md) · [Dashboard](ai-agent/review/PDD-075-D2/index.html) · 3 çağrı, 1699 token. Java ve onarım BLOCKED.

[PDD-075-D · Hedefli doğrulama](docs/reports/075-D-dogrulama.md) · [Dashboard](ai-agent/review/PDD-075-D/index.html) · Docker kontrolleri geçti. Canlı Groq BLOCKED.

[PDD-075-C2 · Canlı Docker doğrulaması](docs/reports/075-C2-docker.md) · 5/5 geçti.

[PDD-075-C · Docker izolasyonu](docs/reports/075-C-docker.md) · AI test ve onarım doğrulaması Docker olmadan BLOCKED döner.

[PDD-075-G2.1 · Jenkins deploy ortamı](docs/reports/075-G2.1-jenkins.md) · [Blue-green hazırlığı](docs/reports/075-G2-hazirlik.md) · [Dağıtım geçmişi](deploy/history.md). Yerel Jenkinsfile otomatik güncellemeyi LiftSafe-CI-CD ve origin/main için etkinleştirir. Jenkins arayüzüne ek parametre girilmez.

[PDD-075-G1 · İlk yerel yayın](docs/reports/075-G1-yerel.md) · [LiftSafe #68](http://127.0.0.1:8185/) blue üzerinde doğrulandı. [Jenkins #68 denetimi](docs/reports/075-F5-denetim.md) ve [yerel Dashboard](backend/target/site/quality-dashboard/index.html) 665/665 ve Gate PASS gösteriyor.

[PDD-075-B · Jenkins ve Selenium](docs/reports/075-B-jenkins-selenium.md) · İnceleme koşulu `script` içinde çalışır. Şirketi arayarak seçen `askidaAudit` gerçek Chrome ile üç kez geçti.

LiftSafe, asansörlerin bakım kayıtları, arıza geçmişleri ve güvenlik kontrol listeleri üzerinden kullanım uygunluğunun değerlendirilmesini amaçlayan web tabanlı bir uygulamadır. Proje, yazılım test otomasyonu ve CI/CD süreçleri odaklı geliştirilecektir.

Jenkins CI/CD entegrasyonu ve otomatik tetikleme için GitHub webhook’u yapılandırıldı.

## PDD-067-I · Jenkins kalite kontrolleri

[Jenkinsfile](Jenkinsfile) FULL akışında ön derleme ve frontend derlemesi → birim testleri → entegrasyon ve Selenium → JaCoCo → JAR → AI Agent → Quality Dashboard → Quality Gate → Deploy sırasını izler. [PDD-092-C](docs/reports/092-C-paketleme.md)

Şirket yöneticisi Asansör Detay → Uygunluk Değerlendirmesi sekmesinde bakım, denetim ve açık bulguları inceleyerek kararı onaylar. [PDD-092-B](docs/reports/092-B-uygunluk.md)

[PDD-093-A](docs/reports/093-A-unit.md) kapsamında 150 birim test metodu parametrelerle birlikte 310 başarılı çalıştırma üretti.

Güncel CI alt sınırları 130 birim ve 60 entegrasyon testidir. [Selenium](docs/reports/092-D-selenium.md) FULL 34, FAST 19 senaryo içerir. [AI Agent ile üretilen onaylı test](docs/reports/092-E-agent.md) standart Surefire seçimine dahildir.

[PDD-075-F2 · Dağıtım ön kontrolü](docs/reports/075-F2-on-kontrol.md) · [Jenkins doğrulaması ve Secret file kurulumu](deploy/README.md#pdd-075-f2--manuel-jenkins-adımları)

[PDD-075-E · Yerel Docker dağıtımı](deploy/README.md) uygun origin/main çalışmaları için açıktır. Jenkins Quality Gate PASS sonrası sürümlü ZIP doğrulanır. AI Agent Dashboard ve `deployment.json` dağıtım sonucunu gösterir. [Doğrulama raporu](docs/reports/075-E-deploy.md)

Windows düğümünde JDK17, Maven3, Node.js, Chrome, yerel ChromeDriver, Python 3.12+, PostgreSQL 17 ve [ajan ayarları](ai-agent/README.md#pdd-067-i) gerekir. Jenkins Secret Text kimliği `groq-api-key`. Her build sonunda mevcut JUnit ve Selenium XML’leri, Vite günlüğü, JaCoCo, AI Agent ve Quality Dashboard çıktıları arşivlenir. [Statik doğrulama](docs/reports/067-I-ai-agent.md)

[PDD-073 · Hata analizi](docs/reports/073-hata-analizi.md) test hatalarını AI Agent Dashboard’da gösterir. [İsteğe bağlı Groq önerileri](ai-agent/README.md#pdd-073) yalnız insan incelemesine sunulur. Başarısız build engelli kalır.

[PDD-072 · Test önerileri](docs/reports/072-test-onerileri.md) için Jenkins’te varsayılanı açık `REVIEW_TESTS` parametresi bulunur. [İnceleme akışı](ai-agent/README.md#pdd-072) kabul edilen adayları uygulama testlerinden ayrı tutar.

[PDD-071 · Kapsam regresyonu](docs/reports/071-kapsam-regresyonu.md) son başarılı Jenkins build’iyle satır, dal ve değişen Java kodu kapsamını karşılaştırır. Eksik testler ve riskler AI Agent Dashboard’da gösterilir. [Eşikler ve referans](ai-agent/README.md#pdd-071)

[PDD-070 · Dinamik ajan](docs/reports/070-dinamik-ajan.md) mevcut on şablondan beşini risk, değişiklik etkisi ve zorunlu regresyonlara göre seçer. [Çalıştırma](ai-agent/README.md#pdd-070)

### PDD-067-K · Jenkins #61 SUCCESS

[A–K kapanış raporu](docs/reports/067-K-ai-agent.md) · Webhook build’i 5 dk 41,854 sn sürdü. 635 uygulama testi, 29 Python testi ve 5 AI senaryosu geçti. Groq bir çağrıda 378 token kullandı. Quality Gate PASS. 49 kısmi ve 14 eksik gereksinim kaldı. Deploy altyapısı yok.

Şirket yönetiminin Güvenlik ve Operasyon menüsünde Asansörler, Bakım Yönetimi, Arıza Yönetimi ve Güvenlik Denetimleri bulunur. Dashboard takvimleri ve asansör detayındaki uygunluk değerlendirmesi korunur. [PDD-048](docs/reports/048-menu-temizligi-raporu.md)

Yönetim menüsünde Kullanıcı Yönetimi ve Ayarlar bulunur. Raporlar menüsü ve ona yönlendiren Dashboard kısayolu kaldırıldı. Diğer ekranların rapor, PDF, Excel ve belge işlevleri korundu. [PDD-052](docs/reports/052-raporlar-menusu-raporu.md)

## PDD-054 entegrasyon testleri

Windows üzerinde JDK 17, Maven ve PostgreSQL 17 araçları gerekir. PostgreSQL farklı konumdaysa `PG_BIN` değişkenine bin dizinini verin. Proje kökünde çalıştırın.

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1
```

Betik geçici bir dizinde rastgele port ve parola ile yalnızca localhost üzerinde PostgreSQL başlatır. Flyway ve MockMvc testlerinden sonra kümeyi kapatır ve dizini temizler. Jenkins aynı komutu birim testlerinden sonra, paketlemeden önce çalıştırır. Hata, atlanan test veya 30 altı senaryo sonraki aşamaları engeller. [Sonuçlar](docs/reports/054-entegrasyon.md)

## PDD-055 · Yeni Kullanıcı Ekle

V23 ve V24 ile şirket yöneticisi Kullanıcı Yönetimi → Yeni Kullanıcı Ekle yolundan kendi şirketine kullanıcı ekleyebilir. Ön izleme e-posta adresini ayırmaz. Kayıt sırasında çakışan adresler 2, 3… eki alır. Başarı mesajı kesin adresi ve kullanıcı numarasını gösterir. Aynı formun yeniden gönderimi aynı kullanıcıya döner.

Fotoğraf için JPEG/PNG, teknisyen belgeleri için ayrıca PDF kabul edilir. Dosya başına 5 MB ve en fazla beş belge yüklenebilir. İlk girişte değişim etkinse yeni parola belirlenene kadar oturum açılmaz. [Doğrulama raporu](docs/reports/055-F-dogrulama.md)

## PDD-056 · Kullanıcı Detayı

Kullanıcı Yönetimi → İşlemler → Detay yolundan şirket yöneticisi kendi şirketindeki kullanıcıları görüntüler. V25 ile yönetici notları, belge doğrulama zamanı, ilk giriş ve oturum sürümü saklanır. Belge yüklemek doğrulama sağlamaz. PDF ön izlemesi ilk sayfayı gösterir.

Üç nokta menüsünden aktif teknisyen için bakım planlanabilir. Geçici parola tanımlama ve zorunlu değişiklik işlemleri açık oturumları geçersiz kılar. Yönetici kendi hesabına bu işlemleri uygulayamaz. Başka kullanıcıyı düzenleme ve rol yönetimi pasiftir. [A–G doğrulaması](docs/reports/056-G-kullanici-detay.md)

## Test ve kod kalitesi (PDD-057-D1)

Proje kökünde Python 3 ile `python backend/quality.py` çalıştırın. [Bağımsız HTML raporunu](backend/target/site/quality-dashboard/index.html) tarayıcıda açın. Kaynak bağlantıları için yanındaki jacoco klasörünü koruyun.

Komut test çalıştırmadan mevcut Surefire, Failsafe ve JaCoCo raporlarını okur. JUnit tarihleri XML dosya zamanıdır. Kaynağı bulunmayan sınıflar toplama girmez. Düşük kapsam eşiği seçilen ölçütte %80’dir. [Doğrulama](docs/reports/057-D1-dashboard.md)

## Selenium ile uçtan uca testler (PDD-057-C4)

Java 17, Maven, Chrome, PostgreSQL 17 araçları (gerekirse PG_BIN), Node.js ve kurulu frontend bağımlılıkları gerekir. 8085 ve 5175 portları boşken proje kökünde çalıştırın.

[PDD-075-F4](docs/reports/075-F4-selenium.md) kapsamında [yerel sürücü kontrolü](backend/chrome-local.ps1) Chrome'u Program Files altında arar. Chrome güncellendiğinde ilk üç sürüm bileşeni eşleşen güvenilir ChromeDriver'ı önceden `%USERPROFILE%\.cache\selenium\chromedriver\win64\<sürüm>\chromedriver.exe` konumuna kurun. Jenkins LocalSystem için profil kökü `%SystemRoot%\SysWOW64\config\systemprofile`. Eşleşme yoksa test indirme yapmadan durur. #67 için tek tur komutu `powershell.exe -NoProfile -File backend/integration.ps1 -Regression67`. Tam CI paketi için `-E2E -Coverage` kullanılır.

```powershell
powershell.exe -NoProfile -File backend/integration.ps1 -C4
python backend/quality.py
```

`-C4` yalnız PlatformE2E sınıfındaki 4 testi çalıştırır. Denetim ve kullanıcı yönetimi için `-C3`, bakım ve arıza için `-C2`, 30 senaryonun tümü için `-E2E` kullanın. Her senaryo yeni bir Chrome oturumu ve rastgele hesap kullanır. Vite 5175 üzerinden API isteklerini Spring Boot'a (8085) iletir. PostgreSQL kümesi geçicidir. İkinci komut önceki XML sonuçlarını da içeren Quality Dashboard'u yeniler. [C1](docs/reports/057-C1-selenium.md) · [C2](docs/reports/057-C2-selenium.md) · [C3](docs/reports/057-C3-selenium.md) · [C4](docs/reports/057-C4-selenium.md)

## PDD-059-F · Platform testleri

[Doğrulama raporu](docs/reports/059-F-sirket-yonetimi.md) · PDD-058 ve PDD-059 açık. Şirket yönetimi ekranının Stitch karşılaştırması bekleniyor.

## PDD-060 · Yeni Şirket

[Form](docs/reports/060-E-yeni-sirket.md) ve [atomik kayıt](docs/reports/060-F-yeni-sirket.md) doğrulandı. Kayıt için V29 ve etkin paket gerekir. [Chrome ve kapsam raporunda](docs/reports/060-G-yeni-sirket.md) Stitch karşılaştırması açık.

[PDD-069](docs/reports/069-jacoco.md) · Gate en az 487 birim, 128 entegrasyon ve 50 Selenium testi ister. Dashboard birleşik XML’deki oturumları gösterir. Backend dizininde temiz başlangıçla aynı sınıfları kullanın. Herhangi bir adım başarısız olursa durun.

```powershell
mvn.cmd -B clean package -DskipTests
mvn.cmd -B jacoco:prepare-agent surefire:test '-Djacoco.destFile=target/jacoco-unit.exec' '-Djacoco.sessionId=unit' '-Djacoco.append=false'
.\integration.ps1 -Coverage -DeferReport
.\integration.ps1 -E2E -Coverage
mvn.cmd -B 'jacoco:merge@combined' jacoco:report
python quality.py
```

## PDD-061 · Super Admin Şirket Detayı

PDD-061-H **PARTIAL** · Satır kapsamı %75,48’den %76,22’ye yükseldi. V29 yedek kaydı doğrulanamadı.

Şirket Yönetimi listesinden Detay işlemini seçin. Finans ve belge alanları V30, yönetim işlemleri ve dahili notlar V31 gerektirir. [A–G doğrulamasında](docs/reports/061-H-sirket-detayi-dogrulama.md) 461 birim ve 69 entegrasyon testi geçti. Birleşik satır kapsamı %76,22. Eski 10 Selenium sonucu güncel toplama dahil değildir.

## PDD-062 · Abonelik ve Paket Yönetimi

[PDD-062-H doğrulaması](docs/reports/062-H-abonelik-dogrulama.md) **PARTIAL** · 464 birim ve 81 entegrasyon testi geçti. Birleşik satır kapsamı %76,22’den %77,79’a yükseldi. V32–V34 yalnızca izole PostgreSQL’de doğrulandı. Manuel tarayıcı ve Stitch kontrolü kullanıcıya bırakıldı.

## PDD-063 · Ödeme ve Finans Yönetimi

[PDD-063-H doğrulaması](docs/reports/063-H-finans-dogrulama.md) **PARTIAL** · 467 birim ve 93 entegrasyon testi geçti. V35–V37 izole PostgreSQL üzerinde doğrulandı. Birleşik JaCoCo kapsamı satırda %77,79’dan %80,41’e, dalda %64,54’ten %65,34’e yükseldi. Manuel tarayıcı ve Stitch kontrolü kullanıcıya bırakıldı.

## PDD-064 · Super Admin Sistem İzleme

[PDD-064-H doğrulaması](docs/reports/064-H-sistem-izleme-dogrulama.md) **PARTIAL** · 479 birim ve 96 entegrasyon testi geçti. Birleşik JaCoCo satır kapsamı %80,41’den %81,86’ya yükseldi, dal kapsamı %65,34’ten %64,74’e düştü. [Test eşlemesi](docs/testing/04-gereksinim-test-izlenebilirligi.md#pdd-064-h) · [Quality Dashboard](backend/target/site/quality-dashboard/index.html). Manuel tarayıcı, Stitch ve canlı Jenkins kontrolleri kullanıcıda.

## PDD-065 · Sistem Ayarları

[PDD-065-H doğrulaması](docs/reports/065-H-sistem-ayarlari-dogrulama.md) **PARTIAL** · 483 birim ve 107 entegrasyon testi geçti. İzole PostgreSQL’de V38/V39 doğrulandı. Birleşik JaCoCo satır kapsamı %81,86’dan %81,82’ye, dal kapsamı %64,74’ten %63,04’e düştü. [Test eşlemesi](docs/testing/04-gereksinim-test-izlenebilirligi.md#pdd-065-h) · [Quality Dashboard](backend/target/site/quality-dashboard/index.html). Manuel tarayıcı, Stitch ve canlı Jenkins doğrulaması kullanıcıda.

## PDD-066 · Merkezi Audit Log

[PDD-066-H doğrulaması](docs/reports/066-H-denetim-dogrulama.md) · 487 birim ve 118 entegrasyon testi geçti. V40–V42 izole PostgreSQL 17 üzerinde doğrulandı. Birleşik JaCoCo satır kapsamı %82,37, dal kapsamı %63,69. Manuel tarayıcı ve Stitch kontrolü kullanıcıda.

[Test eşlemesi](docs/testing/04-gereksinim-test-izlenebilirligi.md#pdd-066-h) · [Quality Dashboard](backend/target/site/quality-dashboard/index.html) · [JaCoCo HTML](backend/target/site/jacoco/index.html) · [XML](backend/target/site/jacoco/jacoco.xml)

## PDD-068-H · Super Admin kullanıcı yönetimi

[Otomatik doğrulama](docs/reports/068-H-platform-dogrulama.md) · 487 birim ve 128 entegrasyon testi geçti. V43/V44 izole PostgreSQL 17 üzerinde doğrulandı. [Quality Dashboard](backend/target/site/quality-dashboard/index.html) önceki 20 Selenium sonucuyla birlikte 635 test gösterir. [JaCoCo](backend/target/site/jacoco/index.html) satır %80,23, dal %61,41. Chrome ve Stitch kontrolü kullanıcıda.

[PDD-075-G2.2 · Jenkins #69](docs/reports/075-G2.2-jenkins.md) · Rol testi düzeltildi ve hedefli geçti. #68 paket özeti eşleşti. Canlı yayın doğrulanamadı.

[PDD-075-G2.4 · Push READY](docs/reports/075-G2.4-jenkins.md) · #68 blue o tarihte sağlıklı, rol testi HTTP 200 ile 3/3 geçti. [Önceki engel](docs/reports/075-G2.3-jenkins.md) giderildi.

[PDD-076-B · Jenkins optimizasyonu](docs/reports/076-B-optimizasyon.md) · Tek ajanda paralel paketleme, SHA-256 doğrulamalı AI çalıştırıcısı ve sınırlı assertion seçimi. [Önceki ölçümler](docs/reports/076-A-analiz.md).

[PDD-078-A · Türkçe AI Agent paneli](docs/reports/078-A-panel.md) · Proje kökünden `.\ai-agent\panel.cmd` ile başlatın ve [localhost:8501](http://localhost:8501) adresini açın.

[PDD-078-B · Gereksinim ayrıntıları](docs/reports/078-B-panel.md) · Eksik test analizinde satırın solundaki kutuyu seçin. Desteklenen hedeflerde Groq onayından sonra Mutasyon doğrulaması bölümünde adayı inceleyin. Başarılı yerel kaydı seçerek testi ayrı onayla ekleyebilirsiniz.

[PDD-078-C · Canlı DR-01 doğrulaması ve Docker bulguları](docs/reports/078-C-panel.md) · Mutasyon için Docker Desktop Linux Engine ve yerel JDK imajı gerekir.

[PDD-078-C2/D · LocalSystem Docker kontrolü ve DR-01](docs/reports/078-C2-D-panel.md)


[PDD-079 · Jenkins #73](docs/reports/079-jenkins.md) · DR-01 ReviewTest.mockitoBoundary ve canlı S1 PASS. 666 test, Gate ve green dağıtımı PASS. SQLite doğrulaması BLOCKED.

[PDD-080-A · Güvenilirlik](docs/reports/080-A-jenkins.md) · SYSTEM SQLite doğrulandı. İzole FR-17 hatası Gate’i durdurdu. Rollback doğrulandı. Panelde hata ayrıntısı ve rollback eksik.

[PDD-080-B · Panel ve süre ölçümü](docs/reports/080-B-panel.md) · FR-17 HTTP kanıtı ve rollback görünümü Chrome’da doğrulandı. 128 entegrasyon ve 10 Selenium testi geçti.

[PDD-081-B · Teslim kontrolü ve demo](docs/reports/081-B-final.md) · #75 FAILURE, Gate BLOCKED, Deploy atlandı. 081-B kontrolünde 8185 erişilemedi. [376 madde](docs/reports/081-B-matris.md) · 280 doğrulanmış, 50 kısmi, 46 eksik.

[PDD-081-A · Final teknik raporu](docs/reports/081-A-jenkins.md) · #74 CI/CD PASS, 666/666, AI 5/5, blue o tarihte sağlıklı. Genel durum PARTIAL. 96 gereksinim kısmi veya eksik.


## PDD-089-A/B · Otomatik test PR’ları

[Kurulum ve onay](ai-agent/README.md#pdd-089-ab) · [Doğrulama raporu](docs/reports/089-AB-pr.md). Canlı yayın varsayılan olarak kapalıdır.

[PDD-090-F3 · Jenkins #86](docs/reports/090-F3-jenkins.md) · FULL 125 birim, 60 entegrasyon, 30 Selenium. FAST 18 Selenium ve dağıtım yok. Python alt sınırı 81. [Geçiş kaydı](ai-agent/pdd090.json) yalnızca #83 referanslı eşleşen FULL için #86 JaCoCo sayaçlarından oranları hesaplar. Geçişte `coverage-diff.json` bu sayaçları `measurement_counters` alanında gösterir. İlk başarılı FULL sonrasında normal karşılaştırma sürer.
 [PDD-091-A · Veritabanı analizi](docs/reports/091-A-veritabani.md) — Mevcut 59 tablo için iki koşullu birleşmeyle 57 tablo önerildi. Şema değişmedi.

