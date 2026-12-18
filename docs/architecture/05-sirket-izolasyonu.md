# Şirket izolasyonu

PDD-015, 018, 020, 021 · AsansorServisi.sirketKimligi oturumdaki şirketi ve SIRKET_ADMIN rolünü arar. Liste ve sayımlar bu şirketle sınırlandırılır. Detay ve düzenleme findByIdAndSirket_Id kullanır. Geçmiş sorgusundan önce asansör erişimi denetlenir, sorguya şirket de aktarılır.

AsansorDosyaServisi yüklemede şirket kapsamındaki asansörü kilitler. İçerik için dosya, asansör ve şirket eşleşmelidir. [Sözlükteki](../database/03-veri-sozlugu.md) ayrı yabancı anahtarlar teknisyenin aynı şirkette olduğunu tek başına garantilemez. Servis uygun teknisyen listesini denetler. Veritabanı düzeyinde satır izolasyonu ve gerçek HTTP üzerinden şirketler arası erişim doğrulanmadı.
