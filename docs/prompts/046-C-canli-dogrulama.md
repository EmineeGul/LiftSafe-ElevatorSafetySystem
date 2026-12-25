PDD-046-C — Migration ve canlı entegrasyon doğrulaması.

- AGENTS.md ve PDD-046-A/B kayıtlarını oku.
- V16 migration'ı önce izole PostgreSQL ortamında doğrula; mevcut verileri koru.
- Başarılıysa geliştirme veritabanına uygula.
- Backend ve frontend başlat.
- API, şirket izolasyonu, rol yetkileri, istatistikler, grafikler, filtreler, sekmeler, uyarılar ve sayfalamayı doğrula.
- Boş ve dolu veri durumlarını kontrol et; sahte üretim verisi ekleme.
- Yalnızca tespit edilen hataları düzelt.
- Gereksiz test, build ve refactor yapma.
- Başlattığın süreçleri kapat; 8085 ve 5175 boş kalsın.
- Promptu PDD-046-C olarak arşivle; rapor, indeks ve izlenebilirliği güncelle.
- PDD-045 PARTIAL, PDD-046 AÇIK kalsın.
- Commit/push yapma, sonraki aşamaya geçme.

Minimum token kullan. PASS/PARTIAL/FAIL olarak kısa raporla.
