# PDD-079 · 31.12.2026 · [İstek](../prompts/079-jenkins.md)

[Son push #73](http://localhost:8080/job/LiftSafe-CI-CD/73/) **SUCCESS**. Jenkins HTTP API 403 verdi. Yerel jobs/LiftSafe-CI-CD/builds/73 altında log, junitResult.xml, build.xml ve [arşiv](http://localhost:8080/job/LiftSafe-CI-CD/73/artifact/ai-agent/reports/) okundu.

| Kontrol | Sonuç | Kanıt |
|---|---|---|
| Push ve testler | PASS | log başında GitHub push, sonunda SUCCESS. Maven birim 488, entegrasyon 128, Selenium 50. Her grupta hata, başarısız ve atlanan 0. Son başarılı #68 sırasıyla 487, 128, 50. |
| DR-01 | PASS | junitResult.xml ve log, ReviewTest.mockitoBoundary 1/1, 0,245 sn. 488’e dahil. |
| JaCoCo | PASS | coverage-diff.json #68 → #73 satır %86,9558 → %86,9716 (+0,0158 puan), dal %65,8276 → %65,8063 (−0,0213 puan). Dal gerilemesi 1 puan sınırı içinde. Değişen satır 0/0, oran hesaplanmadı. |
| AI Agent | PASS | log ve results.json, 72 Python testi geçti. 376 gereksinimin 280’i doğrulandı, 50 kısmi, 46 eksik. |
| Groq | PASS | scenarios.json ve results.json, openai/gpt-oss-20b, 2 çağrı, 741 token, 5 kabul, 0 ret. |
| Gerçek senaryolar | PASS | execution-results.json, geçici PostgreSQL ve Java PID 22300, 8739 ms, 5/5. DR-01 201 ve şirket/rol eşleşti. NFR-01 200→401, NFR-02 403 ve kullanıcılar değişmedi, FR-17 200→404, NFR-07 iki şirkette yalnız kendi satırı. |
| SYSTEM ve Docker mutasyonu | PASS | Jenkins hizmeti LocalSystem, log PostgreSQL sahibi SYSTEM. proposals.json #71 BLOCKED:container_execution → #73 NFR-03 integration accepted, baseline_pass_mutation_killed. [Önceki SYSTEM deneyi](078-C2-D-panel.md) eski bind çıkış 125, anonim birim 0. #71 stderr saklanmadığından özgün neden kesinleştirilemedi. |
| SQLite | BLOCKED | results.json run 5a7b1158bcea4aa1848fc8448a099dab. reporting.py kayıt sonrası rapor üretti. SYSTEM profilinde history.sqlite3 salt okunur açılamadı. runs ve scenarios satırları bağımsız sayılamadı. |
| Gate ve otomatik dağıtım | PASS | quality-gate.json PASS, ardından Deploy. deployment.json confirmed, 68-eb808dc81f19 → green 73-d4f8c2ef2e59, yedek doğrulandı, rollback yapılmadı. Flyway, DB, frontend, API, health ve commit kontrolleri true. |
| Canlı sürüm | PASS | 8185 / HTTP 200, [release.json](http://127.0.0.1:8185/release.json) ve checkout SHA d4f8c2ef2e59d9beacab3c32577077a4df9e4c39. docker ps green ve db healthy. |
| Panel | PASS | 8501 Streamlit yanıt verdi. Aynı uygulamanın AppTest varsayılan arşiv görünümü #73, PASS, 666, 548,7 sn, 741 token, 280/376, 2 çağrı, 5/5 ve öneri kabulü arşivle eşleşti. |

## Aşama süreleri · PASS

pipeline-graph-view-tree.v3.json ve build.xml değerleri saniye olarak karşılaştırıldı.

| Aşama | #68 | #72 | #73 |
|---|---:|---:|---:|
| Tool Install |0,1|0,1|0,1|
| Checkout |7,6|6,1|7,2|
| Build |17,0 + 6,4|16,8|26,8|
| Unit |19,3|18,1|29,0|
| Integration |101,6|9668,3|108,0|
| Selenium |244,4|222,9|247,5|
| Coverage |8,5|8,6|15,4|
| AI Agent |67,0|57,0|65,5|
| Dashboard |1,4|1,3|1,4|
| Gate |1,9|1,4|1,9|
| Deploy |1,3|atlandı|39,2|
| Post |2,1|3,7|2,8|
| Toplam |482,642|10007,397|548,742|

#68’de backend ve frontend ayrıydı. #73 toplamı #68’den 66,1 sn uzun. En büyük artış Deploy (+37,9 sn). #72 FAIL nedeni Gate’te eksik ajan yürütmesi, proposals.json BLOCKED:docker_or_image. Motor ve imaj ayrımı ile uzun entegrasyon süresinin nedeni kayıttan belirlenemedi.
