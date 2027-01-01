# PDD-090-B2 · YDG birim test seçimi

2027-01-01 · [Özgün istek](../prompts/090-B2-unit.md) · [451 testlik başlangıç](090-B-unit.md) · [İzlenebilirlik](../../prompts/traceability.md)

**125/125 geçti.** 35 sınıfın tümü temsil ediliyor. Önceki 287 metodun 171’i kaldırıldı (267 çalıştırma). 26 metotta veri çeşitliliği azaltıldı (59 çalıştırma). Yeni birleştirme veya devre dışı bırakma yapılmadı. 116 metot, parametre girdileri dahil 125 gerçek çalıştırma üretiyor.

| Birim ölçümü | Önce | Sonra | Fark |
|---|---:|---:|---:|
| Surefire çalıştırması | 451 | 125 | −326 |
| Başarısız / hata / atlanan | 0 / 0 / 0 | 0 / 0 / 0 | 0 |
| JaCoCo satır | 2550 / 6281 (%40,60) | 1527 / 6281 (%24,31) | −1023 satır · −16,29 puan |
| JaCoCo dal | 1547 / 4684 (%33,03) | 720 / 4684 (%15,37) | −827 dal · −17,66 puan |

## Seçim ve kalan risk

- Doğru ve yanlış giriş, yedi JWT doğrulaması, şifre değişimi, şirket ve rol sınırları korundu. Artık boş oturum, eksik şirket ve eksik rol her uçta ayrı denenmiyor. Örneğin arıza sorgusunda personel, bakım okumasında rolsüz kullanıcı kaldı. Yetki hatasının başka bir oturum türüne özgü olması gözden kaçabilir.
- Asansör kodu, kayıt, liste, yetkisiz erişimde 404, güncellemede kimlik ve geçmiş tarihleri, çakışmada yazmama, belge ekleme ve silme kaldı. Güncellemenin bütün teknik alanları ve işlem günlüğünün tam metni artık doğrulanmıyor. Şirket koşulu için Criteria kontrolü kaldı. Arşivde şirket ve yetki matrisi üç yazma işlemine indirildi. Detay, uygunluk ve liste için aynı matris yok. Silme gerekçesinin salt boşluk durumu servis seviyesinde çıkarıldı.
- Bakımda çakışma, tekrar gönderim, teknisyen ataması, eski sürüm, kapalı kayıt ve onay kontrolleri kaldı. Kanıt dosyası türleri, şablon ve bulgu çeşitleri, bitişik görevler, raporlar ve SQL ayrıntılarında hata yakalama gücü azaldı. Arıza aktarımında şirket bağları, sıralama ve sayfalama kontrol edilir. Her filtre parametresi, tarih ve SQL ifadesi tek tek karşılaştırılmıyor.
- Kullanıcı yönetiminde son yönetici, açık görev, kendi hesabı, yabancı şirket ve eşzamanlı değişiklik korundu. Başarılı durum değişikliği için pasifleştirme temsilî örnektir. CSV ve Excel formül güvenliği, finans yetkisi ve kuruş hesabı korunuyor. Sağlık, yedek, dağıtım ve CI raporu ayrıntılarının birim kapsamı önemli ölçüde düştü.
- Bazı sınıflar yalnızca olumsuz senaryo içeriyor. Örneğin kullanıcı eklemede yetki ve parola uyuşmazlığı, platform şirketinde boş gerekçe var. Olumlu akışlar başka katmanlarda da bulunuyor. Kısa AAA örnekleri için AsansorGuncellemeIstegiTest, ReviewTest ve PlatformSirketTest uygun. Özel kalıcı alanlar ve işlem geçmişinde reflection, AssertJ ve Mockito captor, Excel’de POI gibi teknikler hâlâ var.

### Diğer katmanlarla örtüşme

| Çıkarılan veya daraltılan birim kontrolü | Kaynakta kalan senaryo | Doğrudan kapsanmayan bölüm |
|---|---|---|
| Aktif kullanıcıyı e-postayla bulma | LiftSafeIT.session, GirisE2E.basariliGiris | Aynı nesnenin dönmesi |
| Profil formu | LiftSafeIT.invalidEmail | Kontrol karakteri ve kısa telefon |
| Asansör alan ve yükleme çeşitleri | GirisE2E.asansorGuncellenir, belgeYuklenir | Tüm zorunlu alanlar, MIME ve boyut matrisi |
| Bakım planı çeşitleri | BakimArizaE2E.planDuzenle, personelCakismasi | Tüm sınır saatleri ve şablonlar |
| Hesap ve kullanıcı ekleme | LiftSafeIT.selfProtection, GirisE2E.kullaniciOlusturma | Tüm rol ve ek dosya bileşimleri |

Bu eşlemeler kaynak incelemesine dayanır. Entegrasyon, Selenium ve Python çalıştırılmadı. Birleşik kapsam veya Quality Gate sonucu çıkarılamaz.

