# PDD-064-D — Veritabanı izleme

[Özgün ortak prompt](../prompts/064-D-veritabani.md) · 2026-12-28

SUPER_ADMIN için GET /api/super-admin/sistem-izleme/detay eklendi. Mevcut bağlantı kontrolü, PostgreSQL istemci kapasitesi, boyut, bekleyen kilitler, bir saniyeyi aşan görünür aktif sorgular ve HikariCP ölçümleri bağlandı. Ortalama yürütme süresi pg_stat_statements erişimi gerektirir. Ölçüm sorgusunun süresi ayrıca gösterilir. JDBC sorguları için 2 saniye, önbellek için 30 saniye kullanılır.

Flyway info ve validateWithResult ile sürüm, durum sayıları, son 100 kayıt ve doğrulama sunulur. Önbellek 5 dakikadır. Migration uygulanmadı.

İlk Maven çağrısı POM erişiminde durdu. İkinci çağrıda Java derlemesi bir kez çalıştı ve başarılı oldu. Ortak frontend build bir kez başarılı oldu. Vite paket boyutu uyarısı verdi. Test ve canlı doğrulama yapılmadı.
