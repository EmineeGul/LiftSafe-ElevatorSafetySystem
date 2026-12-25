# PDD-047-C — Asansör seçimi

[Özgün prompt](../prompts/047-C-asansor-secimi.md) · 2026-12-25

AsansorSecimi mevcut bakım API’sinden alınan aktif asansörleri yerelde filtreler. AsansorOzeti fotoğraf ve kimlik bilgilerini gösterir. %70/%30 yerleşim korundu.

GET /api/denetimler/planlama/asansorler/{id}?tur= şirket yöneticisinin şirketi ve seçilen aktif asansörle sınırlıdır. Güvenlik bilgileri, gerçekleşme tarihine göre son tamamlanan denetim ve iptal edilmemiş denetimlerin açık bulguları okunur.

Tür serbest metindir. Adında arıza veya bakım geçen türler için ilgili iptal edilmemiş kayıtlar sunulur. Asansör veya tür değişince ilişkili seçimler temizlenir.

Backend compile ve frontend build birer kez geçti. Migration uygulanmadı. Sunucu, test ve görsel doğrulama çalıştırılmadı.

PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK
