# PDD-032 – Yeni Bakım Planlama Unit Testleri

[Özgün prompt](../prompts/032-yeni-bakim-planlama-unit-testleri.md) · [Test envanteri](../testing/02-unit-test-envanteri.md)

19 Aralık 2026 · Backend dizininde `mvn.cmd test` ile **BUILD SUCCESS**. Surefire XML toplamı 217 mevcut ve 24 yeni çalıştırma ile 241/241 başarılı. Failures 0, errors 0, skipped 0. Yeni 12 metodun 4’ü parametreli.

BakimPlanlamaServisiTest, JUnit 5 ve Mockito ile gerçek servisi sabit İstanbul saatinde çalıştırır. Başarılı akışta gerçek repository ve taklit JdbcTemplate kullanıldı. İstek modelinde numara ve süre alanı yoktur. Java sıra değerinden numara üretir, dolu numarayı atlar ve süreyi saatlerden hesaplar.

FR-16 ve DR-06 için plan, şablon, belge ve geçmiş parametreleri, NFR-08 için şirket kapsamı ve tekrar gönderim, BR-08 için sınır ve kesişimler sınandı. SQL filtreleri ve yazma çağrıları incelendi. Aynı boş sonuca yol açan erişim ve şablon retleri servis düzeyinde birleştirildi.

Üretim hatası saptanmadı. İlk koşuda geçersiz belge için testteki 400 beklentisi mevcut 415 davranışına göre düzeltildi. Üretim kodu ve mevcut testler değişmedi.

## Doğrulama sınırları

PostgreSQL entegrasyonunda yabancı şirket, pasif ve arşivli kaynaklar, teknisyen rolü, uygunsuz aktif asansör ve şablon eşleşmesini gerçek satırlarla doğrula. Daha geç plan eklendiğinde ilk açık görev, son bakım, periyot ve uygunluğun korunduğunu kontrol et. Sonuç ve gerçek tarihlerin boşluğunu, işaretlenmemiş şablon kopyasını, UNIQUE, eşzamanlı kilitleme ve belge hatasında rollback davranışını sına.

Spring Boot bağlamı, sunucu, Flyway ve gerçek veritabanı çalıştırılmadı. Git ve GitHub kullanılmadı.
