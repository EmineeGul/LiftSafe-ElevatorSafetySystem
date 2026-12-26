# PDD-047-H · PARTIAL

26.12.2026 · [Özgün prompt](../prompts/047-H-dogrulama.md) · [Chrome 1440 px](047-H-masaustu.jpg) · [Chrome 390 px](047-H-mobil.jpg)

- PASS · PostgreSQL 17 üzerinde önce izole V16 → V19, ardından liftsafe_db V16 → V19. Flyway 19 migration doğruladı. Geliştirme DB geçmişinde 17–19 başarılı. Deneme kayıtları izole DB ile sınırlı kaldı.
- PASS · BakimPlanlamaServisiTest ve DosyaBicimiTest toplam 32/32. DenetimPlanlamaController ortak hata yönetimi kapsamına eklendi. Önceden 500 dönen iş kuralları düzeltme sonrasında API üzerinden yeniden doğrulandı.
- PASS · Oturumsuz 401, teknisyen 403. Diğer şirketin asansörü, teknisyeni ve şablonu seçilemedi. Yabancı detay ve belge doğrulama 404. Eksik zorunlu kategori ve boş başlık 400. Aynı anda iki kayıt 201 ve 409. Ayrı asansörde aynı personel 409.
- PASS · PDF, JPG, JPEG ve PNG kabul edildi. İmza, uzantı, MIME, adet, tekil ve toplam boyut ihlalleri reddedildi. Chrome ön izleme, kaldırma ve bırakma geçti.
- PASS · Asansör arama, geçmiş, kritik bulgu, şablon, zorunlu seçim, süre, görev uyarısı ve özet kontrol edildi. Arıza ve bakım ilişkileri boş listelerle kontrol edildi. Chrome’da 409 sonrası belge ve metin korundu. Yeni tarihle 201 alındı, DNT-3 listede görüldü. SQL ile talimat, önlem, açıklama ve PNG doğrulandı.
- PARTIAL · Masaüstü 70/30, mobil tek sütun ve sayfa genişlikleri doğrulandı. Stitch referans eki erişilebilir olmadığından birebir görsel karşılaştırma yapılamadı.

Başlangıçta ve sonunda 8085 ve 5175 boştu. Doğrudan Java ve Node çalıştırıldı. İlk üst süreç 49308, Java 51340 ve Vite 50620. İkinci üst süreç 41676, Java 66484 ve Vite 59780. Tümü kapandı. Başlangıç zamanı, komut ve süreç ağacı kontrol edildi. Sahipliği doğrulanan eski Vite kilitleri kaldırıldı. İzole PostgreSQL kapatıldı. Mevcut PostgreSQL 9000 çalışıyor.
