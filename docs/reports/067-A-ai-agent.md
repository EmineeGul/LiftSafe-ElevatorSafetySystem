# PDD-067-A · Altyapı analizi

[Özgün prompt](../prompts/067-A-ai-agent.md) · 2026-12-29 · Analiz tamamlandı, B aşamasında arşivlendi.

AGENTS.md, vizyon, PDD indeksi, Jenkinsfile, pom.xml, integration.ps1, GirisE2E, e2e.mjs ve quality.py incelendi. Bildirilen başlangıç 487 birim, 118 entegrasyon ve 20 Selenium testi, satır %82,37 ve dal %63,69. Ölçümler tekrarlanmadı.

CI kaynak ve araç kontrolü, birim, entegrasyon, paketleme, npm ci ve frontend derlemesiyle bitiyor. Deploy, E2E ve dashboard aşaması yok. Maven tekrarları, PostgreSQL ve npm kurulumu olası darboğazlar, süre ölçülmedi. Surefire ve JaCoCo çıktıları temizlik öncesinde korunmalı.

Groq [ücretsiz kota](https://console.groq.com/docs/rate-limits) dakika/gün için 10/100 istek ve 8.000/200.000 token. [Strict şema](https://console.groq.com/docs/structured-outputs) GPT-OSS 20B için destekleniyor. Toplu analizde üç deneme, 2.500 token/deneme, 30 saniye ve bir tekrar planlandı.

| Aşama | ai-agent bileşeni ve kabul ölçütü | Saat |
|---|---|---|
| B | agent.py sağlayıcı sözleşmesi ve strict doğrulama | 2–3 |
| C | inventory.py gereksinimler ve 625 testin eşleşmesi | 3–4 |
| D | gap_analysis.py eksik senaryoların gereksinime bağlanması | 3–4 |
| E | schemas/ ve generator.py izinli JSON senaryoları | 3–4 |
| F | runner.py geçici PostgreSQL, sentetik iki şirket, sınırlı HTTP işlemleri, temizlik | 5–7 |
| G | memory/ SQLite ile rol, işlem, gereksinim ve kural bazlı tekilleştirme, kapanan hatanın tekrar kontrolü | 2–3 |
| H | reports/ HTML ve JSON, Quality Dashboard bağlantısı | 2–3 |
| I | E2E sonrası Jenkins artifact ve gelecekteki deploy engeli | 4–6 |

Sabit beklentiler tümüyle sağlanırsa PASS, ihlalde FAIL, eksik yürütmede BLOCKED. Yalnız PASS geçişe izin verir. Model komutu veya kodu yürütülmez. Fiziksel güvenlik kararı kapsam dışıdır.
