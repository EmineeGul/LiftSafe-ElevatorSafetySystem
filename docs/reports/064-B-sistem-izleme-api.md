# PDD-064-B — Sistem İzleme API

[Özgün ortak prompt](../prompts/064-B-sistem-izleme-api.md) · 2026-12-28

GET /api/super-admin/sistem-izleme mevcut SUPER_ADMIN kuralını kullanır. Ortam yalnızca mevcut, dakika seçenekleri 15, 60, 1440 ve 10080. Ham Actuator web ve JMX erişimi kapatıldı. Spring Boot hazır olma durumu ve PostgreSQL bağlantısı genel sağlığı belirler.

Micrometer HTTP gözlemlerinden modül, durum kodu ve süre toplandı. İzleme trafiği hariçtir. Yüzdelikler logaritmik histogramdan yaklaşık hesaplanır. Sistem, JVM, OSHI ağ ve havuz ölçümleri yaklaşık 30 saniyede bir alınır. Ağ hızı iki örnek gerektirir. Geçmiş her uygulama örneğinin belleğinde en çok 7 gün ve 20.160 örnektir. Yeniden başlatma geçmişi siler. V38 gerekmedi.

mvn.cmd compile bir kez başarılı. Test, sunucu ve migration çalıştırılmadı. Çalışma zamanı doğrulaması bekliyor.
