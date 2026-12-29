# PDD-067-B · Bağımsız adaptör

[Özgün prompt](../prompts/067-B-ai-agent.md) · [Analiz](067-A-ai-agent.md) · [Kullanım](../../ai-agent/README.md) · 2026-12-29

Python 3.12.10 izole ortamında üçüncü taraf paket kullanılmadı. Provider arayüzü, Groq, yerel kapalı şema denetimi, çağrı bütçesi ve BLOCKED yönetimi eklendi. Beş adaptör testi geçti. Tek gerçek openai/gpt-oss-20b strict JSON isteği PASS, 197 token, 547 ms, tekrar yok. Ölçümler yerel reports/metrics.jsonl dosyasında.

Girdi bütçesi muhafazakâr tahminle ayrılır. Kesin toplam sağlayıcı yanıtında denetlenir. 30 saniye ağ işlemi zaman aşımıdır. Uygulama testleri ve CI çalıştırılmadı.
