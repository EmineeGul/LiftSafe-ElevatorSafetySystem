# PDD-090-A · YDG test analizi

2027-01-01 · [Özgün istek](../prompts/090-A-test-analizi.md) · [Gereksinimler](../requirements/05-izlenebilirlik-matrisi.md) · [Önceki FULL](088-D-jenkins.md)

**666 uygulama senaryosu** kaynakta doğrulandı. Öneri sonrasında da 666 bekleniyor. Ajanın 80 testi ayrı kalır. Yeni çalıştırma, başarı veya kapsam ölçümü yok. Yerel Surefire dizinindeki 13 XML tüm sınıfları temsil etmiyor. #82’deki 72 Python sonucuna karşılık bugün test_pull_requests.py içinde sekiz ek metot var.

| Katman | Sınıf | Metot | Tekil + parametre girdisi | Bugün → öneri | K1 | K2 | K3 | K4 | K5 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Birim | 35 | 291 | 211 + 277 | 488 → 488 | 32 | 177 | 1 | 201 | 77 |
| Entegrasyon | 3 | 126 | 125 + 3 | 128 → 128 | 15 | 21 | 0 | 91 | 1 |
| Selenium | 4 | 50 | 50 + 0 | 50 → 50 | 7 | 20 | 0 | 23 | 0 |
| Python ajan | 13 | 80 | 80 + 0 | 80 → 80 | 0 | 0 | 0 | 51 | 29 |

## Sayım ve sınıflandırma

backend/src/test içindeki IT sınıfları entegrasyon, kalan test sınıfları birim, backend/src/e2e tarayıcı testidir. 80 birim ve bir entegrasyon metodu parametreli. CsvSource satırları, ValueSource sabitleri, enum dahil/hariç kümeleri, null ve boş değerler ile MethodSource akışları ayrı sayıldı. Örneğin gecersizIstekler 16, csvRiskliAlaniMetneCevirir 12, sekizRaporUcBicimdeOkunur 3 girdi sağlar. Döngü içindeki kontroller ek test sayılmadı. Python sayısı ai-agent/test_*.py altında unittest metotlarından gelir. review arşivindeki Java önerileri hariç, backend içindeki ReviewTest dahildir.

Her satır bir metoda, N aynı kararı paylaşan girdi sayısına karşılık gelir. Metot bağlantısı doğrudan kaynağa gider. Kategoriler ad, gövde, yardımcı çağrıları ve risk işaretlerinden üretilmiş statik değerlendirmelerdir. K1 basit ve uygun, K2 gerekli ve sadeleştirilebilir, K3 düşük değerli veya tekrar adayı, K4 kritik ve aynen korunacak, K5 ders dışı teknik içerir. Kritik güvence teknik karmaşıklıktan önce gelir. K1 ortak kurulumdan bağımsız olarak senaryo gövdesini değerlendirir. **Hiçbir kategori silme onayı vermez.**

[Eski envanter](../testing/02-unit-test-envanteri.md) ile sınıf ve metot üzerinden eşleşen ID’ler aktarıldı. Yıldız konuya göre önerilen ilişkiyi, çizgi doğrulanmış ID eksikliğini gösterir. [İzlenebilirlik dizinindeki](../../prompts/traceability.md) birebir sınıf ve metot eşleşmelerinden 306 satıra kayıt etiketi eklendi. PDD geliştirme kaydıdır. Teknik ve assertion sütunları seçili çağrıları tekilleştirir. Dolaylı kontroller için yardımcı adı veya bekleme koşulu gösterilir. Ortak kurulum, tüm iç çağrılar ve bütün beklenen değerler listelenmez.

## Ders için öncelikler ve riskler

- İlk örnekler için zorunluAlanDoluOlmali, hataliGiris ve basariliGiris uygun. Boşluk, null, hatalı biçim ve geçerli değeri ayrı tut. Hatalı girişte tam hata metni, başarılı girişte kullanıcı adı, çıkışta oturum öğelerinin kaybolması kontrol edilmeli.
- asansorOlusturulur, asansorGuncellenir ve asansorFiltreleme için girilen veriyi, kaydet düğmesini ve beklenen detay başlığını veya liste satırını AAA sırasıyla göster. planDuzenle içinde URL beklemesini ve kalıcı kayıt kontrolünü birlikte koru. Bir düğmenin görünmesi sunucu yetkisini kanıtlamaz.
- ArsivTestVerisi yedi alanı setField ile kuruyor. AsansorArsivPolitikasiTest, AsansorArsivServisiTest, AsansorServisiTest, BakimGerceklestirmeTest, BakimGuncellemeTest ve KimlikDogrulamaServisiTest içinde de reflection var. Açık kurucu veya gerçek nesneyle aynı durum üretilemiyorsa kritik hazırlığı koru. Test için üretim erişimini genişletme.
- onayliSablonVeBelgeDegisikliginiYenidenOkuyupKaydeder içinde 10, arsivKosullariVeSayfaAktarilir ve acikSayisiSurelerVeEksikPolitikalar içinde sekizer when var. Bunlar hazırlık yoğunluğu gösterir. Derin mock zinciri kanıtı yok. Basit DTO ve listeleri gerçek değerlerle kur. verifyNoInteractions yerine tek bir never kullanmak diğer yazma yollarını açık bırakabilir.
- BakimRepositoryTest SQL metnini Captor ve AssertJ ile denetliyor. Şirket filtresi, izinli sıralama ve sayfalama için gerçek iki şirketli sonuç karşılaştırması olmadan bu kontrolleri azaltma. LiftSafeIT.call HTTP durumunu, disable ayrıca hesap durumunu doğrular. auditSaltOkunur SQL istisna davranışına dayanır. Bunları koru.
- Selenium one/count satır sayısını, text gövde metnini bekler. finish(boolean) iki farklı sonucu gizler. Açık kalan ve çözülen arızanın beklenen metinlerini kendi testlerinde göster. Ortak oturum, bekleme ve paralel veri temizliğini çoğaltma.
- ReviewTest.mockitoBoundary tek bir olumlu mock dönüşünü kontrol ediyor. Eşdeğer ikinci test kanıtlanmadı. Aynı test sayısıyla olumsuz rol sonucunu da doğrulama seçeneğini incele. Birim, HTTP ve tarayıcı katmanlarındaki benzer girişler farklı hataları yakalar.
- Excel için Pdd040ArizaAktarimiTest XSSFWorkbook ile çıktı kontrolü yapar. Formül riskini ve hücre tipini koru. Basit parametre tablolarında CsvSource yeterli. POI ile çıktı okumayı Excel kaynaklı parametre sayma.

## PDD-090-B–F uygulama önerisi

| Aşama | İş ve kabul ölçütü |
|---|---|
| B | ID boşluklarını ürün gereksinimleriyle doğrula. K4 ve her parametre girdisini başlangıç listesine sabitle. K3 için davranış karşılaştırması yap. |
| C | Birim testlerinde AAA, açık hata beklentisi, CsvSource veya MethodSource ve gerçek DTO kullan. 488 girdiyi ve yazmama kontrollerini karşılaştır. |
| D | 128 entegrasyon örneğinde gerçek servis, repository ve DB bağını koru. JWT, rol, yabancı şirket, çakışma, geri alma ve bakiye kontrollerini ayrı izle. |
| E | 50 Selenium senaryosunda form, düğme, hata, filtre ve yönlendirmeyi görünür yap. FAST seçimini, FULL listesini ve paralel tarayıcı izolasyonunu koru. |
| F | Ayrı uygulama izniyle önce/sonra sonuçları ve JaCoCo satır/dal kapsamını karşılaştır. Eksik girdi, kayıp kritik assertion veya kapsam düşüşünde değişikliği kabul etme. Quality Gate eşiklerini değiştirme. |

Jenkins, AI Agent, otomatik PR, SQLite, Docker izolasyonu, FAST/FULL, paralel Selenium ve deployment aynı kalır. Ajanın yayın, izolasyon, geçmiş ve dağıtım kontrolleri kendi bağlamında değerlendirilir. Python için K5 yalnızca Java ders kapsamı dışını belirtir.

## Birim


### GuvenlikYapilandirmasiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [gecerliJwtKabulEdilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L44) | 1 | 4 | NFR-01 · U-GuvenlikYapilandirmasiTest.gecerliJwtKabulEdilmeli | @Test | assertAll, assertEquals | Mevcut kontrolü aynen koru |
| [bozukJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L63) | 1 | 4 | NFR-01 · U-GuvenlikYapilandirmasiTest.bozukJwtReddedilmeli | @Test | assertThrows, beklenen JwtException | Mevcut kontrolü aynen koru |
| [farkliAnahtarlaImzalanmisJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L73) | 1 | 4 | NFR-01 · U-GuvenlikYapilandirmasiTest.farkliAnahtarlaImzalanmisJwtReddedilmeli | @Test | assertThrows, beklenen JwtException | Mevcut kontrolü aynen koru |
| [suresiDolmusJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L84) | 1 | 4 | NFR-01 · U-GuvenlikYapilandirmasiTest.suresiDolmusJwtReddedilmeli | @Test | assertThrows, beklenen JwtValidationException | Mevcut kontrolü aynen koru |
| [farkliYayimcininJwtDegeriReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L95) | 1 | 4 | NFR-01 · U-GuvenlikYapilandirmasiTest.farkliYayimcininJwtDegeriReddedilmeli | @Test | assertThrows, beklenen JwtValidationException | Mevcut kontrolü aynen koru |
| [sonaErmeTarihiOlmayanJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L106) | 1 | 4 | NFR-01 · U-GuvenlikYapilandirmasiTest.sonaErmeTarihiOlmayanJwtReddedilmeli | @Test | assertThrows, beklenen JwtValidationException | Mevcut kontrolü aynen koru |
| [kimlikAlaniOlmayanJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L116) | 1 | 4 | NFR-01 · U-GuvenlikYapilandirmasiTest.kimlikAlaniOlmayanJwtReddedilmeli | @Test | assertThrows, beklenen JwtValidationException | Mevcut kontrolü aynen koru |

### SistemIzlemeTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [eskiVeEksikOlcumSaglikliSayilmaz](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L33) | 1 | 2 | — | when | assertEquals, assertNull, beklenen 204 | Hazırlığı ayır, tek eylemi görünür kıl |
| [apiGozlemiModulVeYuzdelikleriBirlestirir](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L45) | 1 | 2 | PDD-064-H-Eksik ölçüm, durum kodları, modül ve yüzdelikler | when | assertTrue, isEmpty, assertEquals, beklenen 4, 2L | Hazırlığı ayır, tek eylemi görünür kıl |
| [sirketKimligiYalnizDogrulanmisOturumdanAlinir](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L72) | 1 | 4 | FR-01* | @Test | assertEquals, beklenen 1, 0, 2000000 | Mevcut kontrolü aynen koru |
| [guvenlikOlaylariVeMaskeleme](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L94) | 1 | 5 | PDD-064-H-Şirket ayrımı ve güvenlik olayları | @Test | assertEquals, assertFalse | Akışı basit döngü ve açık beklentilere ayır |
| [logMesajiVeAuditDisaridaKalir](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L111) | 1 | 4 | PDD-064-H-Log gizliliği, Audit ayrımı ve sayfalama | @Test | assertEquals, assertFalse, beklenen 2 | Mevcut kontrolü aynen koru |
| [teknikLogFiltreSayfaVeGruplama](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L132) | 1 | 2 | — | @Test | assertEquals, beklenen 12, 2, 1 | Hazırlığı ayır, tek eylemi görünür kıl |
| [esikTekrariKesintiVeOlcumBosluklari](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L145) | 1 | 4 | PDD-064-H-Tekil uyarı, kesinti boşluğu ve yedekler | @Test | assertEquals, assertTrue, isEmpty, beklenen 1 | Mevcut kontrolü aynen koru |
| [yedekButunlukVeGeriYuklemeBagimsiz](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L160) | 1 | 4 | — | @Test | assertTrue, isEmpty, assertEquals, assertNull, beklenen 1 | Mevcut kontrolü aynen koru |
| [xmlSonSinifRaporuVeKapsam](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L176) | 1 | 2 | PDD-064-H-XML, mükerrer sonuçlar ve kapsam | @Test | assertEquals, assertTrue, beklenen 1, 0, 75, 50 | Hazırlığı ayır, tek eylemi görünür kıl |
| [baglantiHatasiVeZamanAsimiBasariSayilmaz](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L204) | 1 | 2 | PDD-064-H-Harici bağlantılar, zaman aşımı, CI/CD durumları | mock, when, thenThrow, verify | assertNull, assertEquals, verify, times, assertThrows, beklenen IOException | Hazırlığı ayır, tek eylemi görünür kıl |
| [jenkinsBuildTestDeployVeTekilKosu](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L226) | 1 | 2 | — | @Test | assertEquals, assertTrue, beklenen 2, 50 | Hazırlığı ayır, tek eylemi görünür kıl |
| [webhookTeslimiVeDepoAyriDogrulanir](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L250) | 1 | 2 | — | mock | assertEquals, assertTrue, assertFalse, beklenen 502 | Hazırlığı ayır, tek eylemi görünür kıl |

### DosyaBicimiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [guvenliEtiketOlusturulmali](../../backend/src/test/java/com/liftsafe/service/DosyaBicimiTest.java#L16) | 1 | 1 | NFR-03 · U-DosyaBicimiTest.guvenliEtiketOlusturulmali | @Test | assertEquals | AAA düzenini koru |
| [uyumsuzUzantiReddedilmeli](../../backend/src/test/java/com/liftsafe/service/DosyaBicimiTest.java#L25) | 5 | 2 | NFR-03 · U-DosyaBicimiTest.uyumsuzUzantiReddedilmeli | ValueSource | yardımcı → reddedilmeli | Aynı girdileri MethodSource ile ver |
| [webpBoyutuVeKapsamiDogrulanmali](../../backend/src/test/java/com/liftsafe/service/DosyaBicimiTest.java#L32) | 1 | 1 | NFR-03 · U-DosyaBicimiTest.webpBoyutuVeKapsamiDogrulanmali | @Test | assertEquals | AAA düzenini koru |
| [kesilmisDosyalarReddedilmeli](../../backend/src/test/java/com/liftsafe/service/DosyaBicimiTest.java#L42) | 1 | 2 | NFR-03 · U-DosyaBicimiTest.kesilmisDosyalarReddedilmeli | @Test | yardımcı → reddedilmeli | Hata beklentisini test gövdesine taşı |

### FinansTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [yetkisizFinansErisimiDbOncesindeKesilir](../../backend/src/test/java/com/liftsafe/service/FinansTest.java#L16) | 1 | 4 | NFR-02* · PDD-063-H-Rol kontrolü | mock | assertThrows, verifyNoInteractions, beklenen AccessDeniedException | Mevcut kontrolü aynen koru |
| [yaslandirmaEsikleriVeKuruslar](../../backend/src/test/java/com/liftsafe/service/FinansTest.java#L34) | 1 | 5 | — | @Test | assertEquals, beklenen 2 | Akışı basit döngü ve açık beklentilere ayır |
| [yaklasanVadelerBugunuVeSonGunuIcerir](../../backend/src/test/java/com/liftsafe/service/FinansTest.java#L45) | 1 | 1 | PDD-063-H-Kuruş hassasiyeti, yaşlandırma, 7/15/30 gün | @Test | assertEquals | AAA düzenini koru |

### ReviewTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [mockitoBoundary](../../backend/src/test/java/com/liftsafe/service/ReviewTest.java#L7) | 1 | 3 | U-ReviewTest.mockitoBoundary | mock, when | assertTrue | Rol yokken false sonucuyla eşleştir |

### BakimRepositoryTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [detayPlanKopyasiniVeKayitliSurecVerileriniSecer](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L32) | 1 | 5 | FR-07* · U-BakimRepositoryTest.detayPlanKopyasiniVeKayitliSurecVerileriniSecer | verify, capture, argThat, @Mock | verify, assertThat, containsAllEntriesOf, containsEntry, doesNotContain | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [belgeyiYalnizAyniSirketVeBakimIleEsler](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L48) | 1 | 4 | FR-07* · U-BakimRepositoryTest.belgeyiYalnizAyniSirketVeBakimIleEsler | verify, capture, any, @Mock | assertTrue, isEmpty, verify, assertThat, assertEquals | Mevcut kontrolü aynen koru |
| [bakimKapsamDisindaysaGecmisSecenekleriniBileOkumaz](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L57) | 1 | 5 | FR-07* · U-BakimRepositoryTest.bakimKapsamDisindaysaGecmisSecenekleriniBileOkumaz | verify, capture, eq, @Mock | assertTrue, isEmpty, verify, assertThat, assertEquals, verifyNoMoreInteractions | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [gecmisIstanbulGununuVeFiltreleriSayimlaBirlikteUygular](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L67) | 1 | 5 | FR-07* · U-BakimRepositoryTest.gecmisIstanbulGununuVeFiltreleriSayimlaBirlikteUygular | when, eq, verify, capture, argThat, @Mock | assertEquals, verify, assertThat, doesNotContain, containsEntry, beklenen 2 | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [filtreleriVeSayfalariHesaplar](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L103) | 1 | 5 | FR-07* · U-BakimRepositoryTest.filtreleriVeSayfalariHesaplar | when, eq, verify, capture, any, @Mock | assertEquals, verify, assertThat, doesNotContain, containsAllEntriesOf, containsEntry, beklenen 3, 25, 51L | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [bosListeyiOlusturur](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L134) | 1 | 5 | FR-07* · U-BakimRepositoryTest.bosListeyiOlusturur | when, eq, verify, capture, any, @Mock | assertEquals, verify, assertThat, containsEntry | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [durumlariToplar](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L147) | 1 | 2 | FR-07* · U-BakimRepositoryTest.durumlariToplar | when, eq, @Mock | assertEquals, beklenen 3L | Somut girdi kullan, çağrı yasaklarını koru |
| [bosOzetiTamamlar](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L166) | 1 | 1 | FR-07* · U-BakimRepositoryTest.bosOzetiTamamlar | @Mock | assertEquals, beklenen 0L | AAA düzenini koru |
| [yilGecisindeIlkAyiBulur](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L175) | 1 | 5 | FR-07* · U-BakimRepositoryTest.yilGecisindeIlkAyiBulur | verify, capture, any, @Mock | verify, assertThat, containsAllEntriesOf, containsEntry | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [gecmisSecenekleriniAyirir](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L184) | 1 | 2 | FR-07* · U-BakimRepositoryTest.gecmisSecenekleriniAyirir | when, eq, any, @Mock | assertEquals | Somut girdi kullan, çağrı yasaklarını koru |

### AbonelikTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [yetkisizIsteklerVeritabaninaUlasmaz](../../backend/src/test/java/com/liftsafe/unit/service/AbonelikTest.java#L20) | 1 | 4 | NFR-02* | @Test | assertThrows, verifyNoInteractions, beklenen AccessDeniedException | Mevcut kontrolü aynen koru |
| [eksikYonetimSemasiYazmayiEngeller](../../backend/src/test/java/com/liftsafe/unit/service/AbonelikTest.java#L29) | 1 | 4 | — | verify | assertThrows, verify, verifyNoMoreInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [altiTakvimAyiSiniriVeTersAralik](../../backend/src/test/java/com/liftsafe/unit/service/AbonelikTest.java#L35) | 1 | 2 | — | when, verify | assertThrows, verify, times, verifyNoMoreInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |

### ArizaDuzenlemeServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [kapaliArizaDegistirilemez](../../backend/src/test/java/com/liftsafe/unit/service/ArizaDuzenlemeServisiTest.java#L46) | 2 | 2 | FR-08* · PDD-045-G-edit | EnumSource | yardımcı → reddet | Aynı girdileri MethodSource ile ver |
| [bekleyenKayittaIslemVarsaAsansorDegistirilemez](../../backend/src/test/java/com/liftsafe/unit/service/ArizaDuzenlemeServisiTest.java#L53) | 1 | 2 | FR-03* | when | yardımcı → reddet | Hata beklentisini test gövdesine taşı |
| [kritikOnceligeGecisGerekceIster](../../backend/src/test/java/com/liftsafe/unit/service/ArizaDuzenlemeServisiTest.java#L60) | 1 | 4 | FR-08* | when | yardımcı → reddet | Mevcut kontrolü aynen koru |
| [yenidenAtamaIcinGenelGerekceYetmez](../../backend/src/test/java/com/liftsafe/unit/service/ArizaDuzenlemeServisiTest.java#L67) | 1 | 2 | FR-08* | when | yardımcı → reddet | Hata beklentisini test gövdesine taşı |

### AsansorArsivDosyaTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [arsivdeYazmaEngellenir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivDosyaTest.java#L40) | 5 | 4 | FR-11* · U-AsansorArsivDosyaTest.arsivdeYazmaEngellenir | EnumSource, when, MockMultipartFile, verify, @Mock | assertThrows, assertEquals, assertThat, verify, verifyNoMoreInteractions, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [eklerOkunabilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivDosyaTest.java#L64) | 2 | 5 | FR-12* · U-AsansorArsivDosyaTest.eklerOkunabilir | ValueSource, when, @Mock, when ×5 | assertThat, assertEquals, assertArrayEquals, verifyNoInteractions | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |

### AsansorArsivIstegiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [aciklamaSiniri](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivIstegiTest.java#L26) | 3 | 5 | FR-11* · U-AsansorArsivIstegiTest.aciklamaSiniri | ValueSource | assertThat, isEmpty | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [bilinmeyenNedenReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivIstegiTest.java#L35) | 1 | 5 | FR-11* · U-AsansorArsivIstegiTest.bilinmeyenNedenReddedilir | @Test | assertThrows, assertThat, isEqualTo, beklenen InvalidFormatException | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [alanHatasi](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivIstegiTest.java#L65) | 16 | 5 | FR-11* · U-AsansorArsivIstegiTest.alanHatasi | MethodSource | assertThat | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [silmeSinirlariGecerli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivIstegiTest.java#L72) | 1 | 4 | FR-14* · U-AsansorArsivIstegiTest.silmeSinirlariGecerli | @Test | assertThat, isEmpty | Mevcut kontrolü aynen koru |

### AsansorArsivPolitikasiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [gecersizSureReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L38) | 2 | 2 | FR-11* · U-AsansorArsivPolitikasiTest.gecersizSureReddedilir | ValueSource, @Mock | assertThrows, beklenen IllegalArgumentException | Aynı girdileri MethodSource ile ver |
| [yapilandirilanGunEklenir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L45) | 3 | 2 | FR-11* · U-AsansorArsivPolitikasiTest.yapilandirilanGunEklenir | CsvSource, when, @Mock | assertEquals | Hazırlığı ayır, tek eylemi görünür kıl |
| [saklananTarihYeniAyaraUstundur](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L59) | 3 | 5 | FR-12* · U-AsansorArsivPolitikasiTest.saklananTarihYeniAyaraUstundur | CsvSource, when, @Mock | assertEquals, assertFalse, assertThat | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [arsivDisiSilinemez](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L80) | 2 | 4 | FR-14* · U-AsansorArsivPolitikasiTest.arsivDisiSilinemez | EnumSource, setField, @Mock | assertEquals | Mevcut kontrolü aynen koru |
| [sureDolmadanSilinemez](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L89) | 1 | 4 | FR-14* · U-AsansorArsivPolitikasiTest.sureDolmadanSilinemez | verify, @Mock | verify, never | Mevcut kontrolü aynen koru |
| [sureSonundaSilinemez](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L97) | 2 | 4 | FR-14* · U-AsansorArsivPolitikasiTest.sureSonundaSilinemez | ValueSource, when, verify, @Mock | verify, assertEquals | Mevcut kontrolü aynen koru |
| [silmeDogrulamasi](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L108) | 3 | 4 | FR-14* · U-AsansorArsivPolitikasiTest.silmeDogrulamasi | CsvSource, verify, @Mock | verify, never | Mevcut kontrolü aynen koru |

### AsansorArsivServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [arsivlemeBilgileriKorur](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L73) | 2 | 4 | FR-11* · U-AsansorArsivServisiTest.arsivlemeBilgileriKorur | EnumSource, setField, verify, @Mock | assertEquals, assertThat, verify | Mevcut kontrolü aynen koru |
| [acikBakimArsiviEngeller](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L94) | 1 | 4 | FR-07* · U-AsansorArsivServisiTest.acikBakimArsiviEngeller | when, verify, any, @Mock | assertThrows, assertEquals, assertThat, assertNull, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [geriYuklemeKimligiVeDurumuKorur](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L113) | 4 | 4 | FR-13* · U-AsansorArsivServisiTest.geriYuklemeKimligiVeDurumuKorur | CsvSource, setField, @Mock | assertEquals, assertThat | Mevcut kontrolü aynen koru |
| [digerAciklamaGerektirir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L132) | 3 | 2 | FR-11* · U-AsansorArsivServisiTest.digerAciklamaGerektirir | NullAndEmptySource, ValueSource, @Mock | assertFalse | Aynı girdileri MethodSource ile ver |
| [tekrarArsivlenemez](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L142) | 1 | 4 | FR-12* · U-AsansorArsivServisiTest.tekrarArsivlenemez | @Mock | assertEquals | Mevcut kontrolü aynen koru |
| [arsivDisindanDonulemez](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L152) | 2 | 5 | FR-13* · U-AsansorArsivServisiTest.arsivDisindanDonulemez | EnumSource, setField, @Mock | assertEquals | Açık API varsa onunla kur ve oku |
| [arsivdeDuzenlemeEngellenir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L162) | 1 | 4 | FR-11* · U-AsansorArsivServisiTest.arsivdeDuzenlemeEngellenir | when, mock, verify, @Mock | assertThrows, assertEquals, assertThat, verifyNoInteractions, verify, verifyNoMoreInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [eskiSurumReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L189) | 3 | 4 | FR-11* · U-AsansorArsivServisiTest.eskiSurumReddedilir | EnumSource, setField, @Mock | assertThat, assertEquals | Mevcut kontrolü aynen koru |
| [digerSirketKaydaErisemez](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L201) | 5 | 4 | FR-11* · U-AsansorArsivServisiTest.digerSirketKaydaErisemez | EnumSource, verify, @Mock | assertThrows, assertEquals, verify, verifyNoMoreInteractions, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [olmayanKayitReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L214) | 3 | 2 | FR-11* · U-AsansorArsivServisiTest.olmayanKayitReddedilir | EnumSource, @Mock | yardımcı → reddet | Aynı girdileri MethodSource ile ver |
| [yetkisizIslemReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L221) | 6 | 4 | NFR-02* · U-AsansorArsivServisiTest.yetkisizIslemReddedilir | EnumSource, @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [depoHatasiIletilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L234) | 1 | 2 | FR-11* · U-AsansorArsivServisiTest.depoHatasiIletilir | when, thenThrow, @Mock | assertSame, assertThrows, verifyNoInteractions, beklenen DataAccessResourceFailureException | Somut girdi kullan, çağrı yasaklarını koru |
| [kodSirketBazindaKorunur](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L243) | 2 | 4 | FR-11* · U-AsansorArsivServisiTest.kodSirketBazindaKorunur | ValueSource, when, verify, any, thenAnswer, @Mock, when ×4 | assertThrows, assertEquals, assertThat, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |

### AsansorArsivSorguTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [arsivKosullariVeSayfaAktarilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivSorguTest.java#L55) | 2 | 5 | FR-11* · U-AsansorArsivSorguTest.arsivKosullariVeSayfaAktarilir | ValueSource, when, any, eq, verify, capture, mock, ArgumentCaptor, @Mock, when ×8 | assertEquals, assertThat, assertFalse, verify, hasSize, times, beklenen 11, 3, 18, 6, 12 | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [operasyonArsiviDislar](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivSorguTest.java#L108) | 1 | 5 | FR-11* · U-AsansorArsivSorguTest.operasyonArsiviDislar | when, any, verify, capture, mock, @Mock, when ×3 | verify | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [bosArsivVarsayilanlari](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivSorguTest.java#L124) | 1 | 2 | FR-11* · U-AsansorArsivSorguTest.bosArsivVarsayilanlari | when, any, eq, @Mock | assertEquals | Somut girdi kullan, çağrı yasaklarını koru |
| [gecersizYilReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivSorguTest.java#L133) | 2 | 2 | FR-11* · U-AsansorArsivSorguTest.gecersizYilReddedilir | ValueSource, @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen AsansorApiException | Aynı girdileri MethodSource ile ver |
| [arsivGecmisiOkunur](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivSorguTest.java#L143) | 1 | 5 | FR-12* · U-AsansorArsivSorguTest.arsivGecmisiOkunur | when, @Mock | assertThat, verifyNoInteractions | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [panelSayaclariAyriKalir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivSorguTest.java#L157) | 2 | 5 | FR-11* · U-AsansorArsivSorguTest.panelSayaclariAyriKalir | ValueSource, mock, when, verify, @Mock, when ×6 | assertEquals, verify | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |

### AsansorDosyaServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [fotografYuklemeKurali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L61) | 3 | 5 | FR-06* · U-AsansorDosyaServisiTest.fotografYuklemeKurali | CsvSource, when, any, thenAnswer, MockMultipartFile, ArgumentCaptor, verify, capture, @Mock | assertEquals, assertNotNull, assertNull, verify, never, assertArrayEquals | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [fotografSiniriDahilOlmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L90) | 1 | 5 | FR-06* · U-AsansorDosyaServisiTest.fotografSiniriDahilOlmali | when, any, thenAnswer, MockMultipartFile, @Mock | assertEquals, assertFalse | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [belgeYuklenmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L107) | 4 | 5 | FR-06* · U-AsansorDosyaServisiTest.belgeYuklenmeli | CsvSource, when, any, thenAnswer, MockMultipartFile, ArgumentCaptor, verify, capture, @Mock | assertEquals, assertNotNull, assertNull, verify, assertArrayEquals | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [ayniAdEskiIcerigiDegistirmemeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L133) | 1 | 4 | FR-06 · U-AsansorDosyaServisiTest.ayniAdEskiIcerigiDegistirmemeli | when, any, thenAnswer, MockMultipartFile, ArgumentCaptor, verify, capture, @Mock | verify, times, assertNotSame, assertArrayEquals | Mevcut kontrolü aynen koru |
| [tekrarYuklemedeMevcutKayitDonmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L153) | 2 | 4 | FR-06* · U-AsansorDosyaServisiTest.tekrarYuklemedeMevcutKayitDonmeli | ValueSource, mock, when, @Mock | assertEquals, verifyNoMoreInteractions, verifyNoInteractions | Mevcut kontrolü aynen koru |
| [adetSiniriAsilmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L174) | 2 | 2 | FR-06* · U-AsansorDosyaServisiTest.adetSiniriAsilmamali | ValueSource, mock, when, @Mock | verifyNoInteractions | Aynı girdileri MethodSource ile ver |
| [belgeTuruDogrulanmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L186) | 1 | 2 | NFR-03 · U-AsansorDosyaServisiTest.belgeTuruDogrulanmali | mock, verify, any, @Mock | verify, never, verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [bosVeyaSahteIcerikReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L195) | 2 | 4 | NFR-03 · U-AsansorDosyaServisiTest.bosVeyaSahteIcerikReddedilmeli | ValueSource, MockMultipartFile, @Mock | yardımcı → yuklemeReddedilmeli | Mevcut kontrolü aynen koru |
| [boyutAsimindaIcerikOkunmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L208) | 2 | 1 | NFR-03 · U-AsansorDosyaServisiTest.boyutAsimindaIcerikOkunmamali | CsvSource, mock, when, verify, @Mock | verify, never | AAA düzenini koru |
| [okumaHatasiYonetilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L219) | 1 | 2 | NFR-03 · U-AsansorDosyaServisiTest.okumaHatasiYonetilmeli | when, mock, thenThrow, @Mock | yardımcı → yuklemeReddedilmeli | Hata beklentisini test gövdesine taşı |
| [kayitHatasindaGecmisOlusmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L229) | 1 | 2 | FR-06 · U-AsansorDosyaServisiTest.kayitHatasindaGecmisOlusmamali | when, any, thenThrow, MockMultipartFile, @Mock | assertSame, assertThrows, verifyNoInteractions, beklenen DataAccessResourceFailureException | Somut girdi kullan, çağrı yasaklarını koru |
| [anaFotografDegistirilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L241) | 1 | 5 | FR-06* · U-AsansorDosyaServisiTest.anaFotografDegistirilmeli | doAnswer, when, verify, @Mock | assertFalse, verify, assertTrue | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [anaSecimiTekrarlanabilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L260) | 1 | 4 | FR-06* · U-AsansorDosyaServisiTest.anaSecimiTekrarlanabilmeli | verify, @Mock | verify, never, verifyNoInteractions | Mevcut kontrolü aynen koru |
| [silinenAnaFotografinYerineIlkKalanSecilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L270) | 1 | 5 | FR-06* · U-AsansorDosyaServisiTest.silinenAnaFotografinYerineIlkKalanSecilmeli | when, verify, @Mock | verify, assertTrue, assertThat | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [yeniAnaGerekmeyenSilme](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L293) | 2 | 4 | FR-06* · U-AsansorDosyaServisiTest.yeniAnaGerekmeyenSilme | ValueSource, verify, @Mock | verify, times | Mevcut kontrolü aynen koru |
| [belgeSilinmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L310) | 1 | 2 | FR-06 · U-AsansorDosyaServisiTest.belgeSilinmeli | verify, @Mock | verify, verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [silmeHatasindaGecmisYazilmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L323) | 2 | 4 | FR-06 · U-AsansorDosyaServisiTest.silmeHatasindaGecmisYazilmamali | ValueSource, when, @Mock | assertSame, assertThrows, verifyNoInteractions, beklenen DataAccessResourceFailureException | Mevcut kontrolü aynen koru |
| [dosyaListeleriKapsamliOlmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L343) | 1 | 2 | FR-06 · U-AsansorDosyaServisiTest.dosyaListeleriKapsamliOlmali | when, verify, @Mock, when ×3 | assertEquals, assertTrue, isEmpty, verify, times | Hazırlığı ayır, tek eylemi görünür kıl |
| [iceriklerEksiksizDonmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L359) | 1 | 2 | FR-06* · U-AsansorDosyaServisiTest.iceriklerEksiksizDonmeli | @Mock | assertEquals, assertArrayEquals | Hazırlığı ayır, tek eylemi görünür kıl |
| [baskaSirketinDosyalariDegistirilememeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L378) | 1 | 4 | NFR-02 · U-AsansorDosyaServisiTest.baskaSirketinDosyalariDegistirilememeli | mock, verify, @Mock | verify, times, verifyNoInteractions | Mevcut kontrolü aynen koru |
| [yabanciIcerikOkunamamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L394) | 2 | 4 | NFR-02 · U-AsansorDosyaServisiTest.yabanciIcerikOkunamamali | ValueSource, verify, @Mock | verify, verifyNoMoreInteractions | Mevcut kontrolü aynen koru |
| [eslesmeyenDosyaDegistirilememeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L404) | 1 | 4 | NFR-02 · U-AsansorDosyaServisiTest.eslesmeyenDosyaDegistirilememeli | verify, @Mock | verify, times, verifyNoMoreInteractions, verifyNoInteractions | Mevcut kontrolü aynen koru |
| [yetkisizRolReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L417) | 1 | 4 | NFR-02 · U-AsansorDosyaServisiTest.yetkisizRolReddedilmeli | @Mock | verifyNoInteractions | Mevcut kontrolü aynen koru |

### AsansorGuncellemeIstegiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [zorunluAlanDoluOlmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorGuncellemeIstegiTest.java#L28) | 6 | 2 | FR-05* · U-AsansorGuncellemeIstegiTest.zorunluAlanDoluOlmali | ValueSource | assertFalse, assertTrue | Aynı girdileri MethodSource ile ver |
| [pozitifTamSayiGerekli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorGuncellemeIstegiTest.java#L38) | 4 | 2 | FR-05* · U-AsansorGuncellemeIstegiTest.pozitifTamSayiGerekli | ValueSource | assertFalse, assertTrue | Aynı girdileri MethodSource ile ver |
| [ondalikSiniriKorunmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorGuncellemeIstegiTest.java#L48) | 2 | 4 | FR-05* · U-AsansorGuncellemeIstegiTest.ondalikSiniriKorunmali | ValueSource | assertTrue, assertFalse | Mevcut kontrolü aynen koru |
| [teknikNotSiniriKorunmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorGuncellemeIstegiTest.java#L58) | 1 | 4 | FR-05* · U-AsansorGuncellemeIstegiTest.teknikNotSiniriKorunmali | @Test | assertTrue, assertFalse | Mevcut kontrolü aynen koru |
| [surumEksikVeyaNegatifOlamaz](../../backend/src/test/java/com/liftsafe/unit/service/AsansorGuncellemeIstegiTest.java#L65) | 1 | 4 | FR-05* · U-AsansorGuncellemeIstegiTest.surumEksikVeyaNegatifOlamaz | @Test | assertFalse, assertTrue | Mevcut kontrolü aynen koru |

### AsansorServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [gecerliBilgilerleAsansorOlusturulmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L99) | 1 | 4 | FR-03 · U-AsansorServisiTest.gecerliBilgilerleAsansorOlusturulmali | when, ArgumentCaptor, verify, capture, @Mock | verify, assertAll, assertEquals | Mevcut kontrolü aynen koru |
| [ayniSirketteTekrarEdenKodReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L122) | 1 | 4 | FR-03* · U-AsansorServisiTest.ayniSirketteTekrarEdenKodReddedilmeli | when, verify, any, @Mock | assertThrows, assertEquals, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [farkliSirketlerdeAyniKodKullanilabilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L139) | 1 | 4 | FR-03* · U-AsansorServisiTest.farkliSirketlerdeAyniKodKullanilabilmeli | verify, any, @Mock | verify, times, assertEquals | Mevcut kontrolü aynen koru |
| [baskaSirketinAsansoruneErisilememeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L164) | 1 | 4 | NFR-02 · U-AsansorServisiTest.baskaSirketinAsansoruneErisilememeli | when, verify, @Mock | assertThrows, assertEquals, verify, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [sirketeAitAsansorlerListelenmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L184) | 1 | 4 | FR-03 · U-AsansorServisiTest.sirketeAitAsansorlerListelenmeli | when, any, eq, verify, capture, mock, @Mock, when ×3 | assertEquals, verify, beklenen 1, 2L, 2 | Mevcut kontrolü aynen koru |
| [gelecektekiUretimYiliReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L218) | 1 | 2 | FR-03* · U-AsansorServisiTest.gelecektekiUretimYiliReddedilmeli | @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [gecersizTarihIliskileriReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L233) | 1 | 2 | FR-03* · U-AsansorServisiTest.gecersizTarihIliskileriReddedilmeli | @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [yeniAsansorunUygunluguDegerlendirilmediOlmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L248) | 1 | 5 | FR-03* · U-AsansorServisiTest.yeniAsansorunUygunluguDegerlendirilmediOlmali | ArgumentCaptor, verify, capture, @Mock | verify, assertEquals | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [bulunmayanAsansorHataUretmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L266) | 1 | 1 | FR-04 · U-AsansorServisiTest.bulunmayanAsansorHataUretmeli | when, @Mock | assertThrows, assertEquals, beklenen AsansorApiException | AAA düzenini koru |
| [detayKayitBilgileriniKorumali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L280) | 1 | 4 | FR-04 · U-AsansorServisiTest.detayKayitBilgileriniKorumali | @Mock | assertAll, assertEquals, assertNull, verifyNoInteractions, beklenen 630, 5 | Mevcut kontrolü aynen koru |
| [gecmisFiltreleriVeSayfalamaAktarilmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L308) | 1 | 2 | FR-04 · U-AsansorServisiTest.gecmisFiltreleriVeSayfalamaAktarilmali | when, @Mock | assertEquals, beklenen 2, 11 | Hazırlığı ayır, tek eylemi görünür kıl |
| [yabanciGecmisOkunamamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L328) | 1 | 4 | NFR-02 · U-AsansorServisiTest.yabanciGecmisOkunamamali | verify, @Mock | assertThrows, assertEquals, verify, verifyNoMoreInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [gecersizGecmisFiltresiReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L338) | 3 | 2 | FR-04 · U-AsansorServisiTest.gecersizGecmisFiltresiReddedilmeli | CsvSource, verify, any, @Mock | assertThrows, assertEquals, verify, never, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [guncellemeKayitButunlugunuKorumali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L349) | 1 | 4 | FR-05 · U-AsansorServisiTest.guncellemeKayitButunlugunuKorumali | setField, getField, verify, any, ArgumentCaptor, capture, @Mock | assertEquals, assertSame, verify, never, assertThat, doesNotContain, beklenen 12L, 800, 10, 9 | Mevcut kontrolü aynen koru |
| [normalizeKodSirketKapsamindaDenetlenmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L422) | 1 | 4 | FR-03* · U-AsansorServisiTest.normalizeKodSirketKapsamindaDenetlenmeli | when, verify, @Mock | assertThrows, assertEquals, verifyNoInteractions, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [baskaSirkettekiKodKabulEdilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L436) | 1 | 4 | FR-03* · U-AsansorServisiTest.baskaSirkettekiKodKabulEdilmeli | when, eq, thenAnswer, verify, any, @Mock | assertEquals, verify | Mevcut kontrolü aynen koru |
| [degisiklikYoksaIslemYazilmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L449) | 1 | 5 | FR-03* · U-AsansorServisiTest.degisiklikYoksaIslemYazilmamali | when, getField, verify, any, @Mock | assertEquals, assertNull, verify, never | Açık API varsa onunla kur ve oku |
| [opsiyonelBilgilerTemizlenebilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L465) | 1 | 5 | FR-05 · U-AsansorServisiTest.opsiyonelBilgilerTemizlenebilmeli | setField, verify, any, @Mock | assertNull, assertEquals, verify | Açık API varsa onunla kur ve oku |
| [eskiPersonelAdiKorunmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L486) | 1 | 4 | FR-05 · U-AsansorServisiTest.eskiPersonelAdiKorunmali | setField, verify, @Mock | assertEquals, assertNull, verify, never | Mevcut kontrolü aynen koru |
| [teknisyenSecimiKimlikleYapilmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L498) | 1 | 2 | FR-05 · U-AsansorServisiTest.teknisyenSecimiKimlikleYapilmali | when, verify, @Mock | assertEquals, verify, beklenen 42L | Hazırlığı ayır, tek eylemi görünür kıl |
| [uygunOlmayanPersonelReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L513) | 1 | 2 | FR-05 · U-AsansorServisiTest.uygunOlmayanPersonelReddedilmeli | when, @Mock | assertThrows, assertEquals, assertNull, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [guncellemedeGerceklesmisTarihlerEsasAlinmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L527) | 1 | 2 | FR-03* · U-AsansorServisiTest.guncellemedeGerceklesmisTarihlerEsasAlinmali | verify, @Mock | assertThrows, assertEquals, verifyNoInteractions, verify, never, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [kapsamDisiKayitGuncellenememeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L551) | 1 | 4 | NFR-02 · U-AsansorServisiTest.kapsamDisiKayitGuncellenememeli | verify, any, @Mock | assertThrows, assertEquals, verify, never, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [yetkisizIslemlerDepoyaUlasmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L570) | 1 | 4 | NFR-02 · U-AsansorServisiTest.yetkisizIslemlerDepoyaUlasmamali | @Mock | assertEquals, assertThrows, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [eskiSurumReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L585) | 1 | 4 | FR-03* · U-AsansorServisiTest.eskiSurumReddedilmeli | setField, verify, @Mock | assertThrows, assertEquals, verify, never, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [yazmaCakismasindaGecmisYazilmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L601) | 1 | 4 | FR-03* · U-AsansorServisiTest.yazmaCakismasindaGecmisYazilmamali | when, verify, any, @Mock | assertThrows, verify, never, beklenen OptimisticLockingFailureException | Mevcut kontrolü aynen koru |
| [yazmaSonrasiBilgilerDonmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L613) | 1 | 5 | FR-03* · U-AsansorServisiTest.yazmaSonrasiBilgilerDonmeli | doAnswer, setField, when, @Mock | assertEquals, beklenen 4L | Açık API varsa onunla kur ve oku |
| [ayniAdliTeknisyenDegisikligiKaydedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L632) | 1 | 5 | FR-03* · U-AsansorServisiTest.ayniAdliTeknisyenDegisikligiKaydedilmeli | setField, when, ArgumentCaptor, verify, capture, @Mock | assertEquals, verify, assertThat, isEqualTo, beklenen 42L | Açık API varsa onunla kur ve oku |

### BakimGerceklestirmeTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [atananTeknisyenBirKezBaslatir](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L71) | 1 | 5 | FR-07* · U-BakimGerceklestirmeTest.atananTeknisyenBirKezBaslatir | mock, when, doAnswer, eq, any, verify, when ×3 | assertEquals, verify | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [rolAtamaVeSirketSiniriniKorur](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L87) | 1 | 4 | NFR-02* | verify, any | verifyNoInteractions, verify, never | Mevcut kontrolü aynen koru |
| [kapaliVeyaGecikmisGoreviBaslatmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L99) | 3 | 2 | FR-07* | EnumSource | yardımcı → reddet | Aynı girdileri MethodSource ile ver |
| [kontroluKaydederVeEskiSurumuReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L106) | 3 | 4 | FR-07* | EnumSource, when | assertEquals | Mevcut kontrolü aynen koru |
| [gecersizAciklamaVeyaIzniReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L119) | 4 | 2 | FR-07* · U-BakimGerceklestirmeTest.kontroluKaydederVeEskiSurumuReddeder | CsvSource, when | yardımcı → reddet | Hata beklentisini test gövdesine taşı |
| [tamamlanmisBakimdaKontrolVeKanitDegismez](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L128) | 1 | 2 | FR-07* | MockMultipartFile | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [eksikBulguBilgileriniReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L137) | 5 | 2 | FR-07* · U-BakimGerceklestirmeTest.eksikBulguBilgileriniReddeder | CsvSource | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [yalnizSorunluMaddeyeTekAcikBulguOlusturur](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L146) | 1 | 5 | FR-07* | when, any, thenAnswer, setField, verify, eq | assertEquals, verify, times, verifyNoMoreInteractions, beklenen 1 | Açık API varsa onunla kur ve oku |
| [kanitiMaddeyeBaglar](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L175) | 3 | 2 | FR-07* | CsvSource, when, eq, MockMultipartFile | assertEquals | Somut girdi kullan, çağrı yasaklarını koru |
| [hataliPdfYapisiVeBoyutAsimindaKanitYazmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L199) | 1 | 2 | FR-07* · U-BakimGerceklestirmeTest.kanitiMaddeyeBaglar | MockMultipartFile | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [eksikTaslagiSaklarEskiSurumleEzmez](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L210) | 1 | 4 | FR-07* · U-BakimGerceklestirmeTest.eksikTaslagiSaklarEskiSurumleEzmez | when, any, thenAnswer, setField, verify | assertEquals, verify, times, verifyNoMoreInteractions | Mevcut kontrolü aynen koru |
| [kontrolVeBulguyaGoreOnerir](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L239) | 5 | 1 | FR-07* | CsvSource | assertEquals | AAA düzenini koru |
| [eksigiBildirirVeTamamlamaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L270) | 7 | 5 | FR-07* | CsvSource, verify, any | assertTrue, verify, never | Akışı basit döngü ve açık beklentilere ayır |
| [onayGuncelSurumVeOnerilenSonucGerekir](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L289) | 1 | 4 | FR-07* | verify, any | assertTrue, isEmpty, verify, never | Mevcut kontrolü aynen koru |
| [acikBulguylaBirKezTamamlarVeIstanbulTarihiniKullanir](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L300) | 1 | 5 | FR-07* · U-BakimGerceklestirmeTest.eksigiBildirirVeTamamlamaz | when, eq, ArgumentCaptor, verify, capture, any | assertTrue, isEmpty, assertEquals, verify, times, assertFalse, never | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |

### BakimGuncellemeTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [yalnizDegisenBilgileriYazar](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L94) | 2 | 2 | FR-18* | EnumSource, when, verify, @Mock | assertSame, verify, times, verifyNoMoreInteractions | Aynı girdileri MethodSource ile ver |
| [normalizasyonSonrasiFarkYoksaYazmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L116) | 1 | 2 | FR-18* · U-BakimGuncellemeTest.yalnizDegisenBilgileriYazar | verify, @Mock | assertEquals, verify, verifyNoMoreInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [yetkisizBelgeSilinemez](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L125) | 3 | 4 | NFR-02* | MethodSource, @Mock | assertEquals, assertThrows, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [baskaSirketinBakiminaErisemez](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L133) | 1 | 4 | FR-07* · U-BakimGuncellemeTest.yetkisizBelgeSilinemez | verify, @Mock | assertEquals, assertThrows, verify, verifyNoMoreInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [kapaliVeyaDevamEdenBakimiKorur](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L141) | 3 | 4 | FR-07* | EnumSource, when, @Mock | verifyNoInteractions | Mevcut kontrolü aynen koru |
| [gecersizYeniAraligiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L150) | 4 | 1 | FR-18* | CsvSource, @Mock | assertEquals | AAA düzenini koru |
| [uygunOlmayanTeknisyeniReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L160) | 1 | 1 | FR-18* | when, verify, @Mock | assertTrue, verify | AAA düzenini koru |
| [digerGorevleCakismayiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L170) | 2 | 4 | FR-18* · U-BakimGuncellemeTest.gecersizYeniAraligiReddeder | CsvSource, when, @Mock | assertEquals | Mevcut kontrolü aynen koru |
| [kendiKaydiniHaricTutupSureyiHesaplar](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L181) | 1 | 2 | FR-18* · PDD-041-K | when, verify, @Mock | assertEquals, verify, verifyNoMoreInteractions, beklenen 75 | Somut girdi kullan, çağrı yasaklarını koru |
| [sablonKosullariniDenetler](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L200) | 3 | 2 | FR-18* | CsvSource, when, @Mock | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [uyumsuzSablondaGecmisYazmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L210) | 1 | 1 | FR-18* | when, verify, @Mock | assertTrue, verify | AAA düzenini koru |
| [gerekceZorunluluguVeSiniri](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L220) | 3 | 2 | FR-18* · U-BakimGuncellemeTest.sablonKosullariniDenetler | CsvSource, @Mock | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [baskaBakiminBelgesiniKaldiramaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L230) | 1 | 1 | FR-07* · U-BakimGuncellemeTest.baskaBakiminBelgesiniKaldiramaz | when, verify, @Mock | assertTrue, verify | AAA düzenini koru |
| [kategoriEksigiBozukPdfVeAdetAsiminiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L238) | 3 | 2 | FR-18* | ValueSource, MockMultipartFile, when, verify, any, @Mock | assertThrows, assertEquals, verify, never, verifyNoInteractions, beklenen AsansorApiException | Aynı girdileri MethodSource ile ver |
| [onayliSablonVeBelgeDegisikliginiYenidenOkuyupKaydeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L253) | 1 | 5 | FR-18* | mock, when, @Mock, when ×10 | assertSame | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L277) | 2 | 4 | FR-18* · U-BakimGuncellemeTest.eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz | ValueSource, verify, @Mock | verify, verifyNoInteractions | Mevcut kontrolü aynen koru |

### BakimPlanlamaServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [duzelticiBakimPlanlar](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L64) | 1 | 5 | FR-16* · U-BakimPlanlamaServisiTest.duzelticiBakimPlanlar | when, argThat, eq, any, verify, @Mock, when ×6 | assertEquals, verify, never | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [sirketKimligiGerekir](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L100) | 1 | 4 | FR-16* · U-BakimPlanlamaServisiTest.sirketKimligiGerekir | @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [erisilemeyenKaynagiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L110) | 2 | 2 | FR-16* · U-BakimPlanlamaServisiTest.erisilemeyenKaynagiReddeder | ValueSource, when, @Mock | yardımcı → reddet | Aynı girdileri MethodSource ile ver |
| [zamaniDogrular](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L126) | 5 | 2 | FR-16* · U-BakimPlanlamaServisiTest.zamaniDogrular | CsvSource, @Mock | yardımcı → reddet | Hata beklentisini test gövdesine taşı |
| [cakismayiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L136) | 5 | 4 | FR-16* · U-BakimPlanlamaServisiTest.cakismayiReddeder | CsvSource, when, @Mock | assertThrows, assertEquals, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [bitisikGorevleriAyirir](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L150) | 1 | 2 | FR-16* · U-BakimPlanlamaServisiTest.bitisikGorevleriAyirir | when, @Mock | assertFalse, assertEquals | Hazırlığı ayır, tek eylemi görünür kıl |
| [tekrarYazmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L165) | 1 | 4 | FR-16* · U-BakimPlanlamaServisiTest.tekrarYazmaz | when, verify, @Mock | assertEquals, verify | Mevcut kontrolü aynen koru |
| [sablonGerekir](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L179) | 1 | 1 | FR-16* · U-BakimPlanlamaServisiTest.sablonGerekir | when, verify, @Mock | verify, never | AAA düzenini koru |
| [belgeyiBaglar](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L188) | 1 | 2 | FR-16* · U-BakimPlanlamaServisiTest.belgeyiBaglar | MockMultipartFile, when, verify, @Mock | verify | Hazırlığı ayır, tek eylemi görünür kıl |
| [gecersizBelgeyiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L203) | 1 | 2 | FR-16* · U-BakimPlanlamaServisiTest.gecersizBelgeyiReddeder | when, MockMultipartFile, verify, any, @Mock | assertThrows, assertEquals, verify, never, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [belgeSinirlariniUygular](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L217) | 4 | 2 | FR-16* · U-BakimPlanlamaServisiTest.belgeSinirlariniUygular | CsvSource, mock, when, @Mock | yardımcı → reddet | Hata beklentisini test gövdesine taşı |
| [ilkAcikGoreviSorgular](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L228) | 1 | 5 | FR-16* · U-BakimPlanlamaServisiTest.ilkAcikGoreviSorgular | when, argThat, eq, @Mock | assertEquals | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |

### BakimServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [oturumKapsaminiKorur](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L42) | 1 | 4 | FR-01* · U-BakimServisiTest.oturumKapsaminiKorur | verify, @Mock | verify, verifyNoMoreInteractions | Mevcut kontrolü aynen koru |
| [birlesikFiltreleriKabulEder](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L61) | 1 | 1 | FR-07* · U-BakimServisiTest.birlesikFiltreleriKabulEder | verify, @Mock | verify | AAA düzenini koru |
| [detayBelgeVeGecmisiYetkisizOkutmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L73) | 3 | 4 | NFR-02* · U-BakimServisiTest.detayBelgeVeGecmisiYetkisizOkutmaz | MethodSource, @Mock | assertEquals, assertThrows, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [sirketKapsamindaBulunmayanDetayVeBelgeyiGizler](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L86) | 1 | 4 | FR-07* · U-BakimServisiTest.sirketKapsamindaBulunmayanDetayVeBelgeyiGizler | verify, @Mock | assertEquals, assertThrows, verify, verifyNoMoreInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [bosGecmisiBulunamayanBakimdanAyirir](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L97) | 1 | 2 | FR-07* · U-BakimServisiTest.bosGecmisiBulunamayanBakimdanAyirir | when, verify, @Mock | assertEquals, assertThrows, verify, beklenen AsansorApiException | Hazırlığı ayır, tek eylemi görünür kıl |
| [gecersizGecmisFiltresiniSorgudanOnceReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L119) | 6 | 2 | FR-07* · U-BakimServisiTest.gecersizGecmisFiltresiniSorgudanOnceReddeder | MethodSource, @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [yetkisizErisimiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L133) | 3 | 4 | NFR-02* · U-BakimServisiTest.yetkisizErisimiReddeder | MethodSource, @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [hataliFiltreyiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L153) | 6 | 2 | FR-07* · U-BakimServisiTest.hataliFiltreyiReddeder | MethodSource, @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |

### DenetimPlanlamaServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [teknisyenPlanlamaKilidiBileAlamaz](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L49) | 1 | 2 | FR-09* | @Test | assertEquals, assertThrows, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [baskaSirketinAsansoruIcinBelgeOkunmaz](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L57) | 1 | 4 | FR-03* · PDD-047-B-role | mock, verify | assertEquals, assertThrows, verify, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [takvimPersoneliReddederseGorevleriSorgulanmaz](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L66) | 1 | 2 | FR-09* | when, thenThrow | assertThrows, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [asansoreAitOlmayanBaglantiKaydiEngeller](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L75) | 2 | 4 | FR-03* | ValueSource, when, verify, any | assertThrows, assertTrue, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [bozukSablonlarSecimeSunulmaz](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L84) | 1 | 1 | FR-09* | when | assertEquals | AAA düzenini koru |
| [degisenSablonSurumuIlePlanYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L93) | 1 | 4 | FR-09* | when, verify, any | assertThrows, assertTrue, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [zorunluEksikTekrarliVeyaYabanciKategoriReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L102) | 3 | 4 | NFR-02* | ValueSource, when, verify, any | assertThrows, assertTrue, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [kilitSonrasiYalnizSecilenKapsamVeTemizBelgeAdiYazilir](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L112) | 1 | 4 | FR-09* | when, MockMultipartFile, verify | assertEquals, verify | Mevcut kontrolü aynen koru |
| [toplamBoyutSiniriAsilincaDosyalarOkunmadanDurulur](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L133) | 1 | 2 | FR-09* | mock, when | assertThrows, assertTrue, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |

### DenetimServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [yakinPlanlarBugunVeYedinciGunuIcerirIptalleriDislar](../../backend/src/test/java/com/liftsafe/unit/service/DenetimServisiTest.java#L31) | 1 | 2 | FR-09* | when | assertEquals, beklenen 2, 0 | Hazırlığı ayır, tek eylemi görünür kıl |
| [uyariSayisiTumunuKapsarIlkUcKritikSayisiVeTariheGoreSiralidir](../../backend/src/test/java/com/liftsafe/unit/service/DenetimServisiTest.java#L44) | 1 | 4 | FR-09* | when | assertEquals, beklenen 4L, 1L | Mevcut kontrolü aynen koru |
| [tersTarihAraligiAktarimdaDaReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/DenetimServisiTest.java#L57) | 1 | 2 | FR-09* | @Test | assertEquals, assertThrows, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [aktarimSayfaSiniriniKaldirirSirketVeFiltreyiKorur](../../backend/src/test/java/com/liftsafe/unit/service/DenetimServisiTest.java#L65) | 1 | 4 | FR-09* | when | assertEquals | Mevcut kontrolü aynen koru |

### KimlikDogrulamaServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [zorunluDegisimEskiOturumuDaEngeller](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L73) | 1 | 4 | FR-01* | when, @Mock | assertThrows, beklenen BadCredentialsException | Mevcut kontrolü aynen koru |
| [geciciParolaYenidenKullanilamaz](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L80) | 1 | 4 | FR-01* | when, verify, any, @Mock | assertThrows, verify, never, verifyNoInteractions | Mevcut kontrolü aynen koru |
| [yeniParolaBaytSiniriniAsamaz](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L92) | 1 | 4 | FR-01* | when, @Mock | assertThrows, verifyNoInteractions | Mevcut kontrolü aynen koru |
| [dogruBilgilerleGirisOturumVeJwtDonmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L104) | 1 | 4 | FR-01 · U-KimlikDogrulamaServisiTest.dogruBilgilerleGirisOturumVeJwtDonmeli | setField, when, any, ArgumentCaptor, verify, capture, @Mock, when ×4 | verify, assertAll, assertEquals, assertFalse | Mevcut kontrolü aynen koru |
| [yanlisParolaIleGirisReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L146) | 1 | 4 | FR-01 · U-KimlikDogrulamaServisiTest.yanlisParolaIleGirisReddedilmeli | when, verify, any, @Mock | assertThrows, assertEquals, verify, never, verifyNoInteractions, beklenen BadCredentialsException | Mevcut kontrolü aynen koru |
| [kayitsizKullaniciGenelHataIleReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L160) | 1 | 2 | FR-01 · U-KimlikDogrulamaServisiTest.kayitsizKullaniciGenelHataIleReddedilmeli | when, thenThrow, verify, @Mock | assertThrows, assertEquals, verify, verifyNoInteractions, beklenen BadCredentialsException | Somut girdi kullan, çağrı yasaklarını koru |
| [uygunOlmayanHesapGenelHataIleReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L173) | 1 | 4 | NFR-01* · U-KimlikDogrulamaServisiTest.uygunOlmayanHesapGenelHataIleReddedilmeli | when, thenThrow, verify, @Mock | assertThrows, assertEquals, verify, verifyNoInteractions, beklenen BadCredentialsException | Mevcut kontrolü aynen koru |
| [uzunParolaHesapSorgulanmadanReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L186) | 1 | 4 | FR-01 · U-KimlikDogrulamaServisiTest.uzunParolaHesapSorgulanmadanReddedilmeli | verify, any, @Mock | assertThrows, verifyNoInteractions, verify, never, beklenen BadCredentialsException | Mevcut kontrolü aynen koru |
| [desteklenenRoluOlmayanKullaniciReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L198) | 1 | 4 | NFR-02 · U-KimlikDogrulamaServisiTest.desteklenenRoluOlmayanKullaniciReddedilmeli | when, @Mock | assertThrows, verifyNoInteractions, beklenen BadCredentialsException | Mevcut kontrolü aynen koru |
| [oturumGuncelRollerdenOlusturulmali](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L211) | 1 | 4 | FR-01 · U-KimlikDogrulamaServisiTest.oturumGuncelRollerdenOlusturulmali | setField, when, @Mock | assertEquals, verifyNoInteractions | Mevcut kontrolü aynen koru |
| [gecersizOturumKimligiSorgulanmamali](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L228) | 1 | 4 | FR-01 · U-KimlikDogrulamaServisiTest.gecersizOturumKimligiSorgulanmamali | @Mock | assertThrows, assertEquals, verifyNoInteractions, beklenen BadCredentialsException | Mevcut kontrolü aynen koru |

### KullaniciEklemeServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [rolKaybiKaydiEngeller](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java#L37) | 1 | 4 | — | @Test | assertThrows, assertEquals, verifyNoInteractions, beklenen 403, AsansorApiException | Mevcut kontrolü aynen koru |
| [parolaTekrariUyusmuyor](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java#L44) | 1 | 4 | FR-01* | @Test | assertThrows, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [teknikAlanlarDenetciyeEklenemez](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java#L49) | 1 | 1 | FR-09* | verify | assertThrows, verify, never, beklenen AsansorApiException | AAA düzenini koru |
| [uzunFirmaAdindaEkIcinYerKalir](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java#L56) | 1 | 4 | — | when | assertEquals | Mevcut kontrolü aynen koru |
| [dosyaBoyutuOkumadanDogrulanir](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java#L63) | 1 | 2 | — | mock, when, verify | assertThrows, verify, never, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [teknikBelgeMetaverisiZorunludur](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java#L72) | 1 | 2 | — | mock | assertThrows, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |

### KullaniciServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [aktifSirketKullanicisiEpostaIleBulunmali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L46) | 1 | 4 | FR-01 · U-KullaniciServisiTest.aktifSirketKullanicisiEpostaIleBulunmali | @Mock | assertSame | Mevcut kontrolü aynen koru |
| [kayitsizEpostaBulunamamali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L60) | 1 | 1 | FR-01 · U-KullaniciServisiTest.kayitsizEpostaBulunamamali | when, @Mock | assertThrows, beklenen KayitBulunamadiException | AAA düzenini koru |
| [aktifHesapAktifOlarakDonmeli](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L70) | 1 | 1 | U-KullaniciServisiTest.aktifHesapAktifOlarakDonmeli | when, @Mock | assertTrue | AAA düzenini koru |
| [pasifHesapGirisYapamamali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L83) | 1 | 4 | FR-01* · U-KullaniciServisiTest.pasifHesapGirisYapamamali | when, @Mock | assertThrows, assertEquals, beklenen IsKuraliException | Mevcut kontrolü aynen koru |
| [atanmisRolBulunmali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L95) | 1 | 4 | NFR-02 · U-KullaniciServisiTest.atanmisRolBulunmali | when, @Mock | assertTrue | Mevcut kontrolü aynen koru |
| [atanmamisRolBulunmamali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L108) | 1 | 4 | NFR-02 · U-KullaniciServisiTest.atanmamisRolBulunmamali | when, @Mock | assertFalse | Mevcut kontrolü aynen koru |
| [dogruSirketUyeligindeOlumluDonmeli](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L121) | 1 | 4 | NFR-02 · U-KullaniciServisiTest.dogruSirketUyeligindeOlumluDonmeli | when, @Mock | assertTrue | Mevcut kontrolü aynen koru |
| [farkliSirketeUyelikReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L134) | 1 | 4 | NFR-02 · U-KullaniciServisiTest.farkliSirketeUyelikReddedilmeli | when, @Mock | assertFalse | Mevcut kontrolü aynen koru |
| [pasifSirketeBagliKullaniciGirisYapamamali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L147) | 1 | 4 | FR-01* · U-KullaniciServisiTest.pasifSirketeBagliKullaniciGirisYapamamali | @Mock | assertThrows, assertEquals, beklenen IsKuraliException | Mevcut kontrolü aynen koru |
| [sirketsizSuperAdminGirisYapabilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L161) | 1 | 4 | FR-01* · U-KullaniciServisiTest.sirketsizSuperAdminGirisYapabilmeli | @Mock | assertSame | Mevcut kontrolü aynen koru |
| [sirketsizSirketAdminGirisYapamamali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L175) | 1 | 4 | FR-01* · U-KullaniciServisiTest.sirketsizSirketAdminGirisYapamamali | @Mock | assertThrows, assertEquals, beklenen IsKuraliException | Mevcut kontrolü aynen koru |

### KullaniciYonetimiServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [teknisyenListeyiOkuyamazVeHesapDegistiremez](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L37) | 1 | 2 | — | @Test | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [listeVeAktarimAyniSirketFiltreVeOtuzGunEsiginiKullanir](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L45) | 1 | 4 | — | when, verify | assertSame, verify, never, verifyNoInteractions | Mevcut kontrolü aynen koru |
| [gecersizFiltreSorgulanmaz](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L59) | 4 | 2 | — | CsvSource | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [kendiHesabiniDegistiremez](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L68) | 2 | 2 | — | EnumSource | verifyNoInteractions | Aynı girdileri MethodSource ile ver |
| [sirketKapsamindaKilitlenemeyenHedefGizlenir](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L75) | 1 | 4 | — | when, verify | verify, verifyNoMoreInteractions | Mevcut kontrolü aynen koru |
| [engellenenDegisiklikDurumVeGecmisYazmaz](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L83) | 4 | 4 | — | CsvSource, when, verify | verify, verifyNoMoreInteractions | Mevcut kontrolü aynen koru |
| [esZamanliDegisiklikteBasariKaydiOlusmaz](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L95) | 1 | 4 | NFR-05* | when, verify | verify, never | Mevcut kontrolü aynen koru |
| [yoneticiDurumuDegisinceIkiHesabaDaGecmisYazilir](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L104) | 2 | 2 | — | CsvSource, when, verify | verify, verifyNoMoreInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [yoneticilikGeriAlinmissaProfilOkunmaz](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L117) | 1 | 4 | NFR-05* | verify | verify, verifyNoMoreInteractions | Mevcut kontrolü aynen koru |
| [gecersizNotKaydaGirmez](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L123) | 1 | 1 | — | when, verify | verify, never | AAA düzenini koru |
| [kendiParolasiniYoneticiOlarakSifirlayamaz](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L130) | 1 | 4 | FR-01* | @Test | verifyNoInteractions | Mevcut kontrolü aynen koru |

### MerkeziDenetimTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [okumaYetkisi](../../backend/src/test/java/com/liftsafe/unit/service/MerkeziDenetimTest.java#L17) | 1 | 4 | NFR-02* | @Test | assertThrows, beklenen AccessDeniedException | Mevcut kontrolü aynen koru |
| [aktarimYetkisi](../../backend/src/test/java/com/liftsafe/unit/service/MerkeziDenetimTest.java#L23) | 1 | 4 | NFR-02* · PDD-066-H-Okuma ve rapor yetkisi | @Test | assertThrows, beklenen AccessDeniedException | Mevcut kontrolü aynen koru |
| [tarihSiniri](../../backend/src/test/java/com/liftsafe/unit/service/MerkeziDenetimTest.java#L29) | 1 | 1 | — | @Test | assertEquals, assertThrows, beklenen 400, ResponseStatusException | AAA düzenini koru |
| [gecersizKaynakVeSiralama](../../backend/src/test/java/com/liftsafe/unit/service/MerkeziDenetimTest.java#L36) | 1 | 1 | PDD-066-H-Tarih, kaynak ve sıralama sınırı | @Test | assertThrows, beklenen ResponseStatusException | AAA düzenini koru |

### Pdd040ArizaAktarimiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [csvRiskliAlaniMetneCevirir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaAktarimiTest.java#L29) | 12 | 4 | FR-08* | ValueSource | assertTrue | Mevcut kontrolü aynen koru |
| [csvTirnakVeAyraciAlanIcindeTutarAtamayaSureVermez](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaAktarimiTest.java#L37) | 1 | 1 | FR-08* | @Test | assertTrue | AAA düzenini koru |
| [excelFormulYerineMetinYazarAtamayaSureVermez](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaAktarimiTest.java#L44) | 1 | 5 | FR-08* | XSSFWorkbook | assertEquals | Akışı basit döngü ve açık beklentilere ayır |

### Pdd040ArizaTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [yetkisizIstekVeriyeErisemez](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L56) | 4 | 4 | NFR-02* | MethodSource | verifyNoInteractions | Mevcut kontrolü aynen koru |
| [gecersizSayfaVeyaSiralamaAktarimdaDaReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L69) | 4 | 2 | FR-08* | CsvSource | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [filtreSinirlari](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L78) | 5 | 2 | FR-08* · AR-01 | CsvSource | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [varsayilanSayfalama](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L87) | 3 | 2 | FR-08* | CsvSource, when, eq, verify, any | assertEquals, verify, beklenen 1, 10 | Somut girdi kullan, çağrı yasaklarını koru |
| [buyukSayfadaOfsetTasmaz](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L100) | 1 | 2 | FR-08* | when, eq, verify, any | verify | Somut girdi kullan, çağrı yasaklarını koru |
| [aktarimFiltreleriVeSirayiKorurSayfaSiniriniKaldirir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L118) | 1 | 4 | FR-08* | when, eq, any | assertEquals, assertArrayEquals, assertTrue, assertFalse, beklenen 4 | Mevcut kontrolü aynen koru |
| [atanmamisFiltresiPersonelBaglantisiOlmayanlariKapsar](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L150) | 1 | 2 | FR-08* | when, eq | assertTrue | Somut girdi kullan, çağrı yasaklarını koru |
| [seceneklerVeTurDagilimiOturumSirketiyleSinirli](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L161) | 1 | 4 | FR-01* | @Test | assertEquals, assertTrue, assertArrayEquals, beklenen 4 | Mevcut kontrolü aynen koru |
| [istanbulYilBasindaBildirimVeCozumAyriSayilir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L176) | 3 | 2 | FR-08* | CsvSource | assertArrayEquals, assertTrue | Hazırlığı ayır, tek eylemi görünür kıl |
| [gecersizGrafikDonemi](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L187) | 3 | 2 | FR-08* | ValueSource | verifyNoInteractions | Aynı girdileri MethodSource ile ver |
| [acikSayisiSurelerVeEksikPolitikalar](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L194) | 3 | 5 | FR-08* · AR-04 | CsvSource, mock, when, any, eq, thenAnswer, when ×8 | assertEquals, assertTrue | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |

### Pdd042ArizaKaydiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [zorunluAlanlarVePersonelsizBildirim](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L84) | 1 | 5 | FR-08* · U-Pdd042ArizaKaydiTest.zorunluAlanlarVePersonelsizBildirim | @Mock | assertEquals, assertTrue, isEmpty | Akışı basit döngü ve açık beklentilere ayır |
| [atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L98) | 1 | 5 | FR-03* · U-Pdd042ArizaKaydiTest.atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz | when, any, ArgumentCaptor, verify, capture, @Mock, when ×4 | verify, assertEquals, assertNull, verifyNoMoreInteractions, verifyNoInteractions | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L131) | 1 | 2 | FR-08* · U-Pdd042ArizaKaydiTest.teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz | @Mock | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [arsivlenmisAsansorAktifKayitSorgusundanDonmezseYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L142) | 1 | 5 | FR-11* · U-Pdd042ArizaKaydiTest.arsivlenmisAsansorAktifKayitSorgusundanDonmezseYazilmaz | verify, argThat, eq, @Mock | assertEquals, verify | Girdiyi gerçek nesneyle kur, sonucu doğrudan karşılaştır |
| [bakimOturumSirketiVeSecilenAsansorlaEslesmeli](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L154) | 1 | 4 | FR-01* · U-Pdd042ArizaKaydiTest.bakimOturumSirketiVeSecilenAsansorlaEslesmeli | when, verify, @Mock | verify, assertEquals | Mevcut kontrolü aynen koru |
| [bosGerekceReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L164) | 2 | 2 | FR-08* · U-Pdd042ArizaKaydiTest.bosGerekceReddedilir | EnumSource, @Mock | assertEquals | Aynı girdileri MethodSource ile ver |
| [gelecektekiTespitVeGecmisPlanReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L173) | 1 | 2 | FR-08* · U-Pdd042ArizaKaydiTest.gelecektekiTespitVeGecmisPlanReddedilir | when, @Mock | assertEquals | Hazırlığı ayır, tek eylemi görünür kıl |
| [birDakikalikCakismaBileKaydiEngeller](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L185) | 2 | 4 | FR-08* · U-Pdd042ArizaKaydiTest.birDakikalikCakismaBileKaydiEngeller | CsvSource, when, @Mock, when ×3 | yardımcı → reddet | Mevcut kontrolü aynen koru |
| [ayniIstekteKayitVeBelgelerTekrarYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L197) | 1 | 4 | FR-08* · U-Pdd042ArizaKaydiTest.ayniIstekteKayitVeBelgelerTekrarYazilmaz | MockMultipartFile, when, any, ArgumentCaptor, verify, capture, @Mock, when ×3 | verify, assertNull, assertFalse, times, verifyNoMoreInteractions | Mevcut kontrolü aynen koru |
| [onMbUstuDosyaOkunmadanReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L219) | 1 | 2 | FR-08* · U-Pdd042ArizaKaydiTest.onMbUstuDosyaOkunmadanReddedilir | when, verify, @Mock | verify, never, verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [pngIcerigiFarkliMimeIleBildirilemez](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L228) | 1 | 2 | FR-08* · U-Pdd042ArizaKaydiTest.pngIcerigiFarkliMimeIleBildirilemez | MockMultipartFile, @Mock | verifyNoInteractions | Somut girdi kullan, çağrı yasaklarını koru |
| [belgeIcerigiSirketArizaVeDosyaKapsamindaAranir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L238) | 1 | 4 | FR-08* · U-Pdd042ArizaKaydiTest.belgeIcerigiSirketArizaVeDosyaKapsamindaAranir | verify, argThat, any, eq, @Mock | verify | Mevcut kontrolü aynen koru |

### Pdd044MudahaleTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [oncekiMudahaleninAcikKritikBulgusuDaKapanisiEngeller](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L29) | 1 | 4 | FR-08* | verify, any | assertThrows, assertEquals, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [gerekceliBasarisizKontrolBileCozumuEngeller](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L39) | 1 | 4 | FR-08* | verify, any | assertThrows, assertEquals, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [kapananKritikBulguVeBasariliKontrolCozumeIzinVerir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L48) | 1 | 4 | FR-08* | when, verify | assertEquals, assertNotNull, verify, times | Mevcut kontrolü aynen koru |
| [eskiSurumTaslagiOkumadanReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L74) | 1 | 4 | FR-08* | when, verify, any | assertThrows, assertEquals, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [gerekcesizUygulanamazKontrolBirlikteGonderilenIncelemeyiDeEngeller](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L83) | 1 | 4 | FR-08* | when, verify, any | assertThrows, assertEquals, verify, never, beklenen AsansorApiException | Mevcut kontrolü aynen koru |

### PlatformPolitikaTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [planliBakimYalnizAraliktaEtkin](../../backend/src/test/java/com/liftsafe/unit/service/PlatformPolitikaTest.java#L22) | 1 | 1 | FR-07* · PDD-065-H-Bakım aralığı ve geçersiz plan | @Test | assertTrue, assertFalse, assertThrows, beklenen AsansorApiException | AAA düzenini koru |
| [izlemeSinirlariVeLogGorunurlugu](../../backend/src/test/java/com/liftsafe/unit/service/PlatformPolitikaTest.java#L33) | 1 | 2 | — | @Test | assertDoesNotThrow, assertThrows, beklenen AsansorApiException | Hazırlığı ayır, tek eylemi görünür kıl |
| [istekParolasiJsonVeMetindeYok](../../backend/src/test/java/com/liftsafe/unit/service/PlatformPolitikaTest.java#L44) | 1 | 4 | FR-01* · PDD-065-H-Parolanın çıktıdan çıkarılması | @Test | assertEquals, assertFalse | Mevcut kontrolü aynen koru |
| [islemSinirlariVarsayilanlariBozmaz](../../backend/src/test/java/com/liftsafe/unit/service/PlatformPolitikaTest.java#L52) | 1 | 1 | PDD-065-H-İzleme ve iş kuralı sınırları | @Test | assertThrows, assertEquals, beklenen AsansorApiException | AAA düzenini koru |

### PlatformSirketTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [hataliDetayDonemiSorguCalistirmaz](../../backend/src/test/java/com/liftsafe/unit/service/PlatformSirketTest.java#L16) | 3 | 2 | — | CsvSource | assertThrows, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [gecersizGerekceVeritabaninaUlasmaz](../../backend/src/test/java/com/liftsafe/unit/service/PlatformSirketTest.java#L27) | 4 | 2 | — | NullAndEmptySource, ValueSource | assertThrows, verifyNoInteractions, beklenen AsansorApiException | Aynı girdileri MethodSource ile ver |
| [gecersizSutunTercihiKaydedilmez](../../backend/src/test/java/com/liftsafe/unit/service/PlatformSirketTest.java#L35) | 3 | 2 | — | ValueSource | assertThrows, verifyNoInteractions, beklenen AsansorApiException | Aynı girdileri MethodSource ile ver |

### ProfilServisiTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [kayittaKritikTercihlerKorunurVeGuncelProfilDonderilir](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L40) | 1 | 4 | — | when, any, eq, verify | assertEquals, verify | Mevcut kontrolü aynen koru |
| [istegeBagliBildirimlerKapatilabilirAmaIkiKritikBildirimZorunludur](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L54) | 1 | 4 | — | @Test | assertTrue, isEmpty, assertEquals | Mevcut kontrolü aynen koru |
| [kontrolKarakteriGecersizEpostaVeKisaTelefonReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L65) | 1 | 5 | — | @Test | assertEquals | Akışı basit döngü ve açık beklentilere ayır |
| [desteklenmeyenBoyutKisiselBilgilerYazilmadanReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L74) | 1 | 2 | — | @Test | assertEquals, assertThrows, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [hesapSirkettenAyrilmissaTercihlerYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L81) | 1 | 4 | — | verify, eq | assertThrows, assertEquals, verify, verifyNoMoreInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [cakisanEpostaIcinDigerHesapBilgisiDonmez](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L91) | 1 | 2 | — | when, any, thenThrow | assertThrows, assertEquals, assertFalse, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [teknisyenSirketOzetineErisemezVeGecmisKendiHesabiylaSinirlidir](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L99) | 1 | 4 | — | verify, any, eq | assertEquals, assertThrows, verify, verifyNoMoreInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [guvenlikOzetiEksikParolaGecmisiniUydurmaz](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L108) | 1 | 4 | FR-01* | mock, when, any, eq, thenAnswer, when ×3 | assertEquals | Mevcut kontrolü aynen koru |
| [buyukFotografBellegeAlinmadanReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L121) | 1 | 2 | — | mock, when, verify | assertEquals, assertThrows, verify, never, verifyNoInteractions, beklenen AsansorApiException | Somut girdi kullan, çağrı yasaklarını koru |
| [gecersizYeniFotografEskiFotografiSilmez](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L131) | 1 | 4 | — | MockMultipartFile | assertEquals, assertThrows, verifyNoInteractions, beklenen AsansorApiException | Mevcut kontrolü aynen koru |

### YeniSirketTest

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [gecerliPdfBelgeOlabilirAmaLogoOlamaz](../../backend/src/test/java/com/liftsafe/unit/service/YeniSirketTest.java#L13) | 1 | 2 | — | MockMultipartFile | assertEquals, assertThrows, beklenen AsansorApiException | Hazırlığı ayır, tek eylemi görünür kıl |
| [sirketYetkisiDosyaOkumayaYetmez](../../backend/src/test/java/com/liftsafe/unit/service/YeniSirketTest.java#L27) | 1 | 4 | NFR-02* | @Test | assertThrows, beklenen AccessDeniedException | Mevcut kontrolü aynen koru |
| [logoBoyutuIceriktenOnceSinirlanir](../../backend/src/test/java/com/liftsafe/unit/service/YeniSirketTest.java#L32) | 1 | 1 | — | MockMultipartFile | assertThrows, assertTrue, beklenen AsansorApiException | AAA düzenini koru |
| [sahteBelgeVeFazlaDosyaReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/YeniSirketTest.java#L38) | 1 | 4 | — | MockMultipartFile | assertThrows, assertTrue, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
## Entegrasyon


### FinansIT

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [v34TahsilatiKorunurVeGecisTekrarlanabilir](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L120) | 1 | 4 | PDD-063-H-Boş şema ve V34 → V37 geçişi | DB | assertEquals, assertThrows, beklenen 0, 1 | Mevcut kontrolü aynen koru |
| [dekontYuklemeRetVeSirketSiniri](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L130) | 1 | 4 | NFR-02* · PDD-063-H-Dekont, ret, onay, şirket sınırı | DB, MockMultipartFile | assertArrayEquals, assertThrows, beklenen AsansorApiException | Mevcut kontrolü aynen koru |
| [kismiOdemeLimitVeAudit](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L151) | 1 | 4 | — | DB | assertThrows, assertEquals, beklenen 1, AsansorApiException, DataIntegrityViolationException | Mevcut kontrolü aynen koru |
| [iadeOnayRetVeHariciTeyit](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L166) | 1 | 4 | PDD-063-H-İade aşamaları, harici teyit ve üst sınır | DB | assertThrows, beklenen AsansorApiException, DataIntegrityViolationException | Mevcut kontrolü aynen koru |
| [kismiVeTamIadeMukkerrerReferans](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L178) | 1 | 4 | — | DB | assertThrows, beklenen AsansorApiException, DataIntegrityViolationException | Mevcut kontrolü aynen koru |
| [duzeltmeVeIptalGecmisiKorur](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L195) | 1 | 4 | PDD-063-H-Fatura iptali, düzeltme ve geçmiş | DB | assertThrows, assertEquals, beklenen 2, AsansorApiException | Mevcut kontrolü aynen koru |
| [auditTekrariTumYazimiGeriAlir](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L209) | 1 | 4 | NFR-05* · PDD-063-H-Kısmi, fazla ve mükerrer ödeme, denetim kaydı | DB | assertThrows, assertEquals, beklenen DataIntegrityViolationException | Mevcut kontrolü aynen koru |
| [eszamanliTahsilattaBakiyeAsilamaz](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L218) | 1 | 4 | NFR-05* · PDD-063-H-Eşzamanlı ödeme | DB | assertEquals, beklenen 1 | Mevcut kontrolü aynen koru |

### LiftSafeIT

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [belgeKotaVeAbonelikAyniSirketeBaglanir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L130) | 1 | 4 | PDD-060-E-Dosya, kota, abonelik ve rollback | MockMvc, mock, MockMultipartFile | assertArrayEquals, call→assertEquals HTTP, HTTP 201 | Mevcut kontrolü aynen koru |
| [yeniSirketRolVePaketSiniri](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L147) | 1 | 4 | — | MockMvc | assertTrue, call→assertEquals HTTP, HTTP 403, 200 | Mevcut kontrolü aynen koru |
| [donemFinansVeDogrulanmamisOdeme](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L157) | 1 | 4 | PDD-060-E-Yetki, paket ve finans | MockMvc | assertEquals, beklenen 6, call→assertEquals HTTP, HTTP 200 | Mevcut kontrolü aynen koru |
| [yeniSirketTekrarKodParolaVeDenetim](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L165) | 1 | 4 | FR-01* · PDD-060-E-Yönetici, tekrar ve audit | MockMvc | assertEquals, assertTrue, call→assertEquals HTTP, HTTP 201, 409 | Mevcut kontrolü aynen koru |
| [gecersizBelgeGercekTransactionGeriAlir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L185) | 1 | 4 | NFR-05* | MockMvc, mock, MockMultipartFile | assertEquals, call→assertEquals HTTP, HTTP 200, 415 | Mevcut kontrolü aynen koru |
| [izlemeRolVeGizlilik](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L218) | 1 | 4 | PDD-064-H-SUPER_ADMIN erişimi, kapalı Actuator, filtreler | MockMvc | assertTrue, assertFalse, call→assertEquals HTTP, HTTP 401, 403, 400, 200 | Mevcut kontrolü aynen koru |
| [izlemePostgresFlyway](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L232) | 1 | 2 | PDD-064-H-PostgreSQL kapasitesi, Flyway sürümü ve doğrulaması | MockMvc | assertTrue, assertEquals, assertFalse, beklenen 0, call→assertEquals HTTP, HTTP 200 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [izlemeSaglikVeJvm](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L246) | 1 | 1 | PDD-064-H-Sağlık ve JVM | MockMvc | assertEquals, assertTrue, call→assertEquals HTTP, HTTP 200 | AAA düzenini koru |
| [ayarYetkisiVeZorunluKurallar](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L271) | 1 | 4 | NFR-02* | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 401, 403, 200, 400 | Mevcut kontrolü aynen koru |
| [v38V39KalicilikSurumVeVarsayilanlar](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L288) | 1 | 4 | — | MockMvc | assertTrue, assertEquals, assertFalse, beklenen 82, 1, 30, 15, 2, call→assertEquals HTTP, HTTP 200, 409 | Mevcut kontrolü aynen koru |
| [acikOnayVeYenidenDogrulama](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L315) | 1 | 4 | PDD-065-H-SUPER_ADMIN, zorunlu politikalar, onay ve tekrar doğrulama | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 400, 403, 200 | Mevcut kontrolü aynen koru |
| [auditCakismasiGercekKaydiGeriAlir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L331) | 1 | 4 | NFR-05* · PDD-065-H-V38/V39, sürüm, kalıcılık, izleme, varsayılanlar ve atomik audit | DB | assertThrows, assertEquals | Mevcut kontrolü aynen koru |
| [ilkParolaVeJwtSuresi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L347) | 1 | 4 | NFR-01* | MockMvc, clear | assertFalse, assertEquals, beklenen 420, call→assertEquals HTTP | Mevcut kontrolü aynen koru |
| [hesapKilidiSuresiVeSirketIzolasyonu](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L364) | 1 | 4 | NFR-02* · PDD-065-H-Parola, JWT, kilit ve izolasyon | DB | assertEquals, beklenen 1, HTTP 401, 200 | Mevcut kontrolü aynen koru |
| [fiyatDegisimiPolitikasi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L374) | 1 | 1 | — | DB | assertEquals | AAA düzenini koru |
| [faturaPolitikasi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L385) | 1 | 4 | PDD-065-H-Abonelik kataloğu ve finans | MockMvc, mock, MockMultipartFile | assertEquals, call→assertEquals HTTP | Mevcut kontrolü aynen koru |
| [denetimPlanlamaSiniri](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L398) | 1 | 2 | — | DB | yardımcı → plan, HTTP 400, 201, call→assertEquals | Hata beklentisini test gövdesine taşı |
| [bildirimVeDosyaPolitikasi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L405) | 1 | 2 | PDD-065-H-Operasyon, bildirim ve yükleme | MockMvc, mock, MockMultipartFile | assertFalse, assertTrue, assertNull, call→assertEquals HTTP | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [bakimModundaKritikKayitlarKorunur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L419) | 1 | 4 | FR-07* · PDD-065-H-Bakım modu, kritik kayıtlar ve şirket sınırı | MockMvc | assertTrue, call→assertEquals HTTP, HTTP 503, 404, 200 | Mevcut kontrolü aynen koru |
| [platformRolSiniri](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L435) | 1 | 4 | NFR-02* | MockMvc | call→assertEquals HTTP, HTTP 200, 403 | Mevcut kontrolü aynen koru |
| [platformKotaVeAylikDagilim](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L447) | 1 | 4 | — | MockMvc | assertEquals, beklenen 3, 2, 1, 5, call→assertEquals HTTP, HTTP 200 | Mevcut kontrolü aynen koru |
| [ikinciSayfaVeTamFiltreliCsv](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L470) | 1 | 2 | PDD-059-F-Türkçe arama, durum filtresi, sıralama, ikinci sayfa ve CSV | MockMvc | assertEquals, assertTrue, assertFalse, beklenen 11, 1, call→assertEquals HTTP, HTTP 200 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [durumGecmisiVeOturumIzolasyonu](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L493) | 1 | 4 | NFR-02* · PDD-059-F-Durum geçişleri, sürüm, oturum ve audit | MockMvc, clear | assertEquals, call→assertEquals HTTP, HTTP 200, 204, 409, 401 | Mevcut kontrolü aynen koru |
| [kotaEsikleriVeLimitsizSirket](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L515) | 1 | 4 | PDD-059-F-KPI girdileri, aylık büyüme ve kota eşikleri | MockMvc | assertEquals, beklenen 1, call→assertEquals HTTP, HTTP 200 | Mevcut kontrolü aynen koru |
| [kritikArizaVeKendiSirketiEngeli](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L533) | 1 | 4 | FR-08* · PDD-059-F-Rol ve şirket sınırı | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 409 | Mevcut kontrolü aynen koru |
| [teknikSirketKorunur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L547) | 1 | 4 | — | MockMvc | assertFalse, assertEquals, call→assertEquals HTTP, HTTP 200, 404 | Mevcut kontrolü aynen koru |
| [sirketYoneticisiPlatformKayitlariniOkuyamazVeYazamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L585) | 1 | 4 | — | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 403 | Mevcut kontrolü aynen koru |
| [detaySirketKapsamiVeKritikSayaclar](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L592) | 1 | 4 | PDD-061-H-Yetki, şirket ve KPI kapsamı | MockMvc | assertEquals, beklenen 2, 1, 0, call→assertEquals HTTP, HTTP 404 | Mevcut kontrolü aynen koru |
| [tamOnIkiAyVeIstanbulGunSiniri](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L607) | 1 | 2 | PDD-061-H-Geçmiş, boş değer, İstanbul tarih sınırı | MockMvc | assertEquals, assertTrue, beklenen 12, 1, 0, call→assertEquals HTTP, HTTP 200 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [dahiliNotVeSurumCakismasi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L621) | 1 | 4 | PDD-061-H-Not gizliliği ve işlem sürümü | DB | assertEquals, assertFalse | Mevcut kontrolü aynen koru |
| [sonYoneticiVeYabanciHesapKorunur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L633) | 1 | 4 | NFR-02* | DB | assertEquals | Mevcut kontrolü aynen koru |
| [yoneticiEklePasiflestirVeEtkinlestir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L641) | 1 | 2 | — | DB | assertEquals, assertFalse, assertTrue, beklenen 2 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [parolaSifirlamaOturumuGecersizKilar](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L654) | 1 | 4 | FR-01* · PDD-061-H-Yönetici, rol, oturum | MockMvc, clear | assertEquals, assertFalse, call→assertEquals HTTP, HTTP 200, 400, 401, 409 | Mevcut kontrolü aynen koru |
| [abonelikKotaVeOdemeAyrimi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L668) | 1 | 4 | PDD-061-H-Abonelik ve finans | MockMvc | assertEquals, beklenen 1, call→assertEquals HTTP, HTTP 201, 400, 200, 409 | Mevcut kontrolü aynen koru |
| [kismiTahsilatVadeSiniriVeFinansIzolasyonu](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L686) | 1 | 4 | NFR-02* | DB | assertEquals, beklenen 100, 2 | Mevcut kontrolü aynen koru |
| [belgeIndirmeIzolasyonVeIcerikKoruma](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L702) | 1 | 4 | NFR-02* · PDD-061-H-Belge ve XLSX | MockMvc, mock, MockMultipartFile | assertArrayEquals, assertTrue, assertEquals, call→assertEquals HTTP, HTTP 201, 404, 415 | Mevcut kontrolü aynen koru |
| [xlsxYalnizSeciliSirketOzeti](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L719) | 1 | 4 | — | DB, XSSFWorkbook | assertEquals, assertTrue, assertFalse, beklenen 200 | Mevcut kontrolü aynen koru |
| [abonelikUclariSirketYoneticisineKapali](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L778) | 1 | 4 | PDD-062-H-HTTP yetkisi ve şirket kapsamı | MockMvc | call→assertEquals HTTP, HTTP 403 | Mevcut kontrolü aynen koru |
| [aylikYillikMatrahVeDenemeAyrimi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L785) | 1 | 2 | PDD-062-H-MRR, ARR, ortalama ve ücretsiz deneme | DB | assertEquals, assertTrue, isEmpty, beklenen 2, 1, 3 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [kendiSirketiVeTeknikKayitKorunur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L800) | 1 | 4 | — | MockMvc | assertEquals, beklenen 2, call→assertEquals HTTP, HTTP 404, 403 | Mevcut kontrolü aynen koru |
| [katalogSurumuSozlesmeyiDegistirmez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L813) | 1 | 4 | PDD-062-H-Paket sürümü, fiyat koruması | DB | assertEquals, assertFalse, beklenen 2, 1, 3 | Mevcut kontrolü aynen koru |
| [aylikDusurmeyiYillikFiyatTersineCeviremez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L830) | 1 | 2 | PDD-062-H-Dönem eşlemesi, eksik fiyat | DB | assertEquals, beklenen 72 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [yillikYukseltmeAylikFiyataBakmaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L843) | 1 | 2 | — | DB | assertEquals | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [kullanimAltinaDusurmeKayitSilmez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L858) | 1 | 4 | PDD-062-H-Kota ve mevcut kayıtlar | DB | assertEquals, beklenen 2 | Mevcut kontrolü aynen koru |
| [askiAcmaVeIptalSirketIleOdemeyiDegistirmez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L874) | 1 | 4 | PDD-062-H-Durum, ödeme bağımsızlığı ve audit | DB | assertEquals, assertFalse, beklenen 0 | Mevcut kontrolü aynen koru |
| [yenilemeVeUzatmaFiyatiKorur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L894) | 1 | 4 | PDD-062-H-Uzatma ve yenileme | DB | assertEquals | Mevcut kontrolü aynen koru |
| [talepOnayiUygulamadanAyridir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L907) | 1 | 2 | PDD-062-H-Talep, onay, uygulama, ret, izolasyon | DB | assertEquals | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [yabanciTalepVeReddedilenTalepUygulanamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L924) | 1 | 4 | NFR-02* | DB | assertEquals | Mevcut kontrolü aynen koru |
| [finansYetkiVeBelgeIzolasyonu](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L942) | 1 | 4 | NFR-02* · PDD-063-H-HTTP yetkisi, şirket ve belge izolasyonu | MockMvc | assertTrue, isEmpty, call→assertEquals HTTP, HTTP 403, 404, 400 | Mevcut kontrolü aynen koru |
| [mrrFaturaVeTahsilatAyriKalir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L970) | 1 | 4 | PDD-063-H-MRR/ARR, fatura, tahsilat, vadeler ve maskeleme | DB | assertEquals, assertFalse, beklenen 0, 6, 1 | Mevcut kontrolü aynen koru |
| [faturaMultipartVergiVePdf](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L997) | 1 | 4 | PDD-063-H-Vergi, PDF fatura ve sekiz raporun 24 çıktısı | MockMvc, mock, MockMultipartFile | assertEquals, assertTrue, call→assertEquals HTTP, HTTP 200 | Mevcut kontrolü aynen koru |
| [sekizRaporUcBicimdeOkunur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1011) | 1 | 2 | — | DB, XSSFWorkbook | assertTrue, assertFalse | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [merkeziYetki068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1049) | 1 | 4 | NFR-02* · PDD-068-H-merkeziYetki068 | MockMvc | assertTrue, call→assertEquals HTTP, HTTP 403, 200 | Mevcut kontrolü aynen koru |
| [tekilSirketKaydi068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1056) | 1 | 4 | PDD-068-H-tekilSirketKaydi068 | MockMvc, clear | assertFalse, assertEquals, assertTrue, call→assertEquals HTTP, HTTP 201, 200, 404 | Mevcut kontrolü aynen koru |
| [tekPlatformYoneticisi068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1073) | 1 | 2 | PDD-068-H-tekPlatformYoneticisi068 | MockMvc | assertTrue, call→assertEquals HTTP, HTTP 200, 409 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [doluKota068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1085) | 1 | 4 | PDD-068-H-doluKota068 | MockMvc | assertTrue, assertEquals, call→assertEquals HTTP, HTTP 409 | Mevcut kontrolü aynen koru |
| [rolOturumVeMuhur068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1097) | 1 | 4 | FR-01* · PDD-068-H-rolOturumVeMuhur068 | MockMvc, clear | assertEquals, call→assertEquals HTTP, HTTP 200, 401 | Mevcut kontrolü aynen koru |
| [sonYonetici068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1111) | 1 | 4 | PDD-068-H-sonYonetici068 | MockMvc | assertTrue, call→assertEquals HTTP, HTTP 409 | Mevcut kontrolü aynen koru |
| [yetkiYukseltme068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1118) | 1 | 4 | NFR-02* · PDD-068-H-yetkiYukseltme068 | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 409 | Mevcut kontrolü aynen koru |
| [aktifGorev068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1124) | 1 | 4 | PDD-068-H-aktifGorev068 | MockMvc | assertTrue, assertEquals, call→assertEquals HTTP, HTTP 409 | Mevcut kontrolü aynen koru |
| [eskiSurum068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1130) | 1 | 4 | PDD-068-H-eskiSurum068 | MockMvc | assertTrue, call→assertEquals HTTP, HTTP 200, 409 | Mevcut kontrolü aynen koru |
| [yenidenDogrulama068](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1139) | 1 | 4 | PDD-068-H-yenidenDogrulama068 | MockMvc | assertFalse, call→assertEquals HTTP, HTTP 403 | Mevcut kontrolü aynen koru |
| [migrations](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1149) | 1 | 5 | PDD-054-Flyway | DB | assertTrue, assertEquals, beklenen 0 | Akışı basit döngü ve açık beklentilere ayır |
| [session](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1159) | 1 | 1 | FR-01* | DB | assertTrue | AAA düzenini koru |
| [wrongPassword](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1160) | 1 | 4 | NFR-01* | DB | yardımcı → login, HTTP 401, call→assertEquals | Mevcut kontrolü aynen koru |
| [firstLoginRequiresNewPassword](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1161) | 1 | 4 | FR-01* | MockMvc | assertFalse, assertTrue, assertEquals, call→assertEquals HTTP, HTTP 409, 200, 401 | Mevcut kontrolü aynen koru |
| [repeatedCreationReturnsSameUser](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1173) | 1 | 2 | — | MockMvc | assertEquals, assertTrue, call→assertEquals HTTP, HTTP 201 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [yetkisizKayit](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1192) | 1 | 4 | NFR-02* | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 200, 403 | Mevcut kontrolü aynen koru |
| [platformRoluAtanamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1197) | 1 | 4 | — | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 400 | Mevcut kontrolü aynen koru |
| [sirketVeAdresIstekteDegistirilemez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1202) | 1 | 4 | — | MockMvc | assertEquals, assertFalse, call→assertEquals HTTP, HTTP 201, 200 | Mevcut kontrolü aynen koru |
| [sahteFotografReddedilir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1210) | 1 | 4 | — | MockMvc, mock, MockMultipartFile | assertEquals, call→assertEquals HTTP, HTTP 415 | Mevcut kontrolü aynen koru |
| [belgeYoluTemizlenirVeTeknikPersonelleEslesir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1237) | 1 | 2 | — | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 201 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [farkliAdlaAyniBelgeKaydiEngeller](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1246) | 1 | 4 | — | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 400 | Mevcut kontrolü aynen koru |
| [eszamanliKayitlar](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1252) | 1 | 4 | NFR-05* · PDD-055-B · Şirket, roller, BCrypt ve çakışmalar | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 200, 201 | Mevcut kontrolü aynen koru |
| [disabled](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1285) | 1 | 4 | — | DB | yardımcı → login, HTTP 401, call→assertEquals | Mevcut kontrolü aynen koru |
| [anonymous](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1289) | 1 | 4 | NFR-02* · PDD-054-JWT, giriş, rol | MockMvc | call→assertEquals HTTP, HTTP 401 | Mevcut kontrolü aynen koru |
| [corruptSignature](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1290) | 1 | 4 | NFR-01* | MockMvc | call→assertEquals HTTP, HTTP 401 | Mevcut kontrolü aynen koru |
| [technicianCannotManageUsers](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1294) | 1 | 4 | — | MockMvc | call→assertEquals HTTP, HTTP 200, 403 | Mevcut kontrolü aynen koru |
| [companyUsers](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1295) | 1 | 1 | — | MockMvc | assertTrue, assertFalse, call→assertEquals HTTP, HTTP 200 | AAA düzenini koru |
| [selfProtection](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1304) | 1 | 4 | — | DB | yardımcı → disable, HTTP 403, call→assertEquals + aktiflik | Mevcut kontrolü aynen koru |
| [foreignAccount](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1305) | 1 | 4 | NFR-02* | DB | yardımcı → disable, HTTP 404, call→assertEquals + aktiflik | Mevcut kontrolü aynen koru |
| [activeTask](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1306) | 1 | 4 | PDD-056-F · Yönetici sınırları ve hesap güvenliği | DB | yardımcı → disable, HTTP 409, call→assertEquals + aktiflik | Mevcut kontrolü aynen koru |
| [disableIdleUser](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1307) | 1 | 2 | — | DB | yardımcı → disable, HTTP 204, call→assertEquals + aktiflik | Hata beklentisini test gövdesine taşı |
| [profile](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1308) | 1 | 1 | — | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 200 | AAA düzenini koru |
| [invalidEmail](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1312) | 1 | 1 | PDD-054-Profil ve ayarlar | MockMvc | call→assertEquals HTTP, HTTP 400 | AAA düzenini koru |
| [pageSize](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1322) | 1 | 2 | — | DB | yardımcı → settings, HTTP 200, call→assertEquals | Hata beklentisini test gövdesine taşı |
| [mandatoryNotification](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1323) | 1 | 2 | — | DB | yardımcı → settings, HTTP 400, call→assertEquals | Hata beklentisini test gövdesine taşı |
| [lift](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1324) | 1 | 1 | FR-03* | DB | assertTrue | AAA düzenini koru |
| [foreignLift](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1325) | 1 | 4 | NFR-02* | MockMvc | call→assertEquals HTTP, HTTP 404 | Mevcut kontrolü aynen koru |
| [assignedWork](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1326) | 1 | 1 | FR-07* · PDD-054-Asansör ve bakım | MockMvc | assertTrue, call→assertEquals HTTP, HTTP 200 | AAA düzenini koru |
| [startWork](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1329) | 1 | 1 | FR-07* | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 200 | AAA düzenini koru |
| [unassigned](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1333) | 1 | 4 | NFR-02* | MockMvc | call→assertEquals HTTP, HTTP 200, 404 | Mevcut kontrolü aynen koru |
| [fault](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1334) | 1 | 1 | FR-08* | DB | assertTrue | AAA düzenini koru |
| [foreignFault](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1335) | 1 | 4 | NFR-02* | MockMvc | call→assertEquals HTTP, HTTP 404 | Mevcut kontrolü aynen koru |
| [emptyAction](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1336) | 1 | 1 | — | MockMvc | call→assertEquals HTTP, HTTP 400 | AAA düzenini koru |
| [staleAction](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1337) | 1 | 4 | — | MockMvc | call→assertEquals HTTP, HTTP 409 | Mevcut kontrolü aynen koru |
| [draft](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1338) | 1 | 1 | PDD-054-Arıza ve müdahale | MockMvc | assertEquals, assertTrue, call→assertEquals HTTP, HTTP 200 | AAA düzenini koru |
| [checklist](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1346) | 1 | 1 | PDD-054-Denetim ve kontrol listesi | DB | assertTrue | AAA düzenini koru |
| [inactiveChecklist](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1347) | 1 | 1 | — | DB | assertEquals | AAA düzenini koru |
| [snapshot](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1359) | 1 | 1 | — | DB | assertTrue, HTTP 201 | AAA düzenini koru |
| [obsoleteVersion](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1363) | 1 | 4 | — | DB | yardımcı → plan, HTTP 400, call→assertEquals | Mevcut kontrolü aynen koru |
| [duplicateCategory](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1364) | 1 | 2 | — | DB | yardımcı → plan, HTTP 400, call→assertEquals | Hata beklentisini test gövdesine taşı |
| [detaySirketVeRolSiniri](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1366) | 1 | 4 | NFR-02* · PDD-056-B · Şirket izolasyonu ve istatistikler | MockMvc | call→assertEquals HTTP, HTTP 200, 403, 401, 404 | Mevcut kontrolü aynen koru |
| [notYazariVeGecmis](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1380) | 1 | 2 | — | MockMvc | assertEquals, assertTrue, assertFalse, beklenen 0, call→assertEquals HTTP, HTTP 400, 201, 401, 200 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [belgeIcerigiVeSahipligi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1399) | 1 | 4 | PDD-056-D/E · Belge erişimi, notlar ve hareketler | MockMvc | assertFalse, assertEquals, assertTrue, beklenen 200, call→assertEquals HTTP, HTTP 201, 200, 404 | Mevcut kontrolü aynen koru |
| [istatistikKaynaklariTekilVeGecikmeAyrik](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1416) | 1 | 2 | — | MockMvc | assertEquals, beklenen 5, 2, 1, call→assertEquals HTTP, HTTP 200 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [zorunluDegisimVeSifirlama](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1438) | 1 | 2 | — | MockMvc | assertEquals, assertTrue, assertFalse, call→assertEquals HTTP, HTTP 204, 404, 200 | Beklenen HTTP kodunu veya DB sonucunu son adımda göster |
| [auditHttpYetki](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1469) | 1 | 4 | NFR-02* | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 403 | Mevcut kontrolü aynen koru |
| [auditFiltreKpi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1477) | 1 | 4 | PDD-066-H-HTTP yetkisi, şirket izolasyonu, filtre ve KPI | MockMvc | assertEquals, beklenen 1, call→assertEquals HTTP, HTTP 200 | Mevcut kontrolü aynen koru |
| [auditDetayMaske](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1489) | 1 | 4 | PDD-066-H-Eski ve yeni değerler, maskeleme | MockMvc | assertEquals, assertFalse, call→assertEquals HTTP, HTTP 200 | Mevcut kontrolü aynen koru |
| [auditSaltOkunur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1503) | 1 | 4 | — | DB, when | SQL istisna denetimi | Mevcut kontrolü aynen koru |
| [auditRollback](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1520) | 1 | 4 | NFR-05* · PDD-066-H-Yazma koruması, bağımsız hata kaydı | DB | assertEquals | Mevcut kontrolü aynen koru |
| [auditV40V42Muhru](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1533) | 1 | 4 | — | MockMvc | assertTrue, assertEquals, beklenen 0, call→assertEquals HTTP, HTTP 200 | Mevcut kontrolü aynen koru |
| [auditDegismisKayit](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1545) | 1 | 4 | PDD-066-H-V40–V42 ve SHA-256 | DB | assertEquals | Mevcut kontrolü aynen koru |
| [auditRapor](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1557) | 3 | 4 | — | MockMvc, ValueSource, XSSFWorkbook | assertEquals, assertTrue, assertFalse, beklenen 200, 2, 1, call→assertEquals HTTP, HTTP 409 | Mevcut kontrolü aynen koru |
| [auditBinSiniri](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L1589) | 1 | 4 | PDD-066-H-CSV, Excel ve PDF içeriği, filtre, maskeleme, tekil kayıt ve 1.000 satır sınırı | MockMvc | assertEquals, call→assertEquals HTTP, HTTP 200, 413 | Mevcut kontrolü aynen koru |

### Pdd044MigrationIT

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [eskiBulguZamaniVeSirketSiniriKorunur](../../backend/src/test/java/com/liftsafe/integration/Pdd044MigrationIT.java#L11) | 1 | 4 | NFR-02* · PDD-044-I-migration | DB, Flyway | assertEquals, assertThrows, assertTrue, beklenen 2, 1, 0, SQLException | Mevcut kontrolü aynen koru |
| [eskiSozlesmeKorunurVeAyniSurumuTekYazarDegistirir](../../backend/src/test/java/com/liftsafe/integration/Pdd044MigrationIT.java#L102) | 1 | 4 | — | DB, Flyway, TransactionTemplate | assertTrue, assertEquals, assertThrows, beklenen 3, 0, 1, 2, 75 | Mevcut kontrolü aynen koru |
## Selenium


### BakimArizaE2E

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [talimatliPlan](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L44) | 1 | 2 | FR-16* · PDD-057-C2-21 | WebDriver, sendKeys | one→assertEquals(1) | Eylemden sonra görünür sonucu açıkça doğrula |
| [planDuzenle](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L51) | 1 | 2 | FR-18* · PDD-057-C2-22 | WebDriver, click, sendKeys | one→assertEquals(1), until | Eylemden sonra görünür sonucu açıkça doğrula |
| [personelCakismasi](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L80) | 1 | 4 | FR-16* · PDD-057-C2-23 | WebDriver, click | one→assertEquals(1), text→bekleme | Mevcut kontrolü aynen koru |
| [bakimTamamla](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L95) | 1 | 2 | FR-07* · PDD-057-C2-24 | WebDriver, By, click, sendKeys | one→assertEquals(1), text→bekleme, until | Somut girdi kullan, çağrı yasaklarını koru |
| [planGecmisi](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L115) | 1 | 2 | FR-17* · PDD-057-C2-25 | WebDriver, By | one→assertEquals(1), text→bekleme, until | Eylemden sonra görünür sonucu açıkça doğrula |
| [kritikAriza](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L125) | 1 | 4 | FR-08* · PDD-057-C2-26 | WebDriver, sendKeys, click | one→assertEquals(1), text→bekleme | Mevcut kontrolü aynen koru |
| [arizaDuzenle](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L154) | 1 | 2 | FR-08* · PDD-057-C2-27 | WebDriver, Keys | one→assertEquals(1), until | Eylemden sonra görünür sonucu açıkça doğrula |
| [teknikBulgu](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L176) | 1 | 2 | FR-08* · PDD-057-C2-28 | WebDriver | one→assertEquals(1), text→bekleme | Eylemden sonra görünür sonucu açıkça doğrula |
| [acikKalir](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L200) | 1 | 2 | FR-08* · PDD-057-C2-29 | WebDriver | finish→sonuç metni | Eylemden sonra görünür sonucu açıkça doğrula |
| [cozum](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java#L201) | 1 | 2 | FR-08* · PDD-057-C2-30 | WebDriver | finish→sonuç metni | Eylemden sonra görünür sonucu açıkça doğrula |

### DenetimKullaniciE2E

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [guvenlikPlani](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L58) | 1 | 2 | FR-09* · PDD-057-C3-31 | WebDriver | count→assertEquals | Eylemden sonra görünür sonucu açıkça doğrula |
| [denetciUygunlugu](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L65) | 1 | 2 | FR-09* · PDD-057-C3-32 | WebDriver | assertFalse, count→assertEquals, text→bekleme | Eylemden sonra görünür sonucu açıkça doğrula |
| [bulguVeKontrolListesi](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L96) | 1 | 2 | FR-09* · PDD-057-C3-33 | WebDriver, By | assertFalse, assertTrue, count→assertEquals, text→bekleme | Eylemden sonra görünür sonucu açıkça doğrula |
| [kritikUyari](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L110) | 1 | 4 | PDD-057-C3-34 | WebDriver, By | assertTrue, count→assertEquals, until | Mevcut kontrolü aynen koru |
| [tamamlananSonuc](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L122) | 1 | 2 | PDD-057-C3-35 | WebDriver, Select, By | assertTrue, count→assertEquals, until | Eylemden sonra görünür sonucu açıkça doğrula |
| [sirketHesapDurumu](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L135) | 1 | 4 | PDD-057-C3-36 | WebDriver, click, By | count→assertEquals, text→bekleme, until | Mevcut kontrolü aynen koru |
| [merkeziFiltre](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L164) | 1 | 1 | PDD-057-C3-37 | WebDriver, sendKeys, By | assertTrue, count→assertEquals, until | AAA düzenini koru |
| [kotaSiniri](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L173) | 1 | 4 | PDD-057-C3-38 | WebDriver, sendKeys, By, click | assertFalse, count→assertEquals, text→bekleme, until | Mevcut kontrolü aynen koru |
| [rolVeYetki](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L190) | 1 | 4 | NFR-02* · PDD-057-C3-39 | WebDriver, By, executeScript, click | isEmpty, assertEquals, count→assertEquals, text→bekleme, until, beklenen 200L | Mevcut kontrolü aynen koru |
| [sonYoneticiAudit](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java#L220) | 1 | 4 | PDD-057-C3-40 | WebDriver | count→assertEquals, text→bekleme, until | Mevcut kontrolü aynen koru |

### GirisE2E

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [oturumSuresiDolar](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L156) | 1 | 4 | FR-01* · PDD-057-C1-11. JWT süresi bitince 401 ve giriş ekranı | WebDriver, WebDriverWait, By, click | isEmpty, noSession→assertTrue, until | Mevcut kontrolü aynen koru |
| [teknisyenAsansorYonetemez](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L169) | 1 | 2 | FR-03* · PDD-057-C1-12. Teknisyenin düzenleme bağlantısı | WebDriver, By | assertTrue, isEmpty, text→bekleme | Somut girdi kullan, çağrı yasaklarını koru |
| [pasifHesapReddedilir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L178) | 1 | 4 | PDD-057-C1-13. Pasif hesap reddi | WebDriver | assertEquals, noSession→assertTrue, beklenen 1 | Mevcut kontrolü aynen koru |
| [yabanciSirketKaydiGizlenir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L186) | 1 | 4 | NFR-02* · PDD-057-C1-14. Başka şirkete ait detay için 404 | WebDriver | assertTrue, assertFalse, text→bekleme | Mevcut kontrolü aynen koru |
| [geciciParolaTekrarKullanilamaz](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L200) | 1 | 4 | FR-01* · PDD-057-C1-15. Geçici parola tekrarının reddi ve değişim | WebDriver, clear | assertEquals, text→bekleme | Mevcut kontrolü aynen koru |
| [asansorOlusturulur](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L212) | 1 | 4 | FR-03* · PDD-057-C1-16. Asansör oluşturma | WebDriver, click | başlık bekleme | Detay başlığını girilen adla karşılaştır |
| [asansorGuncellenir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L220) | 1 | 1 | FR-05* · PDD-057-C1-17. Asansör güncelleme | WebDriver, click | assertEquals, başlık bekleme | AAA düzenini koru |
| [mukerrerKodReddedilir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L232) | 1 | 4 | FR-03* · PDD-057-C1-18. Tekrarlanan kodun reddi | WebDriver, click | assertEquals, text→bekleme | Mevcut kontrolü aynen koru |
| [asansorArsivlenir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L240) | 1 | 1 | FR-11* · PDD-057-C1-19. Arşiv listesine taşıma | WebDriver, click, Select | assertTrue | AAA düzenini koru |
| [belgeYuklenir](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L253) | 1 | 2 | FR-06* · PDD-057-C1-20. Teknik belge yükleme | WebDriver, By, sendKeys, click | text→bekleme | Eylemden sonra görünür sonucu açıkça doğrula |
| [asansorFiltreleme](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L267) | 1 | 1 | FR-03* · PDD-057-B1-Asansörleri listele, koda göre filtrele ve filtreyi kaldır | WebDriver, click, sendKeys, By | assertEquals, until | AAA düzenini koru |
| [bakimPlanlama](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L279) | 1 | 2 | FR-16* · PDD-057-B1-Teknisyen ve şablon seçerek bakım planla | WebDriver, click, Select, sendKeys, By | assertEquals, text→bekleme, until | Eylemden sonra görünür sonucu açıkça doğrula |
| [arizaOlusturma](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L296) | 1 | 2 | FR-08* · PDD-057-B1-Arıza oluştur ve kaydı doğrula | WebDriver, sendKeys, click | assertEquals, text→bekleme | Eylemden sonra görünür sonucu açıkça doğrula |
| [kullaniciOlusturma](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L311) | 1 | 2 | PDD-057-B1-Rol ve geçici parola ile kullanıcı oluştur | WebDriver, click, By, sendKeys | assertEquals, count→assertEquals, text→bekleme, until, beklenen 1 | Eylemden sonra görünür sonucu açıkça doğrula |
| [kullaniciDetayi](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L325) | 1 | 2 | PDD-057-B1-Seçilen teknisyenin kimliğini detayda doğrula | WebDriver, click, By | text→bekleme, until | Eylemden sonra görünür sonucu açıkça doğrula |
| [basariliGiris](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L336) | 1 | 1 | FR-01* · PDD-057-A-Geçerli hesapla kullanıcı adını göster | WebDriver | assertEquals | AAA düzenini koru |
| [hataliGiris](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L342) | 1 | 1 | FR-01* · PDD-057-A-Yanlış parolayı reddet | WebDriver | assertEquals, noSession→assertTrue | Hata metnini birebir koru |
| [cikis](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L349) | 1 | 2 | FR-01* · PDD-057-A-Çıkışta oturumu kapat | WebDriver | noSession→assertTrue | Oturum alanının kaybolduğunu sonda göster |
| [yetkisizErisim](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L356) | 1 | 4 | NFR-02* · PDD-057-A-Oturumsuz arıza sayfasını engelle ve API için 401 döndür | WebDriver, executeAsyncScript | assertEquals, noSession→assertTrue, beklenen 401L | Mevcut kontrolü aynen koru |
| [zorunluParola](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java#L362) | 1 | 4 | FR-01* · PDD-057-A-İlk parolayı değiştir, eskiyi reddet ve yeniyi kabul et | WebDriver | assertEquals | Mevcut kontrolü aynen koru |

### PlatformE2E

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [genelBakis](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L41) | 1 | 1 | PDD-057-C4-41 | WebDriver | assertTrue, count→assertEquals, text→bekleme | AAA düzenini koru |
| [sirketVeIlkYonetici](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L52) | 1 | 4 | PDD-057-C4-42 | WebDriver, sendKeys, click, By | one→assertEquals(1), until | Mevcut kontrolü aynen koru |
| [detayKotalari](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L83) | 1 | 4 | PDD-057-C4-43 | WebDriver, click | one→assertEquals(1), text→bekleme | Mevcut kontrolü aynen koru |
| [askidaAudit](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L96) | 1 | 4 | PDD-057-C4-44 | WebDriver, sendKeys, click | one→assertEquals(1), text→bekleme | Mevcut kontrolü aynen koru |
| [paketFiyati](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L120) | 1 | 2 | PDD-057-C4-45 | WebDriver | one→assertEquals(1) | Eylemden sonra görünür sonucu açıkça doğrula |
| [abonelikKotasi](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L131) | 1 | 4 | PDD-057-C4-46 | WebDriver | one→assertEquals(1) | Mevcut kontrolü aynen koru |
| [faturaVergisi](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L147) | 1 | 4 | PDD-057-C4-47 | WebDriver, click | one→assertEquals(1), text→bekleme | Mevcut kontrolü aynen koru |
| [odemeTekrari](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L160) | 1 | 4 | PDD-057-C4-48 | WebDriver, click, By | one→assertEquals(1), text→bekleme | Mevcut kontrolü aynen koru |
| [parolaPolitikasi](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L181) | 1 | 4 | FR-01* · PDD-057-C4-49 | WebDriver, click | assertEquals, one→assertEquals(1), count→assertEquals, text→bekleme, until, beklenen 0 | Mevcut kontrolü aynen koru |
| [merkeziAudit](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java#L192) | 1 | 4 | PDD-057-C4-50 | WebDriver, By, Select, click | assertFalse, one→assertEquals(1), text→bekleme, until | Mevcut kontrolü aynen koru |
## Python AI Agent · ayrı envanter


### test_agent.py · Tests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_request](../../ai-agent/test_agent.py#L18) | 1 | 5 | — | unittest, Mock | assertEqual, assertTrue, assertLess | Ajan katmanında ayrı tut |
| [test_limits](../../ai-agent/test_agent.py#L27) | 1 | 4 | — | unittest, Mock | assertEqual | Güvenceyi koru |
| [test_connection](../../ai-agent/test_agent.py#L34) | 1 | 5 | — | unittest, Mock | assertEqual | Ajan katmanında ayrı tut |
| [test_bad_response](../../ai-agent/test_agent.py#L39) | 1 | 5 | — | unittest, Mock | assertEqual, assert_called_once | Ajan katmanında ayrı tut |
| [test_preflight](../../ai-agent/test_agent.py#L47) | 1 | 5 | — | unittest, Mock, patch | assertEqual, assert_not_called | Ajan katmanında ayrı tut |

### test_analysis.py · AnalysisTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_xml](../../ai-agent/test_analysis.py#L13) | 1 | 5 | — | unittest, TemporaryDirectory | assertEqual | Ajan katmanında ayrı tut |
| [test_indirect_and_missing](../../ai-agent/test_analysis.py#L34) | 1 | 5 | — | unittest | assertEqual | Ajan katmanında ayrı tut |
| [test_selection](../../ai-agent/test_analysis.py#L41) | 1 | 5 | — | unittest, TemporaryDirectory | assertTrue, assertFalse, assertEqual | Ajan katmanında ayrı tut |
| [test_no_raw_data](../../ai-agent/test_analysis.py#L65) | 1 | 5 | — | unittest, Mock | assertEqual | Ajan katmanında ayrı tut |

### test_coverage_diff.py · CoverageTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_gate_checks_build_and_regression](../../ai-agent/test_coverage_diff.py#L32) | 1 | 4 | — | unittest, patch | assertRaisesRegex, assertRaises | Güvenceyi koru |
| [test_exact_success_only](../../ai-agent/test_coverage_diff.py#L64) | 1 | 5 | — | unittest | assertEqual, assertIsNone, assertFalse | Ajan katmanında ayrı tut |
| [test_changed_line_and_branch_regression](../../ai-agent/test_coverage_diff.py#L71) | 1 | 5 | — | unittest | assertEqual, assertIn | Ajan katmanında ayrı tut |
| [test_new_file_and_line_shift](../../ai-agent/test_coverage_diff.py#L87) | 1 | 5 | — | unittest | assertEqual, assertTrue | Ajan katmanında ayrı tut |
| [test_deleted_and_unexecuted_tests_even_with_replacements](../../ai-agent/test_coverage_diff.py#L98) | 1 | 5 | — | unittest | assertEqual, assertIsNone | Ajan katmanında ayrı tut |

### test_deployment.py · ReleaseTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_missing_target_never_connects](../../ai-agent/test_deployment.py#L38) | 1 | 4 | — | unittest, patch | assertRaisesRegex, assertRaises, assertEqual, assert_not_called, assertIn | Güvenceyi koru |
| [test_failed_and_blocked_reports_stop_before_packaging](../../ai-agent/test_deployment.py#L58) | 1 | 4 | — | unittest, subTest, patch | assertEqual, assertRaises, assert_not_called | Güvenceyi koru |
| [test_gate_and_stale_build](../../ai-agent/test_deployment.py#L76) | 1 | 4 | — | unittest, patch | assertRaises, assert_not_called | Güvenceyi koru |
| [test_local_api_and_unsafe_origins_rejected](../../ai-agent/test_deployment.py#L82) | 1 | 4 | — | unittest | assertRaisesRegex, assertRaises | Güvenceyi koru |
| [test_pending_migration_stops_before_upload](../../ai-agent/test_deployment.py#L101) | 1 | 4 | — | unittest | assertRaisesRegex, assertEqual | Güvenceyi koru |
| [test_staging_cannot_enable_migrations](../../ai-agent/test_deployment.py#L108) | 1 | 4 | — | unittest | assertRaisesRegex, assertEqual | Güvenceyi koru |
| [test_bad_probe_rolls_back_and_stays_failed](../../ai-agent/test_deployment.py#L116) | 1 | 4 | — | unittest | assertRaisesRegex, assertEqual | Güvenceyi koru |
| [test_unverified_rollback_is_not_success](../../ai-agent/test_deployment.py#L125) | 1 | 4 | — | unittest | assertRaisesRegex, assertEqual | Güvenceyi koru |
| [test_mismatched_commit](../../ai-agent/test_deployment.py#L132) | 1 | 4 | — | unittest, Mock | assertRaisesRegex, assertEqual | Güvenceyi koru |

### test_failures.py · FailureTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_evidence](../../ai-agent/test_failures.py#L34) | 1 | 5 | — | unittest | assertEqual, assertTrue, assertIsNone, assertNotIn, assertFalse | Ajan katmanında ayrı tut |
| [test_lifecycle](../../ai-agent/test_failures.py#L64) | 1 | 5 | — | unittest, sqlite3 | assertEqual | Ajan katmanında ayrı tut |
| [test_repair_guard](../../ai-agent/test_failures.py#L74) | 1 | 5 | — | unittest | assertRaises | Ajan katmanında ayrı tut |
| [test_application_change_blocks_repair](../../ai-agent/test_failures.py#L111) | 1 | 4 | — | unittest, patch | assert_not_called, assertEqual | Güvenceyi koru |
| [test_review_never_flips_gate](../../ai-agent/test_failures.py#L120) | 1 | 4 | — | unittest, patch | assert_called_once, assertIn, assertEqual, assertRaises | Güvenceyi koru |

### test_generator.py · GeneratorTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_completion](../../ai-agent/test_generator.py#L13) | 1 | 5 | — | unittest, patch, TemporaryDirectory, Mock | assertGreater, assertEqual, assertTrue, assertRaises, assert_called_once | Ajan katmanında ayrı tut |
| [test_local_oracle](../../ai-agent/test_generator.py#L56) | 1 | 5 | — | unittest | assertEqual | Ajan katmanında ayrı tut |
| [test_rejections](../../ai-agent/test_generator.py#L61) | 1 | 4 | — | unittest | assertEqual, assertFalse, assertTrue, assertNotIn | Güvenceyi koru |
| [test_selection](../../ai-agent/test_generator.py#L73) | 1 | 5 | — | unittest | assertNotIn, assertRaises | Ajan katmanında ayrı tut |
| [test_http_error_redaction](../../ai-agent/test_generator.py#L88) | 1 | 5 | — | unittest, patch, Mock | assertEqual, assertNotIn | Ajan katmanında ayrı tut |
| [test_offline_pipeline](../../ai-agent/test_generator.py#L94) | 1 | 5 | — | unittest, patch, TemporaryDirectory | assertEqual | Ajan katmanında ayrı tut |
| [test_dynamic_batch](../../ai-agent/test_generator.py#L115) | 1 | 5 | — | unittest, patch | assertGreater, assertIn, assertNotIn, assertEqual, assertRaises | Ajan katmanında ayrı tut |
| [test_batch_budget](../../ai-agent/test_generator.py#L150) | 1 | 5 | — | unittest, patch, Mock | assertEqual, assertTrue, assertGreater, assert_called_once | Ajan katmanında ayrı tut |

### test_local_deploy.py · LocalTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_system_engine](../../ai-agent/test_local_deploy.py#L15) | 1 | 4 | — | unittest, patch, subprocess | assertEqual, assertRaisesRegex, assert_called_once | Güvenceyi koru |
| [test_confirm_after_probe](../../ai-agent/test_local_deploy.py#L53) | 1 | 4 | — | unittest, patch, Mock | assertEqual, assert_called_once | Güvenceyi koru |
| [test_rollback_requires_previous_probe](../../ai-agent/test_local_deploy.py#L62) | 1 | 4 | — | unittest, patch, Mock | assertRaises, assertEqual | Güvenceyi koru |
| [test_history](../../ai-agent/test_local_deploy.py#L73) | 1 | 4 | — | unittest, patch, TemporaryDirectory | assertEqual, assertRaises | Güvenceyi koru |
| [test_live_evidence](../../ai-agent/test_local_deploy.py#L87) | 1 | 4 | — | unittest, patch | assertEqual, assertRaises | Güvenceyi koru |
| [test_running_is_not_healthy](../../ai-agent/test_local_deploy.py#L104) | 1 | 4 | — | unittest, patch | assertRaisesRegex | Güvenceyi koru |
| [test_jenkins_never_bootstraps](../../ai-agent/test_local_deploy.py#L113) | 1 | 4 | — | unittest, patch, Mock | assertRaisesRegex, assert_not_called | Güvenceyi koru |
| [test_archive_tampering](../../ai-agent/test_local_deploy.py#L120) | 1 | 4 | — | unittest, patch, TemporaryDirectory, Mock | assertRaisesRegex, assert_not_called | Güvenceyi koru |

### test_memory.py · HistoryTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_new_rules_survive_slot_changes](../../ai-agent/test_memory.py#L28) | 1 | 4 | — | unittest | assertEqual | Güvenceyi koru |
| [test_lifecycle](../../ai-agent/test_memory.py#L39) | 1 | 4 | — | unittest | assertEqual | Güvenceyi koru |
| [test_distinct_rules](../../ai-agent/test_memory.py#L56) | 1 | 4 | — | unittest | assertEqual | Güvenceyi koru |
| [test_manual](../../ai-agent/test_memory.py#L61) | 1 | 4 | — | unittest, patch | assertRaises, assertEqual, assertFalse | Güvenceyi koru |
| [test_anonymous](../../ai-agent/test_memory.py#L75) | 1 | 4 | — | unittest, Mock | assertNotIn | Güvenceyi koru |
| [test_workspace_guard](../../ai-agent/test_memory.py#L83) | 1 | 4 | — | unittest, patch | assertRaises | Güvenceyi koru |
| [test_critical_selection](../../ai-agent/test_memory.py#L88) | 1 | 4 | — | unittest | assertIn | Güvenceyi koru |
| [test_gate_missing_regression](../../ai-agent/test_memory.py#L108) | 1 | 4 | — | unittest | assertEqual | Güvenceyi koru |
| [test_report_idempotency](../../ai-agent/test_memory.py#L114) | 1 | 4 | — | unittest | assertEqual, assertIsNone, assertFalse | Güvenceyi koru |

### test_panel_details.py · PanelTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_evidence](../../ai-agent/test_panel_details.py#L14) | 1 | 5 | — | unittest | assertEqual | Ajan katmanında ayrı tut |
| [test_install](../../ai-agent/test_panel_details.py#L21) | 1 | 5 | — | unittest, TemporaryDirectory, patch, sqlite3 | assertRaises, assertIsNone | Ajan katmanında ayrı tut |

### test_pull_requests.py · Publication

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_success_and_duplicate](../../ai-agent/test_pull_requests.py#L43) | 1 | 4 | PDD-089-A/B | unittest | assertEqual, assertTrue, assertIn | Güvenceyi koru |
| [test_failure_no_replay](../../ai-agent/test_pull_requests.py#L55) | 1 | 4 | PDD-089-A/B | unittest | assertEqual | Güvenceyi koru |
| [test_same_revision_different_proposal](../../ai-agent/test_pull_requests.py#L60) | 1 | 4 | PDD-089-A/B | unittest | assertEqual | Güvenceyi koru |
| [test_stale_main](../../ai-agent/test_pull_requests.py#L66) | 1 | 4 | PDD-089-A/B | unittest | assertEqual | Güvenceyi koru |
| [test_unauthorized](../../ai-agent/test_pull_requests.py#L71) | 1 | 4 | PDD-089-A/B | unittest, patch | assertEqual, assertNotIn | Güvenceyi koru |
| [test_loop_fast_and_gate](../../ai-agent/test_pull_requests.py#L77) | 1 | 4 | PDD-089-A/B | unittest, patch | assertEqual, assert_not_called | Güvenceyi koru |
| [test_tampering](../../ai-agent/test_pull_requests.py#L86) | 1 | 4 | PDD-089-A/B | unittest | assertEqual, assert_not_called | Güvenceyi koru |
| [test_repair_only_fixture](../../ai-agent/test_pull_requests.py#L91) | 1 | 4 | PDD-089-A/B | unittest, patch | assertEqual, assert_not_called, assertTrue | Güvenceyi koru |

### test_review.py · ReviewTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_risk_and_existing_test](../../ai-agent/test_review.py#L35) | 1 | 5 | — | unittest | assertEqual | Ajan katmanında ayrı tut |
| [test_target_no_fallback](../../ai-agent/test_review.py#L44) | 1 | 5 | — | unittest, Mock | assertEqual, assert_not_called | Ajan katmanında ayrı tut |
| [test_closed_code](../../ai-agent/test_review.py#L51) | 1 | 5 | — | unittest | assertRaises | Ajan katmanında ayrı tut |
| [test_mockito_closed_choices_and_retry](../../ai-agent/test_review.py#L58) | 1 | 5 | — | unittest, patch | assertEqual, assertNotIn | Ajan katmanında ayrı tut |
| [test_budget_history_and_integrity](../../ai-agent/test_review.py#L82) | 1 | 5 | — | unittest, patch | assertGreater, assertNotIn, assertFalse, assertEqual, assertTrue | Ajan katmanında ayrı tut |
| [test_reject_survivor](../../ai-agent/test_review.py#L103) | 1 | 4 | — | unittest, patch | assertEqual, assertFalse | Güvenceyi koru |

### test_review_box.py · ContainerTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_no_engine_or_image](../../ai-agent/test_review_box.py#L16) | 1 | 4 | — | unittest, patch | assertRaisesRegex, assertEqual | Güvenceyi koru |
| [test_stage_only](../../ai-agent/test_review_box.py#L22) | 1 | 4 | — | unittest, subprocess, patch | assertRaises, assertEqual | Güvenceyi koru |
| [test_limits_and_cleanup](../../ai-agent/test_review_box.py#L29) | 1 | 4 | — | unittest, subprocess, patch | assertRaisesRegex, assertEqual, assertIn, assertNotIn, assert_called_with | Güvenceyi koru |
| [test_copy_failure_never_starts_worker](../../ai-agent/test_review_box.py#L46) | 1 | 4 | — | unittest, patch | assertRaisesRegex, assertEqual, assertIn | Güvenceyi koru |
| [test_mutation_verdicts](../../ai-agent/test_review_box.py#L57) | 1 | 4 | — | unittest, patch | assertEqual, assertIn, assertRaisesRegex | Güvenceyi koru |

### test_runner.py · RunnerTests

| Metot | N | K | ID | Teknik | Mevcut assertion veya koşul | Öneri |
|---|---:|---:|---|---|---|---|
| [test_expiry_poll](../../ai-agent/test_runner.py#L17) | 1 | 4 | — | unittest, patch | assertTrue, assertEqual | Güvenceyi koru |
| [test_unsupported_and_missing](../../ai-agent/test_runner.py#L28) | 1 | 4 | — | unittest, patch | assertEqual, assert_not_called | Güvenceyi koru |
| [test_tenant_requires_both_positive_controls](../../ai-agent/test_runner.py#L37) | 1 | 4 | — | unittest, patch | assertEqual | Güvenceyi koru |
| [test_denial_with_write](../../ai-agent/test_runner.py#L45) | 1 | 4 | — | unittest, patch | assertEqual | Güvenceyi koru |
| [test_invalid_before_expiry](../../ai-agent/test_runner.py#L50) | 1 | 4 | — | unittest, patch | assertEqual | Güvenceyi koru |
| [test_timeout](../../ai-agent/test_runner.py#L54) | 1 | 4 | — | unittest, patch | assertEqual | Güvenceyi koru |
