# PDD-058-A · Platform Genel Bakış

[Özgün prompt](../prompts/058-A-platform-genel-bakis.md) · 26.12.2026

GirisSayfasi yalnız SUPER_ADMIN rolünü bağımsız SuperAdminLayout ekranına yönlendirir. PlatformGenelBakis mevcut logoyu, koyu temayı ve mobil menüyü kullanır. Diğer menüler ve desteklenmeyen işlemler pasiftir.

Kimlik ve rol /api/auth/oturum üzerinden kontrol edilir. Gösterilen süre tarayıcının son başarılı oturum isteği ölçümüdür. Geçmiş yalnızca açık oturumu kapsar. Platform geneli veri uçları bulunmadığından sekiz KPI, grafikler, operasyonlar, şirketler, yenilemeler ve kaynak kullanımı alanları veri yok durumundadır. Şirket verileri platform toplamı olarak kullanılmadı.

Frontend üretim derlemesi bir kez çalıştı ve geçti. Vite ana JS paketi için 580,04 kB boyut uyarısı verdi. Test ve tarayıcı doğrulaması yapılmadı.
