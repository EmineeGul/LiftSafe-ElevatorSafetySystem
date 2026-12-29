# PDD-067-J4 · BLOCKED

[Prompt](../prompts/067-J4-ai-agent.md) · [#59](067-J3-ai-agent.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-067-j4)

Statik incelemede #59 ve başarılı yerel H2 aynı istemciyi kullandı. Model openai/gpt-oss-20b, reasoning_effort low, response_format json_schema, strict true, zorunlu alanlar ve additionalProperties false. H2 tarih alanları, CI beş tam senaryo dizesi kullanıyor. İstek başına 2500 token sınırından gövde boyutu ve 256 pay düşülüyor.

| İzole gerçek çağrı | Tamamlama sınırı | Sonuç |
|---|---:|---|
| #59 arşiv girdileri ve özgün CI şeması, yerel anahtar | 1305 | HTTP 200, beş geçerli senaryo, toplam 415 token |
| Python 3.13.12 ve yalnız veri seçimi isteyen daraltılmış şema | 1345 | HTTP 400, json_validate_failed, tüketim bilinmiyor |

İkinci yanıtta model çıktısı şemaya uymadı. #59 yalnız http_400 sakladığından aynı neden kanıtlanamadı. Deneysel şema geri alındı. [CI üretimi](../../ai-agent/ci.py) yalnız json_validate_failed için izinli seçenekleri açıkça sıralayarak aynı şemayla bir kez yeniden üretir. Ortak üç çağrı sınırı korunur. Ham yanıt kaydedilmez.

Çevrimdışı yanıtlarla toparlanma, ikinci ret, diğer 400 kodunda tekrar yapılmaması ve hassas alanların rapora girmemesi doğrulandı. #59 arşiviyle Quality Gate BLOCKED döndü. Yerel SQLite geçmişi salt okunur açıldı, aynı üst dizinde geçici SQLite yazımı ve bütünlük kontrolü başarılı. Jenkins hesabının yazma izni ve yeni tekrar akışının canlı sonucu doğrulanmadı. Uygulama testleri çalıştırılmadı.
