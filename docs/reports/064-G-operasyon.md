# PDD-064-G — Operasyon ve sistem raporu

[Ortak prompt](../prompts/064-G-operasyon.md) · 2026-12-28

LIFTSAFE_ALERT_CPU, LIFTSAFE_ALERT_RAM, LIFTSAFE_ALERT_DISK ve LIFTSAFE_ALERT_5XX için sıfırdan büyük, en fazla 100 olan yüzde eşikleri okunur. Aşılan her eşik ve hazır olmayan her servis için tek etkin uyarı gösterilir. Kesinti geçmişi ve teknik hareketler ölçüm değişimlerinden türetilir. Erişilebilirlik yalnızca durumu bilinen örnekler üzerinden hesaplanır.

LIFTSAFE_BACKUP_STATUS_FILE yerel JSON dizi dosyasını belirtir. Her satırda time Unix milisaniyesidir. status, integrity ve restoreTest ayrı alanlardır. SUCCESS, FAILED, RUNNING ve SKIPPED kabul edilir. Dosya en fazla 512 KiB olabilir. Son 100 kayıt gösterilir. Harici dosya sağlanmadığı için gerçek yedek sonuçları doğrulanmadı.

Sistem Raporu Al seçili dönem, anlık özetler, operasyon ve görünen teknik log sayfasını JSON olarak indirir. V38 gerekmedi. [PDD-064-F](064-F-guvenlik-log.md) ile ortak frontend build başarılı, backend compile başarısız oldu. Düzeltme yeniden derlenmedi. Test, migration, sunucu, Jenkins ve Git işlemi yapılmadı.
