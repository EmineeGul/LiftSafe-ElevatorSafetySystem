PDD-059-F: PDD-058/059 kapsamında geliştirilen backend işlevlerini incele. Eksik anlamlı JUnit ve entegrasyon testlerini yaz.

- SUPER_ADMIN yetkilendirmesi ve diğer rollerin erişim engeli.
- Şirket izolasyonu, KPI, istatistik ve kota hesaplamaları.
- Arama, filtreleme, sıralama ve sayfalama.
- Şirket aktifleştirme, pasifleştirme, askıya alma ve gerekçe doğrulaması.
- Audit Log, teknik kayıt koruması ve dışa aktarma.
- V26/V27 migration doğrulaması.

Mevcut 447 birim, 46 entegrasyon ve 10 Selenium testini koru. Mükerrer test yazma. İzole PostgreSQL kullan, ana DB'ye dokunma.



Tüm birim ve entegrasyon testlerini çalıştır. JaCoCo HTML/XML raporlarını ve python backend/quality.py ile Quality Dashboard'u güncelle. Mevcut Selenium sonuçlarını eski çalışma olarak doğru etiketle.



PDD-059 canlı doğrulama ve Stitch uyumunu kontrol et. Başarılıysa kapat. PDD-058 açık kalsın. PDD, README ve izlenebilirliği güncelle.



Yeni Selenium testi, AI Agent, Jenkins, deploy ve Git işlemi yapma. Mevcut süreçleri koru. Minimum token kullan, kısa rapor ver.
