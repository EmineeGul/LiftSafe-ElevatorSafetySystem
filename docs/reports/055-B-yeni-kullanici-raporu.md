# PDD-055-B — Kullanıcı oluşturma API’si

[Özgün istek](../prompts/055-B-yeni-kullanici.md) · 26.12.2026

POST `/api/sirket-admin/kullanicilar` isteği bilgiler, parola, parolaTekrari ve isteğe bağlı aktif, parolaDegistirilmeli alanlarını alır. Her iki bayrak varsayılan olarak açıktır. Yanıt 201 ile kullaniciNo (mevcut kimlik) ve eposta döndürür. Oturum şirketi ve aktif yönetici doğrulanır. BCrypt, V1 benzersiz indeksi ve ON CONFLICT ile sıralı ekler kullanılır. Rol atamaları, teknik bilgiler ve hesap hareketleri aynı işlemde yazılır.

Parola için 12 karakter alt sınırı ve 72 UTF-8 bayt üst sınırı seçildi. V23 hazırlandı, uygulanmadı. Oluşturma için gereklidir. LiftSafeIT.migrations halen V22 beklediğinden V23 ile uyumsuzdur. Tek Maven compile başarılı. Test ve sunucu çalıştırılmadı.
