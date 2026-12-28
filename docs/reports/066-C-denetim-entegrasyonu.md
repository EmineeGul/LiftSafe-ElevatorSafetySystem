# PDD-066-C — Denetim ekranı entegrasyonu

[Özgün ortak prompt](../prompts/066-C-denetim-entegrasyonu.md) · 2026-12-28

Ayar geçmişi bağlantısı [merkezi API](066-B-merkezi-denetim.md) ile değiştirildi. Sekiz gösterge eşit uzunlukta önceki dönemle karşılaştırılır. Grafikler, dokuz sekme, uyarılar, şirket analizi, alt tablolar ve kritik zaman çizelgesi kaynak kayıtlarını kullanır. Arama, filtreler, sıralama ve 10/25/50/100 sayfalama sunucuda yapılır. Detay paneli kayıt numarasıyla yüklenir.

Eksik alanlar boş gösterilir. Raporlama, saklama ve bütünlük verileri için önceki pasif durum korunur. Vite build başarılı, 500 kB paket uyarısı var. V40 uygulanmadığı için canlı veri ve görsel doğrulama yapılmadı.
