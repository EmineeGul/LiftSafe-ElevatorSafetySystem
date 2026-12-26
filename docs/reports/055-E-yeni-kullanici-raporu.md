# PDD-055-E — Kayıt ve ilk giriş

[Özgün istek](../prompts/055-E-yeni-kullanici.md) · 26.12.2026

Gönderim kilidi ve şirket, yönetici, istek kimliği birleşimi aynı formun tekrar kaydını engeller. E-posta çakışmalarında numaralı ek korunur. Bildirimler ve açıklamalar kullanıcıyla kaydedilir. Başarıda liste son adresi gösterir. Kayıt hatalarında oturum açıkken form korunur.

Geçici parola değişimi gerekiyorsa giriş servisi JWT vermeden 409 döndürür. Mevcut parola tekrar doğrulanır ve yeni parola BCrypt ile yazılır. Pasif hesap kontrolü korunur.

LiftSafeIT içinde Flyway doğrulaması ve bekleyen migration kontrolü korundu. V22, V23 ve V24 varlığı ve son sürüm V24 beklenir. İlk giriş ve tekrar kayıt senaryoları eklendi. Birim testi verileri yeni fotoğraf sınırına ve normal giriş durumuna uyarlandı.

D/E ortak doğrulamasında Maven compile bir kez başarılı döndü, sınıfları güncel buldu. Tek frontend build başarılı, 551,12 kB paket uyarısı var. Test ve sunucu çalıştırılmadı. Migration uygulanmadı.
