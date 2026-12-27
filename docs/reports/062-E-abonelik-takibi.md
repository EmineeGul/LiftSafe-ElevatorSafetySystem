# PDD-062-E · Abonelik takibi

2026-12-27 · [Özgün D/E promptu](../prompts/062-E-abonelik-takibi.md)

SUPER_ADMIN panelindeki şirket kapsamı korunur. Abonelikler istemcide aranır, filtrelenir, sıralanır ve sayfalanır. Yenileme filtresi aktif, deneme veya askıdaki kayıtların bugün dahil 30 gün içindeki sözleşme bitişini kullanır. Deneme süresi ayrıca gösterilir.

V33 talebi şirket ve abonelik numarasına birlikte bağlar. Onay ile uygulama ayrı tarih ve durumlardır. F/G yönetim işlemleri eklenmedi. V32 ve V33 uygulanmadan tüm takip verileri kullanılamaz.

Performans en fazla 12 aylık tamamlanmış İstanbul günlerine dayanır. Yenileme oranı vadesi gelen ücretli dönemlerin ardından kaydedilen yeni ücretli dönemleri, dönüşüm denemenin ertesi günü ücretli olanları sayar. Kayıp oranı başlangıçta ücretli olup kapanışta ücretli olmayanların payıdır. Yükseltme ve düşürme yalnız uygulanan talepleri ve talep gözlem dönemi başındaki ücretli aboneleri esas alır. Ortalama süre açık ücretli dönemin gün sayısıdır. Eksik gözlem veya payda yokluğunda veri yetersiz gösterilir.

D/E ortak doğrulamasında Maven compile bir kez başarılı oldu. Sınıflar güncel olduğundan Maven yeniden derlemedi. Vite build bir kez başarılı oldu, 664,36 kB boyut uyarısı verdi. Migration uygulanmadı. Test ve canlı doğrulama yapılmadı.
