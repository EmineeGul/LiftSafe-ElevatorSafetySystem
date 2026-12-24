# Teknik inceleme, teşhis, müdahale ve bulgu entegrasyonu

[PDD-044-C/D](../prompts/044-CD-teknik-mudahale.md) · 24.12.2026 · PDD-044 açık

GET ve POST `/api/arizalar/{id}/mudahale` mevcut şirket yöneticisi denetimini, arıza sürümünü ve geçmiş tetikleyicisini kullanır. Bildirilen belirtiler salt okunur. Doğrulanan gözlemler, teşhis, olası ve doğrulanmış nedenler ayrı saklanır.

İşlemler ve bulgular kendi bölümlerinde eskiden yeniye sıralanır. Yalnız açık arızanın taslağı düzenlenebilir. Kapanmış bulgular korunur. Açık kritik bulgular uyarı üretir. Tarih aralığı bildirim anından şimdiye kadardır. Girişler Türkiye saatidir. Nihai tamamlama pasiftir.

V13, V12 üzerine neden alanlarını, bulgu zamanını ve çoklu teknik işlem tablosunu ekler. İki migration da uygulanmadı. Backend ve frontend derlemeleri birer kez başarılı oldu. Sunucu, tarayıcı, veritabanı ve unit test doğrulaması yapılmadı. E aşamasına geçilmedi.
