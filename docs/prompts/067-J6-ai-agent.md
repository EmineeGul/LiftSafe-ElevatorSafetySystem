PDD-067-J6: Jenkins #60 fixture_database BLOCKED hatasını çöz.

- #60 Console Output ve execution-results.json kayıtlarını incele.
- backend/integration.ps1 -AiAgent, ai-agent/isolated.ps1 ve fixture hazırlama kodunu kontrol et.
- Başarılı yerel J5 ile Jenkins SYSTEM hesabındaki yürütmeyi karşılaştır.
- PostgreSQL bağlantısı, geçici port 55557, kullanıcı yetkileri, Flyway, fixture SQL ve ortam değişkenlerini inceleyerek kesin kök nedeni belirle.
- Yalnızca tespit edilen sorunu düzelt. Güvenli hata detaylandırması ekle.
- Mevcut 5 senaryoyu yeniden kullanarak izole yürütmeyi doğrula. Yeni Groq çağrısı yapma.
- SQLite, Quality Gate ve geçici süreç temizliğini doğrula.
- PDD-J6 raporu ve izlenebilirlik kayıtlarını güncelle.

Tüm testleri tekrar çalıştırma. Jenkins build, Git, deploy veya gerçek DB değişikliği yapma. Minimum token kullan. Kesin kök neden ve READY/BLOCKED sonucunu kısa raporla.
