# PDD-073 · Test hatası analizi · 30.12.2026

[Prompt](../prompts/073-hata-analizi.md) · [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-073) · [Çalışma koşulları](../../ai-agent/README.md#pdd-073)

Jenkins erken test hatalarında da değişiklik yollarını ve son SUCCESS numarasını kullanır. Yerel analiz XML, istisna zinciri, ilişkili günlükler, kaynak özetleri ve Selenium görüntü sinyalini birleştirir. SQLite açık, bilinen, çözülmüş ve yeniden açılmış hataları izler. Başarısız veya kararsız test Gate geçişini engeller.

14 hedefli Python testi geçti. Kontrollü XML örnekleri beş sınıfı, referans yokluğunu, tekrarlı kayıtları, uygulama değişikliğinde ret kararını ve onarımın sonucu değiştirmemesini kapsadı. Deneme sırasında bulunan SQLite parametre sayısı ve Windows dosya kilidi sorunları düzeltildi.

Geçici DosyaBicimiTest kopyasında 300 karakterlik girdi 30 karaktere indirildi. Kısıtlı JDK 17 sürecinde özgün hata tekrarlandı. Başarılı referans girdisine dönüş dört assertion ile geçti. Kesme sınırı 255 yerine 355 yapılan uygulama kopyasında test assertion hatası verdi. İnceleme kararı REVIEW_ONLY, Gate BLOCKED kaldı. İki yapay PNG ile tek renk ve farklı piksel ayrımı, Node ile hata paneli doğrulandı.

Canlı Groq yerine kontrollü sağlayıcı yanıtı kullanıldı. Gerçek tarayıcı, Git, Jenkins build ve deploy çalıştırılmadı. Uygulama ve mevcut test kaynakları değiştirilmedi. 665 uygulama testi yeniden çalıştırılmadı.
