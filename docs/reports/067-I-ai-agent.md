# PDD-067-I · Jenkins AI Agent entegrasyonu

29.12.2026 · [Prompt](../prompts/067-I-ai-agent.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-067-i) · [Jenkinsfile](../../Jenkinsfile) · [Komutlar](../../ai-agent/README.md#pdd-067-i)

Jenkins workspace temizliği başa alındı. Birim ve entegrasyon verileri aynı JaCoCo dosyasında birikir. Paketleme XML’leri korur. Selenium sonrasında [CI betiği](../../ai-agent/ci.py) güncel açıklar üzerinden beş izinli senaryo üretimini ve kalite kontrollerini yönetir. BR-01 için model pasif hesap veya şirket seçer. Yürütme geçici PostgreSQL ve Spring Boot kullanır. H2 devre dışı. SQLite workspace dışında kalır.

Secret Text kapsamı yalnızca üretimdir. Üç çağrı, istek başına 2500 token, toplam beş dakika sınırı uygulanır. Hata halinde eldeki raporlar arşivlenir. Ajan sonuç üretemediyse BLOCKED yazılır. Deploy altyapısı bulunmadığından son aşama Quality Gate. GitHub webhook etkin, polling yok.

Groovy 2.4.21 ayrıştırması, on aşamanın sırası, PowerShell sözdizimi ve mevcut JaCoCo raporu kontrol edildi. 29 Python testi keşfedildi, seçilen yedisi geçti. Çevrimdışı 429 yanıtı üretimi engelledi. XML incelemesinde 487 birim, 128 entegrasyon, 20 Selenium kaydı ve 342 gereksinim bulundu. 279 doğrulanmış, 49 kısmi, 14 eksik.

Yerel eski raporlarda kaynaksız Pdd044MigrationTest XML’i de bulunduğu için CI kontrolü JUnit adımında BLOCKED verdi. Dosyaya dokunulmadı. Jenkins başlangıcında eski çıktı temizlenir. Jenkins Declarative linter, canlı build, gerçek Groq, tam test paketi ve deploy çalıştırılmadı. Credential ve düğüm yapılandırması canlı doğrulanmadı.
