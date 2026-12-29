# PDD-067-C · Gereksinimler ve envanter

PDD-067-C/D: AI Agent gereksinim okuyucu, test envanteri ve eksik senaryo analiz modüllerini geliştir.

- Vizyon ve Kapsam Belgesi, PDD izlenebilirlik kayıtları ve mevcut JUnit/Selenium raporlarından gereksinim ve test envanteri oluştur.
- 487 birim, 118 entegrasyon ve 20 Selenium testini mevcut raporlarla eşleştir. Sayıları sabit kodlama.
- Gereksinimlere benzersiz kimlik, modül, öncelik, beklenen davranış ve deterministik doğrulama kuralı tanımla.
- Gereksinim-test eşleştirmesiyle eksik, kısmi ve doğrulanmış senaryoları belirle. JaCoCo kapsamını fonksiyonel doğrulama kanıtı sayma.
- Güvenlik, şirket izolasyonu, yetkilendirme, bakım, arıza ve denetim senaryolarına öncelik ver.
- Git değişikliklerini dikkate alan risk odaklı senaryo seçimi geliştir. Bilinen kritik regresyonları kapsam dışında bırakma.
- Groq'a yalnızca gerekli, anonimleştirilmiş gereksinim özetlerini gönderecek yapıyı hazırla. Tüm repoyu veya hassas verileri gönderme.
- Gereksinim, envanter ve eksik senaryo sonuçlarını JSON olarak üret.
- Gerekli küçük Python testlerini yaz ve çalıştır. Mevcut Groq adaptörünü tekrar kullan.
- PDD-C/D prompt, rapor, indeks ve izlenebilirlik kayıtlarını ayrı güncelle.

Bu aşamada gerçek LLM çağrısı, uygulama testi, sunucu, Jenkins, deploy ve Git işlemi yapma. Mevcut Java/React altyapısını değiştirme. Minimum token kullan, kısa rapor ver.
