# PDD-061-B · Şirket detayı API

2026-12-27 · [Özgün prompt](../prompts/061-B-sirket-detayi.md) · [Analitik](061-C-sirket-analizi.md)

PlatformSirketController ve PlatformSirketServisi üzerinden GET /api/super-admin/sirketler/{id}/detay eklendi. Sayısal şirket ID’si kullanılır. Güvenlik filtresi ve servis SUPER_ADMIN gerektirir. Yanıt önbelleğe alınmaz. Teknik ve geliştirme şirketleri listeyle aynı kurallarla dışlanır. Teknik karar yazma işlemi yoktur.

SirketDetaySorgusu seçilen şirketin profil, iletişim, faaliyet, abonelik, ödeme ve analiz verilerini tek SQL ifadesinde toplar. Listeyle ortak üyelik ve envanter kapsamı kullanılır. Detay açıkken genel liste isteği durur. V29 yeterli. Oluşturan kişi kayıt auditinden, son durum değişikliği durum auditinden gelir. Şemada genel profil güncelleme tarihi yoktur.

Backend derlemesi bir kez başarılı oldu. SQL ve yetkilendirme çalışma zamanında sınanmadı. Test, migration, sunucu ve Git işlemi yapılmadı.
