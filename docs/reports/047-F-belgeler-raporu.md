# PDD-047-F — Denetim belgeleri ve teknik talimatlar

[Özgün prompt](../prompts/047-F-belgeler.md) · 2026-12-26

Mevcut Belge ve DosyaBicimi kullanıldı. Seçilen veya bırakılan belgeler sunucuda doğrulanır, formda ön izlenir ve kaldırılır. Bakım planındaki 5 dosya ve toplam 10 MB sınırı kullanıldı. Uzantı, MIME, imza, şirket yöneticisi yetkisi ve aktif asansörün şirketi kod üzerinden kontrol edildi. Multipart plan kaydı belgeleri aynı işlemde saklar. V19 hazırlandı, uygulanmadı. Planlama düğmesi pasif kaldı.

Stitch yerleşimi korundu. Talimat, önlem ve açıklama alanları DTO adlarına bağlandı. Beş metin alanına 2000 karakter sınırı ve sayaç eklendi.

Frontend build tek denemede geçti. Maven compile tek denemede Spring Boot 3.5.16 üst POM çözümlemesinde durdu. Java derlemesi, çalışma zamanı ve görsel doğrulama yapılamadı. Sunucu, test ve Git işlemi yapılmadı. PDD-047 açık.
