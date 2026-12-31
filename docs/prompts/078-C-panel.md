PDD-078-C: PDD-078-B kapsamındaki iki PARTIAL durumu tamamla.

- Docker Engine erişimini kullanıcı ve Jenkins SYSTEM hesabında doğrula.
- \#71 container_execution hatasını izole ortamda yeniden üretmeye çalış; kök nedeni kanıtla ve düzelt. Kanıtlanamayan nedeni uydurma.
- Panelden P0 öncelikli bir eksik gereksinim seçerek hedefli test üretimi, ön izleme, izole çalıştırma ve Docker mutasyon zincirini canlı doğrula.
- Önce gerçek test eksikliği ile kanıt eksikliğini ayır.
- Groq için yalnız anonim, hassas olmayan sentetik veri kullan; mevcut üç çağrı bütçesini aşma.
- Kullanıcı onayı olmadan üretilen testi kaynak koda ekleme.
- Chrome üzerinden butonları, canlı ilerlemeyi ve gerçek sonuçları doğrula.
- Quality Gate, güvenlik ve izolasyon kurallarını gevşetme.
- PDD raporu, README ve izlenebilirlik kayıtlarını güncelle.
- Paneli 8501 portunda açık bırak; geçici süreçleri temizle.

Ana veritabanına dokunma. Tam Jenkins build, deploy, commit ve push yapma. Minimum token kullan.
