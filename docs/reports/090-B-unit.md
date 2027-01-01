# PDD-090-B · Birim testlerinin sadeleştirilmesi

2027-01-01 · [Özgün istek](../prompts/090-B-unit.md) · [Başlangıç analizi](090-A-test-analizi.md) · [İzlenebilirlik](../../prompts/traceability.md)

**451/451 geçti.** 35 sınıfta 37 bağımsız çalıştırma azaldı (%7,58). Birim testlerine ait JaCoCo satır ve dal ölçümleri değişmedi. Aşağıdaki örneklerin bir kısmı artık tek başına çalıştırılmıyor.

| Ölçüm | Önce | Sonra |
|---|---:|---:|
| JUnit metodu | 291 | 287 |
| Surefire çalıştırması | 488 | 451 |
| Başarısız / hata / atlanan | 0 / 0 / 0 | 0 / 0 / 0 |
| JaCoCo satır | 2550 / 6281 (%40,60) | 2550 / 6281 (%40,60) |
| JaCoCo dal | 1547 / 4684 (%33,03) | 1547 / 4684 (%33,03) |

Her iki ölçümde backend dizininde aynı 365 üretim sınıfı ve JaCoCo 0.8.13 kullanıldı. Aşağıdaki PowerShell komutunda ilk ölçüm için before, son ölçüm için verified kullanıldı. İlk kısıtlı Maven denemesi bağımlılık erişiminde durdu. İzinli çalıştırmalar başarılı oldu.

~~~powershell
$etiket = 'verified'
mvn.cmd -B jacoco:prepare-agent test jacoco:report "-Djacoco.destFile=target/090b-$etiket.exec" "-Djacoco.dataFile=target/090b-$etiket.exec" '-Djacoco.sessionId=unit' '-Djacoco.append=false'
~~~

Yerel kanıtlar backend/target altında 090b-before ve 090b-verified önekli log, exec ve XML dosyalarıdır. site/jacoco son birim ölçümünü gösterir. Her kaynak satırında kapsanan komut ve dal adetleri eşleşti. Aynı sayıda dalın kapsanması, her girdi kombinasyonunun veya her hatanın hâlâ yakalanacağını garanti etmez.

## 220 kararı

090-A’da yalnız bir çalıştırma düşük değerliydi. Rol sorgusunun tek örneğiydi, olumsuz sonuçla güçlendirildi. 451 içinde eski sınıflandırmayla 185 kritik ve 28 basit çalıştırma var. Bunları tutarak 220’ye inmek, kalan 238 çalıştırmadan yalnız yedisini seçmeyi gerektirir. Örneğin güncelleme formundaki altı zorunlu alan ve dört pozitif sayı kuralı bile birbirinden bağımsız değişebilir. Bunları aynı döngüye almak hatanın hangi alanda olduğunu gizler. **451 bu incelemede gerekçelendirilebilen sınırdır.** Matematiksel bir alt sınır hesaplanmadı.

## Kaldırma ve birleştirme kaydı

Adlar önceki metotları gösterir. Sayılar Surefire tarafından sayılan girdilerdir. Aynı kalan metoda eklenen kontroller ikinci kez sayılmadı. Yıldızlı gereksinimler 090-A’daki öneri niteliğindeki eşlemelerdir.

