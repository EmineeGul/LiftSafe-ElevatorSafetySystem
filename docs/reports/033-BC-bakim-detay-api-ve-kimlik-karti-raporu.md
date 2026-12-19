# [PDD-033-B/C](../prompts/033-BC-bakim-detay-api-ve-kimlik-karti.md) – Bakım Detay

**B** — Salt okunur `GET /api/bakimlar/{id}` mevcut şirket kapsamını ve gecikme hesabını kullanarak detay DTO’su döndürür. Kapsam dışı kayıtlar için 404 döner.

**C** — Dinamik gezinme yolu, fotoğraflı kimlik kartı, rozetler, süreç, gecikme, iptal ve hata durumları bağlandı. Teknik kontroller yalnızca `TEKNIK_KONTROLLER_TAMAMLANDI` kaydıyla işaretlenir. Bu kodun mevcut verilerde kullanıldığı doğrulanmadı.

Backend derlemesi ve frontend build başarılı. Test ve sunucu çalıştırılmadı. 8085 ve 5175 boş. PDD-033 açık.