## Ölçüm ve CI

Her iki koşuda backend dizininde aynı 365 sınıf, JaCoCo 0.8.13 ve aşağıdaki komut kullanıldı. İlk etiket b2before, son etiket b2verified. Yerel karşılaştırma dosyaları backend/target/090b2-before.xml ve 090b2-after.xml. Aynı dizindeki 090b-b2before.log ve 090b-b2verified.log Surefire sonuçlarını içerir.

~~~powershell
$etiket = 'b2verified'
mvn.cmd -B jacoco:prepare-agent test jacoco:report "-Djacoco.destFile=target/090b-$etiket.exec" "-Djacoco.dataFile=target/090b-$etiket.exec" '-Djacoco.sessionId=unit' '-Djacoco.append=false'
~~~

En çok kapsanan satır kaybeden dosyalar OperasyonController.java (100), CiVerileri.java (87), BakimRepository.java (85), KaliteRaporu.java (70) ve ApiOlcumleri.java (50). **125, FAST/FULL için 488 ve panel için 487 alt sınırını karşılamıyor.** Eşikler ve altyapı aynı kaldı. Final aşamasında tüm katmanların kapsamı ve kritik açıklar birlikte değerlendirilmeli.

## Metot envanteri

Her satır eski ve yeni çalıştırma sayısını verir. Sıfır, adında belirtilen kontrolün bağımsız birim testinin kaldırıldığını gösterir. Birden fazla girdi azaltıldığında kalan örnekler son sütundadır. Bağlantılar güncel kaynaklara gider. Eski gereksinim etiketleri [090-A](090-A-test-analizi.md) ve [090-B](090-B-unit.md) kayıtlarındadır.

