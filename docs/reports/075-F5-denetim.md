# PDD-075-F5 · 31.12.2026 · Jenkins #68 SUCCESS

[İstek](../prompts/075-F5-denetim.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-075-f5) · [#68 arşivi](http://localhost:8080/job/LiftSafe-CI-CD/68/artifact/)

## Test ve kapsam

build.xml ve Surefire XML kayıtları eşleşti. #68 zaman aralığında arşivlenen 487 birim, 128 entegrasyon ve 50 Selenium testi geçti. 665 testte hata, başarısızlık ve atlama yok. Yerel sonuçlar bu sayıya eklenmedi.

Her iki birleşik jacoco.xml dosyasında unit, integration ve selenium oturumları kendi build zaman aralığında. coverage-diff.json referansı #66 ve revizyonu eşleşti.

| Ölçüm | #66 | #68 | Fark (yüzde puan) |
|---|---:|---:|---:|
| LINE | %87,05047 | %86,95584 | −0,09464 |
| BRANCH | %65,91297 | %65,82765 | −0,08532 |

Her iki düşüş 1 puan sınırının altında. İki kritik olmayan bulgu var. Değişen ölçülebilir satır sayısı sıfır, oran hesaplanmadı.

## Ajan ve yayın

- results.json ve execution-results.json ile AI Agent 5/5 PASS, reddedilen senaryo ve kayıtlı kusur yok. Groq openai/gpt-oss-20b için 1 çağrı, 543 token kaydedilmiş. python-tests.json 63 test PASS.
- REVIEW_TESTS=false ve günlükte verify çağrısı yok. Docker inceleme ortamı ve mutasyon doğrulaması çalışmadı. #68 motor sağlığına veya mutasyon başarısına kanıt sağlamıyor.
- [SQLite karşılaştırıcısı](../../ai-agent/coverage_diff.py) #66 kaydını okuyup #68 karşılaştırmasını PASS olarak üretmiş. #68 kaydının kalıcılığı ayrıca SQLite üzerinden denetlenmedi.
- quality-gate.json PASS. Revizyon kapsam raporuyla, ZIP SHA-256 özeti arşivle eşleşti. deployment.json BLOCKED, target_not_configured. Deploy kapalı kaldı.

## Yerel Dashboard uyarıları

29.12.2026 23.31 tarihli yerel HTML, üretildiğinde 487 birim, 128 entegrasyon ve 30 Selenium sonucunu güncel sınıflandırmıştı. Bu 645 kayıt #68 kanıtı olarak kullanılmadı. [Jenkins Dashboard](http://localhost:8080/job/LiftSafe-CI-CD/68/artifact/backend/target/site/quality-dashboard/index.html) 31.12.2026 09.11 tarihli, 665 güncel kayıt içeriyor. Uyarı ve eski kayıt yok.

1. Yerel 25 Aralık Pdd044MigrationTest.xml kalıntısının Java karşılığı yok. [Raporlayıcı](../../backend/quality.py) tek testi dışlıyor. Güncel Pdd044MigrationIT sınıfının iki testi #68 arşivinde geçti.
2. Yerel GirisE2E XML zamanı 29 Aralık 09.44. Ana kaynak AsansorHataYonetimi.java aynı gün 17.46'da değişmiş. XML, ana kaynakların ve sınıf kaynağının en yeni zamanından eski olduğu için 20 Selenium sonucu eski işaretlenmiş.
3. [HTML şablonu](../../backend/quality.html) herhangi bir eski sınıf bulunca genel uyarıyı ekliyor. Aynı GirisE2E kaydı iki uyarıyı tetikliyor.

Yerel XML dizini daha sonra kısmi çalışmalarla değişmiş. BakimArizaE2E 3, PlatformE2E 1 test içeriyor. #68 arşivinde her ikisi de 10 test. Yerel HTML yenilenmedi ve dosyalar silinmedi. Denetimde yeni test, build, Groq çağrısı, Git veya deploy yapılmadı.
