PDD-090-B2: Mevcut 451 unit testini toplam 100–150 çalıştırmaya düşür. Hedef 125 unit testidir.



Bu çalışma yalnızca mükerrer test temizliği değildir. Unit test stratejisini YDG lisans dersi seviyesine göre yeniden düzenle.

- Her modülün temel işlevlerini temsil eden anlamlı pozitif ve negatif senaryoları seç.
- Doğru veri, boş alan, yanlış veri, kayıt, güncelleme, silme, bulunamayan kayıt ve temel iş kurallarına odaklan.
- Aynı davranışın çok sayıda veri kombinasyonuyla tekrarlandığı testleri azalt.
- Entegrasyon ve Selenium tarafından yeterince doğrulanan davranışların gereksiz unit tekrarlarını kaldır.
- Düşük riskli uç durumları ve aşırı ayrıntılı teknik testleri azalt.
- Temel JUnit 5, Mockito ve Arrange–Act–Assert kullan.
- Testleri kısa, anlaşılır ve öğrencinin açıklayabileceği seviyede yaz.
- Kritik JWT, şirket izolasyonu, yetkilendirme ve veri bütünlüğü senaryolarını koru.
- Testleri birleştirerek sayıyı yapay biçimde düşük gösterme.
- JaCoCo kapsamının belirli ölçüde azalması kabul edilebilir. Gerçek kapsam kaybını ve kaldırılan doğrulamaları açıkça raporla.

100–150 aralığına ulaşmaya çalış. Kritik testler nedeniyle ulaşılamıyorsa engelleri somut olarak belirt.



Unit testlerini çalıştır ve önceki/sonraki test sayısını, JaCoCo kapsamını, kaldırılan testleri ve kalan riskleri raporla.



Entegrasyon, Selenium, Python AI Agent, otomatik PR, Jenkins, Quality Gate, Docker, SQLite ve deployment altyapısını değiştirme. CI eşiklerini final aşamasında yeniden değerlendireceğiz.



docs/reports/090-B2-unit.md, README ve prompt izlenebilirliğini güncelle.



Groq, tam Jenkins build, migration, deploy, commit ve push yapma. Minimum token kullan.
