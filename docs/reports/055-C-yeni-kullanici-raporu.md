# PDD-055-C — Yeni kullanıcı form entegrasyonu

[Özgün istek](../prompts/055-C-yeni-kullanici.md) · 26.12.2026

YeniKullaniciSayfasi → KullaniciYonetimiServisi → GET /api/sirket-admin/kullanicilar/yeni ile roller, yetki matrisi, departman, unvan ve uzmanlıklar alınır. POST /api/sirket-admin/kullanicilar/onizleme adresi, departmanı ve teknisyen bilgilerini doğrular. Ön izleme e-posta ayırmaz. Parola ve dosya iletmez. Nihai kayıt kapalıdır.

Tek frontend build başarılı. Vite 546,17 kB paket uyarısı verdi. Test ve sunucu çalıştırılmadı.
