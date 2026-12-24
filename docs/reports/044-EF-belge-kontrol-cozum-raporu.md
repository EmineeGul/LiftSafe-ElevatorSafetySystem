# Belge yönetimi, müdahale sonrası kontroller ve çözüm

[PDD-044-E/F](../prompts/044-EF-belge-kontrol-cozum.md) · 24.12.2026 · PDD-044 açık

POST `/api/arizalar/{id}/mudahale/belgeler` mevcut dosya doğrulama ve depolama altyapısını kullanır. Tek yüklemede ortak kategori ve isteğe bağlı işlem/bulgu bağlantılarıyla en fazla 5 dosya seçilebilir. Dosya başına sınır 10 MB. Arıza detayı ve müdahale ekranı aynı ön izleme ve indirme bileşenini kullanır.

V14 kategori, şirket kapsamlı ilişkiler ve teknik sonuç taslağı için hazırlandı. Kontrol maddeleri kullanıcı tarafından girilir. Başarısız ve uygulanamaz maddeler gerekçe ister. Çözümlendi seçimi çözüm açıklaması, diğer iki seçenek gerekçe ister. Kaydetmek arızayı veya bulguları kapatmaz, kullanım uygunluğunu değiştirmez. Nihai tamamlama pasiftir.

Backend ve frontend derlemeleri birer kez başarılı oldu. Migration uygulanmadı. Sunucu, tarayıcı, veritabanı ve unit test doğrulaması yapılmadı. G aşamasına geçilmedi.
