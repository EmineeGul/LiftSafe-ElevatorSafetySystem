PDD-064-B/C: Sistem İzleme ekranının backend ve gerçek metrik entegrasyonunu tamamla.

- SUPER_ADMIN korumalı, salt okunur sistem izleme API'lerini oluştur.
- Spring Boot Actuator ve Micrometer altyapısını güvenli şekilde kullan. Ham Actuator endpointlerini dışarıya açma.
- Genel sistem sağlığı, sekiz KPI ve servis sağlık durumlarını gerçek verilere bağla.
- CPU, RAM, disk, ağ, JVM Heap/Non-Heap, thread, GC ve uptime metriklerini bağla.
- API istek sayısı, ortalama yanıt süresi, P50/P95/P99, HTTP durum dağılımı ve modül bazlı performansı ölç.
- Tarih/ortam filtreleri, otomatik yenileme ve son ölçüm zamanını işlevsel yap.
- Geçmiş metrikler için düşük maliyetli, sınırlı saklama süreli toplama altyapısı oluştur. Gereksiz kaynak tüketimini önle.
- Ölçülemeyen metrikleri sıfır veya sağlıklı gösterme. Yapılandırılmamış ortamları pasif bırak.
- Şirket izolasyonunu koru. JWT, parola, bağlantı sırrı ve hassas istek içeriklerini gösterme.
- Mevcut servisleri tekrar kullan. Gerekirse V38 migration hazırla, uygulama.

Stitch tasarımını koru. Backend compile ve frontend build birer kez çalıştır. PDD-B/C prompt, rapor ve indeks kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu, Jenkins ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
