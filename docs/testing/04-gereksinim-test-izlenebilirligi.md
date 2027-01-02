# Gereksinim ve test ilişkileri

[PDD-094-B](../reports/094-B-agent.md) · DosyaBicimiTest.uzunDosyaAdindaAltiHarfliUzantiKorunmaz · NFR-03 · 151 birim metodu, 311 çalıştırma.

[PDD-094-A · Güncel envanter](../testing/094-A.csv) · [FR-10 ve NFR-03 kanıtları](../reports/094-A-agent.md). Aşağıdaki geçmiş PDD kayıtları dönemlerine aittir.

[PDD-093-D](../reports/093-D-selenium.md) ekranları Selenium testlerine bağlar. 34 mevcut senaryoya 16 işlem ve doğrulama testi eklendi.

[PDD-093-B](../reports/093-B-integration.md) 43 ek entegrasyon metodunu gereksinimlere bağlar. [PDD-093-C](../reports/093-C-docker.md) eşikleri ve ölçüm kapsamını açıklar.

[PDD-093-A](../reports/093-A-unit.md) alan doğrulama, kimlik, bakım, denetim, arşiv, finans ve kota gereksinimlerini test sınıflarıyla eşler.

[Gereksinim matrisi](../requirements/05-izlenebilirlik-matrisi.md) · [Metot ve PDD ayrıntıları](02-unit-test-envanteri.md). Eşlemeler mevcut test niyetini gösterir. Tam kapsam doğrulanmadı.

| Kimlik | İlgili birim testleri |
|---|---|
| FR-01 | KimlikDogrulamaServisiTest, KullaniciServisiTest |
| FR-02 | Doğrudan eşleme yok |
| FR-03 | AsansorServisiTest |
| FR-04 | AsansorServisiTest |
| FR-05 | AsansorServisiTest |
| FR-06 | AsansorDosyaServisiTest |
| FR-07 | BakimServisiTest, BakimPlanlamaServisiTest, BakimGerceklestirmeTest |
| FR-08 | Pdd042ArizaKaydiTest, ArizaDuzenlemeServisiTest |
| FR-09 | DenetimPlanlamaServisiTest, DenetimServisiTest |
| FR-10 | AsansorServisiTest, UygunlukKarariTest · Selenium GirisE2E.uygunlukYoneticiOnayi · PDD-092-B/D/E |
| NFR-01 | GuvenlikYapilandirmasiTest |
| NFR-02 | AsansorDosyaServisiTest, AsansorServisiTest, KimlikDogrulamaServisiTest, KullaniciServisiTest |
| NFR-03 | AsansorDosyaServisiTest, DosyaBicimiTest |
| NFR-04 | Jenkinsfile statik kontrolü · PDD-092-C |
| NFR-05 | Doğrudan eşleme yok |
| NFR-06 | Doğrudan eşleme yok |
| BR-01 | KimlikDogrulamaServisiTest, KullaniciServisiTest |
| BR-02 | AsansorServisiTest |
| BR-03 | AsansorGuncellemeIstegiTest, AsansorServisiTest |
| BR-04 | AsansorGuncellemeIstegiTest, AsansorServisiTest |
| BR-05 | AsansorDosyaServisiTest |
| BR-06 | AsansorServisiTest |
| DR-01 | Doğrudan eşleme yok |
| DR-02 | AsansorDosyaServisiTest |
| DR-03 | AsansorDosyaServisiTest |
| DR-04 | AsansorServisiTest |

## FR-11–14 · [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) · [Rapor](../reports/027-asansor-arsivleme-geri-yukleme-ve-silme-raporu.md)

PDD-027 aşamasında mevcut 113 birim testi geçti. Arşiv birim testleri PDD-028 kapsamında eklendi. Geçici Java kontrolünde yapay entity ve Mockito bağımlılıklarıyla AKTIF ve PASIF dönüşleri, aynı kimlik, 365 gün, boş Diğer açıklaması, tekrar arşivleme, düzenleme engeli, oturumsuz ve kapsamda bulunmayan kayıt, arşiv dışı ve süre öncesi/sonrası silme reddi ile dört geçmiş yazma çağrısı doğrulandı.

PostgreSQL için izole initdb çalıştırmasını Windows Uygulama Denetimi engelledi. V5 çalıştırılmadı. Tarayıcı, HTTP, gerçek şirketler arası izolasyon, dosya bütünlüğü, liste ve sayaçlar uçtan uca doğrulanmadı. Sonraki aşamada bu senaryolar, kod tekilliği, eşzamanlılık, tarih sınırı, yapılandırma değişikliği, filtreler ve transaction geri alma test edilmelidir.

## [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · [Test raporu](../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md)

| Gereksinim | Test sınıfları | Doğrulanan davranış |
|---|---|---|
| FR-11 | AsansorArsivServisiTest, AsansorArsivIstegiTest, AsansorArsivSorguTest | Kimlik, gerekçe, kod kontrolü, şirket koşulu, operasyon filtresi ve sayaç aktarımı |
| FR-12 | AsansorArsivDosyaTest, AsansorArsivSorguTest, AsansorArsivServisiTest, AsansorArsivIstegiTest | Salt okunur detay ve ekler, geçmiş, filtreler, sayfa ve sıralama |
| FR-13 | AsansorArsivServisiTest, AsansorArsivIstegiTest | Sürüm, aktif veya pasif duruma dönüş, teknik alan ve geçmiş koruması |
| FR-14 | AsansorArsivPolitikasiTest, AsansorArsivServisiTest, AsansorArsivIstegiTest, AsansorArsivSorguTest | Süre sınırları, onay, şirket, ilişkili kayıt ve silme engeli |

PostgreSQL üzerinde V5, FK, CHECK ve şirket bazlı UNIQUE kuralları, arşivli kodun tekrar kullanımı, gerçek sayfalama ve şirket izolasyonu sınanmalı. Arşivleme ve geri yükleme sonrası aktif, pasif, gecikmiş ve yaklaşan bakım sayaçları SQL sonuçlarıyla karşılaştırılmalı. Dosya baytlarının kalıcılığı, geçmişin veritabanında üretilen zamanı, transaction geri alma, gerçek sürüm çakışmaları ve satır kilitleri ayrıca doğrulanmalı. HTTP, DTO bağlama, yapılandırma dönüşümü ve Spring Security filtre zinciri entegrasyon testi gerektirir.

[PDD-030](../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md) · PDD-029 için FR-07 ve FR-15 liste, özet ve grafik başlangıcı BakimRepositoryTest ile, NFR-07 şirket kapsamı ve filtreler BakimServisiTest ve BakimRepositoryTest ile, BR-07 gün aktarımı ve açık bakım engeli BakimServisiTest ve AsansorArsivServisiTest ile sınandı. SQL durum hesapları ve DR-05 entegrasyon aşamasında.

## [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [Geliştirme raporu](../reports/031-yeni-bakim-planlama-modulu-raporu.md)

FR-16 plan oluşturma, NFR-08 şirket ve yarış denetimleri, BR-08 zaman aralıkları ve DR-06 veri bütünlüğü için geliştirme doğrulaması raporda yer alır. [PDD-032](../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md) kapsamında BakimPlanlamaServisiTest, FR-16 plan ve belgeleri, NFR-08 şirket kapsamı ve tekrarı, BR-08 çakışmaları ve DR-06 kayıt parametrelerini doğrular.

### FR-17 · Bakım Detay

[PDD-034](../reports/034-bakim-detay-unit-testleri-raporu.md) kapsamında BakimServisiTest yetki, bulunamayan kayıt ve geçmiş filtrelerini sınar. BakimRepositoryTest şirket ve belge kapsamını, plan kopyasını, süreç kaynaklarını ve geçmiş sayfalamasını sorgu düzeyinde denetler. [Test envanteri](02-unit-test-envanteri.md)

## FR-07 · [PDD-036](../reports/036-bakim-gerceklestirme-unit-testleri-raporu.md)

