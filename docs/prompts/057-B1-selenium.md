PDD-057-B1: Mevcut 5 Selenium testine 5 anlamlı senaryo ekle: asansör listeleme/filtreleme, bakım planlama, arıza oluşturma, kullanıcı oluşturma ve kullanıcı detay görüntüleme.

MockMvc yerine gerçek HTTP, izole PostgreSQL, Spring Boot ve Vite kullan. Dolu portlara ve ana DB'ye dokunma; alternatif port kullan.

Toplam 10 Selenium testini çalıştır. JUnit XML sonuçlarını üret. `python backend/quality.py` ile dashboard'u yeniden oluştur. Test sayısının 498'den 503'e yükseldiğini ve Selenium sayısının 10 olduğunu Chrome üzerinden doğrula. Eski XML sonuçlarını mükerrer sayma.

Dashboard otomatik güncellenmiyorsa nedenini raporla. Mevcut testleri ve tasarımı koru. PDD kayıtlarını güncelle, geçici süreçleri kapat.

Jenkins, AI Agent, deploy ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
