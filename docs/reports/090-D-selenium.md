# PDD-090-D · YDG Selenium testleri

2027-01-01 · [Ortak istek](../prompts/090-CD-testler.md) · [Entegrasyon raporu](090-C-integration.md)

**FULL 30/30, FAST 18/18 geçti.** FAST, FULL içindeki 18 senaryoyu yeniden çalıştırdı. Toplam 30 farklı test var. Önceki 50 testten 21’i çıkarıldı, boş giriş formu için bir test eklendi. Mevcut testler birleştirilmedi.

| Ölçüm | Önce | Sonra | Fark |
|---|---:|---:|---:|
| FULL A | 20/20 | 17/17 | −3 |
| FULL B | 30/30 | 13/13 | −17 |
| Hata, başarısız, atlanan | 0 | 0 | 0 |
| Satır | 3738/6281 (%59,51) | 3043/6281 (%48,45) | -695 (-11,07 puan) |
| Dal | 1551/4684 (%33,11) | 1151/4684 (%24,57) | -400 (-8,54 puan) |

## Ders örnekleri ve kayıplar

- GirisE2E.bosGirisAlanlariUyariVerir gönder düğmesinin etkinliğini kontrol eder, boş gönderir ve iki uyarının tam metnini okur. basariliGiris doğrudan findElement ve sendKeys kullanır. asansorGuncellenir mevcut adı clear ile siler, yeni adı gönderir ve kayıtlı sonucu doğrular.
- Yanlış parola, zorunlu değişiklik, oturum bitişi, yabancı şirket verisinin gizlenmesi, yetkisiz yönlendirme ve API 401 kontrolü kaldı. Bakım planında URL beklenir. Arama ve temizleme, mükerrer kod, arşiv, kritik arıza, denetim, rol değişimi, son yönetici ve ödeme tekrarı temsil ediliyor.
- Teknik bulgu ve çözüm varyasyonları, bazı belge ve fatura işlemleri, merkezi filtre, fiyat ve politika ekranları artık bağımsız tarayıcı testlerine sahip değil. API ve birim sonuçları bu arayüzlerin çalıştığını kanıtlamaz. Özellikle asansör belgesi yükleme ve arıza düzenleme ekranlarında gerileme kaçabilir.
- Ortak kurulumda geçici kullanıcı, ChromeDriver, WebDriverWait ve veritabanı hazırlığı kaldı. Bazı karmaşık formlarda JavaScript, Select veya SQL ile son durum kontrolü hâlâ gerekli. Oturum süresi, yetki ve şirket ayrımı kontrolleri için bu yardımcıları koruduk.

## Çalıştırma ve süreç kaydı

[İzolasyon betiği](../../backend/integration.ps1) her koşuda -E2E -Coverage ile A ve B gruplarında paralel çalıştı. Her grup kendi geçici PostgreSQL kümesini, Chrome profillerini ve Vite önbelleğini kullandı. A 127.0.0.1, B 127.0.0.2 üzerinde 8085 ve 5175 portlarını kullandı. [FAST seçimi](../../ai-agent/selenium.json) ile iki grubun Surefire sonuçları birebir eşleşti. Regression67 içindeki üç metot da FULL içinde kaldı. CI'nın 50 test şartı değiştirilmedi.

JaCoCo yüzdeleri yalnız FULL gruplarının selenium ve selenium-b oturumları birlikte okunarak hesaplanan Java kapsamıdır. Tarayıcıdaki JavaScript kapsamı ölçülmedi. Yerel kanıtlar backend/target altında 090d-before.xml, 090d-after.xml ve grup klasörlerindeki run.log ile Surefire XML dosyalarıdır.

Spring Boot, Maven tarafından açılan Surefire JVM içinde çalıştı. Vite komutu node e2e.mjs 8085 idi. Önce tarayıcı ve servis kapatıldı, Vite giriş akışı kapatılarak normal çıkış beklendi. PostgreSQL her grubun finally adımında durduruldu. Windows süreç tablosunda PID ve başlangıç zamanı birlikte karşılaştırıldı. Altı grupta eşleşen canlı süreç, Vite command-lock kaydı veya 8085 ve 5175 üzerinde dinleyici kalmadı.

| Koşu | Maven PID | Spring PID · UTC | Vite PID · UTC | Son durum |
|---|---:|---|---|---|
| before A | 20564 | 11260 · 17:19:59.748Z | 54348 · 17:20:19.729Z | Kapandı |
| before B | 61500 | 55608 · 17:19:59.714Z | 27664 · 17:20:19.684Z | Kapandı |
| after A | 46708 | 51800 · 17:23:35.968Z | 17168 · 17:23:56.227Z | Kapandı |
| after B | 35540 | 25852 · 17:23:36.266Z | 12644 · 17:23:56.637Z | Kapandı |
| fast A | 65392 | 41040 · 17:25:51.458Z | 39280 · 17:26:08.338Z | Kapandı |
| fast B | 33468 | 57628 · 17:25:51.034Z | 64320 · 17:26:08.182Z | Kapandı |

