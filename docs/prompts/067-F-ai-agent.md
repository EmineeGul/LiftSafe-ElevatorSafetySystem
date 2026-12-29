PDD-067-F: AI Agent kontrollü gerçek test çalıştırıcısını geliştir ve doğrula.

- Mevcut scenarios.json içindeki 5 geçerli AI senaryosunu kullan. Yeni Groq çağrısı yapma.
- integration.ps1 izolasyon altyapısını tekrar kullanarak geçici PostgreSQL ve Spring Boot test ortamı oluştur.
- Sentetik iki şirket, gerekli kullanıcı rolleri ve test kayıtlarını hazırla. Gerçek veritabanına dokunma.
- İzin listeli HTTP işlemleri, JWT oturum yönetimi, güvenli veri şablonları ve deterministik doğrulama fonksiyonları geliştir.
- LLM tarafından üretilen serbest kod, SQL, shell komutu veya URL çalıştırma.
- Beklenen sonuçları mevcut gereksinim kurallarından al. Gerçek HTTP yanıtlarını ve gerektiğinde veri durumunu doğrula.
- Her senaryo için beklenen/gerçek sonuç, süre, kanıt ve PASS/FAIL/BLOCKED kaydet.
- Desteklenmeyen işlemleri veya eksik ön koşulları BLOCKED olarak raporla. Sahte PASS üretme.
- HTTP timeout 5 saniye, agent toplam çalışma hedefi 2–4 dakika olsun.
- Beş senaryoyu gerçek izole uygulamada çalıştır. Tespit edilen uygulama hatalarını kendiliğinden düzeltme.
- Çalıştırıcının gerekli Python testlerini ekle ve çalıştır.
- Sonuçları execution-results.json dosyasına kaydet.
- PDD-F prompt, rapor, indeks ve izlenebilirlik kayıtlarını güncelle.
- İşlem sonunda yalnızca oluşturduğun süreçleri kapat, geçici veritabanını temizle ve portları kontrol et.

Mevcut Java/React uygulamasını, gerçek verileri ve 625 testin raporlarını koru. Jenkins, deploy ve Git işlemi yapma. Minimum token kullan, kısa teknik rapor ver.
