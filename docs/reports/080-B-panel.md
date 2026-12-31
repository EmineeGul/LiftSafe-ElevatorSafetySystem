# PDD-080-B · Panel ve test hazırlığı · 31.12.2026

[İstek](../prompts/080-B-panel.md) · [080-A deney raporu](080-A-jenkins.md) · [Yerel kanıt özeti](080-A-local.json) · [Ölçümler](080-B-timing.json)

## Chrome 159 · PASS

Açık [panelde](http://127.0.0.1:8501) ChromeDriver ile iki bölümün görünür metni denetlendi. İlk kontrolde PowerShell Türkçe arama dizgilerini bozdu. Unicode ile iki kontrol de geçti.

- **Hata analizi** seçili Jenkins #73 kaydını yerel deneyden ayırıyor. PDD-080-A FR-17 S4 için beklenen 200/404, gerçekleşen 200/200, disclosed=true, BK-1, kapatılan şirket filtresi ve onarım önerisi göründü. Genel hata kaydında kanıt yoksa nedenin doğrulanmadığı belirtiliyor.
- **Dağıtım ve rollback** Jenkins arşivlerinin işlem sonundaki durumlarını gösteriyor. #73 green PASS, SHA d4f8c2ef2e59d9beacab3c32577077a4df9e4c39. Ayrı yerel bölümde blue HTTP 503 → VERIFIED → green HTTP 200 göründü. İzole deneyin SHA’sı raporda yok. Panelde kaydedilmedi olarak belirtiliyor.

Yerel özet, önceki rapordaki gerçek bulgulardan aktarıldı. Deney yeniden çalıştırılmadı. PDD-077-A çalışma alanında bulunamadı. Optimizasyonlar istenen maliyetlere, 080-A’ya ve test koduna dayanıyor.

## Testler

LiftSafeIT aynı rastgele sınıf parolasının BCrypt özetini bir kez hesaplayıp parametreli INSERT ile kullanıyor. Her testin verileri, oturumu ve gerçek giriş doğrulaması ayrı. FinansIT kendi şemasında en fazla dört bağlantılı HikariCP kullanıyor. Aynı havuz işlem yöneticisine bağlı ve sınıf sonunda kapanıyor. Selenium her testte yeni parola, profil ve sürücü oluşturuyor. Aynı testte aynı parolanın özeti tekrar kullanılıyor. Vite hazır sinyali ve DOM koşulları 100 ms aralıkla kontrol ediliyor. Zaman aşımı ve güvenlik ayarları değişmedi.

Yerel Maven süreleri saniye cinsinden. Entegrasyon için backend/integration.ps1, Selenium için aynı betik -C3 ile çalıştırıldı. Tüm koşularda hata, başarısız ve atlanan sıfır.

| Grup | Önce | İlk sonra | Ayrı tekrar |
|---|---:|---:|---:|
| FinansIT (8) |20,78|4,350|2,959|
| LiftSafeIT (118) |44,17|54,33|36,24|
| Pdd044MigrationIT (2) |5,660|6,824|4,835|
| Entegrasyon Maven (128) |73|77|52,173|
| DenetimKullaniciE2E (10) |64,23|54,29|—|
| C3 Maven |71|61|—|

İlk entegrasyon tekrarı Chrome panel kontrolüyle çakıştı ve yeniden derleme içerdi. Ayrı tekrarda da derleme vardı. İlk yavaşlamanın kesin nedeni bilinmiyor. C3 sınıf süresi %15,5 kısaldı. Bunlar tekil ölçümler, tam CI kazanımı ölçülmedi.

Panel birim testleri 2/2. #73 envanteri 488 + 128 + 50. Test, assertion ve Gate eşiklerinde azaltma yok. Tam 666 test, Jenkins, Groq ve dağıtım çalıştırılmadı.

## Süreçler

Başlangıçta 8085 ve 5175 boştu. C3 için PowerShell → cmd → Maven JVM → cmd → Surefire Spring Boot → node e2e.mjs 8085 zincirleri (TSİ) aşağıda.

- Önce 49452 → 29820 → 47564 → 18976 → 49104 (15:19:37) → 51736 (15:19:57).
- Sonra 17324 → 51792 → 50664 → 41956 → 41476 (15:22:51) → 49268 (15:23:11).

İlk ölçümde izleme dosyasına yazma çakıştı. Maven BUILD SUCCESS ve E2E süreç günlüğü kontrol edildi. İkinci izlemede kayıtlar bellekte toplandı. İki zincir de kapandı. 42968 Chrome PID’si daha sonra farklı başlangıç zamanlı conhost için kullanıldı, müdahale edilmedi. Vite kilit dizini boş, 8085 ve 5175 boş. Panel PID 32828 açık. 8185 release.json SHA değişmedi.