## Senaryo kaydı

Eski metotlar solda, kalan testlerin kaynak bağlantıları sağda. Çıkarılan satırlar artık bağımsız doğrulama sağlamıyor. Yeni test ayrı gösterildi.

### BakimArizaE2E · 10 → 5

| Önceki metot | Adet | Güncel durum |
|---|---:|---|
| talimatliPlan | 1 | Çıkarıldı |
| planDuzenle | 1 | [planDuzenle](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L39) |
| personelCakismasi | 1 | [personelCakismasi](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L69) |
| bakimTamamla | 1 | [bakimTamamla](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L85) |
| planGecmisi | 1 | [planGecmisi](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L106) |
| kritikAriza | 1 | [kritikAriza](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L117) |
| arizaDuzenle | 1 | Çıkarıldı |
| teknikBulgu | 1 | Çıkarıldı |
| acikKalir | 1 | Çıkarıldı |
| cozum | 1 | Çıkarıldı |

### DenetimKullaniciE2E · 10 → 4

| Önceki metot | Adet | Güncel durum |
|---|---:|---|
| guvenlikPlani | 1 | [guvenlikPlani](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L58) |
| denetciUygunlugu | 1 | Çıkarıldı |
| bulguVeKontrolListesi | 1 | Çıkarıldı |
| kritikUyari | 1 | [kritikUyari](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L80) |
| tamamlananSonuc | 1 | Çıkarıldı |
| sirketHesapDurumu | 1 | Çıkarıldı |
| merkeziFiltre | 1 | Çıkarıldı |
| kotaSiniri | 1 | Çıkarıldı |
| rolVeYetki | 1 | [rolVeYetki](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L112) |
| sonYoneticiAudit | 1 | [sonYoneticiAudit](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L143) |

### GirisE2E · 20 → 17

| Önceki metot | Adet | Güncel durum |
|---|---:|---|
| oturumSuresiDolar | 1 | [oturumSuresiDolar](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L154) |
| teknisyenAsansorYonetemez | 1 | [teknisyenAsansorYonetemez](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L168) |
| pasifHesapReddedilir | 1 | [pasifHesapReddedilir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L178) |
| yabanciSirketKaydiGizlenir | 1 | [yabanciSirketKaydiGizlenir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L187) |
| geciciParolaTekrarKullanilamaz | 1 | [geciciParolaTekrarKullanilamaz](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L202) |
| asansorOlusturulur | 1 | [asansorOlusturulur](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L215) |
| asansorGuncellenir | 1 | [asansorGuncellenir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L224) |
| mukerrerKodReddedilir | 1 | [mukerrerKodReddedilir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L239) |
| asansorArsivlenir | 1 | [asansorArsivlenir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L248) |
| belgeYuklenir | 1 | Çıkarıldı |
| Yeni | 0 | [bosGirisAlanlariUyariVerir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L262) |
| asansorFiltreleme | 1 | [asansorFiltreleme](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L278) |
| bakimPlanlama | 1 | Çıkarıldı |
| arizaOlusturma | 1 | Çıkarıldı |
| kullaniciOlusturma | 1 | [kullaniciOlusturma](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L293) |
| kullaniciDetayi | 1 | Çıkarıldı |
| basariliGiris | 1 | [basariliGiris](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L308) |
| hataliGiris | 1 | [hataliGiris](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L319) |
| cikis | 1 | [cikis](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L327) |
| yetkisizErisim | 1 | [yetkisizErisim](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L335) |
| zorunluParola | 1 | [zorunluParola](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L347) |

### PlatformE2E · 10 → 4

| Önceki metot | Adet | Güncel durum |
|---|---:|---|
| genelBakis | 1 | Çıkarıldı |
| sirketVeIlkYonetici | 1 | [sirketVeIlkYonetici](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L41) |
| detayKotalari | 1 | Çıkarıldı |
| askidaAudit | 1 | [askidaAudit](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L73) |
| paketFiyati | 1 | Çıkarıldı |
| abonelikKotasi | 1 | [abonelikKotasi](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L98) |
| faturaVergisi | 1 | Çıkarıldı |
| odemeTekrari | 1 | [odemeTekrari](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L115) |
| parolaPolitikasi | 1 | Çıkarıldı |
| merkeziAudit | 1 | Çıkarıldı |

