# PDD-064-F — Güvenlik, şirketler ve teknik loglar

[Ortak prompt](../prompts/064-F-guvenlik-log.md) · 2026-12-28

SUPER_ADMIN için GET /api/super-admin/sistem-izleme/operasyon ve /api/super-admin/sistem-izleme/loglar eklendi. Başlangıç öncesi başarısız girişler hesap hareketlerinden alınır. Sonrasında HTTP retleri, geçersiz bearer kimliği ve dört şirket yönetimi işlemindeki kendi şirketine müdahale engelleri izlenir. Belirsiz 404 yanıtlarından izolasyon olayı türetilmez.

Şirket kimliği doğrulanmış oturumdan gelir. SUPER_ADMIN trafiği şirketlere yazılmaz. Dakika düzeyindeki istek, ortalama süre ve 5xx oranı ile mevcut dosya boyutları gösterilir. Depolama 120 saniye önbelleğe alınır.

Audit kayıtları teknik loglara aktarılmaz. Ham mesaj, istek içeriği ve hata izi tutulmaz. Seviye, servis ve olay türü ile gruplama, filtreleme ve onarlı sayfalama eklendi. Bellek sınırları 5000 teknik kayıt, 3000 güvenlik olayı ve 50000 şirket-dakika kaydıdır. En fazla 7 gün saklanır. Yeniden başlatmada temizlenir.

Tek backend compile SLF4J metot adı nedeniyle başarısız oldu. İki çağrı getILoggerFactory olarak düzeltildi, tekrar derlenmedi. Frontend build bir kez başarılı oldu. Vite paket boyutu uyarısı verdi. Test ve canlı doğrulama yapılmadı.
