PDD-090-B: 090-A analizini esas alarak mevcut 488 unit testi yaklaşık 220 anlamlı teste düşürmeyi hedefle.



Amaç: Lisans YDG dersi seviyesinde, öğrencinin anlayabileceği ve sınavda açıklayabileceği sade testler.

- Aynı davranışı doğrulayan, gereksiz getter/setter, tekrarlı mock ve düşük değerli testleri belirle.
- Birim ve entegrasyon katmanlarında gereksiz tekrarları incele.
- JUnit 5, temel Mockito ve Arrange–Act–Assert kullan.
- Basit Türkçe ASCII test isimleri ve kısa öğretici Türkçe yorumlar kullan.
- Boş alan, geçersiz veri, doğru veri, kayıt, güncelleme, hata, yetki ve temel iş kurallarına odaklan.
- Karmaşık assertion, reflection ve gereksiz yardımcı metotları mümkün olduğunca sadeleştir.
- Parametreli testleri anlamlı veri çeşitliliği için kullan; test sayısını yapay olarak düşük göstermek için kullanma.
- Her kaldırılan test için gerekçe ve kalan doğrulama kanıtını kaydet.
- JWT, şirket izolasyonu, yetkilendirme, veri bütünlüğü ve kritik iş kurallarını koru.
- 220 hedefi güvenli değilse mümkün olan en düşük güvenli sayıya ulaş ve gerekçesini açıkla.

Entegrasyon, Selenium ve Python testlerine şimdilik dokunma.



JaCoCo, AI Agent, Jenkins, Quality Gate, otomatik PR, SQLite, Docker, paralel Selenium, FAST/FULL ve deployment mantığını koru. Test sayısı eşiklerini sessizce düşürme; gerekli değişiklikleri gerekçeleriyle final aşamasına bırak.



Unit testlerini çalıştır. Önceki ve sonraki test sayısını, JaCoCo satır/dal kapsamını, kaldırılan testleri ve gereksinim eşlemelerini karşılaştır. Kapsam kaybını gizleme.



docs/reports/090-B-unit.md, README ve prompt izlenebilirlik kayıtlarını güncelle.



Groq, tam Jenkins build, deploy, migration, commit ve push yapma. Minimum token kullan.
