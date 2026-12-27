# PDD-061-A · Şirket Detayı

2026-12-27 · [Özgün prompt](../prompts/061-A-sirket-detayi.md) · CLOSED (frontend kapsamı)

Stitch görseli ve 27.docx temel alındı. SirketYonetimi içindeki Detay işlemi SuperAdminLayout altında seçilen şirket koduna bağlandı. Mevcut SUPER_ADMIN rol kontrolü ve oturumun platform verileri kullanılıyor. SirketDetayi bileşeni sekiz KPI, dokuz sekme ve dar ekranda tek sütuna geçen %70/%30 Genel Bakış düzenini içeriyor. Kota ve durum bileşenleri listeyle ortak.

Şirket kodu, ad, il, yönetici, tarihler, paket, durumlar, kullanıcı ve asansör kullanımı mevcut verilerden geliyor. Yenileme süresi İstanbul tarihine göre hesaplanıyor. Bitişe 30 gün veya daha az kaldığında ve kota kullanımı %80’e ulaştığında uyarı gösteriliyor. Eksik grafik serileri, finans, belge ve diğer eksik alanlar boş durumda. Diğer sekmeler ve desteklenmeyen işlemler pasif.

npm.cmd run build bir kez çalıştı ve başarılı oldu. JavaScript paketi 624,62 kB olduğu için Vite boyut uyarısı verdi. Tarayıcı ve çalışma zamanı doğrulaması yapılmadı. Backend, migration, test, sunucu ve Git işlemi yapılmadı.
