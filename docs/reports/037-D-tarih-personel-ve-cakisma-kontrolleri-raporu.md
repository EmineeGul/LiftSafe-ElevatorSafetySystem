# PDD-037-D – Tarih, Personel ve Çakışma Kontrolleri

[Özgün prompt](../prompts/037-D-tarih-personel-ve-cakisma-kontrolleri.md) · 22.12.2026 · PDD-037 açık

Düzenleme ekranı kayıtlı değerlerle açılır. Aynı şirketin aktif ve yetkili teknisyenleri listelenir. Süre otomatik hesaplanır. Sağ panel seçilen aralığın müsaitliğini ve diğer görevleri gösterir.

Mevcut PUT isteğine isteğe bağlı tarih, baslangic, bitis, personel (kimlik) ve gerekce alanları eklendi. Plan değişirse 1–500 karakterlik gerekçe zorunludur. Servis aynı işlemde asansör ve teknisyen kilitlerini alır, geçmiş zamanı, saat sırasını ve çakışmaları denetler. Önizleme ve güncelleme düzenlenen kaydı dışlar. Eski ve yeni değerlerle gerekçe işlem geçmişine yazılır.

Yetki, şirket, durum ve sürüm kontrolleri korundu. Asansörün son gerçekleşen bakım tarihi ve kullanım uygunluğu değişmez. Migration eklenmedi. Kaydetme bağlantısı G aşamasına bırakıldı.

Maven compile ve frontend build başarılı. Testler çalıştırılmadı. Sunucu başlatılmadı. Canlı API, veritabanı ve eşzamanlılık davranışı çalışma zamanında doğrulanmadı.
