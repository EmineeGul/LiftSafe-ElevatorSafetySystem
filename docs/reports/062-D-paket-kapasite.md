# PDD-062-D · Paket karşılaştırma ve kapasite

2026-12-27 · [Özgün D/E promptu](../prompts/062-D-paket-kapasite.md)

Panel paket fiyatlarını, deneme günlerini, limitleri ve seçilebilir modülleri katalogdan alır. Güvenlik ve Audit Log için SirketAyarServisi içindeki zorunlu yetkiler kullanılır.

Kullanıcı, asansör ve depolama kalanları ile aşımlar önce şirket bazında hesaplanır. Kota tanımlı kayıt sayısı gösterilir. Ortak Kota bileşeni %80 altında yeşil, %80–89 sarı, %90–99 turuncu, %100 ve üzerinde kırmızı gösterir. Tablo ayrıntısı her kaynağı gösterir. Uyarılar şirketin en yüksek kullanım oranına göre filtrelenir.

D/E ortak doğrulamasında Maven compile bir kez başarılı oldu. Sınıflar güncel olduğundan Maven yeniden derlemedi. Vite build bir kez başarılı oldu, 664,36 kB boyut uyarısı verdi. Migration uygulanmadı. Test ve canlı doğrulama yapılmadı.
