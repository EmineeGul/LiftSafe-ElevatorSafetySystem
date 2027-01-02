# İzlenebilirlik matrisi

[PDD-094-A · Güncel envanter](../testing/094-A.csv) · [FR-10 ve NFR-03 kanıtları](../reports/094-A-agent.md). Aşağıdaki geçmiş PDD kayıtları dönemlerine aittir.

Geliştirildi, kaynakta uygulama bulunduğunu gösterir. Kısmen geliştirildi, paneldeki tüm verilerin canlı kaynağı veya süreç kurallarının uygulanması doğrulanamadığında kullanılır. Planlı modüllerde PDD referansları yalnızca bağlamdır. DR satırları [veri sözlüğüne](../database/03-veri-sozlugu.md) dayanır.

| Kimlik | Kapsam | [PDD indeksi](../prompts/README.md) | Durum |
|---|---|---|---|
| FR-16 | Yönetici aktif asansöre teknisyen, zaman, şablon ve referans belgeleriyle bakım planlayabilir. | [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [PDD-032](../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md) | Geliştirildi |
| FR-18 | Şirket yöneticisi başlatılmamış planın bilgilerini, zamanını, teknisyenini, kapsamını ve referans belgelerini karşılaştırıp onayla günceller. | [PDD-037](../reports/037-bakim-duzenleme-modulu-raporu.md) · [Kabul](../reports/037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis-raporu.md) | Tamamlandı |
| FR-17 | Şirket kapsamında salt okunur bakım detayı, plan kopyası, belge erişimi ve filtreli işlem geçmişi. | [PDD-033](../reports/033-bakim-detay-modulu-raporu.md) · [İzole doğrulama](../reports/033-IJK-bakim-detay-modulu-kapanisi-raporu.md) | Geliştirildi |
| NFR-08 | Şirket kapsamı, tekrar gönderim ve eşzamanlı kayıt denetimi sunucuda uygulanır. | [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [PDD-032](../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md) | Geliştirildi |
| BR-08 | Açık görevler aynı asansör veya teknisyen için aynı gün kesişemez. Bitişik saatlere izin verilir. | [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [PDD-032](../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md) | Geliştirildi |
| DR-06 | Şablon kopyası, plan, şirket kapsamlı belgeler ve geçmiş tek işlemde saklanır. | [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [PDD-032](../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md) | Geliştirildi |
| FR-01 | E-posta ve parola ile giriş, oturum bilgisi | PDD-006 · PDD-008 · PDD-009 · PDD-013 | Geliştirildi |
| FR-02 | Şirket paneli ve istatistikler | PDD-011 · PDD-015 | Kısmen geliştirildi |
| FR-03 | Asansör ekleme, filtreleme ve sayfalama | PDD-012 · PDD-014 · PDD-015 · PDD-016 | Geliştirildi |
| FR-04 | Detay ve filtreli işlem geçmişi | PDD-018 · PDD-021 | Geliştirildi |
| FR-05 | Asansör düzenleme ve teknisyen atama | PDD-020 · PDD-021 | Geliştirildi |
| FR-06 | Fotoğraf ve teknik belge yönetimi | PDD-015 · PDD-018 · PDD-020 · PDD-021 | Geliştirildi |
| FR-07 | Bakım yönetimi | PDD-011 · PDD-018 · PDD-029 · [PDD-030](../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md) · [PDD-035](../reports/035-bakim-gerceklestirme-modulu-raporu.md) · [PDD-036](../reports/036-bakim-gerceklestirme-unit-testleri-raporu.md) | Listeleme ve bakım gerçekleştirme geliştirildi. Manuel ve canlı doğrulama bekliyor |
| FR-15 | Bakım listesi, filtreler, yaklaşan işler, sayaçlar ve altı aylık grafik | PDD-029 · [PDD-030](../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md) | Geliştirildi |
| FR-08 | Arıza yönetimi | PDD-011 | Planlandı |
| FR-09 | Güvenlik denetimleri | PDD-011 · PDD-018 · [PDD-046-E](../reports/046-E-kapanis-raporu.md) | Listeleme CLOSED |
| FR-10 | Uygunluk değerlendirmesi | PDD-012 · PDD-018 · PDD-092-B | Birim testleri geçti |
| FR-11 | Şirket yöneticisi gerekçe ile arşivler. Kod korunur ve operasyon sayaçları arşivi dışlar. | [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) · [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · [Test raporu](../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md) | Geliştirildi |
| FR-12 | Arşivde arama, filtre, sıralama, sayfalama ve salt okunur dosya ve geçmiş erişimi | [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) · [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · [Test raporu](../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md) | Geliştirildi |
| FR-13 | Aynı kimlikle önceki duruma dönüş, geçmiş kaydı ve güvenlik uyarısı | [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) · [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · [Test raporu](../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md) | Geliştirildi |
| FR-14 | Sabit saklama tarihi, kod, gerekçe, onay, ilişki ve saklama kontrolleri | [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) · [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · [Test raporu](../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md) | Kısmen geliştirildi. Fiziksel silme engelli |
| NFR-01 | BCrypt ve süreli, imzalı JWT doğrulaması | PDD-008 · PDD-013 | Geliştirildi |
| NFR-02 | Rol ve şirket kapsamı dışındaki erişimi engelleme | PDD-008 · PDD-015 · PDD-018 · PDD-021 | Geliştirildi |
| NFR-03 | Dosya adı, içerik ve boyut denetimi | PDD-015 · PDD-018 · PDD-021 | Geliştirildi |
| NFR-04 | Paketlemeden önce otomatik birim testi | PDD-010 · PDD-017 · PDD-092-C | Statik kontrol geçti |
| NFR-05 | Eşzamanlı işlemlerde gerçek geri alma garantisi | PDD-020 · PDD-021 | Doğrulanmadı |
| NFR-07 | Bakım sorgularında şirket izolasyonu, izinli sıralama ve sunucu sayfalaması | PDD-029 · [PDD-030](../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md) | Geliştirildi |
| NFR-06 | Sunucuların sahiplik ve kapanış denetimi | PDD-007 · PDD-019 | Kısmen geliştirildi |
| BR-01 | Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı | PDD-005 · PDD-008 · PDD-013 | Geliştirildi |
| BR-02 | Kod aynı şirket içinde harf büyüklüğünden bağımsız benzersiz olmalı | PDD-015 · PDD-016 · PDD-020 · PDD-021 | Geliştirildi |
| BR-03 | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | PDD-014 · PDD-015 · PDD-016 · PDD-020 · PDD-021 | Geliştirildi |
| BR-04 | Eski sürüm reddedilmeli, değişiklik yoksa geçmiş yazılmamalı | PDD-020 · PDD-021 | Geliştirildi |
| BR-05 | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | PDD-015 · PDD-018 · PDD-021 | Geliştirildi |
| BR-07 | Geçmiş plan gününde başlamamış iş gecikir. Açık bakım arşivlemeyi engeller. | PDD-029 · [PDD-030](../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md) | Geliştirildi |
| BR-06 | Yeni asansör değerlendirilmemiş başlamalı | PDD-015 · PDD-016 | Geliştirildi |
| DR-01 | Kullanıcı, şirket ve rol bağlantılarını saklama | PDD-002 · PDD-003 · PDD-004 | Geliştirildi |
| DR-02 | Asansör ve ekleri istek veya yükleme kimliğiyle tekilleştirme | PDD-015 · PDD-021 | Geliştirildi |
| DR-03 | Dosya içeriği ve uzunluğunu birlikte saklama | PDD-015 · PDD-018 · PDD-021 | Geliştirildi |
| DR-05 | Bakım numarası şirket içinde tekil olmalı ve geçmiş aynı şirketin aktörüne bağlanmalı | PDD-029 | Geliştirildi |
| DR-04 | İşlem aktörü, zamanı ve kayıt sürümünü saklama | PDD-018 · PDD-020 · PDD-021 | Geliştirildi |

[Test eşlemeleri](../testing/04-gereksinim-test-izlenebilirligi.md)

## PDD-039 · Kapalı

[AR-01 ve AR-02](02-fonksiyonel-gereksinimler.md) A–F aşamalarında, AR-03 ve AR-04 G aşamasında geliştirildi. [H kabul sonuçları](../reports/039-GH-ariza-disa-aktarma-ve-kapanis-raporu.md) başarılı.

## [PDD-040](../reports/040-ariza-yonetimi-ve-listeleme-unit-testleri-raporu.md) · Kapalı

AR-01–AR-04 için [birim testi eşleştirmeleri](../testing/04-gereksinim-test-izlenebilirligi.md) eklendi. 43/43 birim testi geçti.

## [PDD-041](../reports/041-yeni-ariza-kaydi-modulu-raporu.md) · Kapalı

| Kapsam | Uygulama | [I/J kabul sonucu](../reports/041-IJ-ariza-kaydi-ve-kapanis-raporu.md) |
|---|---|---|
| Seçim, doğrulama, kritik onay ve personel | YeniArizaSayfasi, ArizaKayitServisi | Chrome ve API geçti |
| Şirket izolasyonu, mükerrer istekler ve kayıt geçmişi | ArizaKayitRepository, V10–V11 | İzole PostgreSQL geçti |
| Bildirim ekleri ve geri alma | ArizaBelgeleri, ArizaDosyaServisi | Ön izleme, indirme, yetki ve sahipsiz nesne kontrolleri geçti |
| AR-01, AR-02, AR-04 ile liste ve kategori uyumu | ArizaYonetimiSayfasi, ArizaRepository | Liste, sayaç, kritik ve atanmamış kayıt kontrolleri geçti |
| Bakım çakışmaları ve regresyon | BakimPlanlamaServisi | Gerçek API geçti. [Surefire](../testing/04-gereksinim-test-izlenebilirligi.md) [K düzeltmesi](../reports/041-K-regresyon-duzeltmesi-raporu.md) sonrası 369/369 |

## [PDD-042](../reports/042-yeni-ariza-kaydi-unit-testleri-raporu.md) · Kapalı

PDD-041 kayıt ve belge kurallarının [birim testi eşleştirmeleri](../testing/04-gereksinim-test-izlenebilirligi.md) tamamlandı. 14 yeni yürütme ve toplam 383 yürütme geçti. SQL ve işlem bütünlüğünün izole kabul kanıtı [I/J raporundadır](../reports/041-IJ-ariza-kaydi-ve-kapanis-raporu.md).

## [PDD-043-H ve PDD-044-I](../reports/043-H-044-I-toplu-dogrulama-raporu.md) · PASS · Kapalı

PDD-043 detay ve altı sekme, PDD-044 taslak, müdahale, tamamlama ve rapor kabulü geçti. [Test eşleştirmeleri](../testing/04-gereksinim-test-izlenebilirligi.md).

## [PDD-045-G](../reports/045-G-kapanis-raporu.md) · PARTIAL

Tasarım 17 A–F [işlev kontrolleri](../testing/04-gereksinim-test-izlenebilirligi.md) geçti. Stitch karşılaştırması açık.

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

## PDD-049-A — Ayarlar iskeleti

[Prompt](../prompts/049-A-ayarlar.md) → SirketAdminLayout → AyarlarSayfasi.jsx → ayarlar.css → [Rapor](../reports/049-A-ayarlar-raporu.md). Frontend build başarılı. Test çalıştırılmadı. PDD-049 PARTIAL.

## PDD-049-B — Profil ve fotoğraf

[Prompt](../prompts/049-B-profil.md) → AyarlarSayfasi.jsx → ProfilServisi.js → ProfilController → ProfilServisi → ArizaDosyaServisi.oku / kullanicilar → V20__profil.sql → [Rapor](../reports/049-B-profil-raporu.md). Compile ve build başarılı. Test çalıştırılmadı, V20 uygulanmadı. PDD-049 PARTIAL.

## PDD-049-C — Güvenlik özeti

[Prompt](../prompts/049-C-guvenlik.md) → AyarlarSayfasi.jsx → ProfilServisi.js → ProfilController → ProfilServisi → OturumZamanlari / kullanicilar. KimlikDogrulamaServisi → KullaniciServisi → KullaniciRepository → V21__profil_guvenlik.sql → [Rapor](../reports/049-C-guvenlik-raporu.md). Compile ve build başarılı. Test çalıştırılmadı, V21 uygulanmadı. PDD-049 PARTIAL.

## PDD-049-D — Kullanıcı ve bildirim tercihleri

[Prompt](../prompts/049-D-tercihler.md) → AyarlarSayfasi.jsx → ProfilController → ProfilServisi.Tercihler → kullanicilar → V22__tercihler_ve_hareketler.sql → [Rapor](../reports/049-D-tercihler-raporu.md). V22 uygulanmadı. PDD-049 PARTIAL.

## PDD-049-E — Hesap özeti ve hareketler

[Prompt](../prompts/049-E-ozet.md) → AyarlarSayfasi.jsx → ProfilController → ProfilServisi → SirketOzeti / hesap_hareketleri → V22__tercihler_ve_hareketler.sql → [Rapor](../reports/049-E-ozet-raporu.md). V22 uygulanmadı. PDD-049 PARTIAL.

## PDD-049-E-1 — Ayarlar iç navigasyonu

[Prompt](../prompts/049-E-1-navigasyon.md) → AyarlarSayfasi.jsx → AyarMenusu → ayarlar.css → [Chrome doğrulaması ve rapor](../reports/049-E-1-navigasyon-raporu.md).

## PDD-049-E-2 — Ayarlar menüsü

[Prompt](../prompts/049-E-2-ayar-menusu.md) → AyarlarSayfasi.jsx → ProfilServisi.SirketOzeti, BakimPlanlamaController, DenetimPlanlamaController, AsansorIstatistikYaniti ve frontend/package.json → [Rapor](../reports/049-E-2-ayar-menusu-raporu.md).

## PDD-050 — JUnit ve JaCoCo

[Prompt](../prompts/050-junit-jacoco.md) → PDD-044/045 arıza, PDD-046/047 denetim, PDD-049 profil ve giriş → 34 yeni senaryo, 419 başarılı, 0 başarısız → [Test sınıfları ve JaCoCo karşılaştırması](../reports/050-junit-jacoco-raporu.md). PDD-048 frontend kapsamındadır.

## PDD-051-A — Kullanıcı Yönetimi

[Prompt](../prompts/051-A-kullanici-yonetimi.md) → SirketAdminLayout → KullaniciYonetimiSayfasi.jsx → IstatistikKarti, Sayfalama, kullanici-yonetimi.css → [Rapor](../reports/051-A-kullanici-yonetimi-raporu.md). Frontend build başarılı. PDD-051 PARTIAL.

## PDD-051-B — Kullanıcı Yönetimi API

[Prompt](../prompts/051-B-kullanici-api.md) → GuvenlikYapilandirmasi → KullaniciYonetimiController → KullaniciYonetimiServisi → KullaniciYonetimiRepository → kullanicilar, kullanici_rolleri, roller, bakimlar, arizalar, guvenlik_denetimleri → [Rapor](../reports/051-B-kullanici-api-raporu.md). Compile başarılı. Test çalıştırılmadı.

## PDD-051-C — Kullanıcı özetleri

[Prompt](../prompts/051-C-kullanici-ozetleri.md) → KullaniciYonetimiSayfasi.jsx → KullaniciYonetimiServisi.js → KullaniciYonetimiController → KullaniciYonetimiServisi → KullaniciYonetimiRepository → [Rapor](../reports/051-C-kullanici-ozetleri-raporu.md). Frontend build başarılı.

## PDD-051-D — Kullanıcı listesi ve dışa aktarma

[Prompt](../prompts/051-D-kullanici-listesi.md) → KullaniciYonetimiSayfasi.jsx → DisaAktar → GET /filtre-secenekleri ve /disa-aktar → ArizaAktarimi.tablo → [Rapor](../reports/051-D-kullanici-listesi-raporu.md). PDD-051 PARTIAL.

## PDD-051-E — Hesap durumu ve denetim geçmişi

[Prompt](../prompts/051-E-hesap-durumu.md) → KullaniciYonetimiSayfasi.jsx → SatirIslemleri → KullaniciYonetimiServisi.hesapDegistir → KullaniciYonetimiRepository.kilitle → hesap_hareketleri → [Rapor](../reports/051-E-hesap-durumu-raporu.md). PDD-051 PARTIAL.

## PDD-052 — Raporlar menüsünün kaldırılması

[Prompt](../prompts/052-raporlar-menusu.md) → sirketAdminMenusu.js ve DashboardSayfasi.jsx → [Rapor](../reports/052-raporlar-menusu-raporu.md). PDD-052 CLOSED · PDD-051 PARTIAL.

## PDD-054

[En az 30 entegrasyon senaryosu ve izole Flyway doğrulaması](../prompts/054-entegrasyon.md) → [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-054) → Jenkins Backend Integration Test → [Yerel sonuçlar](../reports/054-entegrasyon.md).

## PDD-055 · CLOSED

[A–F kayıtları](../prompts/README.md) → kullanıcı oluşturma, yetkilendirme, belgeler ve ilk giriş → [test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-055) → [Chrome, Flyway ve JUnit sonuçları](../reports/055-F-dogrulama.md).

## PDD-056 · CLOSED

[A–G kayıtları](../prompts/README.md) → kullanıcı detayı, işlemler ve şirket kapsamı → [test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-056) → [Chrome, Flyway ve JUnit sonuçları](../reports/056-G-kullanici-detay.md).

## PDD-058 ve PDD-059 · OPEN

Platform özeti ve şirket yönetimi → [PDD-059-F test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-059-f) → [API doğrulaması ve açık görsel kontrol](../reports/059-F-sirket-yonetimi.md).

[PDD-060-E/F/G testleri](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-060-efg) · [Şirket kaydı](../reports/060-F-yeni-sirket.md) · [Açık Stitch kontrolü](../reports/060-G-yeni-sirket.md)

Şirket Detayı A–G · [PDD-061-H test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-061-h) · [Doğrulama](../reports/061-H-sirket-detayi-dogrulama.md)

Abonelik ve Paket Yönetimi A–G · [PDD-062-H test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-062-h) · [Doğrulama](../reports/062-H-abonelik-dogrulama.md) · Manuel tarayıcı ve Stitch kontrolü kullanıcıda.

Sistem İzleme A–G · [PDD-064-H test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-064-h) · [Doğrulama](../reports/064-H-sistem-izleme-dogrulama.md) · PARTIAL

Sistem Ayarları A–G · [PDD-065-H test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-065-h) · [Doğrulama](../reports/065-H-sistem-ayarlari-dogrulama.md) · PARTIAL

Bakım planlama, görev çakışması, bakım tamamlama, arıza ve müdahale sonuçları · [PDD-057-C2 senaryoları 21–30](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-057-c2) · [Çalıştırma raporu](../reports/057-C2-selenium.md)

Denetim planı, açık kritik bulgu, sonuç filtresi, kullanıcı yetkileri, kota ve yönetici koruması · [PDD-057-C3 senaryoları 31–40](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-057-c3) · [Kapsam sınırları](../reports/057-C3-selenium.md)

Super Admin genel bakış, şirket, paket, kota, fatura, ödeme, parola politikası ve merkezi işlem geçmişi · [PDD-057-C4 senaryoları 41–50](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-057-c4) · [Doğrulama](../reports/057-C4-selenium.md)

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

## PDD-075-F1

[Ön kontrol](../prompts/075-F1-on-kontrol.md) → SYSTEM Docker erişimi, credential, Compose, canlı doğrulayıcı ve #66 kapsam referansı → [PASS/BLOCKED kanıtları](../reports/075-F1-on-kontrol.md).

## PDD-075-E

Jenkins Gate → ZIP ve SHA → [Compose denetleyicisi](../../ai-agent/local_deploy.py) → DB, frontend, API ve rollback → deployment.json ve Dashboard. [Çevrimdışı testler](../../ai-agent/test_local_deploy.py) · [Rapor](../reports/075-E-deploy.md)

## PDD-075-D3

NFR-03 → DosyaBicimi.temizAd → [Java](../../ai-agent/review/PDD-075-D3/review/ReviewTest.java) ve [onarım](../../ai-agent/review/PDD-075-D3/repairs/ReviewTest.java) → [iki mutasyon kanıtı](../reports/075-D3-groq.md). Gate BLOCKED.

## PDD-078-C2/D

DR-01 · Rol varlığı alt davranışı → [ReviewTest.mockitoBoundary](../../backend/src/test/java/com/liftsafe/service/ReviewTest.java) → [hedefli sonuç](../reports/078-C2-D-panel.md).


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
