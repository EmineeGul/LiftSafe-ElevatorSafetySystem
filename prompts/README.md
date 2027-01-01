# LiftSafe geliştirme dizini

[PDD-090-C/D · Entegrasyon ve Selenium](../docs/prompts/090-CD-testler.md)

[PDD-090-B2 · YDG birim test seçimi](../docs/prompts/090-B2-unit.md)

[PDD-090-B · Birim testleri](../docs/prompts/090-B-unit.md)

[PDD-090-A · YDG test analizi](../docs/prompts/090-A-test-analizi.md)

[PDD-084 raporu](../docs/reports/084-denetim.md) · [373 gereksinimin izlenebilirliği](traceability.md) · [Kronolojik arşiv](history/README.md) · [Rol ve ekranlar](screens/README.md) · [PDD-082 raporu](../docs/reports/082-pdd-hiyerarsisi.md)

Her modülde kapsamdan gereksinimlere, yetkiye, iş kurallarına, kaynaklara ve testlere geçebilirsiniz. Ortak testler birden fazla alanı kapsayabilir. Eşleme eksikliği tek başına ürün kusuru göstermez.

## İş modülleri

| Modül | Gereksinim | Test ve sonuç |
|---|---|---|
| [Kimlik ve oturum](modules/kimlik/base.md) · [Yetki](modules/kimlik/authz.md) | [FR-01, NFR-01, BR-01](modules/kimlik/requirements.md) | [32 kayıt](traceability.md#kimlik) |
| [Şirket paneli](modules/panel/base.md) · [Yetki](modules/panel/authz.md) | [FR-02](modules/panel/requirements.md) | [1 kayıt](traceability.md#panel) |
| [Asansör ve arşiv](modules/asansor/base.md) · [Yetki](modules/asansor/authz.md) | [FR-03–06, FR-11–14, BR-02–06, DR-02–04](modules/asansor/requirements.md) | [118 kayıt](traceability.md#asansor) |
| [Bakım](modules/bakim/base.md) · [Yetki](modules/bakim/authz.md) | [FR-07, FR-15–18, BR-07–08, DR-05–06](modules/bakim/requirements.md) | [60 kayıt](traceability.md#bakim) |
| [Arıza ve müdahale](modules/ariza/base.md) · [Yetki](modules/ariza/authz.md) | [FR-08, AR-01–04](modules/ariza/requirements.md) | [28 kayıt](traceability.md#ariza) |
| [Güvenlik denetimleri](modules/denetim/base.md) · [Yetki](modules/denetim/authz.md) | [FR-09–10](modules/denetim/requirements.md) | [10 kayıt](traceability.md#denetim) |
| [Profil ve tercihler](modules/profil/base.md) · [Yetki](modules/profil/authz.md) | [Profil, güvenlik ve açılış tercihleri](modules/profil/requirements.md) | [1 kayıt](traceability.md#profil) |
| [Şirket kullanıcıları](modules/kullanici/base.md) · [Yetki](modules/kullanici/authz.md) | [Liste, yeni hesap, detay ve durum değişimi](modules/kullanici/requirements.md) | [28 kayıt](traceability.md#kullanici) |
| [Platform genel bakışı](modules/platform/base.md) · [Yetki](modules/platform/authz.md) | [V-Platform yönetimi](modules/platform/requirements.md) | [2 kayıt](traceability.md#platform) |
| [Şirket yönetimi](modules/sirket/base.md) · [Yetki](modules/sirket/authz.md) | [Şirket oluşturma, detay, durum ve güvenlik](modules/sirket/requirements.md) | [23 kayıt](traceability.md#sirket) |
| [Abonelik ve paket](modules/abonelik/base.md) · [Yetki](modules/abonelik/authz.md) | [Paket kapasitesi ve abonelik takibi](modules/abonelik/requirements.md) | [12 kayıt](traceability.md#abonelik) |
| [Finans](modules/finans/base.md) · [Yetki](modules/finans/authz.md) | [Alacak, tahsilat, iade ve rapor](modules/finans/requirements.md) | [13 kayıt](traceability.md#finans) |
| [Sistem izleme](modules/izleme/base.md) · [Yetki](modules/izleme/authz.md) | [Metrikler, veritabanı, CI ve operasyonlar](modules/izleme/requirements.md) | [9 kayıt](traceability.md#izleme) |
| [Sistem ayarları ve duyurular](modules/ayarlar/base.md) · [Yetki](modules/ayarlar/authz.md) | [Platform politikaları, dosya ve bakım ayarları](modules/ayarlar/requirements.md) | [10 kayıt](traceability.md#ayarlar) |
| [Merkezi işlem geçmişi](modules/gecmis/base.md) · [Yetki](modules/gecmis/authz.md) | [Denetim kaynakları, bütünlük ve rapor](modules/gecmis/requirements.md) | [8 kayıt](traceability.md#gecmis) |
| [Platform kullanıcıları](modules/platform-kullanici/base.md) · [Yetki](modules/platform-kullanici/authz.md) | [Merkezi hesap arama, kayıt, detay ve düzenleme](modules/platform-kullanici/requirements.md) | [12 kayıt](traceability.md#platform-kullanici) |

[Ortak kontroller](traceability.md#ortak) · 9 kayıt

## Ekranlar

[Rol, modül ve yerleşim içindeki görünümler](screens/README.md) · [PDD-083 denetimi](../docs/reports/083-final-denetim.md)

Çok aşamalı geliştirmelerde ilk ekran promptu gösterilir. Başlangıç ve oturum doğrulama için bağlantılar ilgili proje ve entegrasyon isteklerine gider. Bu iki bileşene özel ayrı bir prompt doğrulanamadı.

| Sayfa | Özgün kayıt |
|---|---|
| [AbonelikYonetimi](../frontend/src/pages/AbonelikYonetimi.jsx) | [PDD-062-A](../docs/prompts/062-A-abonelik-paket-yonetimi.md) |
| [ArizaDetaySayfasi](../frontend/src/pages/ArizaDetaySayfasi.jsx) | [PDD-043-A](../docs/prompts/043-A-ariza-detay-ekran-iskeleti.md) |
| [ArizaDuzenlemeSayfasi](../frontend/src/pages/ArizaDuzenlemeSayfasi.jsx) | [PDD-045-AB](../docs/prompts/045-AB-ariza-bilgilerini-duzenleme.md) |
| [ArizaMudahaleSayfasi](../frontend/src/pages/ArizaMudahaleSayfasi.jsx) | [PDD-044-A](../docs/prompts/044-A-ariza-mudahale.md) |
| [ArizaYonetimiSayfasi](../frontend/src/pages/ArizaYonetimiSayfasi.jsx) | [PDD-039-A](../docs/prompts/039-A-ariza-yonetimi-ekran-iskeleti.md) |
| [AsansorDetaySayfasi](../frontend/src/pages/AsansorDetaySayfasi.jsx) | [PDD-018](../docs/prompts/018-asansor-detay-modulu.md) |
| [AsansorDuzenlemeSayfasi](../frontend/src/pages/AsansorDuzenlemeSayfasi.jsx) | [PDD-020](../docs/prompts/020-asansor-bilgilerini-duzenleme-modulu.md) |
| [AsansorYonetimiSayfasi](../frontend/src/pages/AsansorYonetimiSayfasi.jsx) | [PDD-012](../docs/prompts/012-asansor-yonetimi-listeleme-ekrani.md) |
| [AyarlarSayfasi](../frontend/src/pages/AyarlarSayfasi.jsx) | [PDD-049-A](../docs/prompts/049-A-ayarlar.md) |
| [BakimDetaySayfasi](../frontend/src/pages/BakimDetaySayfasi.jsx) | [PDD-033-A](../docs/prompts/033-A-bakim-detay-ekran-iskeleti.md) |
| [BakimDuzenlemeSayfasi](../frontend/src/pages/BakimDuzenlemeSayfasi.jsx) | [PDD-037-A](../docs/prompts/037-A-bakim-duzenleme-ekran-iskeleti.md) |
| [BakimGerceklestirmeSayfasi](../frontend/src/pages/BakimGerceklestirmeSayfasi.jsx) | [PDD-035-A](../docs/prompts/035-A-bakim-gerceklestirme-ekran-iskeleti.md) |
| [BakimYonetimiSayfasi](../frontend/src/pages/BakimYonetimiSayfasi.jsx) | [PDD-029](../docs/prompts/029-bakim-yonetimi-ve-listeleme-modulu.md) |
| [BaslangicSayfasi](../frontend/src/pages/BaslangicSayfasi.jsx) | [PDD-001](../docs/prompts/001-proje-baslangici-ve-katmanli-mimari.md) · proje iskeleti |
| [DashboardSayfasi](../frontend/src/pages/DashboardSayfasi.jsx) | [PDD-011](../docs/prompts/011-sirket-admin-dashboard.md) |
| [DenetimListesi](../frontend/src/pages/DenetimListesi.jsx) | [PDD-046-A](../docs/prompts/046-A-denetim-listesi.md) |
| [GirisSayfasi](../frontend/src/pages/GirisSayfasi.jsx) | [PDD-006](../docs/prompts/006-giris-ekrani-frontend.md) |
| [IslemGecmisi](../frontend/src/pages/IslemGecmisi.jsx) | [PDD-066-A](../docs/prompts/066-A-islem-gecmisi.md) |
| [KullaniciDetaySayfasi](../frontend/src/pages/KullaniciDetaySayfasi.jsx) | [PDD-056-A](../docs/prompts/056-A-kullanici-detay.md) |
| [KullaniciYonetimiSayfasi](../frontend/src/pages/KullaniciYonetimiSayfasi.jsx) | [PDD-051-A](../docs/prompts/051-A-kullanici-yonetimi.md) |
| [OturumDogrulamaSayfasi](../frontend/src/pages/OturumDogrulamaSayfasi.jsx) | [PDD-009](../docs/prompts/009-test-kullanicisi-ve-giris-entegrasyonu.md) · oturum entegrasyonu |
| [PlatformGenelBakis](../frontend/src/pages/PlatformGenelBakis.jsx) | [PDD-058-A](../docs/prompts/058-A-platform-genel-bakis.md) |
| [PlatformKullanicilari](../frontend/src/pages/PlatformKullanicilari.jsx) | [PDD-068-A](../docs/prompts/068-A-super-admin-kullanicilar.md) |
| [SirketDetayi](../frontend/src/pages/SirketDetayi.jsx) | [PDD-061-A](../docs/prompts/061-A-sirket-detayi.md) |
| [SirketYonetimi](../frontend/src/pages/SirketYonetimi.jsx) | [PDD-059-A](../docs/prompts/059-A-sirket-yonetimi.md) |
| [YeniArizaSayfasi](../frontend/src/pages/YeniArizaSayfasi.jsx) | [PDD-041-A](../docs/prompts/041-A-yeni-ariza-kaydi-sayfa-iskeleti.md) |
| [YeniAsansorEkleSayfasi](../frontend/src/pages/YeniAsansorEkleSayfasi.jsx) | [PDD-014](../docs/prompts/014-yeni-asansor-ekleme-ekrani.md) |
| [YeniBakimPlanlamaSayfasi](../frontend/src/pages/YeniBakimPlanlamaSayfasi.jsx) | [PDD-031](../docs/prompts/031-yeni-bakim-planlama-modulu.md) |
| [YeniDenetimPlanlamaSayfasi](../frontend/src/pages/YeniDenetimPlanlamaSayfasi.jsx) | [PDD-047-A](../docs/prompts/047-A-denetim-planlama.md) |
| [YeniKullaniciSayfasi](../frontend/src/pages/YeniKullaniciSayfasi.jsx) | [PDD-055-A](../docs/prompts/055-A-yeni-kullanici.md) |
| [YeniSirket](../frontend/src/pages/YeniSirket.jsx) | [PDD-060-A](../docs/prompts/060-A-yeni-sirket.md) |

## Güvenlik

[Kimlik doğrulama](security/authentication.md) · [Yetkilendirme](security/authorization.md) · [Şirket izolasyonu](security/tenant-isolation.md) · [Dosya güvenliği](security/data-security.md)

## Kurallar

[İş kuralları](rules/business.md) · [Doğrulama](rules/validation.md) · [Yetki kuralları](rules/authorization.md) · [Kodlama](rules/coding.md)

## Test

[Birim testleri](testing/unit.md) · [Entegrasyon](testing/integration.md) · [Selenium](testing/selenium.md) · [JaCoCo](testing/jacoco.md)

## AI Agent

[Test üretimi](ai-agent/test-generation.md) · [Mutasyon](ai-agent/mutation.md) · [Hata analizi](ai-agent/failure-analysis.md) · [SQLite hafızası](ai-agent/sqlite-memory.md) · [Ajan paneli](ai-agent/panel.md)

## DevOps

[Jenkins](devops/jenkins.md) · [Docker](devops/docker.md) · [Quality Gate](devops/quality-gate.md) · [Dağıtım](devops/deploy.md) · [Geri dönüş](devops/rollback.md)

[Spring Boot](../backend/src/main/java/com/liftsafe) · [React](../frontend/src)

[Dizin](README.md) · [PDD-081](history/README.md#pdd-081) · [Gereksinim ve test eşlemeleri](traceability.md) · [#76 test raporu](../docs/reports/081-B-final.md) · [#75 kanıtları](../docs/reports/081-B-matris.md)

[PDD-085](../docs/reports/085-p0-denetimi.md) · PARTIAL · 325 doğrulanmış, 42 kısmi, 6 eksik. 3 tablo başlığı hariç.

[PDD-088-A · Jenkins #79](history/README.md#pdd-088-a) · Gate PASS · Deploy BLOCKED

[PDD-088-B · #76–80 süreleri ve Docker](history/README.md#pdd-088-b) · #80 PASS · 22/22

[PDD-088-C · FAST ve FULL](history/README.md#pdd-088-c) · 18/50 Selenium · İzole paralel gruplar

[PDD-088-D · #82 FULL SUCCESS](../docs/reports/088-D-jenkins.md) · 738 PASS · 306,361 sn


[PDD-089-A/B · Test PR’ları](ai-agent/pull-requests.md)
