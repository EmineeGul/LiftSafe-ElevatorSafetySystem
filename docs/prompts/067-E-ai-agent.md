PDD-067-E: Groq ile dinamik test senaryosu üretim modülünü geliştir.

- Mevcut 331 gereksinim, 625 test envanteri ve eksik/kısmi senaryo analizini kullan.
- 14 eksik ve 49 kısmi gereksinim arasından risk odaklı seçim yap. Bağlantısı bulunmayan 55 testi otomatik olarak eksik kabul etme.
- Groq GPT-OSS 20B ile toplu dinamik test senaryoları üret.
- İlk doğrulamada 5 yüksek öncelikli senaryo üret: güvenlik, şirket izolasyonu, yetkilendirme ve kritik iş kuralları.
- Strict JSON Schema ile senaryo kimliği, gereksinim kimliği, rol, ön koşul, izinli işlem, test verisi ve doğrulama kuralını tanımla.
- Beklenen sonuçları sürümlenmiş gereksinim kurallarından al. LLM'in beklenen sonucu değiştirmesine izin verme.
- Geçersiz, mükerrer, desteklenmeyen ve güvenli olmayan senaryoları reddet.
- Serbest URL, SQL, shell komutu veya LLM tarafından üretilen kod çalıştırma.
- Mevcut 3 çağrı, çağrı başına 2.500 token, timeout ve retry sınırlarını koru.
- Geçerli senaryoları scenarios.json dosyasına, reddedilenleri gerekçeleriyle ayrı rapora kaydet.
- Gerekli Python testlerini çalıştır. Bir gerçek toplu Groq çağrısıyla senaryo üretimini doğrula.
- PDD-E prompt, rapor, indeks ve izlenebilirliği güncelle.

Henüz üretilen senaryoları uygulamada çalıştırma. Senaryo üretim başarısını uygulama testi PASS olarak gösterme. Backend, frontend, Jenkins, deploy ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
