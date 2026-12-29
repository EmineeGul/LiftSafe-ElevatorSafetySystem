# PDD-067-D · Eksik senaryo analizi

[Özgün ortak prompt](../prompts/067-D-ai-agent.md) · 2026-12-29 · [Analiz](../../ai-agent/analysis.py)

[Envanter](067-C-ai-agent.md) üzerinden 268 doğrudan doğrulanmış, 49 kısmi, 14 eksik kayıt bulundu. 537 yürütmede doğrudan, 33 yürütmede yalnız dolaylı bağlantı var. 55 yürütme eşleşmedi. Eksik kayıtlar arasında DR-01, DR-05 ve manuel ekran kontrolleri bulunuyor. Kanıt eksikliği ürün hatası anlamına gelmez.

Sonuçlar ai-agent/reports/gaps.json içinde. PDD-041-K, kritik riskler ve başarısız yürütmeler zorunlu. Değişiklik listesi verilmediği için bütün kayıtlar seçildi. JaCoCo kullanılmadı. Anonim özet sınırı sahte sağlayıcıyla sınandı. Dokuz Python testi geçti. Gerçek LLM veya uygulama çağrısı yapılmadı.
