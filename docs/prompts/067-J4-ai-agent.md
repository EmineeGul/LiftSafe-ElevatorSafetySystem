PDD-067-J4: Jenkins #59 Groq HTTP 400 hatasını izole olarak çöz.

- Jenkins ve başarılı yerel Groq isteklerini karşılaştır.
- Model, JSON Schema, response_format, token limitleri ve istek parametrelerini kontrol et.
- Önce statik inceleme yap; ardından maksimum 2 gerçek Groq çağrısıyla kesin ret nedenini belirle ve düzeltmeyi doğrula.
- API anahtarını ve hassas verileri loglama.
- Dinamik senaryo üretimini, JSON doğrulamasını ve güvenli hata raporlamasını koru.
- SQLite erişimini ve Quality Gate davranışını kontrol et.
- PDD-J4 raporu ve izlenebilirlik kayıtlarını güncelle.

Tüm testleri yeniden çalıştırma. Jenkins build, Git, deploy veya yeni uygulama testi yapma. Ana uygulamayı değiştirme. Minimum token kullan. Kesin kök neden, düzeltme ve READY/BLOCKED durumunu kısa raporla.
