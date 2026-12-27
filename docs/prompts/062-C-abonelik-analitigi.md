PDD-062-B/C: Abonelik ve Paket Yönetimi ekranının backend altyapısını ve analitik entegrasyonunu tamamla.

- PDD-058/059/060/061 abonelik, paket, kota ve Audit Log servislerini tekrar kullan.
- SUPER_ADMIN korumalı paket ve abonelik listeleme/detay API'lerini oluştur.
- Benzersiz abonelik numarası, paket sürümü, fiyat geçmişi, faturalandırma dönemi, deneme ve yenileme bilgilerini destekle.
- Sekiz KPI kartını gerçek veritabanı kayıtlarına bağla.
- MRR, ARR ve ortalama aylık abonelik gelirini sözleşmedeki geçerli fiyat ve faturalandırma dönemine göre hesapla. Ücretsiz denemeleri hariç tut. Gerçek tahsilatla karıştırma.
- Son altı aylık abonelik büyümesi, paket dağılımı, MRR trendi ve gelir değişimi grafiklerini bağla.
- Tarih aralığı filtresini işlevsel yap. Geçmiş veri yetersizse sahte grafik veya sıfır değer üretme.
- Paket kartlarını gerçek fiyat, kota, durum, aktif abone sayısı ve gelir katkısıyla bağla.
- Paket fiyatı değişikliklerinin mevcut abonelikleri kontrolsüz etkilemesini önle.
- Şirket, abonelik ve ödeme durumlarını ayrı tut. Şirket izolasyonunu koru.
- Örnek paket ve fiyatları veritabanına ekleme. Etkin paket yoksa uygun boş durum göster.
- Gereksiz sorguları ve mükerrer servisleri önle. Gerekirse V32 migration hazırla, uygulama.

Stitch tasarımını koru. Backend compile ve frontend build birer kez çalıştır. PDD-B/C prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
