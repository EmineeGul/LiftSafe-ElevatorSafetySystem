# PDD-065-F · Yedekleme, izleme ve entegrasyonlar · PARTIAL

2026-12-28 · [Özgün ortak prompt](../prompts/065-F-izleme-entegrasyon.md)

10–12. kategoriler PDD-064 verilerini kullanır. LIFTSAFE_BACKUP_STATUS_FILE dizisinin son zamanlı kaydında isteğe bağlı frequencyHours ve retentionDays pozitif tamsayıdır. Eksikler veri yok olarak görünür. Planlama harici kalır.

15/30 saniye örnekleme, CPU, RAM, disk, 5xx ve P95 uyarıları ile olay türü maskelemesi eklendi. PostgreSQL sorgusu, Actuator health bileşeni ve yerel kapsama raporu kontrol edilir. Jenkins ve GitHub için mevcut salt okunur istemciler ve 90 saniyelik önbellek kullanılır. Canlı bağlantılar doğrulanmadı.

V38/V39 kullanıldı. V40 gerekmedi. Backend compile ve frontend build başarılı. Vite 500 kB paket uyarısı verdi. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapılmadı. Çalışma zamanı ve görsel doğrulama bekliyor.
