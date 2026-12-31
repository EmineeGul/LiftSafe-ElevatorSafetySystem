# LiftSafe geliştirme dizini

[376 gereksinimin izlenebilirliği](traceability.md) · [Kronolojik arşiv](history/README.md) · [Rol ve ekranlar](screens/README.md) · [PDD-082 raporu](../docs/reports/082-pdd-hiyerarsisi.md)

Her modülde kapsamdan gereksinimlere, yetkiye, iş kurallarına, kaynaklara ve testlere geçebilirsiniz. Ortak testler birden fazla alanı kapsayabilir. Eşleme eksikliği tek başına ürün kusuru göstermez.

## İş modülleri

| Modül | Gereksinim | Test ve sonuç |
|---|---|---|
| [Kimlik ve oturum](modules/kimlik/base.md) | [FR-01, NFR-01, BR-01](modules/kimlik/requirements.md) | [32 kayıt](traceability.md#kimlik) |
| [Şirket paneli](modules/panel/base.md) | [FR-02](modules/panel/requirements.md) | [1 kayıt](traceability.md#panel) |
| [Asansör ve arşiv](modules/asansor/base.md) | [FR-03–06, FR-11–14, BR-02–06, DR-02–04](modules/asansor/requirements.md) | [118 kayıt](traceability.md#asansor) |
| [Bakım](modules/bakim/base.md) | [FR-07, FR-15–18, BR-07–08, DR-05–06](modules/bakim/requirements.md) | [60 kayıt](traceability.md#bakim) |
| [Arıza ve müdahale](modules/ariza/base.md) | [FR-08, AR-01–04](modules/ariza/requirements.md) | [28 kayıt](traceability.md#ariza) |
| [Güvenlik denetimleri](modules/denetim/base.md) | [FR-09–10](modules/denetim/requirements.md) | [10 kayıt](traceability.md#denetim) |
| [Profil ve tercihler](modules/profil/base.md) | [Profil, güvenlik ve açılış tercihleri](modules/profil/requirements.md) | [1 kayıt](traceability.md#profil) |
| [Şirket kullanıcıları](modules/kullanici/base.md) | [Liste, yeni hesap, detay ve durum değişimi](modules/kullanici/requirements.md) | [28 kayıt](traceability.md#kullanici) |
| [Platform genel bakışı](modules/platform/base.md) | [V-Platform yönetimi](modules/platform/requirements.md) | [2 kayıt](traceability.md#platform) |
| [Şirket yönetimi](modules/sirket/base.md) | [Şirket oluşturma, detay, durum ve güvenlik](modules/sirket/requirements.md) | [23 kayıt](traceability.md#sirket) |
| [Abonelik ve paket](modules/abonelik/base.md) | [Paket kapasitesi ve abonelik takibi](modules/abonelik/requirements.md) | [12 kayıt](traceability.md#abonelik) |
| [Finans](modules/finans/base.md) | [Alacak, tahsilat, iade ve rapor](modules/finans/requirements.md) | [13 kayıt](traceability.md#finans) |
| [Sistem izleme](modules/izleme/base.md) | [Metrikler, veritabanı, CI ve operasyonlar](modules/izleme/requirements.md) | [9 kayıt](traceability.md#izleme) |
| [Sistem ayarları ve duyurular](modules/ayarlar/base.md) | [Platform politikaları, dosya ve bakım ayarları](modules/ayarlar/requirements.md) | [10 kayıt](traceability.md#ayarlar) |
| [Merkezi işlem geçmişi](modules/gecmis/base.md) | [Denetim kaynakları, bütünlük ve rapor](modules/gecmis/requirements.md) | [8 kayıt](traceability.md#gecmis) |
| [Platform kullanıcıları](modules/platform-kullanici/base.md) | [Merkezi hesap arama, kayıt, detay ve düzenleme](modules/platform-kullanici/requirements.md) | [12 kayıt](traceability.md#platform-kullanici) |

[Ortak kontroller](traceability.md#ortak) · 9 kayıt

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

Genel durum PARTIAL · 376 kayıtta 280 doğrulanmış, 50 kısmi, 46 eksik. Modül kabulü için satır kanıtını kontrol edin.
