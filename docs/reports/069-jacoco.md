# PDD-069 · 30.12.2026

[Prompt](../prompts/069-jacoco.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-069)

Jenkins checkout öncesi ve sonrası çıktı dizinlerini temizler. Paketlemede derlenen sınıfları üç Surefire çağrısı paylaşır. GirisE2E.java içindeki E2EDestek, Spring Boot’u Surefire JVM’inde başlatır. E2E profili sadece test kaynaklarını derler. Üç ayrı exec dosyası E2E sonrasında birleştirilir. AI Agent öncesinde HTML, XML, oturumlar ve exec dosyaları kontrol edilir. Dashboard XML’de tanınan grupları gösterir. Test kaynakları ve ajan mimarisi korunmuştur.

Çevrimdışı geçici Java örneğinde üç JaCoCo oturumu, birleşik HTML/XML ve Dashboard üretimi doğrulandı. Uygulama testleri, Jenkins ve deploy çalıştırılmadı. LiftSafe kapsamı ölçülmedi.
