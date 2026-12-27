# PDD-060-G · PARTIAL · 2026-12-27

[Ortak kurtarma promptu](../prompts/060-F-yeni-sirket.md) · [API](060-F-yeni-sirket.md)

Chrome’da 1360 ve 390 pikselde yatay taşma görülmedi. İzole PostgreSQL ile mobil genişlikte form LS-2 kaydını oluşturdu. Chrome içinden API çağrılarında ilk giriş 409, parola değişimi ve yeniden giriş 200, kendi kullanıcı detayı 200, diğer şirket kullanıcısı 404 döndü. Stitch referansı bulunmadığından görsel karşılaştırma açık.

458 birim ve 58 entegrasyon geçti. Hata ve atlama yok. 10 Selenium sonucu eski çalışmadan. Dashboard kaynak dosyası olmayan eski Pdd044MigrationTest XML’ini saymıyor. Yeni birim testi geçerli PDF için belge ve logo kurallarını ayırıyor.

Önceki entegrasyon komutunda JaCoCo ajanı yoktu. Birim oturumunda satır kapsamı %54,33 iken integration.ps1 -Coverage ile aynı exec dosyasına ikinci oturum eklenince %75,48 oldu. Dal kapsamı %49,78’den %62,47’ye çıktı. Birleşik HTML/XML ve Quality Dashboard backend/target/site altında üretildi.

Spring Boot 51028 ve Vite 74616 normal kapandı. Alt süreç, Vite kilidi ve 8085/5175 dinleyicisi kalmadı. Geçici veritabanları temizlendi. Git yasağı nedeniyle yerel dosya ve raporlar incelendi.