PDD-035 B/C → görev yetkisi ve tek başlangıç, D/E → değerlendirme ve sürüm, F → açık bulgu ve istek tekrarı, G/H → kanıt erişimi ve taslak, I → sonuç önerisi, J/K/L → eksikler, onay, süre ve tarih güncellemeleri. [Metot eşleştirmeleri](02-unit-test-envanteri.md) BakimGerceklestirmeTest sınıfındadır.

## FR-18 · [PDD-037](../reports/037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis-raporu.md)

F için Chrome karşılaştırma, sıfırlama ve gerekçe denetimleri yapıldı. G için onay, belge, tekrar gönderim, hata sonrası form ve ekran yenileme sınandı. H için gerçek API ile şirket, rol, durum, çakışma, sürüm, başlatma yarışı, geçmiş ve geri alma doğrulandı. Mevcut 294 test regresyon kapsamındadır.

## FR-18 · [PDD-038](../reports/038-bakim-duzenleme-unit-testleri-raporu.md) · BakimGuncellemeTest

| İş kuralı | Birim testi |
|---|---|
| Yetki, şirket ve durum | `yetkisizBelgeSilinemez` ve [ilgili envanter](02-unit-test-envanteri.md) |
| Alan koruması, geçmiş ve değişiklik olmayan istek | `yalnizDegisenBilgileriYazar` ve [ilgili envanter](02-unit-test-envanteri.md) |
| Tarih, saat, teknisyen, çakışma, kendi kaydı hariç tutma ve süre | `gecersizYeniAraligiReddeder` ve [ilgili envanter](02-unit-test-envanteri.md) |
| Tür, teknik işlem, şablon onayı ve gerekçe | `sablonKosullariniDenetler` ve [ilgili envanter](02-unit-test-envanteri.md) |
| Belge kapsamı, dosya doğrulama ve şablon geçmişi | `baskaBakiminBelgesiniKaldiramaz` ve [ilgili envanter](02-unit-test-envanteri.md) |
| Sürüm denetimi | `eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz` ve [ilgili envanter](02-unit-test-envanteri.md) |

Servis çağrılarında teknik sonuç ve uygunluk için ek yazma yapılmadığı denetlendi. Kalıcı alan koruması ve SQL ile kayıt dışlama entegrasyon kapsamındadır.

## [PDD-039 · Entegrasyon kabulü](../reports/039-GH-ariza-disa-aktarma-ve-kapanis-raporu.md)

- AR-01 · Şirket ayrımı, erişim reddi, V10 korumaları, arama, filtre ve ikinci sayfa geçti.
- AR-02 · Altı kart, 3/6/12 ay, türler, süre ve eksik politikalar geçti.
- AR-03 · API ve Chrome üzerinden üç dosyada 12 kayıt, sıralama, Türkçe ve şirket ayrımı geçti. CSV ve XLSX formül kontrolleri geçti.
- AR-04 · İki kritik açık kayıt, atanmamış uyarısı ve hızlı filtre geçti.

## [PDD-040](../reports/040-ariza-yonetimi-ve-listeleme-unit-testleri-raporu.md) · Birim testleri

| Gereksinim | Test | Sonuç |
|---|---|---|
| AR-01 | yetkisizIstekVeriyeErisemez, filtreSinirlari, varsayilanSayfalama, gecersizSayfaVeyaSiralamaAktarimdaDaReddedilir | Büyük ofset ve filtreli sorgu dahil geçti. |
| AR-02 | acikSayisiSurelerVeEksikPolitikalar, istanbulYilBasindaBildirimVeCozumAyriSayilir, seceneklerVeTurDagilimiOturumSirketiyleSinirli | Java eşleme ve sorgu kontrolleri geçti. SQL çalıştırılmadı. |
| AR-03 | Pdd040ArizaAktarimiTest, yetkisizIstekVeriyeErisemez | CSV, XLSX ve yetki geçti. Filtrelerin korunduğu doğrulandı. |
| AR-04 | acikSayisiSurelerVeEksikPolitikalar, atanmamisFiltresiPersonelBaglantisiOlmayanlariKapsar | Kritik açık sorgu koşulu geçti. Hızlı filtre koşulları geçti. |

## [PDD-041-I/J](../reports/041-IJ-ariza-kaydi-ve-kapanis-raporu.md) · İlk sonuç

İzole API ve Chrome kabulü geçti. Tek Surefire çalıştırmasında 19 XML raporunda 369 testten 367’si geçti. BakimGuncellemeTest.kendiKaydiniHaricTutupSureyiHesaplar doğrulanmamış çağrı nedeniyle başarısız oldu. BakimPlanlamaServisiTest.duzelticiBakimPlanlar yeni arıza çakışma sorgusunda Mockito eşleme hatası verdi. Atlanan test yok.

## [PDD-041-K](../reports/041-K-regresyon-duzeltmesi-raporu.md) · Kapalı

Bakım planlama ve güncellemede açık arıza çakışmalarının sorgulanması için yukarıdaki iki testin Mockito beklentileri güncellendi. İkisi de geçti. Toplam 369/369 başarılı.

## [PDD-042](../reports/042-yeni-ariza-kaydi-unit-testleri-raporu.md) · Kapalı

[PDD-041](../reports/041-yeni-ariza-kaydi-modulu-raporu.md) için [metot envanteri](02-unit-test-envanteri.md) · 14/14 başarılı

| İş kuralı | Pdd042ArizaKaydiTest metotları |
|---|---|
| Kayıt, atama ve uygunluk | zorunluAlanlarVePersonelsizBildirim, atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz |
| Yetki ve şirket kapsamı | teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz, arsivlenmisAsansorAktifKayitSorgusundanDonmezseYazilmaz, bakimOturumSirketiVeSecilenAsansorlaEslesmeli, belgeIcerigiSirketArizaVeDosyaKapsamindaAranir |
| Öncelik, zaman ve görevler | bosGerekceReddedilir, gelecektekiTespitVeGecmisPlanReddedilir, birDakikalikCakismaBileKaydiEngeller |
| Tekrar ve dosya güvenliği | ayniIstekteKayitVeBelgelerTekrarYazilmaz, onMbUstuDosyaOkunmadanReddedilir, pngIcerigiFarkliMimeIleBildirilemez |

## [PDD-043-H ve PDD-044-I](../reports/043-H-044-I-toplu-dogrulama-raporu.md) · PASS · Kapalı

| Gereksinim | Doğrulama |
|---|---|
| 043-H detay, belgeler, geçmiş ve yetki | Chrome altı sekme, PNG ve PDF, 404 ve 403, beş geçmiş satırı |
| 044-I sürüm ve kontrol gerekçesi | Pdd044MudahaleTest.eskiSurumTaslagiOkumadanReddedilir ve gerekcesizUygulanamazKontrolBirlikteGonderilenIncelemeyiDeEngeller |
| 044-I V12–V14 ve şirket sınırı | Pdd044MigrationTest.eskiBulguZamaniVeSirketSiniriKorunur |
| 044-I taslak, çakışma ve sonuç | Chrome ve API ile 400/409 sonrası veri, paralel yazma, iki sonuç, açık bulgular, uygunluk ve rapor |

## [PDD-045-G](../reports/045-G-kapanis-raporu.md) · PARTIAL

| Gereksinim | Kanıt |
|---|---|
| A–B | Chrome 1440/390 px, PostgreSQL 17 V15, PUT 400/403/404/409 ve geçmiş |
| C–D | Kritik öncelik, personel gerekçesi, müsaitlik, çakışma, PNG ve boyut sınırı |
| E–F | Geri al, ayrılma iptali, farklar, 409 sonrası form, detay ve geçmiş. Stitch karşılaştırması bekliyor |

## [PDD-046-A](../reports/046-A-denetim-listesi-raporu.md) · PDD-046 açık

[Listeleme gereksinimi](../prompts/046-A-denetim-listesi.md) → DenetimListesi.jsx → #/denetimler. Tarih bazlı özetler ve filtreler, ayrı durum ve teknik sonuç sütunları. Frontend build başarılı. Tarayıcı doğrulaması ve unit test yapılmadı.

## [PDD-046-B](../reports/046-B-denetim-entegrasyonu-raporu.md) · FR-09 · PDD-046 AÇIK

