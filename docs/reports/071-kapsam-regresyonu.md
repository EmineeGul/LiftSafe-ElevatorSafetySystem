# PDD-071 · Kapsam regresyonu · 30.12.2026

[Prompt](../prompts/071-kapsam-regresyonu.md) · [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-071) · [Eşikler](../../ai-agent/coverage.toml)

Jenkinsfile son SUCCESS kaydına kadar değişiklik yollarını toplar. coverage_diff.py aynı iş ve build numarasına ait SQLite kaydını kullanır. Kaynak satır özetleri, JaCoCo sayaçları ve JUnit kimlikleri karşılaştırılır. Kritik bulgular Dashboard ve Quality Gate kararına katılır. Mevcut senaryolar, uygulama testleri ve güvenlik kontrolleri değişmedi.

Beş izole unittest geçti. Kontrollü örnekte satır ve dal kapsamı ayrı ayrı 50 puan düştü. Değişen tek çalıştırılabilir satır kapsanmadı. Gate engelledi. Silinen ve çalıştırılmayan iki testin yerine iki yeni test eklendiğinde toplam aynı kaldı, iki kayıp da bulundu. Tekrarlarda SQLite iki bulguyu korudu. Referans yokluğu, farklı iş, satır kayması, yeni dosya, eşikler ve eski build reddi doğrulandı. Node ile tam ve yalnız kapsam gösteriminde HTML kaçışı ve engel durumu kontrol edildi.

Sonuçlar kontrollü test verisine aittir. Gerçek Jenkins karşılaştırması ve uygulama kapsamı ölçümü yapılmadı. Git, Groq, Jenkins build ve deploy çalıştırılmadı.
