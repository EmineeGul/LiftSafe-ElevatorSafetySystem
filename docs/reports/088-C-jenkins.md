# PDD-088-C · 01.01.2027

[Özgün istek](../prompts/088-C-jenkins.md) · [#81](http://127.0.0.1:8080/job/LiftSafe-CI-CD/81/) · [Pipeline](../../Jenkinsfile) · [Seçim](../../ai-agent/selenium.json)

## Başlangıç ve ölçüm

Jenkins #81 SUCCESS. pipeline-graph-view-tree.v3.json üst aşamalarının toplamı 408,784 sn. Kuyruk ve aşamalar arası süreler hariç.

| Aşama | Sn | Aşama | Sn |
|---|---:|---|---:|
| Tool Install | 0,131 | Checkout | 6,275 |
| Build | 15,431 | Unit | 18,096 |
| Integration | 71,666 | Selenium | 197,682 |
| Coverage | 6,800 | AI Agent | 54,117 |
| Dashboard | 1,423 | Gate | 1,938 |
| Deploy | 32,473 | Post | 2,752 |

İki yerel PowerShell sürecinin başlatılmasından ikisinin de kapanmasına kadar ölçülen Selenium süreleri FAST 74,72 sn (9+9), FULL 123,68 sn (20+30). #81'e göre FULL farkı 74 sn. Yerel hesap ve Jenkins SYSTEM farklı koşullarda çalıştığı için bu tek ölçüm Jenkins kazancını garanti etmez. Integration iki grupla aynı anda planlandı. Üçlü yük ve uçtan uca FAST 3–4 dk, FULL 5–6 dk hedefleri Jenkins üzerinde ölçülmedi.

## Selenium kapsamı

Kritik seçim kimlik, yetki, şirket ayrımı, oturum, kritik arıza, bakım, denetim ve finans risklerini kapsıyor. FULL her iki sütunu çalıştırır.

| Grup / sınıf | Kritik (18) | Tamamlayıcı (32) |
|---|---|---|
| A / GirisE2E | basariliGiris, hataliGiris, yetkisizErisim, pasifHesapReddedilir, zorunluParola, yabanciSirketKaydiGizlenir, teknisyenAsansorYonetemez, asansorOlusturulur, oturumSuresiDolar | asansorGuncellenir, kullaniciOlusturma, asansorFiltreleme, belgeYuklenir(Path), asansorArsivlenir, arizaOlusturma, cikis, geciciParolaTekrarKullanilamaz, kullaniciDetayi, mukerrerKodReddedilir, bakimPlanlama |
| B / BakimArizaE2E | bakimTamamla, personelCakismasi, kritikAriza | acikKalir, planDuzenle, teknikBulgu, cozum, talimatliPlan, arizaDuzenle, planGecmisi |
| B / DenetimKullaniciE2E | rolVeYetki, sonYoneticiAudit, kritikUyari | sirketHesapDurumu, tamamlananSonuc, kotaSiniri, merkeziFiltre, bulguVeKontrolListesi, denetciUygunlugu, guvenlikPlani |
| B / PlatformE2E | sirketVeIlkYonetici, odemeTekrari, abonelikKotasi | merkeziAudit, faturaVergisi, genelBakis, askidaAudit, paketFiyati, parolaPolitikasi, detayKotalari |

Tam mükerrerliği kanıtlanmış test yok. arizaOlusturma normal öncelik ve kayıt başlığını, kritikAriza ek onayı ve kayıtlı gerekçeyi denetler. kotaSiniri kullanıcı ekleme kapasitesini, abonelikKotasi özel kota tanımını sınar. Hiçbir test veya assertion kaldırılmadı.

## Yerel doğrulama

| Kontrol | Sonuç |
|---|---|
| Unit / integration | PASS 488 / 128, geçici PostgreSQL kapandı |
| Selenium FAST / FULL | PASS 18 / 50, sıfır atlama |
| Python | PASS 72/72 her iki modda |
| FULL kimlikleri | PASS 666 JUnit kimliği #81 inventory.json ile aynı |
| FAST seçimi | PASS 634 JUnit ve 72 Python, toplam 706 |
| JaCoCo | PASS dört oturum, 5514/6340 satır ve 3083/4688 dal |
| Jenkins | Groovy sözdizimi PASS. Declarative eklentisi, canlı Gate ve dağıtım çalıştırılmadı. |

İlk kapsam birleştirmesinde farklı derlemelerin sınıf özetleri uyuşmadı. Aynı derlemenin sınıflarıyla iki FULL grubunu tekrarladım. 50/50, 121,79 sn, PostgreSQL portları 52681 ve 52682. Dört oturum uyarısız birleşti. Yerel rapor kontrolünde FULL analiz dosyası oluşturulmadan Python başlatıldığında üç hata çıktı. Pipeline sırasıyla önce analiz üretilip ardından testler ayrı süreçte çalıştırıldığında 72/72 geçti. Test sonuçları bağımsız koşuların toplamıdır. Tam Jenkins, Groq, canlı mutasyon ve dağıtım yapılmadı.

| Koşu | Spring PID | Vite PID | Son durum |
|---|---|---|---|
| FAST | 62768, 61816 | 51488, 62868 | Kapalı |
| FULL ilk | 43872, 23776 | 16096, 61612 | Kapalı |
| FULL tekrar | 63164, 43180 | 62396, 58388 | Kapalı |

Başlangıç zamanı ve süreç ağacı kontrolünde kalan süreç veya Vite command-lock bulunmadı. 8085 ve 5175 boş.

## İzolasyon ve korumalar

- A ve B, ana derlemenin classes kopyasını ayrı Maven dizinlerinde kullanıyor. PostgreSQL kümeleri, portları, parolalar, Vite önbellekleri, Chrome profilleri ve Surefire çıktıları ayrı. Her grup kendi içinde seri. Proje kuralları gereği Spring 8085 ve Vite 5175 sabit. IP adresleri 127.0.0.1 ve 127.0.0.2. FAST DB portları 58016/58015, ilk FULL 60053/60054.
- [Toplama ve doğrulama](../../ai-agent/ci.py) yinelenen çıktıyı reddeder. FULL, unit, integration, selenium, selenium-b JaCoCo oturumlarını ister. Sayı tabanları 488/128/50/72. Kapsam eşikleri ve mutasyon kontrolleri korunur.
- FAST sadece manuel. Seçilen yöntem kümesi eksiksiz eşleşmeli. Yerel AI analizi değişen alanları ve zorunlu senaryoları işaretler. AbonelikController örneğinde geçmiş regresyon listesi boş alınarak 376 senaryodan 246 seçildi. FAST ve DOCS dağıtım, yedek dağıtım yolu, Groq ve FULL kapsam geçmişi dışında tutuldu.
- [DOCS](../../ai-agent/ci_scope.py) için push, boş olmayan izinli yol listesi ve son başarılı FULL ile aynı SHA-256 girdi özeti birlikte gerekli. Kök README.md ile docs/prompts ve docs/reports altındaki doğrudan basit adlı Markdown dosyaları izinli. Gereksinim ve test belgeleri FULL kalır. İlk çalıştırma, eksik referans, karma liste, kod değişikliği, silinen kod ve belirsiz yollar kısayolu açmaz. FAST ve DOCS başarıları sonraki FULL referansı olarak kullanılmaz.
