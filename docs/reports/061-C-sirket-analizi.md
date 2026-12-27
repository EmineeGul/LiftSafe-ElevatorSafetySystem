# PDD-061-C · Şirket analitiği

2026-12-27 · [Özgün prompt](../prompts/061-C-sirket-analizi.md) · [Detay API](061-B-sirket-detayi.md)

Sekiz KPI şirket üyelerini, aktif hesapları, teknisyenleri, arşiv dışı asansörleri, bu ay tamamlanan bakımları, açık arızaları, tamamlanan denetimleri ve aylık sözleşmenin KDV hariç kayıt fiyatını kullanır. Yıllık sözleşmeden aylık bedel türetilmez.

Başlangıç ve bitiş dahil en fazla 12 takvim ayı seçilebilir. Varsayılan İstanbul takviminde bu ay ve önceki beş aydır. Büyüme, güncel kapsamdaki kullanıcı ve asansörlerin kayıt ayına göre yeni kayıt sayısını gösterir. Geçmiş aktif kullanıcı durumu tutulmaz. Operasyon grafiği tamamlanan bakım, çözülen arıza ve gerçekleşen denetimleri sayar. Geçmiş yoksa grafik çizilmez. Kayıt bulunan serilerde boş aylar sıfırdır. Rol atamaları ve uygunluk güncel dağılımlardır.

Geciken bakım, tarihi geçmiş planlanmış bakımdır. Kritik arızalarda müdahale bekleyen ve devam edenler sayılır. Bekleyen denetimlere planlanan, devam eden ve yeniden denetim bekleyenler dahildir. Açık kritik bulgular denetim ve arıza kayıtlarından gelir.

Frontend build bir kez başarılı oldu. Vite 629,90 kB JavaScript paketi için uyarı verdi. Tarayıcı ve veri sonuçları doğrulanmadı. Test, migration, sunucu ve Git işlemi yapılmadı.
