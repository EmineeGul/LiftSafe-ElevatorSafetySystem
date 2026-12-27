# [PDD-063-C](../prompts/063-C-finans-analitik.md) · Finansal analitik

Mevcut finans içeriği tek özet isteğiyle sekiz KPI, aylık grafikler, paket MRR dağılımı, ödeme yöntemleri, uyarılar, tablolar ve CSV raporlarına bağlandı. Şirket seçilmezse platform kapsamı kullanılır.

baslangic ve bitis en fazla altı takvim ayını kapsar. Önceki dönem aynı uzunluktaki önceki günlerden oluşur. MRR ve ARR dönem sonu değerleridir. İzlenmeyen geçmiş için gelir tahmini yapılmaz. Açık borçlar vadesine göre ayrılır. Nakit akışı doğrulanmış tahsilatlardan gerçekleşmiş iadeleri düşer.

Frontend build tek çalıştırmada başarılı. Vite 500 kB üzerinde paket uyarısı verdi. Stitch karşılaştırması yapılmadı. V35 uygulanmadı. Test ve sunucu çalıştırılmadı. Çalışma zamanı doğrulaması bekliyor.
