# PDD-067-J5 · İzole akış READY

29.12.2026 · [Prompt](../prompts/067-J5-ai-agent.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-067-j5) · [HTML](../../ai-agent/reports/J5/index.html) · [JSON](../../ai-agent/reports/J5/results.json)

Jenkins #59 arşivinden 635 uygulama testi, 342 gereksinim, 29 Python testi ve kapsam kanıtları alındı. Bu testler yeniden çalıştırılmadı. Ayrı dizinde Python 3.13.12 ve Jenkins ile aynı ci-python.ps1 generate, integration.ps1 -AiAgent ve ci-python.ps1 gate komutları kullanıldı. Yerel Groq anahtarıyla ilk istek 930 ms sürdü, 389 token kullandı. Kapalı JSON şeması ve yerel kurallardan beş senaryo geçti.

Geçici Spring Boot ve PostgreSQL üzerinde [gerçek yürütme](../../ai-agent/reports/J5/execution-results.json) 9,342 saniyede beş PASS verdi. DR-01 kayıt ve rol 201, NFR-01 oturum 200 → 401, NFR-02 değişiklik olmadan 403, BR-01 giriş 200 → 401, NFR-07 iki şirkette yalnız kendi kaydı. Quality Gate PASS. Ayrı kalıcı `%LOCALAPPDATA%\LiftSafe\agent\J5.sqlite3` yeniden açıldı. 8bbcf440d3af4a92aea7922884e7a742 için bir çalışma, beş PASS, sıfır hata ve bütünlük kontrolü OK.

[Üretici](../../ai-agent/ci.py) sağlayıcı reddinin yanı sıra yerel JSON, tür, alan, enum ve eksik çıktı hatalarında da en fazla bir kez yeniden üretir. Toplam üç çağrı ve istek başına 2500 token sınırı korunur. Canlı istekte ret oluşmadı. Çevrimdışı ret ardından gerçek yanıtın yeniden doğrulanması başarılı oldu. Çift ret ve çift enum hatası iki çağrıda, 503 ardından çift ret üç çağrıda BLOCKED verdi. Ham hata içeriği rapora geçmedi.

Spring Boot PID 36920 kapandı, alt süreç kalmadı. Vite başlatılmadı. Geçici küme ve çalışma dizini temizlendi. 8085, 5175 ve 55608 dinleyicisiz. Canlı Jenkins hizmet hesabı ve canlı ret sonrası tekrar bu çalışmada doğrulanmadı.
