# PDD-061-G · Şirket yönetim işlemleri

2026-12-27 · [Özgün prompt](../prompts/061-G-sirket-islemleri.md) · [Güvenlik](061-F-sirket-guvenligi.md)

Durum işlemleri PDD-059 onayı, gerekçe, sürüm ve kritik kayıt korumasını kullanır. Şirket detayı içindeki formlar POST /api/super-admin/sirketler/{id}/islem üzerinden çalışır. V31 olmadan yeni yazma işlemleri kapalıdır. SUPER_ADMIN, şirket kapsamı, yönetici rolü, son aktif yönetici ve açık görev kontrolleri sunucuda uygulanır. Parola sıfırlama geçici parola özeti, zorunlu değişiklik ve oturum sürümünü kullanır.

Mevcut abonelikte paket, dönem, otomatik yenileme ve kotalar düzenlenebilir. Kapsam dışına çıkacak etkin modüller varsa değişiklik reddedilir. İşlem gerekçesi ve denetim kaydı aynı transaction içindedir. Önceki ve sonraki abonelik veya kota değerleri kaydedilir. Şirket erişimi, ödeme ve teknik kararlar bu işlemle değiştirilmez.

XLSX özet raporu, belge ön izleme/indirme, listeye dönüş ve bölüm bağlantıları mevcut ekrandadır. Ayrı düzenleme, tüm kullanıcılar ve tam finans geçmişi ekranları bulunmadığı için ilgili düğmeler açıklamalı ve pasiftir.

Backend compile ve frontend build birer kez geçti. Vite 643,93 kB paket uyarısı verdi. V31 uygulanmadı. Test, sunucu ve Git işlemi yapılmadı. SQL, izinler ve tarayıcı akışları çalıştırılarak doğrulanmadı.
