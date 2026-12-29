# PDD-068-G · Kritik hesap yönetimi

[Özgün prompt](../prompts/068-G-platform-kritik.md) · 2026-12-29

KritikIslem → POST /{id}/islem → PlatformHesapYonetimi. Hesap durumu, giriş kilidi, geçici BCrypt parola ve oturum iptali bağlandı. Rol, parola ve durum değişiklikleri oturum sürümünü artırır. İlk girişte parola değişimi zorunludur.

Kendi hesabında kritik işlem kapalıdır. Diğer platform hesaplarını yalnızca izin listesindeki doğrulanmış yönetici yönetebilir. Son şirket yöneticisi ve açık görev denetimleri kilit altında yapılır. V44, KUL kayıtlarını V42 mühürlü merkezi görünüme ekler. Gerekçe hazır seçeneklerden alınır. Kimlik bilgileri ve parolalar eski/yeni değerlerde tutulmaz.

V43 korunarak V44 hazırlandı. LiftSafeIT içindeki mevcut sürüm beklentisi 44 oldu. Maven compile ve Vite build geçti. Vite paket boyutu uyarısı verdi. Migration uygulanmadı, çalışma zamanı ve test doğrulaması yapılmadı.
