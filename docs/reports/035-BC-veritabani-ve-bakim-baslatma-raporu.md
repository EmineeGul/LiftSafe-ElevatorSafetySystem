# PDD-035-B/C – Veritabanı Altyapısı ve Bakım Başlatma

20 Aralık 2026 · [Prompt](../prompts/035-BC-veritabani-ve-bakim-baslatma.md) · PDD-035 açık

V8, plan kopyasından değerlendirmeleri üretir. Dört yeni tablo, JPA entity sınıfları ve şirket kapsamlı repository sorguları eklendi. [ERD](../database/02-erd.md) ve [veri sözlüğü](../database/03-veri-sozlugu.md) güncellendi.

Teknisyen girişine sınırlı görev görünümü ve GET /api/bakimlar/gorevlerim eklendi. Sayısal kimlikle mevcut detay okuması teknisyen için yalnızca atanmış açık görevlere izin verir. Yönetici listesi, geçmiş, belge ve planlama izinleri korunur.

POST /api/bakimlar/{id}/baslat aktif şirket, teknisyen rolü ve atamayı denetler. Satır kilidi altında PLANLANDI durumundan geçiş ve BAKIM_BASLATILDI geçmişi aynı transaction içinde yazılır. Gecikme türetilmiş bir durumdur. Devam eden bakım yeniden başlatılmaz. Başlangıç anı geçmişten okunur. İstemci geçen süreyi kendi saatiyle hesaplar.

## Doğrulama

- Maven compile ve Vite build başarılı.
- V1–V8 SQL dosyaları ağsız, geçici PostgreSQL 17 ortamında doğrudan çalıştırıldı. V8 öncesi ve sonrası birer planda toplam 28 değerlendirilmemiş madde oluştu. Geçersiz sıra ve farklı bakıma bağlanan bulgu reddedildi. Başlatma SQL'i ardışık iki uygulamada tek geçmiş kaydı üretti.
- Flyway çalıştırıcısı, gerçek eşzamanlı HTTP istekleri ve tarayıcı akışı denenmedi. Test paketi çalıştırılmadı. Uygulama sunucusu açılmadı. Geçici ortam kapandı.
- D aşamasına geçilmedi.
