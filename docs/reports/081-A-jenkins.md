# PDD-081-A · Final teknik raporu · 31.12.2026

[İstek](../prompts/081-A-jenkins.md) · [Jenkins #74](http://localhost:8080/job/LiftSafe-CI-CD/74/) · [Arşiv](http://localhost:8080/job/LiftSafe-CI-CD/74/artifact/ai-agent/reports/) · [#73](079-jenkins.md)

**Genel PARTIAL · CI/CD PASS.** GitHub push ile başlayan #74 SUCCESS. 376 gereksinimin 280’i doğrulandı, 50’si kısmi, 46’sı eksik. Öğretim görevlisinin özgün değerlendirme metni bulunamadı. Aşağıdaki eşleme görevdeki başlıklara ve PDD-070, 071, 074 beklentilerine dayanıyor. Tam rubrik uyumu doğrulanamadı.

## Gereksinim ve kanıt eşlemesi

| Beklenti | Durum | #74 kanıtı |
|---|---|---|
| Otomatik derleme ve test | PASS | log ve junitResult.xml. Birim 488, entegrasyon 128, Selenium 50. 666/666, başarısız, hata ve atlanan 0. Ayrı 72 Python testi. |
| JaCoCo ve regresyon | PASS | coverage-diff.json #73 → #74 satır %86,9716 sabit, dal %65,8063 → %65,8276. Bulgu yok. Değişen kapsam satırı 0/0, %80 koşulu ölçülemedi. |
| Eksik test analizi ve üretim | PASS | results.json ve scenarios.json. Groq openai/gpt-oss-20b, 3 çağrı, 1049 token, 5 kabul, 0 ret. Bunlar mevcut build’e ait. |
| Senaryoların yürütülmesi | PASS | execution-results.json, 8,512 sn. DR-01, NFR-01, NFR-02, BR-01 ve NFR-07 geçti. FR-17 bu beşlide yok. |
| Docker mutasyonu | PASS | proposals.json NFR-03 JUnit 1/1 kabul, baseline_pass_mutation_killed. Özgün kod geçti, mutasyon yakalandı. Öneri 666’ya eklenmedi. |
| Kalıcı hafıza | PASS | [SYSTEM SQLite özeti](081-A-sqlite.json). Salt okunur runs ve scenarios birleşiminde execution-results.run_id ile eşleşen 5 PASS, quick_check ok, FK ihlali 0. |
| Hata tanısı ve tekrar takibi | PARTIAL | #74 hatasız. [080-A](080-A-jenkins.md) yerel FR-17 izolasyon hatasını ve OPEN → KNOWN → RESOLVED → REOPENED geçişini gösteriyor. #74 üzerinde canlı hata veya onarım doğrulaması yok. |
| Quality Gate ve otomatik dağıtım | PASS | quality-gate.json PASS ardından Deploy. deployment.json confirmed, green #73 → blue #74, yedek doğrulandı. Flyway, DB, frontend, API, health ve commit true. |
| Çalışan sürüm | PASS | 8185 / HTTP 200. [release.json](http://127.0.0.1:8185/release.json), checkout ve deployment SHA aynı, `7712a678c3c3f57c06b7e28b2765a87d0f7006ef`. Docker blue ve db healthy. |
| Engelleme ve rollback | PARTIAL | #72 gate_not_passed. #74 rollback NOT_RUN. 080-A izole deneyinde blue 503 → VERIFIED → green 200. Tam Compose ve DB geri dönüşü kanıtlanmadı. |

## Chrome · [Panel](http://127.0.0.1:8501)

#74 genel bakışta PASS, 666, 433,6 sn, 280/376, 1049 token ve 5/5 görüldü. Mutasyon ekranında NFR-03 kabul edildi. Hata analizinde #74 için HTTP hatası yoktu. Ayrı 080-A S4 kaydında beklenen 200/404, gerçekleşen 200/200 görüldü. Dağıtım ekranında blue PASS, tam SHA, NOT_RUN ve ayrı yerel VERIFIED kaydı doğrulandı. SQLite ekranında salt okunur çalışmalar ve senaryolar göründü. Kullanıcı panelinde SYSTEM #74 satırları bağımsız okunamadı. Satır doğrulaması yukarıdaki SQL sorgusuna dayanıyor.

## 080-B sonrası süreler

Her iki build için workflow-completed/flowNodeStore.xml StageStep başlangıç ve bitiş farkları, saniye. Toplam build.xml duration değeridir. Paralel alt aşamalar toplama tekrar eklenmez.

| Aşama | #73 | #74 | Kazanç (sn) |
|---|---:|---:|---:|
| Tool Install |0,170|0,162|0,008|
| Checkout |7,277|6,515|0,762|
| Build |26,879|17,603|9,276|
| ↳ Backend |26,699|17,436|9,263|
| ↳ Frontend |16,253|7,386|8,867|
| Unit |29,054|18,713|10,341|
| Integration |108,009|77,644|30,365|
| Selenium |247,500|200,859|46,641|
| Coverage |15,457|6,806|8,651|
| AI Agent |65,502|62,972|2,530|
| Dashboard |1,460|1,339|0,121|
| Gate |1,969|1,958|0,011|
| Deploy |39,244|32,494|6,750|
| Post |2,877|2,744|0,133|
| **Toplam** |548,742|433,627|**115,115**|

[080-B](080-B-panel.md) hedeflerinde entegrasyon %28,1 ve Selenium %18,8 kısaldı. Birlikte 355,509 → 278,503 sn, **77,006 sn (%21,7)** kazanç. Maven sınıf sürelerinde FinansIT 24,860 → 4,608, LiftSafeIT 58,870 → 50,020, Pdd044MigrationIT 5,298 → 6,797 sn. Toplam %21,0 kısaldı. Diğer aşamalar da hızlandığından tek build çiftiyle optimizasyonun bağımsız etkisi ayrıştırılamaz.
