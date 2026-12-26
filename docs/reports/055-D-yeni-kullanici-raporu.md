# PDD-055-D — Fotoğraf ve teknik yeterlilik belgeleri

[Özgün istek](../prompts/055-D-yeni-kullanici.md) · 26.12.2026

Profil fotoğrafı JPG/JPEG/PNG ve en fazla 5 MB. Teknik belgeler için PDF veya aynı görsel biçimleri, dosya başına 5 MB ve en fazla beş dosya seçildi. Tür ve isteğe bağlı geçerlilik tarihi dosya sırasıyla eşlenir.

YeterlilikBelgeleri ve YeniKullaniciSayfasi → multipart POST /api/sirket-admin/kullanicilar → KullaniciEklemeServisi → ArizaDosyaServisi.oku → KullaniciYonetimiRepository. Uzantı, MIME, imza, içerik, rol ve oturum şirketi kontrol edilir. Dosyalar kayıtla aynı işlemde yazılır.

[V24](../../backend/src/main/resources/db/migration/V24__kullanici_kayit_ve_belgeler.sql) fotoğraf sınırını, belge tablosunu ve tekrar gönderim anahtarını tanımlar.

D/E ortak doğrulamasında Maven compile bir kez başarılı döndü, sınıfları güncel buldu. Tek frontend build başarılı, 551,12 kB paket uyarısı var. Test ve sunucu çalıştırılmadı. Migration uygulanmadı.