[Prompt](../prompts/046-B-denetim-entegrasyonu.md) → V16 → DenetimRepository → DenetimServisi → DenetimController → DenetimListesi.jsx. Backend compile ve frontend build başarılı. Canlı şirket izolasyonu, kritik bulgu sayımı, filtreleme ve sayfalama doğrulanmadı. Unit test çalıştırılmadı.

## [PDD-046-C](../reports/046-C-canli-dogrulama-raporu.md) · FR-09 · PASS

[Prompt](../prompts/046-C-canli-dogrulama.md) → V16 → izole PostgreSQL, API ve Chrome → geliştirme veritabanı V16. Şirket izolasyonu, rol erişimi, boş ve dolu liste, istatistikler, grafikler, filtreler, sekmeler, uyarılar ve sayfalama geçti. PDD-045 PARTIAL · PDD-046 AÇIK.

## [PDD-046-D](../reports/046-D-tablo-islemleri-raporu.md) · FR-09 · PDD-046 AÇIK

[Prompt](../prompts/046-D-tablo-islemleri.md) → SatirIslemleri ve DisaAktar → DenetimController → DenetimServisi → DenetimRepository. Yetki, salt okunur durumlar, iptal ve kritik bulgu kuralları kod üzerinden incelendi. Compile ve build başarılı. Canlı doğrulama yapılmadı. PDD-045 PARTIAL.

## [PDD-046-E](../reports/046-E-kapanis-raporu.md) · FR-09 · PASS

[Prompt](../prompts/046-E-kapanis.md) → DenetimListesi, SatirIslemleri ve DisaAktar → şirket kapsamlı API → Chrome, CSV, XLSX ve PDF doğrulandı. İptal ve durum geçişi API’leri kapsam dışıdır. PDD-046 listeleme CLOSED · PDD-045 PARTIAL.

## PDD-047-A — Yeni Güvenlik Denetimi Planla

[Prompt](../prompts/047-A-denetim-planlama.md) → SirketAdminLayout → DenetimListesi → YeniDenetimPlanlamaSayfasi → [Rapor](../reports/047-A-denetim-planlama-raporu.md). Frontend build geçti. Test çalıştırılmadı. PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK.

## PDD-047-B — Denetim planlama

[Prompt](../prompts/047-B-denetim-planlama.md) → DenetimPlani → DenetimPlanlamaController → DenetimPlanlamaServisi → BakimPlanlamaServisi, BakimPlanlamaRepository ve DenetimRepository → V17 → [Rapor](../reports/047-B-denetim-planlama-raporu.md). Derleme geçti. Test çalıştırılmadı, migration uygulanmadı. PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK.

## PDD-047-C — Asansör seçimi ve denetim bilgileri

[Prompt](../prompts/047-C-asansor-secimi.md) → YeniDenetimPlanlamaSayfasi, AsansorSecimi, AsansorOzeti → DenetimPlanlamaController → DenetimPlanlamaServisi → DenetimRepository → [Rapor](../reports/047-C-asansor-secimi-raporu.md). Compile ve build geçti. Test çalıştırılmadı. PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK.

## PDD-047-D — Denetim takvimi ve personel müsaitliği

[Prompt](../prompts/047-D-musaitlik.md) → YeniDenetimPlanlamaSayfasi, PersonelSecimi, useMusaitlik → DenetimPlanlamaController → DenetimPlanlamaServisi → BakimPlanlamaServisi, BakimPlanlamaRepository ve ArizaKayitRepository → [Rapor](../reports/047-D-musaitlik-raporu.md). Compile ve build geçti. Test çalıştırılmadı. PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK.

## PDD-047-E — Denetim kontrol listesi

[Prompt](../prompts/047-E-kontrol-listesi.md) → DenetimKontrolListesi, YeniDenetimPlanlamaSayfasi → DenetimPlanlamaController → DenetimPlanlamaServisi → DenetimRepository → V18 → [Rapor](../reports/047-E-kontrol-listesi-raporu.md). Compile ve build başarılı. Test çalıştırılmadı, V18 uygulanmadı. PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK.

## PDD-050 — JUnit ve JaCoCo

[Prompt](../prompts/050-junit-jacoco.md) → PDD-044/045 arıza, PDD-046/047 denetim, PDD-049 profil ve giriş → 34 yeni senaryo, 419 başarılı, 0 başarısız → [Test sınıfları ve JaCoCo karşılaştırması](../reports/050-junit-jacoco-raporu.md). PDD-048 frontend kapsamındadır.

## PDD-054

[LiftSafeIT](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java) gerçek JWT, Spring Security, MockMvc ve PostgreSQL kullanır. [Rapor](../reports/054-entegrasyon.md)

| Gereksinim | Testler |
|---|---|
| JWT, giriş, rol | session, wrongPassword, disabled, anonymous, corruptSignature, technicianCannotManageUsers |
| Şirket ve kullanıcı yönetimi | companyUsers, selfProtection, foreignAccount, activeTask, disableIdleUser |
| Profil ve ayarlar | profile, invalidEmail, pageSize, mandatoryNotification |
| Asansör ve bakım | lift, foreignLift, assignedWork, startWork, unassigned |
| Arıza ve müdahale | fault, foreignFault, emptyAction, staleAction, draft |
| Denetim ve kontrol listesi | checklist, inactiveChecklist, snapshot, obsoleteVersion, duplicateCategory |
| Flyway | migrations ve [Pdd044MigrationIT](../../backend/src/test/java/com/liftsafe/integration/Pdd044MigrationIT.java) |

## PDD-055

| Gereksinim | Doğrulama |
|---|---|
| A ve C · Stitch, responsive form ve ön izleme | [Chrome kontrolü](../reports/055-F-dogrulama.md) |
| B · Şirket, roller, BCrypt ve çakışmalar | LiftSafeIT.yetkisizKayit, platformRoluAtanamaz, sirketVeAdresIstekteDegistirilemez, repeatedCreationReturnsSameUser, eszamanliKayitlar |
| D · Yükleme güvenliği | KullaniciEklemeServisiTest, LiftSafeIT.sahteFotografReddedilir, belgeYoluTemizlenirVeTeknikPersonelleEslesir, farkliAdlaAyniBelgeKaydiEngeller |
| E · İlk giriş, pasif hesap | KimlikDogrulamaServisiTest, LiftSafeIT.firstLoginRequiresNewPassword, disabled |
| F · Veri koruma ve şema | Pdd044MigrationIT V22 → V24, LiftSafeIT.migrations ve geliştirme DB satır sayıları |

## PDD-056

| Gereksinim | Doğrulama |
|---|---|
| A/C · Stitch, sekmeler, filtreler, bağlantılar | [Chrome doğrulaması](../reports/056-G-kullanici-detay.md) |
| B · Şirket izolasyonu ve istatistikler | LiftSafeIT.detaySirketVeRolSiniri, istatistikKaynaklariTekilVeGecikmeAyrik |
| D/E · Belge erişimi, notlar ve hareketler | LiftSafeIT.belgeIcerigiVeSahipligi, notYazariVeGecmis, KullaniciYonetimiServisiTest.gecersizNotKaydaGirmez |
| F · Yönetici sınırları ve hesap güvenliği | KullaniciYonetimiServisiTest.yoneticilikGeriAlinmissaProfilOkunmaz, kendiParolasiniYoneticiOlarakSifirlayamaz, LiftSafeIT.zorunluDegisimVeSifirlama, selfProtection, activeTask, foreignAccount, disableIdleUser |
| G · V25 ve veri koruma | Pdd044MigrationIT, LiftSafeIT.migrations, geliştirme veritabanı tablo sayımları |

## PDD-057-A — Kimlik doğrulama

[Prompt](../prompts/057-A-selenium.md) → [GirisE2E](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java) → [Rapor](../reports/057-A-selenium.md)

