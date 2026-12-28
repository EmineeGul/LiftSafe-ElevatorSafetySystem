PDD-064-D/E: Sistem İzleme ekranının veritabanı, CI/CD ve yazılım kalitesi entegrasyonlarını tamamla.

- PostgreSQL bağlantı durumu, kapasite, veritabanı boyutu, sorgu performansı ve HikariCP metriklerini bağla.
- Flyway sürümü, başarılı/bekleyen/başarısız migration kayıtları ve doğrulama durumunu gerçek verilerden göster.
- Mevcut LiftSafe-CI-CD Jenkins job'ına salt okunur API entegrasyonu hazırla.
- Build geçmişi, başarı oranı, süre, branch, commit ve gerçek pipeline aşamalarını bağla.
- GitHub repository, webhook teslimatı ve Jenkins tetikleme durumunu erişilebilir gerçek verilerden göster.
- JUnit, entegrasyon, Selenium ve JaCoCo XML raporlarını mevcut Quality Dashboard altyapısını tekrar kullanarak bağla.
- Satır, dal ve metot kapsamı ile son altı build kalite trendini göster. Farklı test koşularını mükerrer sayma.
- Build, test ve deploy başarılarını ayrı tut. Atlanan testleri başarılı sayma.
- Entegrasyon bilgilerini güvenli ortam değişkenlerinden al. Token, parola ve webhook sırlarını gösterme.
- Erişilemeyen veya yapılandırılmamış kaynaklarda sahte veri üretme. Timeout ve sınırlı önbellekleme kullan.
- Jenkinsfile, pipeline ve mevcut Quality Dashboard yapısını gereksiz değiştirme. Build veya deploy tetikleme.

Stitch tasarımını koru. Backend compile ve frontend build birer kez çalıştır. PDD-D/E prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu başlatma, Jenkins çalıştırma ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
