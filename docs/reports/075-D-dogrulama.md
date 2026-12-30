# PDD-075-D · 30.12.2026 · BLOCKED

[Özgün istek](../prompts/075-D-dogrulama.md) · [Dashboard](../../ai-agent/review/PDD-075-D/index.html) · [Sonuçlar](../../ai-agent/review/PDD-075-D/results.json)

Otomatik onay incelemesi proje kaynaklı risk, kapsam ve regresyon bilgilerinin Groq’a gönderimini reddetti. Canlı üretim doğrulanamadı. Kullanım 0 çağrı, 0 token. Bütçe 3 çağrı ve çağrı başına 2500 token.

Mevcut yerel raporlardan 375 gereksinim ve 656 test kaydı okundu. Bu sayı 665 testin güncel çalıştırma sonucu değildir. Kaynak testler ve 10 şablon korunmuştur. Değişiklik listesi kullanılmadı. Yerel risk sıralamasında kontrollü zorunlu DR-01 ile NFR-01, NFR-02, BR-01 ve NFR-07 seçildi. [Beş senaryo](../../ai-agent/review/PDD-075-D/scenarios.json) yerel doğrulamadan geçti. HTTP çalıştırması yapılmadı.

| Kontrol | Gerçek sonuç |
|---|---|
| DR-01 | P0, eksik, JaCoCo açığı, 13 puan. [Yerel Mockito testi](../../ai-agent/review/PDD-075-D/review/ReviewTest.java) JDK 17 container içinde PASS. Rol sorgusunun sonucunu tersine çeviren değişiklik ASSERTION üretti. Şirket ve rol bağlantılarının kalıcılığı açık kalıyor. |
| Kontrollü hata | Test kopyasında 300 yerine 30 karakter kullanıldı. Referans özeti ve değişmeyen uygulama dosyasıyla TEST sınıflandırıldı. Öneri için kontrollü sağlayıcı yanıtı kullanıldı. [Onarım](../../ai-agent/review/PDD-075-D/repairs/ReviewTest.java) Docker içinde ASSERTION → PASS → ASSERTION verdi. 255 yerine 355 sınırı yakalandı. REVIEW_ONLY, Gate BLOCKED. |
| Geçici SQLite | Aynı çalıştırma iki kez kaydedildi, yeniden açıldığında tek olay ve zorunlu DR-01 vardı. İkinci yapı numarasında aynı Java önerisi duplicate gerekçesiyle reddedildi. |
| Quality Gate | FAIL ve BLOCKED için yerel testte paketleyici ve yayın denetleyicisi çağrılmadı. Gerçek dağıtım yapılmadı. |
| Hedefli kontroller | 8 Python testi geçti. Node ile Dashboard çıktısında BLOCKED ve DR-01 görüldü. |

Docker Engine 29.4.2 geçici açıldı. Otomatik başlayan dashboard-postgres ile işlem yapılmadı. Kalan ls-review container sayısı 0. Desktop ve backend PID 27584, 41500 kapandı. Spring Boot ve Vite başlatılmadı. Git, Jenkins build, tam test paketi ve deploy çalıştırılmadı.