| Gereksinim | JUnit 5 metodu |
|---|---|
| Geçerli hesapla kullanıcı adını göster | basariliGiris |
| Yanlış parolayı reddet | hataliGiris |
| Çıkışta oturumu kapat | cikis |
| Oturumsuz arıza sayfasını engelle ve API için 401 döndür | yetkisizErisim |
| İlk parolayı değiştir, eskiyi reddet ve yeniyi kabul et | zorunluParola |

## PDD-057-C1 — Güvenlik ve asansör yönetimi

[Prompt](../prompts/057-C1-selenium.md) · [GirisE2E](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java) · [Rapor](../reports/057-C1-selenium.md)

| Gereksinim | JUnit 5 metodu |
|---|---|
| 11. JWT süresi bitince 401 ve giriş ekranı | oturumSuresiDolar |
| 12. Teknisyenin düzenleme bağlantısı | teknisyenAsansorYonetemez |
| 13. Pasif hesap reddi | pasifHesapReddedilir |
| 14. Başka şirkete ait detay için 404 | yabanciSirketKaydiGizlenir |
| 15. Geçici parola tekrarının reddi ve değişim | geciciParolaTekrarKullanilamaz |
| 16. Asansör oluşturma | asansorOlusturulur |
| 17. Asansör güncelleme | asansorGuncellenir |
| 18. Tekrarlanan kodun reddi | mukerrerKodReddedilir |
| 19. Arşiv listesine taşıma | asansorArsivlenir |
| 20. Teknik belge yükleme | belgeYuklenir |

## PDD-057-B1 — Gerçek HTTP üzerinden Selenium

[Prompt](../prompts/057-B1-selenium.md) · [GirisE2E](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java) · [Rapor](../reports/057-B1-selenium.md)

Beş giriş senaryosu da aynı geçici HTTP sunucularında çalışır.

| Gereksinim | JUnit 5 metodu |
|---|---|
| Asansörleri listele, koda göre filtrele ve filtreyi kaldır | asansorFiltreleme |
| Teknisyen ve şablon seçerek bakım planla | bakimPlanlama |
| Arıza oluştur ve kaydı doğrula | arizaOlusturma |
| Rol ve geçici parola ile kullanıcı oluştur | kullaniciOlusturma |
| Seçilen teknisyenin kimliğini detayda doğrula | kullaniciDetayi |

## PDD-059-F

[İstek](../prompts/059-F-sirket-yonetimi.md) → [Sonuçlar](../reports/059-F-sirket-yonetimi.md)

| Gereksinim | Test |
|---|---|
| Gerekçe ve sütun doğrulama | PlatformSirketTest |
| Rol ve şirket sınırı | LiftSafeIT.platformRolSiniri, teknikSirketKorunur, kritikArizaVeKendiSirketiEngeli |
| KPI girdileri, aylık büyüme ve kota eşikleri | LiftSafeIT.platformKotaVeAylikDagilim, kotaEsikleriVeLimitsizSirket |
| Türkçe arama, durum filtresi, sıralama, ikinci sayfa ve CSV | LiftSafeIT.ikinciSayfaVeTamFiltreliCsv |
| Durum geçişleri, sürüm, oturum ve audit | LiftSafeIT.durumGecmisiVeOturumIzolasyonu |
| V26/V27 geçişi ve audit koruması | LiftSafeIT.migrations, Pdd044MigrationIT |

## PDD-060-E/F/G

| Gereksinim | Kanıt |
|---|---|
| JSX ve mobil form | [Build](../reports/060-E-yeni-sirket.md), [Chrome](../reports/060-G-yeni-sirket.md) |
| Yetki, paket ve finans | LiftSafeIT.yeniSirketRolVePaketSiniri, donemFinansVeDogrulanmamisOdeme |
| Yönetici, tekrar ve audit | LiftSafeIT.yeniSirketTekrarKodParolaVeDenetim |
| Dosya, kota, abonelik ve rollback | YeniSirketTest.gecerliPdfBelgeOlabilirAmaLogoOlamaz, LiftSafeIT.belgeKotaVeAbonelikAyniSirketeBaglanir, gecersizBelgeGercekTransactionGeriAlir |
| İlk giriş ve izolasyon | [Chrome API kontrolü](../reports/060-G-yeni-sirket.md) |

## PDD-061-H

[A–G doğrulama raporu](../reports/061-H-sirket-detayi-dogrulama.md). Entegrasyon metotları aksi belirtilmedikçe LiftSafeIT içindedir.

| Gereksinim | Kanıt |
|---|---|
| V29 → V31, geçmiş koruması | migrations, Pdd044MigrationIT |
| Yetki, şirket ve KPI kapsamı | sirketYoneticisiPlatformKayitlariniOkuyamazVeYazamaz, detaySirketKapsamiVeKritikSayaclar |
| Geçmiş, boş değer, İstanbul tarih sınırı | PlatformSirketTest.hataliDetayDonemiSorguCalistirmaz (3 durum), tamOnIkiAyVeIstanbulGunSiniri |
| Not gizliliği ve işlem sürümü | dahiliNotVeSurumCakismasi |
| Yönetici, rol, oturum | sonYoneticiVeYabanciHesapKorunur, yoneticiEklePasiflestirVeEtkinlestir, parolaSifirlamaOturumuGecersizKilar |
| Abonelik ve finans | abonelikKotaVeOdemeAyrimi, kismiTahsilatVadeSiniriVeFinansIzolasyonu |
| Belge ve XLSX | belgeIndirmeIzolasyonVeIcerikKoruma, xlsxYalnizSeciliSirketOzeti |
| Chrome, yetki, yönetim ve responsive | backend/target/browser061.log ve h1440.png, h768.png, h390.png |
| Stitch düzeni | 27.docx içindeki ilk görsel ve h1440.png, farklar doğrulama raporunda |

## PDD-062-H

[Abonelik ve Paket Yönetimi doğrulaması](../reports/062-H-abonelik-dogrulama.md) · Aksi belirtilmeyen metotlar LiftSafeIT içindedir.

| Gereksinim | Kanıt |
|---|---|
| Servis yetkisi, V34 önkoşulu, tarih sınırı | AbonelikTest (3 birim) |
| HTTP yetkisi ve şirket kapsamı | abonelikUclariSirketYoneticisineKapali, kendiSirketiVeTeknikKayitKorunur |
| MRR, ARR, ortalama ve ücretsiz deneme | aylikYillikMatrahVeDenemeAyrimi |
| Paket sürümü, fiyat koruması | katalogSurumuSozlesmeyiDegistirmez |
| Dönem eşlemesi, eksik fiyat | aylikDusurmeyiYillikFiyatTersineCeviremez, yillikYukseltmeAylikFiyataBakmaz |
| Kota ve mevcut kayıtlar | kullanimAltinaDusurmeKayitSilmez |
| Durum, ödeme bağımsızlığı ve audit | askiAcmaVeIptalSirketIleOdemeyiDegistirmez |
| Uzatma ve yenileme | yenilemeVeUzatmaFiyatiKorur |
| Talep, onay, uygulama, ret, izolasyon | talepOnayiUygulamadanAyridir, yabanciTalepVeReddedilenTalepUygulanamaz |
| V31 → V34, eşzamanlı fiyat yazımı, geçmiş koruması | Pdd044MigrationIT.eskiSozlesmeKorunurVeAyniSurumuTekYazarDegistirir, migrations |

## PDD-063-H

[Prompt](../prompts/063-H-finans-dogrulama.md) · [Doğrulama raporu](../reports/063-H-finans-dogrulama.md) · PARTIAL

