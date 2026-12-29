PDD-067-A: LiftSafe AI Agent Test Otomasyonu için hedefli altyapı analizi yap.



Proje: C:\YDG\LiftSafe



Mevcut: 487 birim, 118 entegrasyon, 20 Selenium, toplam 625 test. JaCoCo satır %82,37, dal %63,69.



Groq sağlayıcısı seçildi. GROQ_API_KEY Windows kullanıcı ortam değişkenine tanımlandı. openai/gpt-oss-20b API erişimi ve JSON yanıt üretimi PASS. İlk çağrı 164 token tüketti. API anahtarını okuma, yazdırma veya raporlama.

- AGENTS.md varsa, Jenkinsfile, pom.xml, E2E altyapısı, quality.py, Vizyon ve Kapsam Belgesi ve PDD indeksini hedefli incele.
- Jenkins aşamalarını, süre darboğazlarını, gerçek deploy varlığını ve entegrasyon noktalarını belirle.
- Groq modelinin güncel ücretsiz kota ve katı JSON şema desteğini resmi kaynaklardan doğrula.
- Bağımsız ai-agent/ dizininde sade Python mimarisi planla.
- Değiştirilebilir LLM adaptörü, gereksinim analizi, test envanteri, eksik senaryo tespiti, dinamik JSON üretimi ve kontrollü gerçek test çalıştırıcısı tasarla.
- PASS/FAIL deterministik olsun. Rastgele LLM kodu veya komutu çalıştırılmasın.
- SQLite kalıcı hata hafızası, mükerrer hata tespiti ve yeniden oluşan hata kontrolünü planla.
- İzole PostgreSQL, güvenli test verileri, toplu API çağrıları, kota, timeout ve token sınırlarını planla.
- Ayrı HTML/JSON raporu, Quality Dashboard bağlantısı ve Jenkins artifact entegrasyonunu planla.
- AI Agent E2E sonrasında ve deploy öncesinde çalışsın. FAIL/BLOCKED deploy'u engellesin.
- PDD-067-B–I aşamalarını, dosya yapısını, kabul kriterlerini ve tahmini süreleri belirle.

Şimdilik yalnızca analiz yap. Kod yazma, dosya değiştirme, paket yükleme, API çağrısı, test, sunucu, Jenkins ve Git işlemi yapma. Mevcut sistemi koru. Minimum token kullan, kısa teknik rapor ver ve onay bekle.
