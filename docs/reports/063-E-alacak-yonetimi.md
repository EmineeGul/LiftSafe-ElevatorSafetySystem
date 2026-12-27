# [PDD-063-E](../prompts/063-E-alacak-yonetimi.md) · Alacak yönetimi ve ödeme inceleme

Gecikmiş bakiye, 1–30, 31–60, 61–90 ve 91+ gün yaşlandırması ve dönem sonundan itibaren 7/15/30 günlük açık vadeler bağlandı. Gecikme takvim günüyle, tutarlar BigDecimal ile hesaplanır.

Bekleyen ödemeler kayıt limitinden düşer. Yalnızca doğrulama borcu azaltır. Dekont ekleme ve indirerek inceleme, gerekçeli doğrulama ve ret ayrıdır. Başarısız kayıtlar salt okunur. Hatırlatma ve sağlayıcı bağlantısı yok. İade ve kapsamlı raporlama F/G aşamasına bırakıldı.

D/E ortak doğrulamasında backend compile ve frontend build birer kez başarılı oldu. Vite 500 kB üzeri paket uyarısı verdi. V36 uygulanmadı. Test, sunucu ve görsel doğrulama yapılmadı.
