# PDD-067 A–K kapanışı · Jenkins #61 SUCCESS

[Prompt](../prompts/067-K-ai-agent.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-067-k) · [Build](http://localhost:8080/job/LiftSafe-CI-CD/61/) · [Konsol](http://localhost:8080/job/LiftSafe-CI-CD/61/console)

GitHub push webhook’u 29.12.2026 22:16:15 TRT’de build’i başlattı. **Toplam 5 dk 41,854 sn. Quality Gate PASS.** On aşama ile Jenkins’in araç kurulumu ve kapanış işlemleri başarılı. Deploy altyapısı yok.

| Aşama | Süre (sn) |
|---|---:|
| Tool Install | 0,117 |
| Checkout | 6,161 |
| Unit Test | 27,670 |
| Integration Test | 97,826 |
| Coverage | 5,797 |
| Backend Package | 5,584 |
| Frontend Build | 4,110 |
| Selenium E2E | 124,689 |
| AI Agent | 63,593 |
| Quality Dashboard | 1,047 |
| Quality Gate | 1,453 |
| Post Actions | 1,187 |

Aşama grafiği toplamı 339,234 sn. Jenkins’in kaydettiği toplam süreye aşamalar dışındaki 2,620 sn de dahil.

## Testler ve arşiv

[Arşivde](http://localhost:8080/job/LiftSafe-CI-CD/61/artifact/) 605 dosya var. 38 JUnit XML’i ile konsol toplamları eşleşti. 487 birim, 128 entegrasyon ve 20 Selenium testi geçti. 635 kayıtta hata, atlama veya envanter dışı kayıt yok. Python 3.13.12 ile 29 ajan testi ayrıca geçti. Beş AI senaryosu da ayrı sayıldı.

JaCoCo exec, XML ve [HTML](http://localhost:8080/job/LiftSafe-CI-CD/61/artifact/backend/target/site/jacoco/index.html) mevcut. Satır kapsamı %80,05, dal kapsamı %61,16. [Quality Dashboard](http://localhost:8080/job/LiftSafe-CI-CD/61/artifact/backend/target/site/quality-dashboard/index.html), Selenium XML’i, Vite günlüğü ve [dokuz ajan dosyası](http://localhost:8080/job/LiftSafe-CI-CD/61/artifact/ai-agent/reports/) arşivlendi.

## Groq ve gerçek yürütme

Jenkins anahtarı maskeledi. openai/gpt-oss-20b tek çağrıda 378 token kullandı. Üretim 503 ms sürdü. Beş senaryo kabul edildi, ret veya tekrar olmadı. [Yürütme](http://localhost:8080/job/LiftSafe-CI-CD/61/artifact/ai-agent/reports/execution-results.json) 9,436 sn sürdü. Beş PASS, sıfır FAIL ve sıfır BLOCKED.

| Senaryo | Gereksinim | Gözlenen sonuç | ms |
|---|---|---|---:|
| S1 | DR-01 | 201, kayıtlı şirket ve teknisyen rolü eşleşti | 944 |
| S2 | NFR-01 | Oturum 200 → 401, kimlik dönmedi | 7132 |
| S3 | NFR-02 | 403, kullanıcılar değişmedi | 274 |
| S4 | BR-01 | Hesap pasifleştirilince 200 → 401, token dönmedi | 340 |
| S5 | NFR-07 | İki şirket de 200 aldı ve yalnız kendi bakımını gördü | 292 |

[HTML](http://localhost:8080/job/LiftSafe-CI-CD/61/artifact/ai-agent/reports/index.html) ve [JSON](http://localhost:8080/job/LiftSafe-CI-CD/61/artifact/ai-agent/reports/results.json) aynı çalışma kimliğini taşıyor (`ddb97ee1bb5b47eca3378ddce0e9dfd0`). Rapor üretimi SQLite kayıt ve okuma adımlarını tamamladı. Hata, hata olayı ve eksik zorunlu regresyon listeleri boş. Windows, LocalSystem profilindeki dosyaya doğrudan erişimi engelledi. Satırlar ve build’ler arası kalıcılık bağımsız doğrulanamadı. SQLite arşive dahil edilmedi.

## A–K kapsamı ve sınırlar

- [A](067-A-ai-agent.md)–[D](067-D-ai-agent.md) altyapı, adaptör, envanter ve açık analizi. 342 gereksinimin 279’u doğrulandı, 49’u kısmi, 14’ü eksik.
- [E](067-E-ai-agent.md)–[H](067-H-ai-agent.md) izinli senaryo üretimi, izole HTTP yürütmesi, SQLite ve raporlama. [H2](067-H2-ai-agent.md) kontrollü hata ve çözüm gösterimi normal pipeline dışında kaldı.
- [I](067-I-ai-agent.md)–[J6](067-J6-ai-agent.md) Jenkins entegrasyonu, Python erişimi, Groq hata yönetimi ve Windows küme yolu düzeltmesi. #61 başarılı akışı doğruladı. Yeniden deneme ve hata yaşam döngüsü bu build’de tetiklenmedi.
- K kapsamında yalnızca mevcut kanıtlar incelendi. Geçiş kararı beş desteklenen senaryoyla sınırlı. Tüm gereksinimlerin kapsandığı veya üretime dağıtım yapıldığı anlamına gelmez.