| Gereksinim | Sınıf | Test |
|---|---|---|
| Rol kontrolü | FinansTest | yetkisizFinansErisimiDbOncesindeKesilir |
| Kuruş hassasiyeti, yaşlandırma, 7/15/30 gün | FinansTest | yaslandirmaEsikleriVeKuruslar, yaklasanVadelerBugunuVeSonGunuIcerir |
| HTTP yetkisi, şirket ve belge izolasyonu | LiftSafeIT | finansYetkiVeBelgeIzolasyonu |
| MRR/ARR, fatura, tahsilat, vadeler ve maskeleme | LiftSafeIT | mrrFaturaVeTahsilatAyriKalir |
| Vergi, PDF fatura ve sekiz raporun 24 çıktısı | LiftSafeIT | faturaMultipartVergiVePdf, sekizRaporUcBicimdeOkunur |
| Boş şema ve V34 → V37 geçişi | LiftSafeIT, FinansIT | migrations, v34TahsilatiKorunurVeGecisTekrarlanabilir |
| Dekont, ret, onay, şirket sınırı | FinansIT | dekontYuklemeRetVeSirketSiniri |
| Kısmi, fazla ve mükerrer ödeme, denetim kaydı | FinansIT | kismiOdemeLimitVeAudit, auditTekrariTumYazimiGeriAlir |
| Eşzamanlı ödeme | FinansIT | eszamanliTahsilattaBakiyeAsilamaz |
| İade aşamaları, harici teyit ve üst sınır | FinansIT | iadeOnayRetVeHariciTeyit, kismiVeTamIadeMukkerrerReferans |
| Fatura iptali, düzeltme ve geçmiş | FinansIT | duzeltmeVeIptalGecmisiKorur |


## PDD-064-H

[Prompt](../prompts/064-H-sistem-izleme-dogrulama.md) · [Doğrulama raporu](../reports/064-H-sistem-izleme-dogrulama.md) · PARTIAL

| Gereksinim | Test sınıfı | Test yöntemleri |
|---|---|---|
| SUPER_ADMIN erişimi, kapalı Actuator, filtreler | LiftSafeIT | izlemeRolVeGizlilik |
| PostgreSQL kapasitesi, Flyway sürümü ve doğrulaması | LiftSafeIT | izlemePostgresFlyway |
| Sağlık ve JVM | LiftSafeIT | izlemeSaglikVeJvm |
| Eksik ölçüm, durum kodları, modül ve yüzdelikler | SistemIzlemeTest | eskiVeEksikOlcumSaglikliSayilmaz, apiGozlemiModulVeYuzdelikleriBirlestirir |
| Şirket ayrımı ve güvenlik olayları | SistemIzlemeTest | sirketKimligiYalnizDogrulanmisOturumdanAlinir, guvenlikOlaylariVeMaskeleme |
| Log gizliliği, Audit ayrımı ve sayfalama | SistemIzlemeTest | logMesajiVeAuditDisaridaKalir, teknikLogFiltreSayfaVeGruplama |
| Tekil uyarı, kesinti boşluğu ve yedekler | SistemIzlemeTest | esikTekrariKesintiVeOlcumBosluklari, yedekButunlukVeGeriYuklemeBagimsiz |
| XML, mükerrer sonuçlar ve kapsam | SistemIzlemeTest | xmlSonSinifRaporuVeKapsam |
| Harici bağlantılar, zaman aşımı, CI/CD durumları | SistemIzlemeTest | baglantiHatasiVeZamanAsimiBasariSayilmaz, jenkinsBuildTestDeployVeTekilKosu, webhookTeslimiVeDepoAyriDogrulanir |

Manuel tarayıcı, Stitch ve canlı Jenkins doğrulaması kullanıcıya bırakıldı.

## PDD-065-H

[Sistem Ayarları raporu](../reports/065-H-sistem-ayarlari-dogrulama.md) · PARTIAL

| Gereksinim | Sınıf | Test |
|---|---|---|
| Bakım aralığı ve geçersiz plan | PlatformPolitikaTest | planliBakimYalnizAraliktaEtkin |
| İzleme ve iş kuralı sınırları | PlatformPolitikaTest | izlemeSinirlariVeLogGorunurlugu, islemSinirlariVarsayilanlariBozmaz |
| Parolanın çıktıdan çıkarılması | PlatformPolitikaTest | istekParolasiJsonVeMetindeYok |
| SUPER_ADMIN, zorunlu politikalar, onay ve tekrar doğrulama | LiftSafeIT | ayarYetkisiVeZorunluKurallar, acikOnayVeYenidenDogrulama |
| V38/V39, sürüm, kalıcılık, izleme, varsayılanlar ve atomik audit | LiftSafeIT | v38V39KalicilikSurumVeVarsayilanlar, auditCakismasiGercekKaydiGeriAlir |
| Parola, JWT, kilit ve izolasyon | LiftSafeIT | ilkParolaVeJwtSuresi, hesapKilidiSuresiVeSirketIzolasyonu |
| Abonelik kataloğu ve finans | LiftSafeIT | fiyatDegisimiPolitikasi, faturaPolitikasi |
| Operasyon, bildirim ve yükleme | LiftSafeIT | denetimPlanlamaSiniri, bildirimVeDosyaPolitikasi |
| Bakım modu, kritik kayıtlar ve şirket sınırı | LiftSafeIT | bakimModundaKritikKayitlarKorunur |

Manuel tarayıcı, Stitch ve canlı Jenkins doğrulaması kullanıcıda.

## PDD-066-H

[Audit Log doğrulaması](../reports/066-H-denetim-dogrulama.md)

| Gereksinim | Sınıf | Test |
|---|---|---|
| Okuma ve rapor yetkisi | MerkeziDenetimTest | okumaYetkisi, aktarimYetkisi |
| Tarih, kaynak ve sıralama sınırı | MerkeziDenetimTest | tarihSiniri, gecersizKaynakVeSiralama |
| HTTP yetkisi, şirket izolasyonu, filtre ve KPI | LiftSafeIT | auditHttpYetki, auditFiltreKpi |
| Eski ve yeni değerler, maskeleme | LiftSafeIT | auditDetayMaske |
| Yazma koruması, bağımsız hata kaydı | LiftSafeIT | auditSaltOkunur, auditRollback |
| V40–V42 ve SHA-256 | LiftSafeIT | auditV40V42Muhru, auditDegismisKayit |
| CSV, Excel ve PDF içeriği, filtre, maskeleme, tekil kayıt ve 1.000 satır sınırı | LiftSafeIT | auditRapor (3 biçim), auditBinSiniri |

Manuel tarayıcı ve Stitch doğrulaması kullanıcıda.

## AI Agent

- [PDD-067-A](../reports/067-A-ai-agent.md) altyapı ve deploy koşulları belge incelemesiyle değerlendirildi.
- [PDD-067-B](../reports/067-B-ai-agent.md) için [adaptör testleri](../../ai-agent/test_agent.py) istek, bütçe, tekrar, bağlantı, kota, şema ve yapılandırmayı kapsar. Beş test ve tek gerçek strict JSON çağrısı geçti. Java test sayısına dahil edilmedi.
- [PDD-067-C](../reports/067-C-ai-agent.md) · test_xml ile parametreli yürütmeler ve kaynaksız rapor ayrımı doğrulandı.
- [PDD-067-D](../reports/067-D-ai-agent.md) · test_indirect_and_missing, test_selection ve test_no_raw_data ile kanıt, risk ve anonimleştirme sınandı.
- [PDD-067-E](../reports/067-E-ai-agent.md) · test_generator.py ile seçim, şema, ret, birleştirme ve bütçe sınandı. DR-01, NFR-02 ve NFR-07 korundu. NFR-01 ve BR-01 üçüncü çağrıda kabul edildi. Uygulama kanıtı üretilmedi.
- [PDD-067-F](../reports/067-F-ai-agent.md) · S1 DR-01 kullanıcı bağlantıları, S2 NFR-01 JWT süresi, S3 NFR-02 rol sınırı, S4 BR-01 pasif şirket, S5 NFR-07 bakım izolasyonu. Beş gerçek HTTP senaryosu geçti. 625 testten ayrı tutuldu.
- [PDD-067-G](../reports/067-G-ai-agent.md) · test_memory.py ile hata yaşam döngüsü, yetkili karar, anonimleştirme ve kritik regresyon seçimi.
- [PDD-067-H](../reports/067-H-ai-agent.md) · test_report_idempotency ve test_gate_missing_regression, mevcut 5/5 gerçek sonuçla masaüstü ve mobil HTML kontrolü.

## PDD-068-A · Super Admin Kullanıcı Yönetimi

