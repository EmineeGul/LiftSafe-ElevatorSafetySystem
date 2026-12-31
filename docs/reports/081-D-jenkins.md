# PDD-081-D · 31.12.2026 · Jenkins #76

[İstek](../prompts/081-D-jenkins.md) · [Demo](081-B-final.md) · [Konsol](http://127.0.0.1:8080/job/LiftSafe-CI-CD/76/console) · [Arşiv](http://127.0.0.1:8080/job/LiftSafe-CI-CD/76/artifact/ai-agent/reports/)

**CI/CD PASS.** Son yerel Jenkins kaydı #76. build.xml içinde GitHubPushCause, konsolda main checkout ve SUCCESS var. Checkout, Quality Gate ve dağıtım SHA’sı `14e025bea71de7b2a251b580fc0017ab4b8cf9ff`.

**Genel proje PARTIAL.** [376 gereksinim](081-B-matris.md) ve results.json aynı dağılımı gösteriyor. 280 doğrulanmış, 50 kısmi, 46 eksik. 96 madde açık.

| Build | Sonuç | Süre (sn) | Groq çağrısı | Token |
|---|---|---:|---:|---:|
| #74 | SUCCESS · blue | 433,627 | 3 | 1049 |
| #75 | FAILURE · deploy atlandı | 4945,192 | 2 | 725 |
| #76 | SUCCESS · green | 406,212 | 2 | 869 |

build.xml sürelerine ve results.json tüketimine göre #76, #74’ten 27,415 sn kısa ve 180 token daha az kullandı. #75 süresine Windows uykusu dahil. [Docker motoru kapanınca](081-C-docker.md) mutasyon engellendi ve Gate dağıtımı durdurdu.

## #76 arşiv doğrulaması

- inventory.json içinde 488 birim, 128 entegrasyon, 50 Selenium. 666/666 geçti. python-tests.json ayrıca 72 geçiş bildirdi.
- JaCoCo satır %87,0662, dal %65,9343. coverage-diff.json regresyon PASS, bulgu yok. #74’e göre +0,0946 ve +0,1067 yüzde puan. Ölçülebilir değişen satır yok.
- Groq openai/gpt-oss-20b ile 5 senaryo üretildi. execution-results.json S1–S5 PASS. proposals.json FR-08 Selenium önerisi kabul edildi. Docker içinde özgün kod geçti, test mutasyonu yakaladı.
- SYSTEM SQLite için arşivdeki çalışma kimliği `67db034ab64241f8b8fcf2befe5e1fd4`. Normal oturumda dosya açılamadı, Windows UAC istemi iptal edildi. #76 satırları ve bütünlük kontrolleri bağımsız doğrulanamadı.
- quality-gate.json PASS. Otomatik Deploy aşamasında #74 blue → #76 green, deployment.json confirmed, 25,145 sn. Yedek, Flyway, veritabanı, frontend, API, sağlık ve commit kontrolleri geçti. 8185 dağıtım anında doğrulandı. Rollback çalışmadı.

## Son erişim kontrolü

8080/login HTTP 200 (Jenkins PID 8540). 8185/ ve /release.json ile 8501/ ve /_stcore/health bağlantıları reddedildi. İki portta da dinleyici yok. Güncel canlı SHA okunamadı.

Docker Desktop motoru çalışmıyor. com.docker.backend.exe.log 18.02.37’de kapanış kaydı, Windows System 18.02.39’da 187 ve 42 uyku olayları gösteriyor. İlk kapanış tetikleyicisi ve panelin neden durduğu kesinleşmedi. [Başlangıç kontrolü](../../deploy/check_74.py) motor sorgusunda BLOCKED verdi. Betik #74’e sabit, #76 için otomatik çalıştığına dair Jenkins kanıtı yok.

Sunucu başlatılmadı veya kapatılmadı. 8085 ve 5175 boş. Yeni build, model çağrısı veya dağıtım yapılmadı.
