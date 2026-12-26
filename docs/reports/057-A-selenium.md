# PDD-057-A — 26.12.2026

[Özgün prompt](../prompts/057-A-selenium.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md)

Surefire GirisE2E sonucunda 5 PASS, 0 hata, 0 başarısız, 0 atlanan test kaydetti. Maven BUILD SUCCESS verdi. Dış PowerShell çıktı filtresi 1 koduyla sonlandı. Geçici PostgreSQL durdu. 447 birim ve 46 entegrasyon testi değiştirilmedi ve çalıştırılmadı.

Mevcut Vite üzerinden headless Chrome, GirisPage ve WebDriverWait kullanıldı. Giriş isteğinin gövdesi MockMvc ile Spring güvenlik zinciri ve geçici PostgreSQL üzerinden işlendi. Canlı HTTP bağlantısı ve CORS doğrulanmadı. Spring Boot sunucusu başlatılmadı.

JaCoCo index.html ve jacoco.xml backend/target/site/jacoco altında mevcut. [PDD-050](050-junit-jacoco-raporu.md) 0.8.13 prepare-agent ve report hedeflerini elle çağırıyor. POM içinde otomatik rapor üretimi yok. Mevcut çıktılar E2E kapsamını göstermez. Raporlar yeniden üretilmedi.
