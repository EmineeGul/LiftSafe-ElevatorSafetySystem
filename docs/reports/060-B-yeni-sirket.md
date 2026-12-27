# PDD-060-B · Yeni Şirket Oluştur

2026-12-27 · [Özgün prompt](../prompts/060-B-yeni-sirket.md)

SUPER_ADMIN korumalı POST /api/super-admin/sirketler/yeni/onizleme alan hatalarını, sabit rolü ve benzersiz e-posta adayını döndürür. Vergi/T.C. numarası 10 veya 11 rakam ve kayıtlı değer kontrolünden geçer. MERSİS mükerrerlik kontrolü V28 gerektirir.

LS-<id> kodu, profil, BCrypt özeti, zorunlu parola değişimi, SIRKET_ADMIN ataması, hesap hareketi ve oluşturma geçmişi tek transaction içinde tasarlandı. Kayıt API’si açılmadı. V28 hazırlandı ve uygulanmadı.

mvn.cmd compile bir kez başarılı. Test ve sunucu çalıştırılmadı. Transaction davranışı çalışma zamanında doğrulanmadı.