[Dört ekran ve rotalar](../reports/068-A-super-admin-kullanicilar.md) · SuperAdminLayout → PlatformKullanicilari (liste ve detay) → PlatformKullaniciFormu (ekleme ve düzenleme). SUPER_ADMIN arayüz kontrolü, rol ön izlemesi, salt okunur kimlikler ve pasif kayıt işlemleri. Frontend build geçti. Canlı ekran ve yetki testi yapılmadı.

## PDD-068-B · Merkezi kullanıcı API’leri

[Rapor](../reports/068-B-merkezi-kullanicilar.md) · PlatformKullaniciController → PlatformKullaniciServisi → SUPER_ADMIN, filtreli liste, istatistik, fotoğraf ve dışa aktarma. Maven compile geçti. Canlı test yapılmadı.

## PDD-068-C · Merkezi kullanıcı arayüzü

[Rapor](../reports/068-C-merkezi-kullanicilar.md) · PlatformKullanicilari → useMerkeziKullanicilar → analiz, kullanıcı tablosu, bağlantılar ve raporlar. Frontend build geçti. Canlı test yapılmadı.

## PDD-068-D · Kullanıcı oluşturma

[Rapor](../reports/068-D-platform-kayit.md) · PlatformKullaniciFormu → PlatformHesapServisi → V43, kota, tekrar kontrolü, yeniden doğrulama ve denetim. LiftSafeIT.migrations sürüm beklentisi güncellendi. Yalnız compile/build geçti.

## PDD-068-E · Kullanıcı detayı

[Rapor](../reports/068-E-platform-detay.md) · PlatformKullanicilari → PlatformKullaniciDetayi → görevler, maskeli profil, oturum geçmişi, belge denetimi ve Audit Log. Yalnız compile/build geçti.

## PDD-068-F · Kullanıcı bilgilerini düzenleme

[Rapor](../reports/068-F-platform-duzenle.md) · PlatformKullaniciFormu → PlatformKullaniciController → PlatformHesapYonetimi · V44 · Yalnız compile/build geçti.

## PDD-068-G · Kritik hesap yönetimi

[Rapor](../reports/068-G-platform-kritik.md) · KritikIslem → POST /{id}/islem → PlatformHesapYonetimi · V44 · Yalnız compile/build geçti.

## PDD-068-H

[Doğrulama raporu](../reports/068-H-platform-dogrulama.md) · [LiftSafeIT](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java) · İzole PostgreSQL 17 ve MockMvc

| Kapsam | Test | Doğrulama |
|---|---|---|
| B/E | merkeziYetki068 | Şirket yöneticisi ve teknisyen merkezi API’ye erişemez. |
| D | tekilSirketKaydi068 | İstek tekrarı, BCrypt, zorunlu değişim, V43, diğer şirket yöneticisine 404 |
| D | doluKota068 | Dolu kotada 409 ve kayıt oluşmaması |
| F/G | rolOturumVeMuhur068 | Rol değişimi, eski JWT ile 401, V44 aktör, gerekçe, eski/yeni rol ve mühür |
| G | sonYonetici068 | Son şirket yöneticisi aktif kalır. |
| G | tekPlatformYoneticisi068 | Tek platform yöneticisi kendisini kapatamaz. |
| F | yetkiYukseltme068 | Şirket hesabına SUPER_ADMIN atanamaz. |
| F | aktifGorev068 | Planlı bakımın sorumlusu ve rolü korunur. |
| F/G | eskiSurum068 | Güncel olmayan sürümle işlem reddedilir. |
| G | yenidenDogrulama068 | Parola reddi, maskeli denetim ve değişmeyen durum |
| D–G | migrations (mevcut) | Flyway doğrulaması, güncel sürüm 44, bekleyen geçiş yok |

Yeni 10 test geçti. Canlı Chrome ve Stitch kontrolü kullanıcıda.

## PDD-067-H2

FR-02 · Şirket paneli güvenlik uyarısı tespit tarihinin ay sınırında hesaplanması · [H2 React testi](../../ai-agent/h2.mjs) · [Mutasyon ve SQLite kanıtı](../reports/067-H2-ai-agent.md). İzole demo 635 kayda eklenmez.

## PDD-067-I

NFR-04 · [Jenkinsfile](../../Jenkinsfile) paketlemeden önce birim, entegrasyon ve kapsam aşamalarını çalıştırır. DR-01, NFR-01, NFR-02, BR-01 ve NFR-07 için [ajan ve kalite kontrolü](../../ai-agent/ci.py) Selenium sonrasındadır. 635 kayıt, 342 gereksinim ve 29 Python testi korunur. [Statik doğrulama ve sınırlamalar](../reports/067-I-ai-agent.md).

## PDD-067-J

