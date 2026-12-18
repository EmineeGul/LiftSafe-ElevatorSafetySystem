# Kimlik doğrulama ve güvenlik

PDD-008, 009 · [Güvenlik yapılandırması](../../backend/src/main/java/com/liftsafe/config/GuvenlikYapilandirmasi.java) giriş POST isteğine izin verir. BCrypt karşılaştırması ve aktif kullanıcı, bağlı şirket ve rol kontrollerinden sonra süreli HS256 JWT üretilir. Spring Security STATELESS çalışır. Bearer token doğrulanırken roller ve şirket güncel kullanıcıdan yüklenir. Yönetici yollarında ilgili rol aranır. Bu kurallar tek başına endpoint varlığı göstermez.

LIFTSAFE_DB_URL, LIFTSAFE_DB_USER, LIFTSAFE_DB_PASSWORD, LIFTSAFE_JWT_SECRET ve LIFTSAFE_JWT_DURATION dışarıdan sağlanır. dev profilinde test hesabı LIFTSAFE_TEST_ADMIN_ENABLED ve LIFTSAFE_TEST_ADMIN_PASSWORD ile yönetilir. Değerler arşivlenmez.

CSRF kapalıdır. CORS yerel 5175 kökenleriyle sınırlıdır. İstemcide çıkış belleği temizler. Tokenın sunucuda anında iptali doğrulanmadı. Dosya adı, boyut, uzantı ve imza kontrolleri zararlı yazılım taraması garantisi vermez.
