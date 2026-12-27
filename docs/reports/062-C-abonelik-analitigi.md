# PDD-062-C · Abonelik analitiği

2026-12-27 · [Özgün B/C promptu](../prompts/062-C-abonelik-analitigi.md)

GET `/api/super-admin/sirketler/abonelikler/panel` sekiz KPI, paketler, abonelik listesi ve trendleri tek yanıtta sunar. Şirket başına detay isteği kaldırıldı. Tarih değişince yalnız trend sorgulanır. Başlangıç ve bitiş dahil en fazla altı takvim ayı seçilir. KPI, kartlar ve ücretli abonelerin paket dağılımı günceldir.

İstanbul tarihine göre etkin ücretli sözleşmelerin indirim sonrası KDV hariç matrahı kullanılır. Yıllık bedel 12’ye bölünür. ARR aylık toplamın 12 katıdır. Ortalama için ücretli abonelik sayısı kullanılır. Deneme ve tahsilatlar dışarıda tutulur. Eksik fiyat varsa gelir boş kalır.

V32 gözlem başlangıcından önceki dönemler gösterilmez. Büyüme yeni kayıt, yenileme ve iptal hareketlerinden oluşur. Önceki bitişten sonra başlayan ve bitişi ileri alınan dönem yenileme sayılır. MRR her dönemin son günündeki kayıtlardan hesaplanır. Değişim için önceki gözlem gerekir.

Vite build tek çalıştırmada PASS. Ana JavaScript dosyası 660,39 kB boyut uyarısı verdi.

Test, canlı API ve veritabanı doğrulaması kapsam dışı bırakıldı.
