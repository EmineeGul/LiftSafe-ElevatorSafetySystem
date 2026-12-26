# PDD-049-B · Profil

[Özgün prompt](../prompts/049-B-profil.md) · 26.12.2026 · B tamamlandı

GET ve PUT /api/profil oturumdaki kullanıcı ve şirketle sınırlıdır. Ad, soyad, e-posta, telefon, unvan ve departman doğrulanır. Rol, yetki ve şirket güncelleme alanlarına dahil edilmedi. Kaydet oturum görünümünü yeniler.

POST ve DELETE /api/profil/fotograf anında uygulanır. Mevcut dosya denetimi kullanıldı. JPEG ve PNG için 2 MB sınırı seçildi. V20__profil.sql oluşturuldu, uygulanmadı. Kullanım için V20 gerekir.

Maven compile ve Vite build birer kez başarılı. Vite paket boyutu uyarısı verdi. Sunucu, test ve Git işlemi yapılmadı. Çalışma zamanı doğrulanmadı. C aşamasına geçilmedi.
