# PDD-059-D · Liste ve dışa aktarma

[Özgün prompt](../prompts/059-D-sirket-yonetimi.md) · 26.12.2026

SUPER_ADMIN yetkili şirket API’sine liste, sütun tercihi ve aktarım uçları eklendi. PostgreSQL arama, durum, il, paket, abonelik ve kota filtrelerini uygular. Sıralama izinli alanlarla sınırlıdır. Sayfa boyutları 10/25/50/100. Ödeme kaynağı olmadığı için bu filtre pasiftir.

Excel, CSV ve PDF için ArizaAktarimi ortak tablo üreticisi kullanılır. Filtreye uyan tüm sayfalar seçili sütun sırasıyla aktarılır. V27 olmadan sütunlar yalnız açık görünümde düzenlenebilir.

D/E için birer derleme başarılı. Vite ana JS paketi 597,15 kB uyarısı verdi. Test ve çalışma zamanı doğrulaması yapılmadı.
