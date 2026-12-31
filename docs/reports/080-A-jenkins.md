# PDD-080-A · 31.12.2026 · Güvenilirlik

[İstek](../prompts/080-A-jenkins.md) · [SQLite ve Jenkins ölçümleri](080-A-evidence.json) · [#73](079-jenkins.md)

| Kontrol | Sonuç | Kanıt |
|---|---|---|
| SYSTEM SQLite | PASS | UAC ile systemprofile/AppData/Local/LiftSafe/agent/history.sqlite3 üzerinde mode=ro, query_only, tek okuma işlemi. quick_check ok, FK ihlali 0. runs.id, scenarios(run,id), occurrences(fingerprint,run,scenario), defects.fingerprint tekrarları 0. ACL değiştirilmedi. |
| Geçmiş | PASS | execution-results.json run_id eşlemesi 8/8. #60 BLOCKED 0/5 PASS, #61/62/66/68/70/72/73 her biri 5/5. #71 incomplete_agent, tamamlanmış senaryo kaydı yok. SYSTEM defects boş. Önceki SQLite engeli kapandı. |
| FR-17 | PASS | Geçici 127.0.0.1:8085 HTTP test uygulamasında S4, kendi şirketi 200, diğer şirket 404. İzolasyon kontrolü kapatılınca ikinci yanıt 200, BK-1 görünür, disclosed=true. runner.execute FAIL, reporting.build FAIL. Diğer dört sonuç #73 arşivinden. Spring Boot değiştirilmedi. |
| Kalıcılık | PASS | Ayrı SQLite dosyası her adımda kapatılıp açıldı. Sağlıklı → hata → tekrar → düzeltme → tekrar hata. Tek kusur OPEN 1 → KNOWN 2 → RESOLVED 2 → REOPENED 3. Her run iki kez işlendi, toplam 5 run. |
| Deploy engeli | PASS | #73 çalışma dizinindeki 666 test ve arşiv önerisiyle ci.gate, BLOCKED: AI Agent çıkışı verdi. Geçici dizinde quality-gate.json oluşmadı. Jenkinsfile 195–213 gereği başarısız komut izin bayrağına ulaşamaz. Jenkins üzerinde negatif build çalıştırılmadı. |
| Rollback | PASS | Ağsız, host bağlantısı ve port yayını olmayan nginx:alpine, tmpfs. Gerçek local_deploy.activate ve deploy/route.sh, izole HTTP probu. green 200 → blue 503 → health_mismatch → cancel → /sites/green 200. status FAIL, rollback VERIFIED. İlk nginx yapılandırmasındaki geçersiz root konumu try_files ile düzeltildi. Deneme konteynerleri kapatıldı. Tam Compose ve DB geçişi kapsam dışı. |
| Panel özet ve hafıza | PASS | Streamlit AppTest geçici arşivde Gate FAIL, ayrı SQLite görünümünde FR-17 REOPENED 3. Panelin varsayılan kullanıcı veritabanı SYSTEM geçmişinden ayrı. |
| Panel hata ayrıntısı | FAIL | Hata analizi JUnit bulgusu yok dedi. panel/app.py 316–323 yalnız JUnit ve öneri nedenlerini kullanıyor. S4 HTTP ve disclosed kanıtları görünmedi. |
| Panel rollback | FAIL | Geçici deployment.json ve results.deployment içine deney sonucu verildi. VERIFIED görünmedi. app.py dağıtım alanını okumuyor. |
| Canlı koruma | PASS | 8185 release.json öncesi ve sonrası d4f8c2ef2e59d9beacab3c32577077a4df9e4c39. Canlı veritabanına yazma veya deploy yapılmadı. Veri içeriği karşılaştırılmadı. |

## Süre analizi · PASS

Jenkins build.xml ve pipeline-graph-view-tree.v3.json, saniye.

| Aşama | #68 | #71 | #73 |
|---|---:|---:|---:|
| Araçlar |0,1|0,1|0,1|
| Checkout |7,6|5,9|7,2|
| Build |17 + 6,4|14,8|26,8|
| Unit |19,3|17,9|29,0|
| Integration |101,6|97,8|108,0|
| Selenium |244,4|226,4|247,5|
| Coverage |8,5|6,6|15,4|
| AI Agent |67,0|18,7|65,5|
| Dashboard |1,4|1,3|1,4|
| Gate |1,9|1,5|1,9|
| Deploy |1,3|atlandı|39,2|
| Post |2,1|3,4|2,8|
| Toplam |482,642|397,621|548,742|

#73 süresinin %64,8’i Selenium ve entegrasyon. #68’e göre +66,1 sn farkın 37,9 sn’si Deploy. #68 deployment.json target_not_configured, #73 gerçek dağıtımın iç süresi 31,334 sn. Unit +9,7, Coverage +6,9, Integration +6,4 sn. Maven unit 17,090 → 26,453 sn. Donanım veya önbellek etkisi ölçülmedi. #71 ajanı tamamlayamadı ve dağıtımı atladı.

Önce Selenium beklemelerini ölçüp sabit gecikmeleri koşullu beklemeye çevirin. Maven ve npm bağımlılık önbelleklerini sürüm ve kilit dosyasıyla anahtarlayın. Deploy yedekleme, başlatma ve sağlık beklemesini ayrı ölçün. 488 + 128 + 50, JaCoCo, mutasyon, güvenlik, yedek ve rollback kontrollerini koruyarak birkaç başarılı koşunun medyanını karşılaştırın.
