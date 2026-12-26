# [PDD-056-B](../prompts/056-B-kullanici-detay.md) · Kullanıcı detay API’si

GET /api/sirket-admin/kullanicilar/{id} oturum rolünü, aktif yöneticiyi ve şirket üyeliğini doğrular. Diğer şirketler ve platform hesapları için 404 döner. Profil, fotoğraf, belge özetleri ve görevler açıkça seçilen alanlarla sınırlıdır. V25 gerekmedi.

İptaller dışlanır. Her görev tür ve kimlik başına bir kez gelir. Tamamlanma, gecikme, aktif çalışma ve bekleme öncelik sırasıyla sınıflandırılır. Fiilî çalışma ayrıca korunur. İstanbul gününe göre bakım ve denetimde plan tarihi, arızada müdahale başlangıç hedefi ve çalışma başladıysa tahmini bitiş esas alınır.

İlk Maven çağrısı üst POM erişiminde durdu. İzinli ortamda compile başarılı oldu, Maven sınıfları güncel buldu. Test, sunucu ve veritabanı doğrulaması yapılmadı.
