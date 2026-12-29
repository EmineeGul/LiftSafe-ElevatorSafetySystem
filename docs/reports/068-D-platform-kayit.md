# PDD-068-D · Kullanıcı oluşturma

[Özgün prompt](../prompts/068-D-platform-kayit.md) · 2026-12-29 · Derleme PASS

PlatformKullaniciFormu, /api/super-admin/kullanicilar altında GET /form, POST /onizleme ve multipart POST ile PlatformHesapServisi'ne bağlandı. Otomatik adres önerisi rezervasyon yapmaz. Kayıtta kimlik ve benzersiz adres sunucudan gelir. Şirketsiz platform hesabında adres kökü LiftSafe olarak seçildi.

Şirket satırı ve abonelik profili kilitlenir. Aktif veya deneme aboneliği ve kapasite kontrol edilir. Şirket kullanıcısı SUPER_ADMIN olamaz. Platform hesabı açmak için mevcut SUPER_ADMIN kimliğinin sunucuda LIFTSAFE_SUPER_ADMIN_CREATORS değişkeninde virgülle ayrılmış kullanıcı numaraları arasında bulunması ve yeniden doğrulanması gerekir. Varsayılan kapalı. Mevcut AYAR doğrulama limiti, BCrypt ve zorunlu ilk giriş değişikliği kullanılır.

[V43](../../backend/src/main/resources/db/migration/V43__platform_kullanici_kaydi.sql) merkezi istek ve dahili notları şirket kayıtlarından ayırır. V43 uygulanana kadar oluşturma kapalıdır. Kayıt, rol, belgeler, not ve hesap hareketi tek işlem içindedir. V41 rol tetikleyicisi atamayı denetim günlüğüne taşır. LiftSafeIT içindeki mevcut son sürüm beklentisi 43 oldu.

Maven çevrimdışı compile ve frontend build geçti. Migration uygulanmadı. Canlı kayıt, eşzamanlılık ve yetki testleri çalıştırılmadı.