### GuvenlikYapilandirmasiTest · 7 → 7

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [gecerliJwtKabulEdilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L44) | 1 | 1 | korundu |
| [bozukJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L61) | 1 | 1 | korundu |
| [farkliAnahtarlaImzalanmisJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L71) | 1 | 1 | korundu |
| [suresiDolmusJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L82) | 1 | 1 | korundu |
| [farkliYayimcininJwtDegeriReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L93) | 1 | 1 | korundu |
| [sonaErmeTarihiOlmayanJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L104) | 1 | 1 | korundu |
| [kimlikAlaniOlmayanJwtReddedilmeli](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java#L114) | 1 | 1 | korundu |

### SistemIzlemeTest · 12 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| eskiVeEksikOlcumSaglikliSayilmaz | 1 | 0 | çıkarıldı |
| apiGozlemiModulVeYuzdelikleriBirlestirir | 1 | 0 | çıkarıldı |
| [sirketKimligiYalnizDogrulanmisOturumdanAlinir](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L21) | 1 | 1 | korundu |
| [guvenlikOlaylariVeMaskeleme](../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java#L43) | 1 | 1 | korundu |
| logMesajiVeAuditDisaridaKalir | 1 | 0 | çıkarıldı |
| teknikLogFiltreSayfaVeGruplama | 1 | 0 | çıkarıldı |
| esikTekrariKesintiVeOlcumBosluklari | 1 | 0 | çıkarıldı |
| yedekButunlukVeGeriYuklemeBagimsiz | 1 | 0 | çıkarıldı |
| xmlSonSinifRaporuVeKapsam | 1 | 0 | çıkarıldı |
| baglantiHatasiVeZamanAsimiBasariSayilmaz | 1 | 0 | çıkarıldı |
| jenkinsBuildTestDeployVeTekilKosu | 1 | 0 | çıkarıldı |
| webhookTeslimiVeDepoAyriDogrulanir | 1 | 0 | çıkarıldı |

### DosyaBicimiTest · 8 → 1

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| guvenliEtiketOlusturulmali | 1 | 0 | çıkarıldı |
| [uyumsuzUzantiReddedilmeli](../../backend/src/test/java/com/liftsafe/service/DosyaBicimiTest.java#L13) | 5 | 1 | rapor.jpg.bat |
| webpBoyutuVeKapsamiDogrulanmali | 1 | 0 | çıkarıldı |
| kesilmisDosyalarReddedilmeli | 1 | 0 | çıkarıldı |

### FinansTest · 3 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [yetkisizFinansErisimiDbOncesindeKesilir](../../backend/src/test/java/com/liftsafe/service/FinansTest.java#L16) | 1 | 1 | korundu |
| [yaslandirmaEsikleriVeKuruslar](../../backend/src/test/java/com/liftsafe/service/FinansTest.java#L34) | 1 | 1 | korundu |
| yaklasanVadelerBugunuVeSonGunuIcerir | 1 | 0 | çıkarıldı |

### ReviewTest · 1 → 1

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [sadeceKayitliRolBulunur](../../backend/src/test/java/com/liftsafe/service/ReviewTest.java#L9) | 1 | 1 | korundu |

### BakimRepositoryTest · 10 → 1

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| detayPlanKopyasiniVeKayitliSurecVerileriniSecer | 1 | 0 | çıkarıldı |
| [belgeyiYalnizAyniSirketVeBakimIleEsler](../../backend/src/test/java/com/liftsafe/unit/repository/BakimRepositoryTest.java#L26) | 1 | 1 | korundu |
| bakimKapsamDisindaysaGecmisSecenekleriniBileOkumaz | 1 | 0 | çıkarıldı |
| gecmisIstanbulGununuVeFiltreleriSayimlaBirlikteUygular | 1 | 0 | çıkarıldı |
| filtreleriVeSayfalariHesaplar | 1 | 0 | çıkarıldı |
| bosListeyiOlusturur | 1 | 0 | çıkarıldı |
| durumlariToplar | 1 | 0 | çıkarıldı |
| bosOzetiTamamlar | 1 | 0 | çıkarıldı |
| yilGecisindeIlkAyiBulur | 1 | 0 | çıkarıldı |
| gecmisSecenekleriniAyirir | 1 | 0 | çıkarıldı |

### AbonelikTest · 3 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [yetkisizIsteklerVeritabaninaUlasmaz](../../backend/src/test/java/com/liftsafe/unit/service/AbonelikTest.java#L19) | 1 | 1 | korundu |
| [eksikYonetimSemasiYazmayiEngeller](../../backend/src/test/java/com/liftsafe/unit/service/AbonelikTest.java#L28) | 1 | 1 | korundu |
| altiTakvimAyiSiniriVeTersAralik | 1 | 0 | çıkarıldı |

### ArizaDuzenlemeServisiTest · 5 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [kapaliArizaDegistirilemez](../../backend/src/test/java/com/liftsafe/unit/service/ArizaDuzenlemeServisiTest.java#L44) | 2 | 1 | COZUMLENDI |
| bekleyenKayittaIslemVarsaAsansorDegistirilemez | 1 | 0 | çıkarıldı |
| [kritikOnceligeGecisGerekceIster](../../backend/src/test/java/com/liftsafe/unit/service/ArizaDuzenlemeServisiTest.java#L50) | 1 | 1 | korundu |
| yenidenAtamaIcinGenelGerekceYetmez | 1 | 0 | çıkarıldı |

### AsansorArsivDosyaTest · 7 → 1

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [arsivdeYazmaEngellenir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivDosyaTest.java#L34) | 5 | 1 | BELGE_SIL |
| eklerOkunabilir | 2 | 0 | çıkarıldı |

### AsansorArsivIstegiTest · 11 → 1

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| aciklamaSiniri | 3 | 0 | çıkarıldı |
| bilinmeyenNedenReddedilir | 1 | 0 | çıkarıldı |
| [alanHatasi](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivIstegiTest.java#L20) | 6 | 1 | Silme formunda eksik sürüm, kod, neden ve onay |
| silmeSinirlariGecerli | 1 | 0 | çıkarıldı |

### AsansorArsivPolitikasiTest · 16 → 3

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| gecersizSureReddedilir | 2 | 0 | çıkarıldı |
| yapilandirilanGunEklenir | 3 | 0 | çıkarıldı |
| saklananTarihYeniAyaraUstundur | 3 | 0 | çıkarıldı |
| arsivDisiSilinemez | 2 | 0 | çıkarıldı |
| [sureDolmadanSilinemez](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L34) | 1 | 1 | korundu |
| sureSonundaSilinemez | 2 | 0 | çıkarıldı |
| [silmeDogrulamasi](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java#L42) | 3 | 2 | yanlış kod / eksik onay |

### AsansorArsivServisiTest · 29 → 11

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [arsivlemeBilgileriKorur](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L78) | 2 | 1 | AKTIF |
| [acikBakimArsiviEngeller](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L96) | 1 | 1 | korundu |
| [geriYuklemeKimligiVeDurumuKorur](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L115) | 2 | 1 | PASIF,366 |
| digerAciklamaGerektirir | 3 | 0 | çıkarıldı |
| tekrarArsivlenemez | 1 | 0 | çıkarıldı |
| arsivDisindanDonulemez | 2 | 0 | çıkarıldı |
| [arsivdeDuzenlemeEngellenir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L133) | 1 | 1 | korundu |
| [eskiSurumReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L157) | 3 | 1 | SIL |
| [digerSirketKaydaErisemez](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L167) | 5 | 3 | kalan ARSIVLE / DON / SIL |
| [yetkisizIslemReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java#L179) | 6 | 3 | kalan ARSIVLE, DON, SIL |
| depoHatasiIletilir | 1 | 0 | çıkarıldı |
| kodSirketBazindaKorunur | 2 | 0 | çıkarıldı |

### AsansorArsivSorguTest · 9 → 1

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| arsivKosullariVeSayfaAktarilir | 2 | 0 | çıkarıldı |
| operasyonArsiviDislar | 1 | 0 | çıkarıldı |
| [bosArsivVarsayilanlari](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivSorguTest.java#L31) | 1 | 1 | korundu |
| gecersizYilReddedilir | 2 | 0 | çıkarıldı |
| arsivGecmisiOkunur | 1 | 0 | çıkarıldı |
| panelSayaclariAyriKalir | 2 | 0 | çıkarıldı |

### AsansorDosyaServisiTest · 35 → 7

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| fotografYuklemeKurali | 3 | 0 | çıkarıldı |
| fotografSiniriDahilOlmali | 1 | 0 | çıkarıldı |
| [belgeYuklenmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L52) | 4 | 1 | pdf |
| ayniAdEskiIcerigiDegistirmemeli | 1 | 0 | çıkarıldı |
| tekrarYuklemedeMevcutKayitDonmeli | 2 | 0 | çıkarıldı |
| adetSiniriAsilmamali | 2 | 0 | çıkarıldı |
| belgeTuruDogrulanmali | 1 | 0 | çıkarıldı |
| [sahtePdfReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L76) | 2 | 1 | Önceki ad bosVeyaSahteIcerikReddedilmeli. Yalnız sahte PDF kaldı. Boş dosya, exe ve fotoğraf çıkarıldı. |
| boyutAsimindaIcerikOkunmamali | 2 | 0 | çıkarıldı |
| okumaHatasiYonetilmeli | 1 | 0 | çıkarıldı |
| kayitHatasindaGecmisOlusmamali | 1 | 0 | çıkarıldı |
| anaFotografDegistirilmeli | 1 | 0 | çıkarıldı |
| anaSecimiTekrarlanabilmeli | 1 | 0 | çıkarıldı |
| silinenAnaFotografinYerineIlkKalanSecilmeli | 1 | 0 | çıkarıldı |
| yeniAnaGerekmeyenSilme | 2 | 0 | çıkarıldı |
| [belgeSilinmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L90) | 1 | 1 | korundu |
| silmeHatasindaGecmisYazilmamali | 2 | 0 | çıkarıldı |
| dosyaListeleriKapsamliOlmali | 1 | 0 | çıkarıldı |
| iceriklerEksiksizDonmeli | 1 | 0 | çıkarıldı |
| [baskaSirketinDosyalariDegistirilememeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L103) | 1 | 1 | korundu |
| [yabanciIcerikOkunamamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L119) | 2 | 2 | korundu |
| eslesmeyenDosyaDegistirilememeli | 1 | 0 | çıkarıldı |
| [yetkisizRolReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java#L129) | 1 | 1 | korundu |

### AsansorGuncellemeIstegiTest · 14 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [zorunluAlanDoluOlmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorGuncellemeIstegiTest.java#L23) | 6 | 1 | kod |
| pozitifTamSayiGerekli | 4 | 0 | çıkarıldı |
| ondalikSiniriKorunmali | 2 | 0 | çıkarıldı |
| teknikNotSiniriKorunmali | 1 | 0 | çıkarıldı |
| [surumEksikVeyaNegatifOlamaz](../../backend/src/test/java/com/liftsafe/unit/service/AsansorGuncellemeIstegiTest.java#L31) | 1 | 1 | korundu |

### AsansorServisiTest · 28 → 10

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [gecerliBilgilerleAsansorOlusturulmali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L91) | 1 | 1 | korundu |
| [ayniSirketteTekrarEdenKodReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L117) | 1 | 1 | korundu |
| [farkliSirketlerdeAyniKodKullanilabilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L134) | 1 | 1 | korundu |
| [baskaSirketinAsansoruneErisilememeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L159) | 1 | 1 | korundu |
| [sirketeAitAsansorlerListelenmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L181) | 1 | 1 | korundu |
| gelecektekiUretimYiliReddedilmeli | 1 | 0 | çıkarıldı |
| gecersizTarihIliskileriReddedilmeli | 1 | 0 | çıkarıldı |
| detayKayitBilgileriniKorumali | 1 | 0 | çıkarıldı |
| gecmisFiltreleriVeSayfalamaAktarilmali | 1 | 0 | çıkarıldı |
| yabanciGecmisOkunamamali | 1 | 0 | çıkarıldı |
| gecersizGecmisFiltresiReddedilmeli | 3 | 0 | çıkarıldı |
| [guncellemeKayitButunlugunuKorumali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L215) | 1 | 1 | Ad ve korunan alanlar, geçmiş yazımı |
| normalizeKodSirketKapsamindaDenetlenmeli | 1 | 0 | çıkarıldı |
| baskaSirkettekiKodKabulEdilmeli | 1 | 0 | çıkarıldı |
| degisiklikYoksaIslemYazilmamali | 1 | 0 | çıkarıldı |
| opsiyonelBilgilerTemizlenebilmeli | 1 | 0 | çıkarıldı |
| eskiPersonelAdiKorunmali | 1 | 0 | çıkarıldı |
| teknisyenSecimiKimlikleYapilmali | 1 | 0 | çıkarıldı |
| uygunOlmayanPersonelReddedilmeli | 1 | 0 | çıkarıldı |
| guncellemedeGerceklesmisTarihlerEsasAlinmali | 1 | 0 | çıkarıldı |
| [kapsamDisiKayitGuncellenememeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L258) | 1 | 1 | korundu |
| [yetkisizIslemlerDepoyaUlasmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L277) | 1 | 1 | korundu |
| [eskiSurumReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L292) | 1 | 1 | korundu |
| [yazmaCakismasindaGecmisYazilmamali](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java#L308) | 1 | 1 | korundu |
| yazmaSonrasiBilgilerDonmeli | 1 | 0 | çıkarıldı |
| ayniAdliTeknisyenDegisikligiKaydedilmeli | 1 | 0 | çıkarıldı |

### BakimGerceklestirmeTest · 38 → 6

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [atananTeknisyenBirKezBaslatir](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L60) | 1 | 1 | korundu |
| [rolAtamaVeSirketSiniriniKorur](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L76) | 1 | 1 | korundu |
| kapaliVeyaGecikmisGoreviBaslatmaz | 3 | 0 | çıkarıldı |
| [kontroluKaydederVeEskiSurumuReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L88) | 3 | 1 | UYGUN |
| gecersizAciklamaVeyaIzniReddeder | 4 | 0 | çıkarıldı |
| [tamamlanmisBakimdaKontrolVeKanitDegismez](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L100) | 1 | 1 | korundu |
| eksikBulguBilgileriniReddeder | 5 | 0 | çıkarıldı |
| yalnizSorunluMaddeyeTekAcikBulguOlusturur | 1 | 0 | çıkarıldı |
| kanitiMaddeyeBaglar | 3 | 0 | çıkarıldı |
| hataliPdfYapisiVeBoyutAsimindaKanitYazmaz | 1 | 0 | çıkarıldı |
| eksikTaslagiSaklarEskiSurumleEzmez | 1 | 0 | çıkarıldı |
| kontrolVeBulguyaGoreOnerir | 5 | 0 | çıkarıldı |
| eksigiBildirirVeTamamlamaz | 7 | 0 | çıkarıldı |
| [onayGuncelSurumVeOnerilenSonucGerekir](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L134) | 1 | 1 | korundu |
| [acikBulguylaBirKezTamamlarVeIstanbulTarihiniKullanir](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java#L145) | 1 | 1 | korundu |

### BakimGuncellemeTest · 29 → 6

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [yalnizDegisenBilgileriYazar](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L86) | 2 | 1 | PLANLANDI |
| normalizasyonSonrasiFarkYoksaYazmaz | 1 | 0 | çıkarıldı |
| [yetkisizBelgeSilinemez](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L109) | 3 | 1 | rol yok |
| [baskaSirketinBakiminaErisemez](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L117) | 1 | 1 | korundu |
| [kapaliVeyaDevamEdenBakimiKorur](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L125) | 3 | 1 | TAMAMLANDI |
| gecersizYeniAraligiReddeder | 1 | 0 | çıkarıldı |
| uygunOlmayanTeknisyeniReddeder | 1 | 0 | çıkarıldı |
| digerGorevleCakismayiReddeder | 2 | 0 | çıkarıldı |
| kendiKaydiniHaricTutupSureyiHesaplar | 1 | 0 | çıkarıldı |
| sablonKosullariniDenetler | 3 | 0 | çıkarıldı |
| uyumsuzSablondaGecmisYazmaz | 1 | 0 | çıkarıldı |
| gerekceZorunluluguVeSiniri | 3 | 0 | çıkarıldı |
| baskaBakiminBelgesiniKaldiramaz | 1 | 0 | çıkarıldı |
| kategoriEksigiBozukPdfVeAdetAsiminiReddeder | 3 | 0 | çıkarıldı |
| onayliSablonVeBelgeDegisikliginiYenidenOkuyupKaydeder | 1 | 0 | çıkarıldı |
| [eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimGuncellemeTest.java#L133) | 2 | 2 | korundu |

### BakimPlanlamaServisiTest · 24 → 5

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| duzelticiBakimPlanlar | 1 | 0 | çıkarıldı |
| [sirketKimligiGerekir](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L63) | 1 | 1 | korundu |
| erisilemeyenKaynagiReddeder | 2 | 0 | çıkarıldı |
| [zamaniDogrular](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L79) | 5 | 1 | geçmiş gün |
| [cakismayiReddeder](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L86) | 5 | 2 | kalan 7,20,09:30,10:01,asansor / 20,8,11:14,12:00,personel |
| bitisikGorevleriAyirir | 1 | 0 | çıkarıldı |
| [tekrarYazmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java#L99) | 1 | 1 | korundu |
| sablonGerekir | 1 | 0 | çıkarıldı |
| belgeyiBaglar | 1 | 0 | çıkarıldı |
| gecersizBelgeyiReddeder | 1 | 0 | çıkarıldı |
| belgeSinirlariniUygular | 4 | 0 | çıkarıldı |
| ilkAcikGoreviSorgular | 1 | 0 | çıkarıldı |

### BakimServisiTest · 19 → 3

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [oturumKapsaminiKorur](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L38) | 1 | 1 | korundu |
| birlesikFiltreleriKabulEder | 1 | 0 | çıkarıldı |
| [detayBelgeVeGecmisiYetkisizOkutmaz](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L57) | 3 | 1 | rol yok |
| [sirketKapsamindaBulunmayanDetayVeBelgeyiGizler](../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java#L74) | 1 | 1 | korundu |
| bosGecmisiBulunamayanBakimdanAyirir | 1 | 0 | çıkarıldı |
| gecersizGecmisFiltresiniSorgudanOnceReddeder | 6 | 0 | çıkarıldı |
| hataliFiltreyiReddeder | 6 | 0 | çıkarıldı |

### DenetimPlanlamaServisiTest · 12 → 4

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [teknisyenPlanlamaKilidiBileAlamaz](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L46) | 1 | 1 | korundu |
| [baskaSirketinAsansoruIcinBelgeOkunmaz](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L54) | 1 | 1 | korundu |
| takvimPersoneliReddederseGorevleriSorgulanmaz | 1 | 0 | çıkarıldı |
| asansoreAitOlmayanBaglantiKaydiEngeller | 2 | 0 | çıkarıldı |
| bozukSablonlarSecimeSunulmaz | 1 | 0 | çıkarıldı |
| [degisenSablonSurumuIlePlanYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L63) | 1 | 1 | korundu |
| zorunluEksikTekrarliVeyaYabanciKategoriReddedilir | 3 | 0 | çıkarıldı |
| [kilitSonrasiYalnizSecilenKapsamVeTemizBelgeAdiYazilir](../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java#L72) | 1 | 1 | korundu |
| toplamBoyutSiniriAsilincaDosyalarOkunmadanDurulur | 1 | 0 | çıkarıldı |

### DenetimServisiTest · 4 → 1

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| yakinPlanlarBugunVeYedinciGunuIcerirIptalleriDislar | 1 | 0 | çıkarıldı |
| uyariSayisiTumunuKapsarIlkUcKritikSayisiVeTariheGoreSiralidir | 1 | 0 | çıkarıldı |
| tersTarihAraligiAktarimdaDaReddedilir | 1 | 0 | çıkarıldı |
| [aktarimSayfaSiniriniKaldirirSirketVeFiltreyiKorur](../../backend/src/test/java/com/liftsafe/unit/service/DenetimServisiTest.java#L28) | 1 | 1 | korundu |

### KimlikDogrulamaServisiTest · 11 → 7

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [zorunluDegisimEskiOturumuDaEngeller](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L72) | 1 | 1 | korundu |
| [geciciParolaYenidenKullanilamaz](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L79) | 1 | 1 | korundu |
| yeniParolaBaytSiniriniAsamaz | 1 | 0 | çıkarıldı |
| [dogruBilgilerleGirisOturumVeJwtDonmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L91) | 1 | 1 | korundu |
| [yanlisParolaIleGirisReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L131) | 1 | 1 | korundu |
| [kayitsizKullaniciGenelHataIleReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L145) | 1 | 1 | korundu |
| uygunOlmayanHesapGenelHataIleReddedilmeli | 1 | 0 | çıkarıldı |
| uzunParolaHesapSorgulanmadanReddedilmeli | 1 | 0 | çıkarıldı |
| [desteklenenRoluOlmayanKullaniciReddedilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L158) | 1 | 1 | korundu |
| [oturumGuncelRollerdenOlusturulmali](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java#L171) | 1 | 1 | korundu |
| gecersizOturumKimligiSorgulanmamali | 1 | 0 | çıkarıldı |

### KullaniciEklemeServisiTest · 6 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [rolKaybiKaydiEngeller](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java#L31) | 1 | 1 | korundu |
| [parolaTekrariUyusmuyor](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java#L38) | 1 | 1 | korundu |
| teknikAlanlarDenetciyeEklenemez | 1 | 0 | çıkarıldı |
| uzunFirmaAdindaEkIcinYerKalir | 1 | 0 | çıkarıldı |
| dosyaBoyutuOkumadanDogrulanir | 1 | 0 | çıkarıldı |
| teknikBelgeMetaverisiZorunludur | 1 | 0 | çıkarıldı |

### KullaniciServisiTest · 11 → 4

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| aktifSirketKullanicisiEpostaIleBulunmali | 1 | 0 | çıkarıldı |
| kayitsizEpostaBulunamamali | 1 | 0 | çıkarıldı |
| aktifHesapAktifOlarakDonmeli | 1 | 0 | çıkarıldı |
| [pasifHesapGirisYapamamali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L45) | 1 | 1 | korundu |
| atanmisRolBulunmali | 1 | 0 | çıkarıldı |
| atanmamisRolBulunmamali | 1 | 0 | çıkarıldı |
| dogruSirketUyeligindeOlumluDonmeli | 1 | 0 | çıkarıldı |
| farkliSirketeUyelikReddedilmeli | 1 | 0 | çıkarıldı |
| [pasifSirketeBagliKullaniciGirisYapamamali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L57) | 1 | 1 | korundu |
| [sirketsizSuperAdminGirisYapabilmeli](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L71) | 1 | 1 | korundu |
| [sirketsizSirketAdminGirisYapamamali](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java#L85) | 1 | 1 | korundu |

### KullaniciYonetimiServisiTest · 19 → 8

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [teknisyenListeyiOkuyamazVeHesapDegistiremez](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L37) | 1 | 1 | korundu |
| listeVeAktarimAyniSirketFiltreVeOtuzGunEsiginiKullanir | 1 | 0 | çıkarıldı |
| gecersizFiltreSorgulanmaz | 4 | 0 | çıkarıldı |
| [kendiHesabiniDegistiremez](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L45) | 2 | 1 | PASIF |
| [sirketKapsamindaKilitlenemeyenHedefGizlenir](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L51) | 1 | 1 | korundu |
| [engellenenDegisiklikDurumVeGecmisYazmaz](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L59) | 4 | 2 | Son yönetici ve açık görev |
| [esZamanliDegisiklikteBasariKaydiOlusmaz](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L70) | 1 | 1 | korundu |
| [yoneticiDurumuDegisinceIkiHesabaDaGecmisYazilir](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L79) | 2 | 1 | PASIF |
| yoneticilikGeriAlinmissaProfilOkunmaz | 1 | 0 | çıkarıldı |
| gecersizNotKaydaGirmez | 1 | 0 | çıkarıldı |
| [kendiParolasiniYoneticiOlarakSifirlayamaz](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java#L95) | 1 | 1 | korundu |

### MerkeziDenetimTest · 4 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [okumaYetkisi](../../backend/src/test/java/com/liftsafe/unit/service/MerkeziDenetimTest.java#L13) | 1 | 1 | korundu |
| [aktarimYetkisi](../../backend/src/test/java/com/liftsafe/unit/service/MerkeziDenetimTest.java#L19) | 1 | 1 | korundu |
| tarihSiniri | 1 | 0 | çıkarıldı |
| gecersizKaynakVeSiralama | 1 | 0 | çıkarıldı |

### Pdd040ArizaAktarimiTest · 3 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [csvRiskliAlaniMetneCevirir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaAktarimiTest.java#L28) | 1 | 1 | korundu |
| csvTirnakVeAyraciAlanIcindeTutarAtamayaSureVermez | 1 | 0 | çıkarıldı |
| [excelFormulYerineMetinYazarAtamayaSureVermez](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaAktarimiTest.java#L46) | 1 | 1 | korundu |

### Pdd040ArizaTest · 27 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [yetkisizIstekVeriyeErisemez](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L47) | 4 | 1 | PERSONEL |
| gecersizSayfaVeyaSiralamaAktarimdaDaReddedilir | 4 | 0 | çıkarıldı |
| filtreSinirlari | 5 | 0 | çıkarıldı |
| varsayilanSayfalama | 3 | 0 | çıkarıldı |
| buyukSayfadaOfsetTasmaz | 1 | 0 | çıkarıldı |
| [aktarimFiltreleriVeSirayiKorurSayfaSiniriniKaldirir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java#L60) | 1 | 1 | Şirket, sıralama, sayfalama, parametreli arama |
| atanmamisFiltresiPersonelBaglantisiOlmayanlariKapsar | 1 | 0 | çıkarıldı |
| seceneklerVeTurDagilimiOturumSirketiyleSinirli | 1 | 0 | çıkarıldı |
| istanbulYilBasindaBildirimVeCozumAyriSayilir | 3 | 0 | çıkarıldı |
| gecersizGrafikDonemi | 1 | 0 | çıkarıldı |
| acikSayisiSurelerVeEksikPolitikalar | 3 | 0 | çıkarıldı |

### Pdd042ArizaKaydiTest · 14 → 6

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| zorunluAlanlarVePersonelsizBildirim | 1 | 0 | çıkarıldı |
| [atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L79) | 1 | 1 | korundu |
| [teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L112) | 1 | 1 | korundu |
| arsivlenmisAsansorAktifKayitSorgusundanDonmezseYazilmaz | 1 | 0 | çıkarıldı |
| [bakimOturumSirketiVeSecilenAsansorlaEslesmeli](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L123) | 1 | 1 | korundu |
| [bosGerekceReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L133) | 2 | 1 | KRITIK |
| gelecektekiTespitVeGecmisPlanReddedilir | 1 | 0 | çıkarıldı |
| birDakikalikCakismaBileKaydiEngeller | 2 | 0 | çıkarıldı |
| [ayniIstekteKayitVeBelgelerTekrarYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L141) | 1 | 1 | korundu |
| onMbUstuDosyaOkunmadanReddedilir | 1 | 0 | çıkarıldı |
| pngIcerigiFarkliMimeIleBildirilemez | 1 | 0 | çıkarıldı |
| [belgeIcerigiSirketArizaVeDosyaKapsamindaAranir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java#L163) | 1 | 1 | korundu |

### Pdd044MudahaleTest · 5 → 4

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [oncekiMudahaleninAcikKritikBulgusuDaKapanisiEngeller](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L29) | 1 | 1 | korundu |
| [gerekceliBasarisizKontrolBileCozumuEngeller](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L39) | 1 | 1 | korundu |
| [kapananKritikBulguVeBasariliKontrolCozumeIzinVerir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L48) | 1 | 1 | korundu |
| [eskiSurumTaslagiOkumadanReddedilir](../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java#L74) | 1 | 1 | korundu |
| gerekcesizUygulanamazKontrolBirlikteGonderilenIncelemeyiDeEngeller | 1 | 0 | çıkarıldı |

### PlatformPolitikaTest · 4 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [planliBakimYalnizAraliktaEtkin](../../backend/src/test/java/com/liftsafe/unit/service/PlatformPolitikaTest.java#L22) | 1 | 1 | korundu |
| izlemeSinirlariVeLogGorunurlugu | 1 | 0 | çıkarıldı |
| [istekParolasiJsonVeMetindeYok](../../backend/src/test/java/com/liftsafe/unit/service/PlatformPolitikaTest.java#L33) | 1 | 1 | korundu |
| islemSinirlariVarsayilanlariBozmaz | 1 | 0 | çıkarıldı |

### PlatformSirketTest · 9 → 1

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| hataliDetayDonemiSorguCalistirmaz | 3 | 0 | çıkarıldı |
| [gecersizGerekceVeritabaninaUlasmaz](../../backend/src/test/java/com/liftsafe/unit/service/PlatformSirketTest.java#L18) | 3 | 1 | boşluk |
| gecersizSutunTercihiKaydedilmez | 3 | 0 | çıkarıldı |

### ProfilServisiTest · 10 → 4

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [kayittaKritikTercihlerKorunurVeGuncelProfilDonderilir](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L34) | 1 | 1 | korundu |
| istegeBagliBildirimlerKapatilabilirAmaIkiKritikBildirimZorunludur | 1 | 0 | çıkarıldı |
| kontrolKarakteriGecersizEpostaVeKisaTelefonReddedilir | 1 | 0 | çıkarıldı |
| desteklenmeyenBoyutKisiselBilgilerYazilmadanReddedilir | 1 | 0 | çıkarıldı |
| [hesapSirkettenAyrilmissaTercihlerYazilmaz](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L48) | 1 | 1 | korundu |
| [cakisanEpostaIcinDigerHesapBilgisiDonmez](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L58) | 1 | 1 | korundu |
| [teknisyenSirketOzetineErisemezVeGecmisKendiHesabiylaSinirlidir](../../backend/src/test/java/com/liftsafe/unit/service/ProfilServisiTest.java#L66) | 1 | 1 | korundu |
| guvenlikOzetiEksikParolaGecmisiniUydurmaz | 1 | 0 | çıkarıldı |
| buyukFotografBellegeAlinmadanReddedilir | 1 | 0 | çıkarıldı |
| gecersizYeniFotografEskiFotografiSilmez | 1 | 0 | çıkarıldı |

### YeniSirketTest · 4 → 2

| Metot | Önce | Sonra | Durum veya kalan örnek |
|---|---:|---:|---|
| [gecerliPdfBelgeOlabilirAmaLogoOlamaz](../../backend/src/test/java/com/liftsafe/unit/service/YeniSirketTest.java#L13) | 1 | 1 | korundu |
| [sirketYetkisiDosyaOkumayaYetmez](../../backend/src/test/java/com/liftsafe/unit/service/YeniSirketTest.java#L27) | 1 | 1 | korundu |
| logoBoyutuIceriktenOnceSinirlanir | 1 | 0 | çıkarıldı |
| sahteBelgeVeFazlaDosyaReddedilir | 1 | 0 | çıkarıldı |

