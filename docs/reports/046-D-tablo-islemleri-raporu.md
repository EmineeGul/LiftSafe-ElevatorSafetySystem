# PDD-046-D · Güvenlik Denetimleri tablo işlemleri

25.12.2026 · [Prompt](../prompts/046-D-tablo-islemleri.md) · [Önceki doğrulama](046-C-canli-dogrulama-raporu.md) · PDD-045 PARTIAL · PDD-046 AÇIK

Şirket yöneticisi satırdan asansör detayını açabilir ve filtreleyebilir. Planlanan ve devam eden satırlarda başlatma veya devam, düzenleme ve iptal kapalıdır. Tamamlanan ve iptal edilen satırlar salt okunurdur. Denetim detay ve rapor ekranları kapalıdır. Asansör tarihleri sekmesinde denetim eylemi yoktur.

Kod incelemesinde denetim API’sinin yalnız GET işlemleri sunduğu doğrulandı. İptal ve durum geçişi için yazma API’si yoktur. Liste ve aktarım aynı şirket, rol ve filtre denetimlerini kullanır. İptal edilen satırlarda açık bulgu ve açık kritik sayıları artık sıfırdır. Diğer satırlarda yalnız kapanış tarihi olmayan kritik bulgular açık kritik sayılır. Toplam bulgu geçmişi korunur.

GET /api/denetimler/disa-aktar, Arıza aktarım altyapısıyla tüm filtrelenmiş kayıtları CSV, Excel veya PDF olarak verir. Asansör tarihleri ayrı başlıklarla aktarılır.

Maven compile ve Vite build birer kez başarılı. Maven sınıfları güncel buldu, yeni imzalar javap ile kontrol edildi. Sunucu başlatılmadı. Menü ve dosya indirme canlı denenmedi. Yeni ekran, veri veya migration eklenmedi.
