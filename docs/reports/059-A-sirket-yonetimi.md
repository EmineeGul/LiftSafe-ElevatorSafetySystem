# PDD-059-A · Şirket Yönetimi

[Özgün prompt](../prompts/059-A-sirket-yonetimi.md) · 26.12.2026

SUPER_ADMIN oturumunda ortak navigasyondan `#/super-admin/sirketler` açılır. PDD-058-A görünümü, logo ve mobil menü korunmuştur. Altı KPI, aylık büyüme, paket dağılımı, kapasite, uyarılar ve kayıt tablosu eklendi.

Şirket listesi ve aylık seri için API mevcut değil. Ekran eksik verileri sıfır olarak göstermez. Kayıt bağlandığında sekmeler, arama, filtreler, sıralama ve 10/25/50/100 sayfalama yerel çalışır. Kullanıcı ve asansör kota renkleri %80, %90 ve %100 eşiklerinde değişir. Şirket, abonelik ve ödeme durumları ayrı sütunlardadır. Desteklenmeyen işlemler pasiftir.

Tek frontend build başarılı. Vite ana JS paketi için 590,22 kB boyut uyarısı verdi. Test ve tarayıcı doğrulaması yapılmadı.
