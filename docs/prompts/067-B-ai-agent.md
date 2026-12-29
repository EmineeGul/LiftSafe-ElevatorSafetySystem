PDD-067-B: Bağımsız AI Agent temel altyapısını geliştir.

- Proje kökünde ai-agent/ dizinini oluştur. Sade Python mimarisi kullan, yalnızca gerekli dosyaları oluştur.
- Ortak LLM sağlayıcı arayüzü ve Groq adaptörünü geliştir. Gemini/Ollama sonradan eklenebilir olsun.
- openai/gpt-oss-20b modelini varsayılan kullan. GROQ_API_KEY ortam değişkeninden alınsın; anahtar log, rapor ve Git'e yazılmasın.
- Strict JSON Schema desteğini uygula. additionalProperties:false ve zorunlu alan doğrulaması kullan.
- Çalıştırma başına maksimum 3 API çağrısı, çağrı başına 2.500 toplam token bütçesi, 30 saniye timeout ve bütçe dahilinde maksimum 1 retry uygula.
- Kota aşımı, bağlantı hatası, geçersiz JSON ve eksik yapılandırmayı BLOCKED olarak yönet.
- API çağrı sayısı, token tüketimi ve süre ölçümlerini kaydet.
- requirements.txt, .gitignore, güvenli örnek yapılandırma ve kısa Türkçe README oluştur.
- İzole Python venv kullan. Minimum bağımlılık ekle.
- Adaptör için gerekli küçük testleri yaz. Tek bir gerçek Groq çağrısıyla strict JSON Schema desteğini doğrula.
- PDD-067-A/B prompt, rapor, indeks ve izlenebilirlik kayıtlarını güncelle.

Mevcut backend, frontend, Java testleri, JaCoCo ve Jenkinsfile'a dokunma. Gerçek uygulama testlerine henüz başlama. Sunucu, Jenkins, deploy ve Git işlemi yapma. Ücretli servise geçme. Minimum token kullan, kısa sonuç raporu ver.
