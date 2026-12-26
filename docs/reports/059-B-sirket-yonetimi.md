# PDD-059-B · Şirket Yönetimi API

[Özgün prompt](../prompts/059-B-sirket-yonetimi.md) · 26.12.2026

GET /api/super-admin/sirketler için mevcut Spring Security rol kuralı ve servis düzeyinde SUPER_ADMIN kontrolü kullanıldı. Salt okunur sorgu şirket bazında gruplanır. Yanıtta vergi, iletişim ve kimlik doğrulama bilgileri yoktur. Şirket kodu LS- ve kalıcı şirket kimliğinden türetilir. Aktif yöneticilerin adları gösterilir. Teknik geliştirme şirketi, teknik işaretli şirketler, platform kullanıcıları ve arşivlenmiş asansörler sayılmaz. Diğer kullanıcılar ve asansörler aktiflikten bağımsız sayılır.

V26 isteğe bağlı profil tablosunu tanımlar. Uygulanmadı. V25 üzerinde paket, kota ve durum ayrıntısı olmadan okuma yolu bulunur. Ödeme altyapısı yoktur. İstanbul takvimine göre son altı ayda kaydolanların bugünkü durumları gösterilir.

mvn.cmd compile -B bir kez başarılı. SQL ve yetki davranışı çalışma zamanında doğrulanmadı.
