# PDD-037-E1 – Bakım Şablonu Migration Düzenlemesi

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-037-E, V8 migration içerisindeki bakim_kopyasini_koru() fonksiyonu nedeniyle durduruldu.



Yeni migration oluşturmana izin veriyorum.

## Görev

Mevcut Flyway sıralamasına uygun yeni migration oluştur ve bakim_kopyasini_koru() fonksiyonunu güvenli şekilde güncelle.

- Mevcut V8 migration dosyasını değiştirme.
- Yalnızca başlatılmamış PLANLANDI durumundaki bakımlarda şablon ve kontrol listesi kopyası değişikliğine izin ver.
- Teknik değerlendirme veya kanıt bulunan kayıtlarda şablon değişikliğini engelle.
- Başlatılmış, tamamlanmış ve iptal edilmiş bakımlardaki mevcut korumaları sürdür.
- Bakımın başlatılmasıyla eşzamanlı şablon değişikliği yapılmasına karşı koruma sağla.
- Mevcut verileri ve diğer tetikleyici kurallarını koru.
- Tetikleyiciyi tamamen kaldırma veya devre dışı bırakma.

## Doğrulama

İzole PostgreSQL ortamında migration doğrulaması yap.



Başlatılmamış bakımda izin verilen değişikliği ve korunan kayıtlarda değişikliğin reddedildiğini doğrula.

## Sınırlar

- Yalnızca ilgili migration ve gerekli bağımlılıkları incele.
- Gerçek veritabanına dokunma.
- Backend ve frontend özelliklerini geliştirme.
- Mevcut 294 Unit Testi çalıştırma.
- Uygulama sunucularını başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.
- Oluşturduğun geçici süreçleri kapat.
- Doğrulama başarısızsa başarılı olarak raporlama.

Prompt:



docs/prompts/037-E1-bakim-sablonu-migration.md



Rapor:



docs/reports/037-E1-bakim-sablonu-migration-raporu.md



İlgili indeksleri, migration geçmişini ve veritabanı dokümantasyonunu güncelle.



PDD-037 açık kalsın. Kısa sonuç raporu ver ve dur. E2 veya F aşamasına geçme.
