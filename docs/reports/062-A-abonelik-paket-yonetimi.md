# PDD-062-A · Abonelik ve Paket Yönetimi

2026-12-27 · [Özgün prompt](../prompts/062-A-abonelik-paket-yonetimi.md) · Frontend

Stitch ve 28.docx temel alınarak mevcut SUPER_ADMIN menüsüne `#/super-admin/abonelikler` bağlandı. PDD-058–061 yerleşimi, şirket listesi, katalog sorgusu, kota, durum ve dağılım bileşenleri kullanıldı.

Sekiz KPI, etkin paket kartları, karşılaştırma, grafikler, kapasite, uyarılar, altı sekme, filtreler, sayfalama, CSV aktarımı ve alt yönetim panelleri eklendi. Detay okumaları abonelikli şirket başına bir istek, aynı anda en fazla üç istek gerektirir. Şirket detayı ve abone listesi bağlantıları açık. Desteklenmeyen işlemler pasif.

MRR aktif ücretli aylık sözleşme bedellerinden hesaplanır. ARR bunun 12 katıdır. Tahsilat ve denemeler dahil edilmez. Eksik tutarlar katalog fiyatıyla doldurulmaz. Katalog yalnız etkin paketleri sağladığından genel toplam boş kalabilir. Geçmiş seriler, talepler, hareketler ve politika için veri bulunmadığında boş durum gösterilir.

Frontend build bir kez PASS. Vite ana JavaScript dosyası için 659,54 kB boyut uyarısı verdi. Tarayıcı ve canlı veri doğrulaması yapılmadı.