NFR-04 · [Webhook build #58](../reports/067-J-ai-agent.md) Checkout sırasında durdu. Eski XML temizliği doğrulandı. Güncel uygulama testi, Groq, SQLite ve Quality Gate kanıtı yok. Önceki 635 kayıt ve 342 gereksinimin yerel analizi canlı build kapsamına eklenmedi.

## PDD-067-J2

NFR-04 · [Hizmet hesabı ön kontrolü](../reports/067-J2-ai-agent.md) BLOCKED. Python dosya izinleri ve eski XML temizliği doğrulandı. Workspace eski sürümde, Groq kimliği eksik ve SQLite yazma izni belirsiz. Yeni test kaydı yok.

## PDD-067-J3

NFR-04 · [Jenkins #59](../reports/067-J3-ai-agent.md) 635 uygulama ve 29 Python testi geçti. HTTP 400 nedeniyle AI senaryoları yürütülmedi. SQLite yazımı doğrulanmadı. Quality Gate eksik rapor düzeltmesi canlı doğrulama bekliyor.

## PDD-067-J4

NFR-04 · [İzole Groq incelemesi](../reports/067-J4-ai-agent.md) özgün şemada beş senaryoyu doğruladı. Alternatif şemada json_validate_failed alındı. Yeniden üretim çevrimdışı kontrol edildi. #59 Quality Gate BLOCKED kaldı. Uygulama test sayısı değişmedi.

## PDD-067-J5

DR-01, NFR-01, NFR-02, BR-01 ve NFR-07 · [İzole canlı yürütme](../reports/067-J5-ai-agent.md) beş PASS, SQLite ve Quality Gate doğrulandı. Tekrar sınırı ve BLOCKED davranışı çevrimdışı denetlendi. Beş ajan senaryosu 635 uygulama kaydına eklenmedi.

## PDD-067-J6

DR-01, NFR-01, NFR-02, BR-01 ve NFR-07 · [Jenkins #60 fixture düzeltmesi](../reports/067-J6-ai-agent.md) sonrası aynı beş senaryo büyük harfli TEMP yolunda geçti. SQLite ve Quality Gate doğrulandı. Yeni test eklenmedi.

## PDD-067-K

[Jenkins #61 kapanışı](../reports/067-K-ai-agent.md) · NFR-04 kapsamında 487 birim, 128 entegrasyon ve 20 Selenium testi geçti. 29 Python testi ve S1 DR-01, S2 NFR-01, S3 NFR-02, S4 BR-01, S5 NFR-07 ayrı doğrulandı. Quality Gate PASS. 342 gereksinimden 279 doğrulanmış, 49 kısmi, 14 eksik. Deploy altyapısı yok.

## PDD-057-C2

[Prompt](../prompts/057-C2-selenium.md) · [BakimArizaE2E](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java) · [Rapor](../reports/057-C2-selenium.md)

| No | Test | Ekran ve PostgreSQL doğrulaması |
|---|---|---|
| 21 | talimatliPlan | Özel talimatlı plan PLANLANDI durumunda kaydedilir. |
| 22 | planDuzenle | Onaylanan talimat değişikliği saklanır. |
| 23 | personelCakismasi | Çakışma ikinci kaydı engeller, bitiş saatinde yeni atama yapılabilir. |
| 24 | bakimTamamla | Atanan teknisyen kontrol ve genel formu tamamlayınca durum TAMAMLANDI olur. |
| 25 | planGecmisi | Detay başlığı ve Bakım Planlandı olayı geçmiş kaydıyla eşleşir. |
| 26 | kritikAriza | Kritik onayından sonra gerekçe korunur. |
| 27 | arizaDuzenle | Gerekçeli değişiklik onaylanınca başlık güncellenir. |
| 28 | teknikBulgu | İlk inceleme ve teknik bulgu taslak müdahaleye bağlanır. |
| 29 | acikKalir | Başarısız kontrol ve müdahale sonrası arıza MUDAHALE_EDILIYOR durumunda kalır, çözüm zamanı boştur. |
| 30 | cozum | Başarılı kontrol ve müdahale sonrası COZUMLENDI durumu ve çözüm zamanı kaydedilir. |

## PDD-057-C3

[Prompt](../prompts/057-C3-selenium.md) · [DenetimKullaniciE2E](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java) · [Kapsam ve sonuçlar](../reports/057-C3-selenium.md)

| No | Test | Doğrulanan kural |
|---|---|---|
| 31 | guvenlikPlani | Plan numarası, sorumlu, tarih, öncelik ve zorunlu kategori kaydedilir. |
| 32 | denetciUygunlugu | Farklı asansördeki görevle çakışan atama engellenir. Bitiş saatinde yeni görev başlayabilir. |
| 33 | bulguVeKontrolListesi | Önceki açık bulgu görünür, kapalı bulgu gizlenir. Zorunlu kategori korunur ve ek seçim plana yazılır. |
| 34 | kritikUyari | Yalnız açık kritik bulgusu olan kayıt uyarı listesine girer. |
| 35 | tamamlananSonuc | Önceden tamamlanmış denetimler teknik sonuca göre süzülür. |
| 36 | sirketHesapDurumu | Şirket yöneticisi teknisyeni onayla pasifleştirir. |
| 37 | merkeziFiltre | Super Admin şirket kapsamında numarayla arama yaptığında yalnız ilgili teknisyen listelenir. |
| 38 | kotaSiniri | Son kontenjana kullanıcı eklenir ve dolu kotada oluşturma engellenir. |
| 39 | rolVeYetki | Teknisyen yöneticiye dönüştürülür. Yeni oturumda kullanıcı listesine erişir. |
| 40 | sonYoneticiAudit | Son şirket yöneticisi aktif kalır. Engellenen işlem hedef ve aktörle kaydedilir. |

## PDD-057-C4

[Prompt](../prompts/057-C4-selenium.md) · [PlatformE2E](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java) · [Rapor](../reports/057-C4-selenium.md)

| No | Test | Ekran ve kalıcı kayıt doğrulaması |
|---|---|---|
| 41 | genelBakis | Pasif şirket toplam sayıya girer, aktif sayıya girmez. İki KPI PostgreSQL ile karşılaştırılır. |
| 42 | sirketVeIlkYonetici | Yeni şirket seçilen paketle ve ilk girişte parolasını değiştirecek şirket yöneticisiyle kaydedilir. |
| 43 | detayKotalari | Bir asansör ve sıfır kullanıcı için kalan kotalar 9 ve 5 olur. |
| 44 | askidaAudit | Askıya alınan şirket pasifleşir. Durum geçişi, gerekçe ve aktör kaydedilir. |
| 45 | paketFiyati | Yeni katalog fiyatı ve işlem kaydı yazılır. Mevcut sözleşme fiyatı korunur. |
| 46 | abonelikKotasi | Kullanıcı kotası 5’ten 8’e çıkar. Asansör kotası 10 kalır ve işlem kaydedilir. |
| 47 | faturaVergisi | %20 KDV dahil 120 TL faturada vergi 20 TL kaydedilir. |
| 48 | odemeTekrari | Bekleyen 100 TL tüm bakiyeyi ayırır. Tekrar ödeme engellenir ve ilk kayıt doğrulanır. |
| 49 | parolaPolitikasi | 11 karakterlik alt sınır reddedilir. 12 karakterlik kural ve ayar geçmişi değişmez. |
| 50 | merkeziAudit | Şirket ve kaynak filtresi tek kayıt döndürür. Detayda doğru şirket ve maskelenmiş gerekçe görünür. |

## PDD-069

[Birleşik JaCoCo](../reports/069-jacoco.md) · Jenkinsfile ve backend/integration.ps1 → backend/pom.xml → backend/quality.py ve ai-agent/ci.py. Gate alt sınırları 487 birim + 128 entegrasyon + 50 Selenium = 665 uygulama testi.

## PDD-070

[İzole ajan kanıtı](../reports/070-dinamik-ajan.md) · ai-agent/runner.py içinde FR-17 → maintenance, FR-08 → tenant (faults), FR-09 → checklist, FR-01 → identity, V-Platform yönetimi → finance. Bu kontroller gereksinimlerin yalnız belirtilen davranışlarını sınar.

## PDD-071

[Kapsam regresyon raporu](../reports/071-kapsam-regresyonu.md) · Jenkinsfile → ai-agent/coverage_diff.py → ci.py ve dashboard.html. [CoverageTests](../../ai-agent/test_coverage_diff.py) son başarılı referansı, satır ve dal düşüşünü, yeni ve değişen kodu, test kaybını, SQLite tekilleştirmesini ve Gate kararını doğrular.

## PDD-072

[İnceleme ve kanıt](../reports/072-test-onerileri.md) · NFR-03 → dosya adı ve fotoğraf türü, DR-01 → rol varlık sorgusu, FR-08 → arıza dosya alanı. [Aday seçimi](../../ai-agent/proposals.py) → [JDK 17 doğrulaması](../../ai-agent/review_box.py) → [Gate testleri](../../ai-agent/test_review.py). Öneriler mevcut test toplamına eklenmez.

## PDD-073

[Hata analizi kanıtı](../reports/073-hata-analizi.md) · Jenkinsfile ve FailureScreen.java → [failures.py](../../ai-agent/failures.py) → SQLite, Dashboard ve Gate. [FailureTests](../../ai-agent/test_failures.py) sınıflandırma, yaşam döngüsü, onarım engelleri ve NFR-03 dosya adı örneğini kapsar.

## PDD-075-B

[#64 ve #63 doğrulaması](../reports/075-B-jenkins-selenium.md) · [Jenkinsfile](../../Jenkinsfile) → AI Agent → REVIEW_TESTS. [PlatformE2E.askidaAudit](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java) → Şirket ara → /liste → Askıya al → durum mesajı ve sirket_durum_audit. Chrome ve geçici PostgreSQL ile 3/3 geçti.

## PDD-074

[Dağıtım kanıtı](../reports/074-guvenli-dagitim.md) · Jenkinsfile → ci.py Quality Gate → [deployment.py](../../ai-agent/deployment.py) → deployment.json ve AI Agent Dashboard. [ReleaseTests](../../ai-agent/test_deployment.py) sürüm kimliği, hedef yokluğu, Flyway, sağlık ve geri dönüş kararlarını çevrimdışı sınar. Canlı doğrulama BLOCKED.

## PDD-075-C

[Test ve onarım izolasyonu](../reports/075-C-docker.md) · proposals.verify ve failures.repair → [review_box.py](../../ai-agent/review_box.py) → ReviewLauncher → SQLite öneri kaydı veya failures.json → Dashboard ve Quality Gate. [çevrimdışı kontroller](../../ai-agent/test_review_box.py) ve [Docker doğrulaması](../../ai-agent/live_review_box.py) ayrı çalışır.

## PDD-075-C2

[Canlı doğrulama](../reports/075-C2-docker.md) · live_review_box → review_box → ReviewLauncher. Dört öneri ve bir onarım mutasyonu yakalandı. Süre aşımı BLOCKED döndürdü.

## PDD-075-D

[Hedefli kanıt](../reports/075-D-dogrulama.md) · DR-01 → RolServisi.rolMevcutMu → [Mockito](../../ai-agent/review/PDD-075-D/review/ReviewTest.java). DosyaBicimi.temizAd → [onarım](../../ai-agent/review/PDD-075-D/repairs/ReviewTest.java). FAIL ve BLOCKED → test_failed_and_blocked_reports_stop_before_packaging. Canlı Groq BLOCKED.

## PDD-075-D2

[Anonim canlı doğrulama](../reports/075-D2-groq.md) · NFR-01, NFR-02, NFR-07, DR-01, BR-01 → [senaryolar](../../ai-agent/review/PDD-075-D2/scenarios.json) → validate_batch geçti. Java kalıp kontrolü ve onarım BLOCKED.

## PDD-075-F2

[İstek](../prompts/075-F2-on-kontrol.md) → SYSTEM Engine ve Nginx, Jenkins kimliği, #66 referansı → [Docker testi](../../ai-agent/test_local_deploy.py) · [Gate testi](../../ai-agent/test_coverage_diff.py) · [Rapor](../reports/075-F2-on-kontrol.md)

## PDD-075-G2.1

[İstek](../prompts/075-G2.1-jenkins.md) → [Deploy ortamı ve yetkilendirme koşulları](../../Jenkinsfile) → [Statik doğrulama](../reports/075-G2.1-jenkins.md)

## PDD-075-G2

[İstek](../prompts/075-G2-hazirlik.md) → [Gate engelleri](../../ai-agent/test_deployment.py) ve [bootstrap, sağlık, geri dönüş](../../ai-agent/test_local_deploy.py) → [Hazırlık raporu](../reports/075-G2-hazirlik.md) · [Geçmiş](../../deploy/history.md)

## PDD-075-G1

[İstek](../prompts/075-G1-yerel.md) → [#68 Gate](../reports/075-F5-denetim.md) → [Compose](../../deploy/compose.yaml) ve [yayın denetleyicisi](../../ai-agent/local_deploy.py) → Flyway, volume, HTTP, API, SHA, SYSTEM SQLite ve Dashboard → [Yayın kanıtı](../reports/075-G1-yerel.md)

## PDD-075-F5

[İstek](../prompts/075-F5-denetim.md) → [#68 arşivi](http://localhost:8080/job/LiftSafe-CI-CD/68/artifact/) → 665 JUnit sonucu, #66 kapsam farkı, ajan ve Gate kanıtı, yerel Dashboard uyarıları → [Denetim raporu](../reports/075-F5-denetim.md)

## PDD-075-F4

[İstek](../prompts/075-F4-selenium.md) → [yerel sürücü](../../backend/chrome-local.ps1) ve [oturum temizliği](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java) → [BakimArizaE2E](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java) personelCakismasi, kritikAriza, planGecmisi → [9/9 ve ön koşullar](../reports/075-F4-selenium.md)

## PDD-075-F1

[Ön kontrol](../prompts/075-F1-on-kontrol.md) → SYSTEM Docker erişimi, credential, Compose, canlı doğrulayıcı ve #66 kapsam referansı → [PASS/BLOCKED kanıtları](../reports/075-F1-on-kontrol.md).

## PDD-075-E

Jenkins Gate → ZIP ve SHA → [Compose denetleyicisi](../../ai-agent/local_deploy.py) → DB, frontend, API ve rollback → deployment.json ve Dashboard. [Çevrimdışı testler](../../ai-agent/test_local_deploy.py) · [Rapor](../reports/075-E-deploy.md)

## PDD-075-D3

NFR-03 → DosyaBicimi.temizAd → [Java](../../ai-agent/review/PDD-075-D3/review/ReviewTest.java) ve [onarım](../../ai-agent/review/PDD-075-D3/repairs/ReviewTest.java) → [iki mutasyon kanıtı](../reports/075-D3-groq.md). Gate BLOCKED.

## PDD-075-G2.2

[İstek](../prompts/075-G2.2-jenkins.md) → V44 hesap sürümü → [rolVeYetki](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java) → [#69 ve hedefli PASS](../reports/075-G2.2-jenkins.md)

## PDD-075-G2.3

[İstek](../prompts/075-G2.3-jenkins.md) → V44 ve PlatformHesapYonetimi → [HTTP 409, Chrome tekrarları ve #68 yayın denetimi](../reports/075-G2.3-jenkins.md) → BLOCKED

## PDD-075-G2.4

[İstek](../prompts/075-G2.4-jenkins.md) → rolVeYetki HTTP 200 ve [Jenkinsfile](../../Jenkinsfile) → [3/3 PASS, SYSTEM ve #68 doğrulaması](../reports/075-G2.4-jenkins.md) → READY

## PDD-076-B

[076-A](../reports/076-A-analiz.md) → [076-B](../prompts/076-B-optimizasyon.md) → DR-01 [şema ve bütçe](../../ai-agent/test_review.py), NFR-01 [oturum](../../ai-agent/test_runner.py), [JAR](../../ai-agent/verified-jar.ps1), [Chrome](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java) → [ölçümler](../reports/076-B-optimizasyon.md).

## PDD-078-B

[İstek](../prompts/078-B-panel.md) → DR-01, FR-08, NFR-03 → [hedef](../../ai-agent/test_review.py), [kanıt ve ekleme](../../ai-agent/test_panel_details.py), [Docker tanısı](../../ai-agent/test_review_box.py) → [rapor](../reports/078-B-panel.md).

## PDD-078-C

[İstek](../prompts/078-C-panel.md) → DR-01 P0 rol sorgusu → [izolasyon ve temizlik](../../ai-agent/test_review_box.py), [canlı mutasyon](../../ai-agent/live_review_box.py) → [sonuçlar ve #71](../reports/078-C-panel.md).

## PDD-078-C2/D

[İstek](../prompts/078-C2-D-panel.md) → DR-01 → RolServisi.rolMevcutMu → [SYSTEM girdi kontrolü ve izole mutasyon](../reports/078-C2-D-panel.md).

DR-01 → [ReviewTest.mockitoBoundary](../../backend/src/test/java/com/liftsafe/service/ReviewTest.java) → [birim testi envanteri](02-unit-test-envanteri.md#reviewtest) → hedefli Maven 1/1 PASS. Rol bağlantılarının tümü bu testle doğrulanmaz.


[PDD-079 · Jenkins #73](../reports/079-jenkins.md) · DR-01 ReviewTest.mockitoBoundary ve canlı S1 PASS. 666 test, Gate ve green dağıtımı PASS. SQLite doğrulaması BLOCKED.

[PDD-080-A · Güvenilirlik](../reports/080-A-jenkins.md) · SYSTEM SQLite doğrulandı. İzole FR-17 hatası Gate’i durdurdu. Rollback doğrulandı. Panelde hata ayrıntısı ve rollback eksik.

[PDD-080-B · Panel ve süre ölçümü](../reports/080-B-panel.md) · FR-17 HTTP kanıtı ve rollback görünümü Chrome’da doğrulandı. 128 entegrasyon ve 10 Selenium testi geçti.

[PDD-081-C · Final PARTIAL](../reports/081-C-docker.md) · #75 envanteri 666 geçiş, FR-08 önerisi engelli. #74 blue, mevcut PostgreSQL birimi ve 44 Flyway kaydı doğrulandı. 376 madde için sınıflandırma değişmedi.

[PDD-081-B · Teslim kontrolü ve demo](../reports/081-B-final.md) · #75 FAILURE, Gate BLOCKED, Deploy atlandı. 081-B kontrolünde 8185 erişilemedi. [376 madde](../reports/081-B-matris.md) · 280 doğrulanmış, 50 kısmi, 46 eksik.

[PDD-081-A · Final teknik raporu](../reports/081-A-jenkins.md) · #74 CI/CD PASS, 666/666, AI 5/5, blue o tarihte sağlıklı. Genel durum PARTIAL. 96 gereksinim kısmi veya eksik.

## PDD-084 · Güncel değerlendirme

[Satır kararları](../../prompts/084-inceleme.md) · [Güncel durum](../../prompts/traceability.md) · [Rapor](../reports/084-denetim.md). Yukarıdaki tarihsel satırlar korunmuştur. PDD-057-C2/C3/C4 No başlıkları gereksinim sayılmaz.

## PDD-085

[BR-08](../reports/085-p0-denetimi.md#br-08) · BakimPlanlamaServisiTest içinde 6/6 geçiş. Güncel durum doğrulanmış.
