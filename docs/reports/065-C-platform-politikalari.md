# PDD-065-C · İlk dört kategori · PARTIAL

2026-12-28 · [Özgün ortak prompt](../prompts/065-C-platform-politikalari.md) · [API raporu](065-B-platform-ayar-api.md)

Platform adı ayarlar sayfasının tarayıcı başlığında kullanılır. Zaman dilimi ve tarih/saat tercihleri yeni kullanıcılar için varsayılandır. Yeni şirket durumu ve şirket başına kullanıcı/asansör kayıt sınırları şirket paketlerinden ayrıdır. Sıfır ek sınır koymaz.

Parola alt sınırı 12–20 karakterdir. JWT süresi yeni girişlerde ortam değerini veya 5–120 dakika seçimini kullanır. Hesap kilidi başlangıçta kapalıdır. Etkinleştirmek için 3–10 deneme ve 1–60 dakika gerekir. Yeni kullanıcıda ilk parola değişimi zorunlu tutulabilir. Rol ön seçimi teknisyen veya denetçi ile sınırlıdır. Tek rol kuralı yeni kayıtlara uygulanır.

Sağ özet, doğrulama, yeniden kimlik doğrulama, kayıt ve son 30 değişiklik API’ye bağlandı. Korunan kurallar, 2FA, oturum yönetimi, özel roller ve desteklenmeyen alanlar pasiftir.

Frontend build tek çalıştırmada başarılı oldu. Vite 500 kB uyarısı verdi. Backend derleme düzeltmesi doğrulanmadı. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapılmadı.
