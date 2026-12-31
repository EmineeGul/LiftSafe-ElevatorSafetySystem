# PDD-076-B · Hedefli doğrulama · 31.12.2026

[İstek](../prompts/076-B-optimizasyon.md) · [Başlangıç ölçümleri](076-A-analiz.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-076-b)

## #70

rejected.json ilk HTTP 400 json_validate_failed sonrasında toplam üç çağrı gösteriyor. Beş senaryo geçti. proposals.json DR-01 Mockito önerisini unsafe_or_invalid_assertion ile reddetti. Eski render satır başı ve sonu boşluklarını ayıkladıktan sonra bile izinli iki Java gövdesinden biriyle eşleşme bulamadı. Ham metin saklanmadığından hangi karakterin veya ifadenin farklı olduğu bilinmiyor. Gate BLOCKED doğru davranıştı.

[Üretim](../../ai-agent/proposals.py) kapalı value ve expected listeleri kullanıyor. Doğru seçim yerel şablon ve mevcut render kontrolünden geçiyor. Sadece biçim ve seçim hataları için kalan bütçede tek tekrar var. #70 gibi üçüncü çağrıda ret olursa dördüncü çağrı yapılmaz. Kota ve bağlantı hatası bu tekrarı tetiklemez. Docker doğrulaması, SQLite geçmişi ve Gate korunuyor.

## Yerel ölçüm

| İşlem | Önce | Sonra |
|---|---:|---:|
| İkinci çevrimdışı Maven package yerine SHA-256 hesaplama, kopyalama ve doğrulama | 18,334 sn | 0,426 sn |
| İki sınıftan iki Chrome testi, Maven toplamı | 39,860 sn | 35,667 sn |
| Spring / Vite başlangıç sayısı | 2 / 2 | 1 / 1 |

Tek örneklerdir. Ayrı ölçümler tam build kazanımı olarak toplanmamalı. Hatalı SHA reddedildi. İzole JAR ile gerçek oturum senaryosu 6,74 sn sürdü. Önceki sabit bekleme tek başına 7 sn idi. Altı saniyelik TTL sonrası sınırlı sorgulama HTTP 200 → 401 ve kimlik dönmediğini doğruladı.

rolVeYetki ve pasifHesapReddedilir iki koşuda da 2/2 geçti. Sunucular yalnız aynı izole Surefire sürecinde paylaşılır. JUnit kök kapanışında Vite durur. Her testte yeni Chrome, profil ve kullanıcı korunur. Parola özeti Chrome açılışıyla eşzamanlı hesaplanır. Chrome maliyeti ayrı ölçülmedi. Tam 50 testte paylaşılan Spring durumunun sınıflar arası etkisi henüz sınanmadı.

11 hedefli Python testi geçti. Gerçek ağsız Docker kontrolünde yerel TEKNISYEN Mockito şablonu geçti ve mutasyonu yakaladı. [Jenkinsfile](../../Jenkinsfile) Groovy ayrıştırması ve statik kontroller geçti. Aynı ajanda backend paketleme ve frontend derleme ayrı dizinlerde paralel, testlerden önce birleşiyor. Test seçimi, 665 test hedefi, JaCoCo, Quality Gate ve deploy koşulları değiştirilmedi. Canlı Groq, tam paket, Jenkins ve deploy çalıştırılmadı.

## Süreçler

Yerel saat. mvn.cmd test -B -Pe2e -Dtest=DenetimKullaniciE2E#rolVeYetki,GirisE2E#pasifHesapReddedilir ve node e2e.mjs 8085 kullanıldı.

- Önce PowerShell 2080 → cmd 48468 → Maven 748 → cmd 41152 → Spring 50792 (11:04:04) → Vite 43488 (11:04:24), 42332 (11:04:36).
- Sonra PowerShell 24456 → cmd 35868 → Maven 20352 → cmd 22764 → Spring 43696 (11:05:34) → Vite 46824 (11:05:53).
- İzole AI PowerShell 13032 → java -cp agent-app.jar AgentHost.java, PID 41000 (11:08:36), kapanışta sıfır alt süreç.

Test süreçleri kapandı, frontend command-lock kalmadı. 8085 ve 5175 başlangıç ve kapanışta boş.
