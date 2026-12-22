# PDD-037-E2 – Kontrol Listesi ve Referans Belge Düzenleme

[Özgün prompt](../prompts/037-E2-kontrol-listesi-ve-belge-duzenleme.md) · [E1 raporu](037-E1-bakim-sablonu-migration-raporu.md) · 22.12.2026

E1 ve E2 tamamlandı. E kapalı, PDD-037 açık.

## Uygulama

Ekran kayıtlı şablon kopyasını ve uyumlu seçenekleri gösterir. Kategori ve madde sayıları seçilen kapsamdan hesaplanır. Şablon değişikliği onay ve 1–500 karakterlik gerekçe gerektirir. Referans belgeleri ön izlenebilir ve indirilebilir. Ekleme ve onaylı kaldırma işlemleri formda bekler. Kaydetme bağlantısı G aşamasına bırakıldı.

Mevcut PUT /api/bakimlar/{id} JSON veya multipart kabul eder. Dosyalı istekte plan JSON parçası ve belgeler dosya parçaları kullanılır. Ek alanlar tur, sablon, sablonOnayi, kaldir (referans belge kimlikleri) ve kategoriler (dosya sırasıyla) şeklindedir.

Şirket, bakım durumu, teknik işlem, asansör ve tür uyumu denetlenir. Mevcut kilitler, sürüm ve zaman çakışması kontrolleri korunur. V9 boş maddeleri yeniler. Plan, referans belgeleri ve eski/yeni değerlerin geçmiş kaydı aynı işlemde yazılır. Teknik kanıtlar ve asansör uygunluğu güncellenmez.

PDF, JPG, JPEG ve PNG için mevcut dosya adı, biçim ve MIME kontrolleri kullanılır. Düzenlemede istek başına en fazla beş yeni belge ve dosya başına 10 MB desteklemek için uygulama genelindeki multipart istek sınırı 11 MB'den 51 MB'ye yükseltildi. Yeni plan oluşturma servisinin toplam 10 MB sınırı korundu.

## Doğrulama

Maven compile güncel sınıflarla başarılı. Frontend build başarılı. Birim testleri, sunucu ve canlı veritabanı doğrulaması çalıştırılmadı. Migration değişikliği yapılmadı.
