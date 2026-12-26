# PDD-059-E · Şirket durumu ve denetim geçmişi

[Özgün prompt](../prompts/059-E-sirket-yonetimi.md) · 26.12.2026

SUPER_ADMIN için PATCH /api/super-admin/sirketler/LS-{id}/durum eklendi. Sunucu onay, gerekçe, önceki durum ve sürümü kontrol eder. Şirket ve profil satırları kilitlenir. Kendi şirketi ve teknik kayıtlar değiştirilemez. Pasif şirket yalnız aktifleştirilebilir. Erişim kapatıldığında mevcut oturum sürümleri geçersizleştirilir. Abonelik ve ödeme değişmez.

Açık kritik arıza, bildirilen güvenlik riski, açık kritik arıza veya denetim bulgusu ve devam eden ya da planlı kritik bakım için erişimi kapatan işlem engellenir. Geçmiş kayıtlar silinmez. Durum değişikliği ve eski/yeni değer, gerekçe, tarih, işlem sahibi kaydı aynı işlemde yazılır.

V27 hazırlandı ve uygulanmadı. V26 ve V27 mevcut olmadan durum değişikliği kapalıdır. D/E kapsamında backend compile ve frontend build birer kez başarılı. Test, sunucu ve F aşaması çalıştırılmadı.
