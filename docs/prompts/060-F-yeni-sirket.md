Önceki PDD-060-F/G çalışması bilgisayarın kapanması nedeniyle yarıda kesilmiş olabilir.

- Önce git diff, PDD raporları, migration geçmişi, test sonuçları, dosyalar ve çalışan süreçleri incele.
- Tamamlanan işlemleri tekrarlama. Yarım kalan değişiklikleri güvenli şekilde tamamla. Mevcut geliştirmeleri geri alma.
- V28/V29 uygulanmışsa tekrar uygulama. Eksikse izole DB doğrulaması ve yedek sonrasında uygula.
- Yarım şirket/yönetici kayıtlarını ve geçici test verilerini kontrol et. Gerçek kayıtları silme.
- JSX düzeltmesini ve frontend build sonucunu doğrula.
- Gerçek şirket oluşturma API'sini, atomik transaction, rollback, mükerrer kayıt koruması, yönetici hesabı, abonelik, kota, belge ve Audit Log işlemlerini tamamla.
- Chrome'da Stitch uyumu, responsive düzen, şirket oluşturma, yeni yönetici girişi ve şirket izolasyonunu doğrula.
- Eksik anlamlı JUnit ve entegrasyon testlerini yaz. Önceden eklenen testleri tekrarlama.
- Mevcut 454 birim, 53 entegrasyon ve 10 Selenium testini koru.
- Tüm birim ve entegrasyon testlerini çalıştır. JaCoCo HTML/XML ve Quality Dashboard'u güncelle. Selenium sonuçlarını eski çalışma olarak etiketle.
- JaCoCo kapsam düşüşünün rapor birleştirme kaynaklı olup olmadığını kontrol et.
- PDD-E/F/G, README ve izlenebilirliği güncelle. Tüm kontroller başarılıysa CLOSED, eksik varsa PARTIAL bırak.
- Geçici test verilerini ve yalnızca ilgili geçici süreçleri temizle.

Yeni Selenium testi, AI Agent, Jenkins, deploy ve Git işlemi yapma. PDD-058/059 durumlarını koru. Minimum token kullan. Kurtarılan, tamamlanan ve eksik kalan işlemleri kısa raporla.
