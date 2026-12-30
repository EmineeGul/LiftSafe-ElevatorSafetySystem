# PDD-074 · Dağıtım BLOCKED · 30.12.2026

[Prompt](../prompts/074-guvenli-dagitim.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-074) · [Hedef sözleşmesi](../../ai-agent/README.md#pdd-074)

Projede onaylı yayın adresi, çalışan sürüm yöneticisi veya dağıtım denetleyicisi bulunamadı. Jenkins yapılandırması ve uzak servisler sorgulanmadı. Bu nedenle dağıtım BLOCKED. Canlı sürüm, süre, sağlık, SHA ve geri dönüş için ölçüm yok.

Jenkinsfile içinde Quality Gate sonrasında Deploy aşaması eklendi. Aynı build ve SHA için PASS olmadan sürüm hazırlanmaz. İstemci JAR ve Vite çıktısını tek pakette toplar. Gerçek geçiş, önceki sürümün tutulması, DB ön kontrolleri ve bağlantı kesildiğinde otomatik geri dönüş için hedef tarafında sözleşmeyi uygulayan servis gereklidir. Bu servis kurulmadı. Bekleyen migration otomatik uygulanmaz.

Sekiz çevrimdışı test geçti. Hedef yokluğu, geçersiz Gate ve build, yerel API adresi ve güvensiz adresler, bekleyen ve açık bırakılan migration, SHA farkı, doğrulanmış ve doğrulanamayan geri dönüş dalları sınandı. HTTP yanıtları test çiftlerinden geldi. Geçici Vite üretim derlemesinde aynı kökenden API erişimi doğrulandı. PowerShell giriş betiği sözdizimi kontrolünden geçti.

Jenkins build, Git, gerçek deploy ve DB değişikliği yapılmadı. 665 uygulama testi ve 10 ajan şablonu değiştirilmedi. Uygulama testleri yeniden çalıştırılmadı.
