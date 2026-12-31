PDD-078-C2/D:

- \#71 için yapılan Docker dizin bağlama düzeltmesini Jenkins SYSTEM hesabında canlı doğrula. Gerekli UAC onayını iste.
- PDD-078-C'de üretilen DR-01 testini yeniden Groq çağrısı yapmadan kullan.
- Mükerrerlik, assertion, güvenlik, izolasyon ve gereksinim eşleşmesini kontrol et.
- Panelde kullanıcı onaylı kaynak koda test ekleme akışını doğrula. Kalıcı ekleme öncesinde onayımı al.
- Onay sonrası hedefli testi çalıştır, izlenebilirliği ve test envanterini güncelle.
- Quality Gate ve regresyon kontrollerini koru.
- Chrome doğrulaması yap, paneli 8501 portunda açık bırak.
- PDD raporu, README ve izlenebilirlik kayıtlarını güncelle.

Groq, tam Jenkins build, deploy, commit ve push yapma. Ana veritabanına dokunma. Minimum token kullan.
