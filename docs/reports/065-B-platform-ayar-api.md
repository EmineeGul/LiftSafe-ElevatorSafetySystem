# PDD-065-B · Platform ayarları API · PARTIAL

2026-12-28 · [Özgün ortak prompt](../prompts/065-B-platform-ayar-api.md)

V38__platform_ayarlari.sql tek platform kaydı, tip ve aralık kısıtları, sürüm, denetim geçmişi ve hesap bazlı deneme sayaçlarını tanımlar. Migration uygulanmadı.

SUPER_ADMIN için /api/super-admin/sistem-ayarlari altında GET, POST /dogrula ve PUT eklendi. Sürüm uyuşmazlığı 409 döndürür. Ayar ve eski/yeni değer farkı aynı işlemde kaydedilir. Her güncellemede yönetici parolası yeniden doğrulanır. Beş başarısız doğrulamada ayar onayı 15 dakika kilitlenir. Yönetici numarası, tarih ve listeden seçilen gerekçe saklanır. Parola denetim kaydına girmez.

Tek backend compile, YeniSirketServisi içinde aynı adlı şirket ve platform ayarı değişkenleri nedeniyle başarısız oldu. Platform değişkeni yeniden adlandırıldı. Tek derleme sınırı nedeniyle düzeltme doğrulanmadı. Test ve sunucu çalıştırılmadı.
