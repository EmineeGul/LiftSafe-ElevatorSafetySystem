# PDD-078-A · Türkçe ajan paneli · 31.12.2026

[İstek](../prompts/078-A-panel.md) · [Başlatıcı](../../ai-agent/panel.cmd) · [Panel](http://localhost:8501) · [Çalıştırıcı](../../ai-agent/panel/worker.py)

Proje kökünden PowerShell ile `.\ai-agent\panel.cmd` çalıştırılır. Python 3.12 ve ilk kurulumda paket erişimi gerekir. Streamlit 1.69.0 kullanıcıya özel sanal ortamda, 127.0.0.1:8501 üzerinde CORS ve XSRF korumasıyla çalışır.

Jenkins arşivleri salt okunur. Panel, tamamlanmış LiftSafe-CI-CD arşivindeki JUnit ve JaCoCo kanıtlarını yerel kaynak ve gereksinimlerle karşılaştırır. Yerel dosyalar eski revizyondan farklı olabilir. Arşiv görünümü özgün sonuçları gösterir. Yerel PASS yalnız seçilen işlemi kapsar. Canlı HTTP senaryoları, Quality Gate ve yayın Jenkins’te kalır.

Çevrimdışı işlem inventory, analysis ve failures fonksiyonlarını çağırır. Üretim için işlem ortamında GROQ_API_KEY ve arayüz onayı gerekir. ci.generate ve proposals.verify kullanılır. En fazla üç çağrı ve çağrı başına 2500 token. Docker doğrulaması öncesinde anahtar ortamdan çıkarılır. Kullanım bilgisi eksikse yalnız bilinen token sayısı gösterilir. Yeni test üretiminden sonra aynı arşiv için bekleyen öneri seçilebilir.

Manuel işlemler Windows dosya kilidiyle sıralanır. Jenkins durumu başlangıçta ve adım sınırlarında kontrol edilir. Aktif veya doğrulanamayan build işlemi engeller. Bu kontrol Jenkins’i kilitlemez, adım sırasında başlayan build devam eden adımı kesmez. Raporlar ve panel.sqlite3 %LOCALAPPDATA%\LiftSafePanel içinde ayrıdır. Ajan geçmişi salt okunur açılır. Uygulama portları ve ana DB kullanılmaz.

Chrome 159 ile yedi bölüm ve çevrimdışı çalıştırma doğrulandı. #71 arşivi 665 test, 279 doğrulanmış, 49 kısmi, 47 eksik gereksinim gösterdi. Yerel analiz 3/3 adımı yaklaşık 1 saniyede tamamladı. #71 Gate BLOCKED, Docker doğrulaması engellenmiş. Üç çağrı ve 904 bilinen token arşive aittir. #69 hata analizi tek Selenium hatasıyla FAIL. İlk kaynak eşleştirme hatası giderildi. Groq ve yeni Docker mutasyonu çalıştırılmadı.

Panel PID 30216 açık. Mevcut 8085 PID 43948 ve 5175 PID 24200 korundu. Spring Boot veya Vite başlatılmadı.
