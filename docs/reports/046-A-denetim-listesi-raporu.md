# PDD-046-A · Güvenlik Denetimleri

[Özgün prompt](../prompts/046-A-denetim-listesi.md) · 2026-12-25 · PDD-046 açık · PDD-045 PARTIAL

SirketAdminLayout içinde #/denetimler rotası DenetimListesi ekranını açar. BakimPerformansGrafigi, Arıza Bekleme bileşeni ve Sayfalama yeniden kullanıldı. Altı kart, iki grafik alanı, dört gösterge, uyarılar, sekmeler, filtreler ve satır menüsü eklendi.

Her asansörün son ve sonraki tarihleri ayrı satırlardır. Sayılar yalnızca bu tarihleri kapsar. Geciken sekmesi geçmiş plan tarihlerini gösterir. Bu tarihlerden kesin durum, teknik sonuç veya resmi uygunluk kararı çıkarılmaz. Eksik bilgiler ve sonuç grafiği boş gösterilir. Asansör başına bir detay isteği gerekir, aynı anda en fazla dört istek yapılır.

Frontend build tek çalıştırmada başarılı. Sunucu, tarayıcı ve unit test çalıştırılmadı.