| Önceki sınıf ve metot | Önce → sonra | Gereksinim | Gerekçe ve kalan kanıt |
|---|---:|---|---|
| AsansorServisiTest.yeniAsansorunUygunluguDegerlendirilmediOlmali | 1 → 0 | FR-03*, BR-06 | Aynı kayıt ve captor kurulumu. gecerliBilgilerleAsansorOlusturulmali kaydedilen nesnede ve yanıtta ilk uygunluğu denetler. |
| AsansorServisiTest.bulunmayanAsansorHataUretmeli | 1 → 0 | FR-04, NFR-02 | Aynı şirket kapsamlı boş repository sonucu. baskaSirketinAsansoruneErisilememeli sahibin erişimini, diğer şirket için 404 ve tam hata mesajını doğrular. |
| AsansorArsivServisiTest.olmayanKayitReddedilir | 3 → 0 | FR-11/13/14, NFR-02 | ARSIVLE, DON ve SIL için aynı boş kilit sorgusu. digerSirketKaydaErisemez üçünde de 404, doğru şirket kimliği, ek sorgu ve yazma olmamasını denetler. Aynı senaryonun 10 yerine 20 şirket kimliğiyle çalışması korunur. |
| BakimServisiTest.yetkisizErisimiReddeder | 3 → 0 | NFR-02, FR-15/17 | Oturum yok, şirket yok ve yönetici rolü yok. detayBelgeVeGecmisiYetkisizOkutmaz her birinde listeyi de çağırır, 403 ve sıfır repository etkileşimi bekler. |
| AsansorArsivIstegiTest.alanHatasi | 16 → 6 | FR-11–14 | Aşağıda aynı formdaki ihlaller bir arada. Her birinin adı ve toplam hata sayısı doğrulanır. |
| Pdd040ArizaAktarimiTest.csvRiskliAlaniMetneCevirir | 12 → 1 | AR-03 | Aynı dışa aktarımı 12 kez kurmak yerine tek gerçek CSV üretildi. Dört ASCII ve dört geniş karakterli formül başlangıcı, sekme, CR, LF ve boşluklu formül ayrı ayrı aranır. Tek satırlı riskli dosya artık ayrıca sınanmıyor. |
| AsansorArsivServisiTest.geriYuklemeKimligiVeDurumuKorur | 4 → 2 | FR-13* | AKTIF/366 ve PASIF/0 çıkarıldı. AKTIF/0 ile PASIF/366 süre öncesi ve sonrasında kimlik, önceki durum, alan temizliği ve geçmişi doğrular. İki çapraz birleşime özgü hata kaçabilir. |
| BakimGuncellemeTest.gecersizYeniAraligiReddeder | 4 → 1 | FR-18*, FR-16 | Geçmiş gün, geçmiş başlangıç, başlangıçtan bir dakika erken bitiş ortak BakimPlanlamaServisi.zaman kuralına gider. BakimPlanlamaServisiTest.zamaniDogrular üçünü de sınar. Güncellemede eşit saat, bitis hatası ve yazmama kaldı. Üç girişin güncelleme üzerinden aktarımı ayrıca sınanmıyor. |
| Pdd040ArizaTest.gecersizGrafikDonemi | 3 → 1 | AR-02 | 0 ve 13 aynı izin listesinde elenir. 4 için 400 ve sorgu yapılmaması, istanbulYilBasindaBildirimVeCozumAyriSayilir ile 3/6/12 kabulü kalır. Uç değerler doğrudan sınanmıyor. |
| PlatformSirketTest.gecersizGerekceVeritabaninaUlasmaz | 4 → 3 | PDD-059-F | Boş metin çıkarıldı. null ve boşluklu girdi strip sonrasında aynı boş gerekçeye ulaşır. 501 karakter ve veritabanına ulaşmama da korunur. |
| ReviewTest.mockitoBoundary | 1 → 1 | PDD-078 | Yeni ad sadeceKayitliRolBulunur. Var olan rol için true, bilinmeyen rol için false beklenir. |

### Arşiv formunun 16 eski doğrulaması

| Tek gönderim | Beklenen hata alanları |
|---|---|
| Arşiv isteği, iki zorunlu alan eksik | surum, neden |
| Geri yükleme, sürüm eksik | surum |
| Silme, eksik bilgiler ve onaysız işlem | surum, kod, neden, onay |
| Silme, 61 ve 501 karakter | kod, neden |
| Sorgu, 161 karakter, geçersiz sıralama ve yön, −1 ve 0 | arama, sirala, yon, sayfa, boyut |
| Sorgu, 20000001 ve 101 | sayfa, boyut |

Çoklu hata testi ilk ihlalde durmayı da yakalar. Alanların tek başına reddi artık ayrı raporlanmaz. Birleştirilen testte ilk başarısız assertion sonraki kontrolleri durdurabilir.

## Ders seviyesi ve katman ayrımı

- Tek değerli ve enum kaynakları CsvSource veya MethodSource oldu. Dört assertAll bloğu temel JUnit kontrollerine dönüştü. Arşiv sorgusunda isimle alan okuma yerine doğrudan erişim kullanıldı. Aktif durum doğal başlangıçtan geliyor. Özel kimlik, sürüm ve pasif durum gibi açık kurucusu bulunmayan verilerde reflection kaldı.
- Asansör kodu için koşullu Mockito yanıtı somut şirket sorgusu ve diğer şirkete never ile değişti. Sadece getter/setter çağıran bağımsız test saptanmadı. Kalıcı nesne, yanıt ve geçmiş karşılaştırmaları farklı hata türlerini yakalıyor. BakimGuncellemeTest içindeki şablon güncellemesi halen 10 when içeriyor. 44 alanlı Detay nesnesini sırf mock sayısını azaltmak için yeniden kurmadık.
- LiftSafeIT.wrongPassword HTTP 401’i sınar. KimlikDogrulamaServisiTest yanlış parola ve JWT içeriğini ayrı doğrular. LiftSafeIT.foreignLift gerçek HTTP erişim sınırını, AsansorServisiTest kullanılan şirket sorgusunu doğrular. Tekrar görünen bu katmanlar korundu. Entegrasyon, Selenium ve Python testlerine dokunulmadı ve bu aşamada çalıştırılmadı.

## CI etkisi ve final aşaması

[FAST ve FULL](../../ai-agent/ci.py) 488, [panel](../../ai-agent/panel/worker.py) 487 birim testi bekliyor. **451 mevcut sayı kontrollerini karşılamaz.** Eşikler aynı kaldı. Son aşamada tüm katmanlar doğrulandıktan sonra onaylanmış yeni tabanı, kritik gereksinimleri ve JaCoCo karşılaştırmasını birlikte değerlendir. Eksik testleri maskeleyen otomatik eşik düşürme yapma. Bu aşamada Jenkins, Groq, migration, dağıtım veya PR işlemi yapılmadı.
