# [PDD-034](../prompts/034-bakim-detay-unit-testleri.md) · Bakım Detay Unit Testleri

Mevcut iki sınıfa 8 JUnit 5 ve Mockito test metodu eklendi. Parametreli örneklerle 15 yeni çalıştırma yapıldı. `mvn.cmd test` bir kez çalıştırıldı. Surefire kayıtları sınıf ve test adıyla karşılaştırıldı. Önceki 241 test korundu. **256/256 başarılı**, 0 başarısızlık, 0 hata, 0 atlama. Üretim kodu değişmedi.

Servis yetkisi, 404, filtre doğrulama, şirket ve belge kapsamı, plan kopyası, süreç veri kaynakları ve geçmiş sayfalaması sınandı. JDBC taklidi sorguyu, parametreleri ve DTO eşleyici seçimini doğrular. PostgreSQL satırları ve DTO alanlarının gerçek eşlemesi çalıştırılmadı. Süreç görünümü ve madde değerlendirme sayıları frontend kapsamında kaldı.

Sunucu başlatılmadı. 8085 ve 5175 boş.
