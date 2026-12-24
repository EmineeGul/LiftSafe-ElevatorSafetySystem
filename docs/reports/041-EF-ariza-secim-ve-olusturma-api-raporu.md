# PDD-041-E/F – Seçim ve arıza oluşturma API’leri

[Prompt](../prompts/041-EF-ariza-secim-ve-olusturma-api.md) · 2026-12-24 · PDD-041 açık

## E – Seçim ve müsaitlik

- GET /api/bakimlar/planlama/asansorler?arama= aktif asansörleri kod, ad, bina veya seri numarasına göre süzer. GET /api/bakimlar/planlama/personeller aktif teknisyenler için korundu.
- GET /api/arizalar/asansorler/{id}/ozet asansör bilgilerini, kayıtlı uygunluğu ve bildirim zamanına göre son üç arızayı döndürür.
- POST /api/arizalar/musaitlik-kontrolu personelId, planlananMudahaleZamani ve tahminiSureDakika alır. Aktif bakım ve arızaları, çakışmaları ve müsaitliği döndürür. Saatler UTC farkıyla gönderilir. Bitiş anı aralığa dahil değildir. Saatsiz eski bakımlar İstanbul saatine göre tüm günü kaplar. Plansız arızalar listelenir, süre varsayılmaz. Bakım planlama ve yeniden planlama da teknisyenin planlı arızalarını kontrol eder.

## F – Oluşturma

POST /api/arizalar için ArizaKaydi, ArizaKayitRepository, ArizaKayitServisi ve ArizaKayitController eklendi. Şirket yöneticisi, oturum şirketi, aktif asansör, varsa aktif teknisyen ve aynı asansöre ait bakım doğrulanır.

istekId (UUID), asansorId, baslik, aciklama, arizaTuru, oncelik, bildirimKaynagi ve tespitZamani zorunludur. Gelecek tespit zamanı reddedilir. Yüksek ve kritik öncelikte gerekçe gerekir. Açıklama 2000, ek teknik talimat 1000 karakterle sınırlıdır. Plan isteğe bağlıdır. Verilirse gelecek zaman ve pozitif dakika birlikte gerekir.

Aynı şirket, kullanıcı ve istekId için sunucu SHA-256 özetinin ilk 160 bitinden aynı ARZ numarasını üretir. PostgreSQL işlem kilidi ve V10 UNIQUE kısıtı kullanılır. Aynı anahtar tekrar gönderildiğinde içerik değişse bile mevcut kayıt döner. Yeni bildirimde yeni UUID gerekir. READ_COMMITTED işleminde asansör ve teknisyen satırları bakım planlamasıyla aynı sırada kilitlenir, çakışma yeniden kontrol edilir.

Başlangıç MUDAHALE_BEKLIYOR. JPA sunucu zamanını, V10 tetikleyicisi kullanıcı ve işlem zamanını kaydeder. Atama müdahaleyi başlatmaz. Bakım ve resmi uygunluk değişmez. Hedef veya tekrar politikası eklenmedi.

## Doğrulama

mvn.cmd -o compile başarılı. 91 kaynak derlendi. Test, canlı API, SQL ve eş zamanlılık denemesi yapılmadı. Sunucu başlatılmadı. 8085 ve 5175 boş. Migration, frontend ve dosya yükleme değişikliği yok.
