# PDD-088-D · Jenkins #82 · 01.01.2027

[İstek](../prompts/088-D-jenkins.md) · [#82 konsol](http://127.0.0.1:8080/job/LiftSafe-CI-CD/82/console) · [Arşiv](http://127.0.0.1:8080/job/LiftSafe-CI-CD/82/artifact/) · [Önceki doğrulama](088-C-jenkins.md)

**FULL SUCCESS · 5 dk 6,361 sn.** 5–6 dk hedefi bu koşuda sağlandı. GitHub push ile başlayan #82, #81’e göre 105,559 sn (%25,63) daha kısa sürdü. Tek karşılaştırma kalıcı hızlanmayı garanti etmez.

## Jenkins süreleri (saniye)

LiftSafe-CI-CD/builds altındaki build.xml duration toplamı ve pipeline-graph-view-tree.v3.json totalDurationMillis değerleri. Toplam kuyruk beklemesini içermez. Girintili dallar üst aşama içinde paraleldir. Aşamalar arası giderler nedeniyle toplam için doğrudan Jenkins kaydı kullanıldı.

| Aşama | [#73](http://127.0.0.1:8080/job/LiftSafe-CI-CD/73/) | [#76](http://127.0.0.1:8080/job/LiftSafe-CI-CD/76/) | [#81](http://127.0.0.1:8080/job/LiftSafe-CI-CD/81/) | [#82](http://127.0.0.1:8080/job/LiftSafe-CI-CD/82/) |
|---|---:|---:|---:|---:|
| **Toplam** | **548,742** | **406,212** | **411,920** | **306,361** |
| Tool Install | 0,136 | 0,125 | 0,131 | 0,166 |
| Checkout | 7,243 | 7,983 | 6,275 | 13,154 |
| Build | 26,840 | 17,435 | 15,431 | 16,783 |
| ↳ Backend Package | 26,740 | 17,345 | 15,345 | 16,623 |
| ↳ Frontend Build | 16,312 | 6,325 | 4,674 | 4,745 |
| Unit Test | 29,021 | 19,594 | 18,096 | 19,154 |
| Integration Test (seri) | 107,966 | 68,939 | 71,666 | — |
| Selenium E2E (seri) | 247,458 | 184,880 | 197,682 | — |
| Test preflight | — | — | — | 2,755 |
| Isolated tests | — | — | — | 147,998 |
| ↳ Integration Test | — | — | — | 94,252 |
| ↳ Selenium A | — | — | — | 128,537 |
| ↳ Selenium B | — | — | — | 146,600 |
| FAST analysis | — | — | — | 0,061 atlandı |
| Coverage | 15,380 | 6,009 | 6,800 | 6,537 |
| AI Agent | 65,459 | 62,290 | 54,117 | 57,324 |
| Quality Dashboard | 1,431 | 1,430 | 1,423 | 1,507 |
| Quality Gate | 1,934 | 1,952 | 1,938 | 1,489 |
| Deploy | 39,208 | 26,990 | 32,473 | 32,398 |
| Post Actions | 2,842 | 2,667 | 2,752 | 2,892 |

#82’nin toplam kazanımı #73’e göre 242,381 sn (%44,17), #76’ya göre 99,851 sn (%24,58). #81’de seri integration ve Selenium 269,348 sn tuttu. #82’de ön kontrol dahil 150,753 sn sürdü. Kazanç 118,595 sn. Diğer süreler net 13,036 sn arttı. Integration tek başına 22,586 sn uzadı. En uzun paralel dal Selenium B.

## Kanıtlar

| Kontrol | Sonuç | #82 kanıtı |
|---|---|---|
| Testler | PASS 738 | backend/target/surefire-reports altında 42 XML, 666 benzersiz kimlik. Hata, başarısızlık ve atlama yok. inventory.json ile tam eşleşme, #81 ile kimlik farkı sıfır. 488 unit + 128 integration + 20 A + 30 B. python-tests.json ve konsol 72 OK, 1,227 sn. Python adları tek tek arşivlenmemiş. |
| Paralellik | PASS | Integration başlangıcından 2 ms sonra A, 5 ms sonra B başladı. A GirisE2E 20, B BakimArizaE2E, DenetimKullaniciE2E ve PlatformE2E 10’ar test. |
| İzolasyon | Kısmen doğrulandı | Konsolda integration JVM 48628 / PostgreSQL 64742, A 62788 / 64744, B 42740 / 64745. Ayrı worker dizinleri, Node 63460 ve 54608, iki VITE_READY, iki loopback adresinde 8085. Chrome profili kodda test başına oluşturuluyor. Arşivde profil yolları ve kapanış sonrası süreç tablosu yok. |
| JaCoCo | PASS | Dört dolu exec dosyası merge günlüğünde. jacoco.exec 897091 bayt. site/jacoco/jacoco.xml içinde unit, integration, selenium ve selenium-b. coverage-diff.json referansı #81, satır ve dal farkı 0, bulgu yok. |
| AI Agent / Groq | PASS | ai-agent/reports/results.json ve execution-results.json çalışma kimlikleri eşleşti. 5 üretim, 5 PASS, 0 ret. Groq openai/gpt-oss-20b, 1 çağrı, 612 token raporlandı. |
| Docker mutasyonu | SKIPPED | proposals.json no_unique_target, 0 öneri. #81 de atlandı. #73 ve #76 baseline_pass_mutation_killed. #82’de mutasyon başarısı iddia edilemez. |
| SQLite | BLOCKED | reporting.py kayıt sonrası rapor üretmiş. 30b5349e0c8c41d6ae52a467489e67c8 için SYSTEM history.sqlite3 salt okunur erişimi PermissionError verdi. runs ve scenarios satırları bağımsız doğrulanamadı. |
| Gate ve otomatik deploy | PASS | quality-gate.json, deployment.json ve ZIP SHA-256 eşleşti. 81-0947a00a0acc → 82-918f0ecd3abd green, confirmed. Yedek doğrulandı, altı kontrol geçti, rollback yok. Denetleyici 30,091 sn. Bugünkü canlı durum sorgulanmadı. |

## FAST ve DOCS kanıt sınırı

[Jenkinsfile](../../Jenkinsfile) Deploy ve fallback yolunu FULL ile sınırlar. [Dağıtım kodu](../../ai-agent/deployment.py) FAST ve DOCS için full_only engeli uygular. [Mevcut test](../../ai-agent/test_deployment.py) iki mod ve iki yolu kapsar. [Sınıflandırıcı](../../ai-agent/ci_scope.py) izinli Markdown listesi ve son başarılı FULL girdi özeti eşleşmesini birlikte ister. [Kapsam testi](../../ai-agent/test_analysis.py) boş, karma, geçersiz yolları ve kod değişikliği/silinmesini kapsar.

#82 coverage-diff.json içinde README ile Jenkinsfile ve Python değişiklikleri birlikte. Push doğru biçimde FULL çalıştı. Yalnız belge değişikliğiyle DOCS geçişi, manuel FAST süresi ve Jenkins’te fiilî FAST deploy engeli bu arşivle doğrulanamaz. Yeni çalıştırma yapılmadı.
