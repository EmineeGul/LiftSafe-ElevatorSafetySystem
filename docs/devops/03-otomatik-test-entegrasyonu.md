# Otomatik test entegrasyonu

PDD-017 · Maven Surefire XML üretir. Backend Unit Test aşamasının post / always bloğundaki JUnit adımı `backend/target/surefire-reports/TEST-*.xml` dosyalarını başarısızlıkta da yayımlamayı dener. Maven sıfırdan farklı çıkış kodu döndürürse paketleme ve frontend aşamaları atlanır. [Yerel 113/113 sonucu](../testing/03-test-sonuclari.md) Jenkins üzerinde doğrulanmadı.
