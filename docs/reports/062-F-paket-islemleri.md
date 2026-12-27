# PDD-062-F · Paket yönetimi ve Audit Log

2026-12-27 · [Özgün F/G promptu](../prompts/062-F-paket-islemleri.md)

SUPER_ADMIN menüsünde etkinleştirme, pasifleştirme, dönem fiyatı güncelleme ve sürüm geçmişi bağlandı. Paket değişiklikleri `POST /api/super-admin/sirketler/paketler/{id}/islem` ile satır kilidi ve sürüm kontrolü altında çalışır. V32 fiyat geçmişi korunur. Katalog fiyatı değiştiğinde mevcut sözleşmelere yazılmaz. Silme işlemi açılmadı. Paket referansları yabancı anahtarlarla korunur.

V34 paket hareketlerini korumalı bir audit tablosuna kaydeder. Son 15 şirket aboneliği ve paket hareketinde eski/yeni değerler, kullanıcı, gerekçe ve zaman gösterilir. Özet, etkin paketlerin deneme sınırları ile şirketlerin gerçek yenileme tercihi, özel kota ve askı durumlarını kullanır. Yenileme, filtrelenmiş CSV aktarımı ve şirket detayı bağlantısı korundu. Ayrı oluşturma, düzenleme, abonelik detayı veya finans ekranı eklenmedi.

F/G ortak doğrulamasında Maven compile (129 kaynak) ve Vite build (151 modül) birer kez PASS. Ana JS dosyası 673,27 kB boyut uyarısı verdi. V34 hazırlandı, uygulanmadı. Yönetim için V32–V34 gereklidir. Test ve canlı doğrulama yapılmadı.
