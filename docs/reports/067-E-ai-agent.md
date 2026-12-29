# PDD-067-E · Dinamik senaryo üretimi · PASS

[Prompt](../prompts/067-E-ai-agent.md) · [Üretici](../../ai-agent/generator.py) · 2026-12-29

331 kayıt ve 625 yürütmeden oluşan envanter kullanıldı. 14 eksik ve 49 kısmi kayıtta seçili P0, desteklenen kural, değişiklik etkisi, kanıt durumu ve yerel risk sırası dikkate alındı. Bağlantısız 55 test yeni açık sayılmadı. Model izinli sentetik veriyi seçer. Beklentiyi 067-E.1 yerel kuralları belirler.

İlk istek HTTP hatası verdi, 1812 ms. Durum kodu ve token sayısı bilinmiyor. Kullanıcı onaylı ikinci istek 844 ms ve 524 token kullandı. Otomatik tekrar kapalıydı. DR-01, NFR-02 ve NFR-07 kabul edildi. NFR-01 ile BR-01 için kural kimliği uyuşmadı. İki ret ve bunlara bağlı iki eksik kayıt ayrı gösterildi.

İlk HTTP durum kodu bilinmiyor. İlk iki denemenin kayıtları reports/067-E-attempt1.json ve reports/067-E-attempt2.json içinde korundu. İki ret de rule_override kaynaklıydı. Hatalı değerler saklanmadı.

Üçüncü ve son çağrı yalnız S2 (NFR-01, süresi dolmuş JWT) ve S4 (BR-01, pasif şirket) için yapıldı. Şema her kimliğe kendi kuralını zorunlu kıldı. Yerel 067-E.1 kuralları değişmedi. Tekrar yok. Son çağrı 609 ms ve 470 token kullandı. Üç çağrının bilinen tüketimi 994 token, kesin toplam bilinmiyor.

reports/scenarios.json içindeki beş benzersiz kayıt yeniden doğrulandı. S1, S3 ve S5 önceki kayıtlarla aynı. reports/rejected.json son çağrıda ret olmadığını gösteriyor. 16 Python testi geçti. PASS yalnız senaryo üretimini kapsar. Uygulama testi NOT_RUN.
