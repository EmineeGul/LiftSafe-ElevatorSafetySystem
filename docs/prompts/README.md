# PDD indeksi

Her prompta kronolojik sırayla benzersiz bir numara verin ve özgün metni özetlemeden, kısaltmadan veya yeniden yazmadan ayrı bir Markdown dosyasında saklayın. Örnek eşleştirme `PDD-001` → `001-proje-baslangici.md`. Revizyonları ayrı dosyalarda tutun.

Yalnızca doğrulanmış bilgileri girin. İlgili tüm [raporları](../reports/README.md) aynı satırda bağlantı olarak listeleyin.

| PDD numarası | Başlık | Tarih | İlgili modül | Prompt dosyası | İlgili rapor | Durum |
| --- | --- | --- | --- | --- | --- | --- |
| PDD-096-A | Final teslim doğrulaması | 2027-01-02 | CI/CD | [Prompt](096-A-final.md) | [Rapor](../reports/096-A-final.md) | Jenkins #96 ve canlı sürüm |
| PDD-095-J | Temiz ortam Python testleri | 2027-01-02 | CI/CD | [Prompt](095-J-ci.md) | [Rapor](../reports/095-J-ci.md) | Rapor dizini olmadan 82/82 |
| PDD-095-I | Jenkins #95 deploy | 2027-01-02 | CI/CD | [Prompt](095-I-ci.md) | [Rapor](../reports/095-I-ci.md) | 2 Groovy ve 18 Python testi geçti · canlı deploy bekliyor |
| PDD-095-H | Public depo PR kontrolü | 2027-01-02 | CI/CD | [Prompt](095-H-ci.md) | [Rapor](../reports/095-H-ci.md) | Yerel kontrol geçti · hosted koşu bekliyor |
| PDD-095-G | Hosted runner değerlendirmesi | 2027-01-02 | CI/CD | [Prompt](095-G-ci.md) | [Rapor](../reports/095-G-ci.md) | 82 Python geçti · hosted FULL doğrulanmadı |
| PDD-095-F | Zorunlu PR ve CI/CD | 2027-01-02 | CI/CD | [Prompt](095-F-ci.md) | [Rapor](../reports/095-F-ci.md) | Yerel kontroller geçti · canlı PR kapalı |
| PDD-095-E | Inbound ajan sırrı | 2027-01-02 | CI/CD | [Prompt](095-E-ci.md) | [Rapor](../reports/095-E-ci.md) | PR kapalı · ajan iptali yönetici doğrulaması bekliyor |
| PDD-095-D | İzole PR ajanı ve webhook | 2027-01-02 | CI/CD | [Prompt](095-D-ci.md) | [Rehber](../reports/095-D-ci.md) | PR işi devre dışı · ajan bekleniyor |
| PDD-095-C | Jenkins yönetim betiği | 2027-01-02 | CI/CD | [Prompt](095-C-ci.md) | [Rapor](../reports/095-C-ci.md) | Derlendi · yönetici oturumu bekleniyor |
| PDD-095-B | PR işi ve SHA kontrolü | 2027-01-02 | CI/CD | [Prompt](095-B-ci.md) | [Rapor](../reports/095-B-ci.md) | Yerel XML ve sözleşme testleri geçti · canlı kurulum bekliyor |
| PDD-095-A1 | Jenkins tetikleme ve #94 | 2027-01-02 | CI/CD | [Prompt](095-A1-ci.md) | [Rapor](../reports/095-A1-ci.md) | Yerel kontrol geçti · canlı PR kurulumu bekliyor |
| PDD-095-A | Korumalı main ve PR FULL | 2027-01-02 | CI/CD | [Prompt](095-A-ci.md) | [Rapor](../reports/095-A-ci.md) | Yerel doğrulama geçti · canlı kurulum bekliyor |
| PDD-094-B | Onaylı DosyaBicimi testi | 2027-01-02 | AI Agent | [Prompt](094-B-agent.md) | [Rapor](../reports/094-B-agent.md) | Surefire 2/2 · +1 satır ve dal · SYSTEM erişimi sınırlı |
| PDD-094-A | AI Agent kapsam ve final doğrulaması | 2027-01-02 | AI Agent | [Prompt](094-A-agent.md) | [Rapor](../reports/094-A-agent.md) | #92 SUCCESS · Docker geçti · Kalıcı ekleme onay bekliyor |
| PDD-093-D | Selenium ekran ve işlem kapsamı | 2027-01-02 | E2E | [Prompt](093-D-selenium.md) | [Rapor](../reports/093-D-selenium.md) | FULL 50/50 · FAST 19/19 |
| PDD-093-C | Docker ve kalite | 2027-01-02 | CI | [Prompt](093-BC-integration-docker.md) | [Rapor](../reports/093-C-docker.md) | Engine ve Compose erişimi, SYSTEM izinleri |
| PDD-093-B | Entegrasyon | 2027-01-02 | PostgreSQL | [Prompt](093-BC-integration-docker.md) | [Rapor](../reports/093-B-integration.md) | 103/103 |
| PDD-093-A | Birim testleri | 2027-01-02 | JUnit ve Mockito | [Prompt](093-A-unit.md) | [Rapor](../reports/093-A-unit.md) | 310/310 |
| PDD-092-E | JaCoCo ve Groq | 2027-01-02 | AI Agent | [Prompt](092-DE-selenium-agent.md) | [Rapor](../reports/092-E-agent.md) | Onaylı test · 130/130 |
| PDD-092-D | Selenium sayfa kapsamı | 2027-01-02 | E2E | [Prompt](092-DE-selenium-agent.md) | [Rapor](../reports/092-D-selenium.md) | FULL 34 · FAST 19 |
| PDD-092-C | Paketleme sırası | 2027-01-02 | CI | [Prompt](092-BC-teslim.md) | [Rapor](../reports/092-C-paketleme.md) | Statik kontrol geçti |
| PDD-092-B | Uygunluk kararı | 2027-01-02 | FR-10 | [Prompt](092-BC-teslim.md) | [Rapor](../reports/092-B-uygunluk.md) | 129/129 birim testi |
| PDD-092-A | Teslim analizi | 2027-01-02 | Analiz | [Prompt](092-A-analiz.md) | [Rapor](../reports/092-A-analiz.md) | B/C öncesi inceleme ve #88 kanıtları |
| PDD-091 | Jenkins final stabilizasyonu | 2027-01-02 | CI/CD | [Prompt](091-jenkins.md) | [Rapor](../reports/091-jenkins.md) | Python 82/82 · #83 sağlıklı · yeni FULL çalıştırılmadı |
| PDD-091-A | Veritabanı sadeleştirme | 2027-01-02 | PostgreSQL | [Prompt](091-A-veritabani.md) | [Rapor](../reports/091-A-veritabani.md) | Yerel 59/59 · Docker BLOCKED |
| PDD-090-F3 | Jenkins #86 | 2027-01-01 | CI/CD | [Prompt](090-F3-jenkins.md) | [Rapor](../reports/090-F3-jenkins.md) | Python 81 PASS · Java 215 XML PASS · FULL Gate BLOCKED |
| PDD-090-F1 | Yerel Quality Dashboard | 2027-01-01 | JaCoCo | [Prompt](090-F1-dashboard.md) | [Rapor](../reports/090-F1-dashboard.md) | Chrome 215/215 · eşikler korunuyor |
| PDD-090-D | YDG Selenium | 2027-01-01 | Selenium | [Ortak prompt](090-CD-testler.md) | [Rapor](../reports/090-D-selenium.md) | FULL 30/30 · FAST 18/18 geçti |
| PDD-090-C | YDG Entegrasyon | 2027-01-01 | Entegrasyon | [Ortak prompt](090-CD-testler.md) | [Rapor](../reports/090-C-integration.md) | 60/60 geçti · betik eşiği 118 |
| PDD-090-B2 | YDG birim test seçimi | 2027-01-01 | Unit | [Prompt](090-B2-unit.md) | [Rapor](../reports/090-B2-unit.md) | 125/125 geçti · kapsam azaldı |
| PDD-090-B | Birim testlerini sadeleştirme | 2027-01-01 | Unit | [Prompt](090-B-unit.md) | [Rapor](../reports/090-B-unit.md) | 451/451 geçti · CI eşikleri değişmedi |
| PDD-090-A | YDG test analizi | 2027-01-01 | Testler | [Prompt](090-A-test-analizi.md) | [Rapor](../reports/090-A-test-analizi.md) | Statik inceleme |
| PDD-089-A | Eksik test PR | 2027-01-01 | AI Agent | [Prompt](089-AB-pr.md) | [Rapor](../reports/089-AB-pr.md) | Yerel doğrulama · canlı yayın kapalı |
| PDD-089-B | Test onarım PR | 2027-01-01 | AI Agent | [Prompt](089-AB-pr.md) | [Rapor](../reports/089-AB-pr.md) | Yerel doğrulama · canlı yayın kapalı |
| PDD-088-D | #82 arşiv denetimi | 2027-01-01 | CI | [Prompt](088-D-jenkins.md) | [Rapor](../reports/088-D-jenkins.md) | FULL PASS · SQLite BLOCKED · Mutasyon SKIPPED |
| PDD-088-C | FAST ve FULL | 2027-01-01 | CI | [Prompt](088-C-jenkins.md) | [Rapor](../reports/088-C-jenkins.md) | FULL #82 doğrulandı · FAST yerel |
| PDD-088-B | Jenkins süreleri | 2027-01-01 | DevOps | [Prompt](088-B-jenkins.md) | [Rapor](../reports/088-B-jenkins.md) | #80 PASS · 22/22 |
| PDD-088-A | Jenkins #79 | 2027-01-01 | DevOps | [Prompt](088-A-jenkins.md) | [Rapor](../reports/088-A-jenkins.md) | Test PASS · Deploy BLOCKED |
| PDD-001 | Proje Başlangıcı ve Katmanlı Mimari | 12.12.2026 | Proje altyapısı | [Prompt](001-proje-baslangici-ve-katmanli-mimari.md) | [Rapor](../reports/PDD-001-rapor-01.md) | Geçmiş geliştirme |
| PDD-002 | PostgreSQL ve Flyway Altyapısı | 12.12.2026 | Veritabanı | [Prompt](002-postgresql-ve-flyway-altyapisi.md) | [Rapor](../reports/PDD-002-rapor-01.md) | Geçmiş geliştirme |
| PDD-003 | Entity Katmanının Oluşturulması | 12.12.2026 | Entity | [Prompt](003-entity-katmani.md) | [Rapor](../reports/PDD-003-rapor-01.md) | Geçmiş geliştirme |
| PDD-004 | Repository Katmanının Oluşturulması | 12.12.2026 | Repository | [Prompt](004-repository-katmani.md) | [Rapor](../reports/PDD-004-rapor-01.md) | Geçmiş geliştirme |
| PDD-005 | Service Katmanının Oluşturulması | 12.12.2026 | Service | [Prompt](005-service-katmani.md) | [Rapor](../reports/PDD-005-rapor-01.md) | Geçmiş geliştirme |
| PDD-006 | Giriş Ekranı Frontend Geliştirmesi | Belirtilmemiş | Giriş ekranı | [Prompt](006-giris-ekrani-frontend.md) | [Rapor](../reports/PDD-006-rapor-01.md) | Geçmiş geliştirme |
| PDD-007 | Backend ve Frontend Port Yapılandırması | Belirtilmemiş | Port yapılandırması | [Prompt](007-port-yapilandirmasi.md) | [Rapor](../reports/PDD-007-rapor-01.md) | Geçmiş geliştirme |
| PDD-008 | Spring Security ve JWT Kimlik Doğrulama | Belirtilmemiş | Kimlik doğrulama | [Prompt](008-spring-security-jwt-kimlik-dogrulama.md) | [Rapor](../reports/PDD-008-rapor-01.md) | Geçmiş geliştirme |
| PDD-009 | Test Şirketi, Kullanıcı ve Giriş Entegrasyonu | Belirtilmemiş | Giriş entegrasyonu | [Prompt](009-test-kullanicisi-ve-giris-entegrasyonu.md) | [Rapor](../reports/PDD-009-rapor-01.md) | Geçmiş geliştirme |
| PDD-010 | Jenkins CI/CD Pipeline Altyapısı | Belirtilmemiş | Jenkins | [Prompt](010-jenkins-ci-cd-pipeline.md) | [Rapor](../reports/PDD-010-rapor-01.md) | Geçmiş geliştirme |
| PDD-011 | Şirket Admin Dashboard Geliştirmesi | Belirtilmemiş | Şirket admin | [Prompt](011-sirket-admin-dashboard.md) | [Rapor](../reports/PDD-011-rapor-01.md) | Geçmiş geliştirme |
| PDD-012 | Asansör Yönetimi Listeleme Ekranı | Belirtilmemiş | Asansör yönetimi | [Prompt](012-asansor-yonetimi-listeleme-ekrani.md) | [Rapor](../reports/PDD-012-rapor-01.md) | Geçmiş geliştirme |
| PDD-013 | Kimlik Doğrulama Modülü Unit Testleri | Belirtilmemiş | Kimlik doğrulama | [Prompt](013-kimlik-dogrulama-unit-testleri.md) | [Rapor](../reports/PDD-013-rapor-01.md) | Geçmiş geliştirme |
| PDD-014 | Yeni Asansör Ekleme Ekranı | Belirtilmemiş | Asansör yönetimi | [Prompt](014-yeni-asansor-ekleme-ekrani.md) | [Rapor](../reports/PDD-014-rapor-01.md) | Geçmiş geliştirme |
| PDD-015 | Asansör Yönetimi Backend ve Veritabanı Entegrasyonu | Belirtilmemiş | Asansör yönetimi | [Prompt](015-asansor-backend-veritabani-entegrasyonu.md) | [Rapor](../reports/PDD-015-rapor-01.md) | Geçmiş geliştirme |
| PDD-016 | Asansör Servisi Unit Testleri | Belirtilmemiş | Asansör yönetimi | [Prompt](016-asansor-servisi-unit-testleri.md) | [Rapor](../reports/PDD-016-rapor-01.md) | Geçmiş geliştirme |
| PDD-017 | Jenkins Otomatik Unit Test Entegrasyonu | Belirtilmemiş | Jenkins | [Prompt](017-jenkins-otomatik-unit-test-entegrasyonu.md) | [Rapor](../reports/PDD-017-rapor-01.md) | Geçmiş geliştirme |
| PDD-018 | Asansör Detay Modülü | Belirtilmemiş | Asansör yönetimi | [Prompt](018-asansor-detay-modulu.md) | [Rapor](../reports/PDD-018-rapor-01.md) | Geçmiş geliştirme |
| PDD-019 | AGENTS.md ve Sunucu Süreç Yönetimi | Belirtilmemiş | Sunucu süreç yönetimi | [Prompt](019-agents-ve-sunucu-surec-yonetimi.md) | [Rapor](../reports/PDD-019-rapor-01.md) | Geçmiş geliştirme |
| PDD-020 | Asansör Bilgilerini Düzenleme Modülü | Belirtilmemiş | Asansör yönetimi | [Prompt](020-asansor-bilgilerini-duzenleme-modulu.md) | [Rapor](../reports/PDD-020-rapor-01.md) | Geçmiş geliştirme |
| PDD-021 | Asansör Detay ve Düzenleme Modülleri Unit Testleri | Belirtilmemiş | Asansör yönetimi | [Prompt](021-asansor-detay-ve-duzenleme-unit-testleri.md) | [Rapor](../reports/PDD-021-rapor-01.md) | Geçmiş geliştirme |
| PDD-022 | Geliştirme Raporları ve İzlenebilirlik | Belirtilmemiş | İzlenebilirlik | [Prompt](022-gelistirme-raporlari-ve-izlenebilirlik.md) | [Belgeler](../reports/README.md) | Dokümantasyon tamamlandı |
| PDD-023 | Katmanlı Mimari Dokümantasyonu | Belirtilmemiş | Mimari | [Prompt](023-katmanli-mimari-dokumantasyonu.md) | [Belgeler](../architecture/README.md) | Dokümantasyon tamamlandı |
| PDD-024 | Gereksinimler, Veritabanı ve Modül Dokümantasyonu | Belirtilmemiş | Gereksinimler ve veri | [Prompt](024-gereksinimler-ve-veritabani-dokumantasyonu.md) | [Belgeler](../requirements/README.md) · [Veri](../database/README.md) · [Modüller](../modules/README.md) | Dokümantasyon tamamlandı |
| PDD-025 | Test Dokümantasyonu | Belirtilmemiş | Test | [Prompt](025-test-dokumantasyonu.md) | [Belgeler](../testing/README.md) | Dokümantasyon tamamlandı |
| PDD-026 | Jenkins ve CI/CD Dokümantasyonu | Belirtilmemiş | Jenkins | [Prompt](026-jenkins-ve-ci-cd-dokumantasyonu.md) | [Belgeler](../devops/README.md) | Dokümantasyon tamamlandı |
| PDD-027 | Asansör Arşivleme, Geri Yükleme ve Silme Yönetimi | 2026-12-18 | Asansör | [Prompt](027-asansor-arsivleme-geri-yukleme-ve-silme.md) | [Rapor](../reports/027-asansor-arsivleme-geri-yukleme-ve-silme-raporu.md) | Geliştirme |
| PDD-028 | Asansör Arşiv Yönetimi Unit Testleri | 2026-12-18 | Test | [Prompt](028-asansor-arsiv-yonetimi-unit-testleri.md) | [Rapor](../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md) | Birim testleri |
| PDD-029 | Bakım Yönetimi ve Listeleme | 2026-12-19 | Geliştirme | [Prompt](029-bakim-yonetimi-ve-listeleme-modulu.md) | [Rapor](../reports/029-bakim-yonetimi-ve-listeleme-modulu-raporu.md) | Bakım yönetimi |
| PDD-030 | Bakım Yönetimi ve Listeleme Unit Testleri | 2026-12-19 | Test | [Prompt](030-bakim-yonetimi-ve-listeleme-unit-testleri.md) | [Rapor](../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md) | Birim testleri |
| PDD-031 | Yeni Bakım Planlama | 2026-12-19 | Geliştirme | [Prompt](031-yeni-bakim-planlama-modulu.md) | [Rapor](../reports/031-yeni-bakim-planlama-modulu-raporu.md) | Bakım yönetimi |
| PDD-032 | Yeni Bakım Planlama Unit Testleri | 2026-12-19 | Test | [Prompt](032-yeni-bakim-planlama-unit-testleri.md) | [Rapor](../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md) | Birim testleri |
| PDD-033-A | Bakım Detay Ekranı İskeleti | 2026-12-19 | Geliştirme | [Prompt](033-A-bakim-detay-ekran-iskeleti.md) | [Rapor](../reports/033-A-bakim-detay-ekran-iskeleti-raporu.md) | Bakım yönetimi |
| PDD-033-B/C | Bakım Detay API ve Kimlik Kartı Entegrasyonu | 2026-12-19 | Geliştirme | [Prompt](033-BC-bakim-detay-api-ve-kimlik-karti.md) | [Rapor](../reports/033-BC-bakim-detay-api-ve-kimlik-karti-raporu.md) | Bakım yönetimi |
| PDD-033-D/E | Genel Bakış ve Kontrol Listesi | 2026-12-19 | Geliştirme | [Prompt](033-DE-genel-bakis-ve-kontrol-listesi.md) | [Rapor](../reports/033-DE-genel-bakis-ve-kontrol-listesi-raporu.md) | Bakım yönetimi |
| PDD-033-F/G/H | Teknik Bulgular, Belgeler ve Bakım Raporu | 2026-12-19 | Geliştirme | [Prompt](033-FGH-teknik-bulgular-belgeler-ve-bakim-raporu.md) | [Rapor](../reports/033-FGH-teknik-bulgular-belgeler-ve-bakim-raporu-raporu.md) | Bakım yönetimi |
| PDD-033-I/J/K | Bakım Detay Modülü Kapanışı | 2026-12-19 | Geliştirme | [Prompt](033-IJK-bakim-detay-modulu-kapanisi.md) | [Rapor](../reports/033-IJK-bakim-detay-modulu-kapanisi-raporu.md) | Bakım yönetimi |
| PDD-033 | Bakım Detay Modülü | 2026-12-19 | Genel | [A](033-A-bakim-detay-ekran-iskeleti.md) · [B/C](033-BC-bakim-detay-api-ve-kimlik-karti.md) · [D/E](033-DE-genel-bakis-ve-kontrol-listesi.md) · [F/G/H](033-FGH-teknik-bulgular-belgeler-ve-bakim-raporu.md) · [I/J/K](033-IJK-bakim-detay-modulu-kapanisi.md) | [Genel rapor](../reports/033-bakim-detay-modulu-raporu.md) | Salt okunur kapsam tamamlandı |
| PDD-034 | Bakım Detay Unit Testleri | 2026-12-19 | Test | [Prompt](034-bakim-detay-unit-testleri.md) | [Rapor](../reports/034-bakim-detay-unit-testleri-raporu.md) | Birim testleri |
| PDD-035-A | Bakım Gerçekleştirme Ekranı İskeleti | 2026-12-20 | Geliştirme | [Prompt](035-A-bakim-gerceklestirme-ekran-iskeleti.md) | [Rapor](../reports/035-A-bakim-gerceklestirme-ekran-iskeleti-raporu.md) | PDD-035 kapalı |
| PDD-035-B/C | Veritabanı Altyapısı ve Bakım Başlatma | 2026-12-20 | Geliştirme | [Prompt](035-BC-veritabani-ve-bakim-baslatma.md) | [Rapor](../reports/035-BC-veritabani-ve-bakim-baslatma-raporu.md) | PDD-035 kapalı |
| PDD-035-D | Kontrol Maddesi Değerlendirme API | 2026-12-20 | Geliştirme | [Prompt](035-D-kontrol-degerlendirme-api.md) | [Rapor](../reports/035-D-kontrol-degerlendirme-api-raporu.md) | PDD-035 kapalı |
| PDD-035-E | Hata Kontrolü ve Kontrol Listesi Entegrasyonu | 2026-12-20 | Geliştirme | [Prompt](035-E-kontrol-listesi-entegrasyonu.md) | [Rapor](../reports/035-E-kontrol-listesi-entegrasyonu-raporu.md) | PDD-035 kapalı |
| PDD-035-F | Teknik Bulgu Oluşturma | 2026-12-20 | Geliştirme | [Prompt](035-F-teknik-bulgu-olusturma.md) | [Rapor](../reports/035-F-teknik-bulgu-olusturma-raporu.md) | PDD-035 kapalı |
| PDD-035-G/H | Teknik Kanıtlar ve Taslak Kaydetme | 2026-12-21 | Geliştirme | [Prompt](035-GH-teknik-kanitlar-ve-taslak-kaydetme.md) | [Rapor](../reports/035-GH-teknik-kanitlar-ve-taslak-kaydetme-raporu.md) | PDD-035 kapalı |
| PDD-035-I | Genel Bakım Açıklaması ve Sonuç Hesaplama | 2026-12-21 | Geliştirme | [Prompt](035-I-bakim-aciklamasi-ve-sonuc.md) | [Rapor](../reports/035-I-bakim-aciklamasi-ve-sonuc-raporu.md) | PDD-035 kapalı |
| PDD-035-J/K/L | Bakım Tamamlama ve Modül Kapanışı | 2026-12-21 | Geliştirme | [Prompt](035-JKL-bakim-tamamlama-ve-kapanis.md) | [Rapor](../reports/035-JKL-bakim-tamamlama-ve-kapanis-raporu.md) · [Genel rapor](../reports/035-bakim-gerceklestirme-modulu-raporu.md) | PDD-035 kapalı |
| PDD-036 | Bakım Gerçekleştirme Unit Testleri | 2026-12-21 | Test | [Prompt](036-bakim-gerceklestirme-unit-testleri.md) | [Rapor](../reports/036-bakim-gerceklestirme-unit-testleri-raporu.md) | Kapalı |
| PDD-037-A | Bakım Düzenleme Ekran İskeleti | 2026-12-21 | Geliştirme | [Prompt](037-A-bakim-duzenleme-ekran-iskeleti.md) | [Rapor](../reports/037-A-bakim-duzenleme-ekran-iskeleti-raporu.md) | PDD-037 tamamlandı |
| PDD-037-B/C | Bakım Bilgileri ve Güncelleme API'si | 2026-12-21 | Geliştirme | [Prompt](037-BC-bakim-bilgileri-ve-guncelleme-api.md) | [Rapor](../reports/037-BC-bakim-bilgileri-ve-guncelleme-api-raporu.md) | PDD-037 tamamlandı |
| PDD-037-D | Tarih, Personel ve Çakışma Kontrolleri | 2026-12-22 | Geliştirme | [Prompt](037-D-tarih-personel-ve-cakisma-kontrolleri.md) | [Rapor](../reports/037-D-tarih-personel-ve-cakisma-kontrolleri-raporu.md) | PDD-037 tamamlandı |
| PDD-037-E1 | Bakım Şablonu Migration Düzenlemesi | 2026-12-22 | Veritabanı | [Prompt](037-E1-bakim-sablonu-migration.md) | [Rapor](../reports/037-E1-bakim-sablonu-migration-raporu.md) | PDD-037 tamamlandı |
| PDD-037-E2 | Kontrol Listesi ve Referans Belge Düzenleme | 2026-12-22 | Geliştirme | [Prompt](037-E2-kontrol-listesi-ve-belge-duzenleme.md) | [Rapor](../reports/037-E2-kontrol-listesi-ve-belge-duzenleme-raporu.md) | E kapalı · PDD-037 tamamlandı |
| PDD-037-F/G/H | Bakım Düzenleme Entegrasyonu ve Modül Kapanışı | 2026-12-22 | Geliştirme ve doğrulama | [Prompt](037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis.md) | [Rapor](../reports/037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis-raporu.md) · [Modül](../reports/037-bakim-duzenleme-modulu-raporu.md) | PDD-037 tamamlandı |
| PDD-038 | Bakım Bilgilerini Düzenleme Unit Testleri | 2026-12-22 | Unit Test | [Prompt](038-bakim-duzenleme-unit-testleri.md) | [Rapor](../reports/038-bakim-duzenleme-unit-testleri-raporu.md) | Kapalı |
| PDD-039-A | Arıza Yönetimi Frontend Ekran İskeleti | 2026-12-23 | Frontend | [Prompt](039-A-ariza-yonetimi-ekran-iskeleti.md) | [Rapor](../reports/039-A-ariza-yonetimi-ekran-iskeleti-raporu.md) | Tamamlandı · PDD-039 kapalı |
| PDD-039-B | Arıza Yönetimi Veritabanı Altyapısı | 2026-12-23 | Veritabanı | [Prompt](039-B-ariza-veritabani-altyapisi.md) | [Rapor](../reports/039-B-ariza-veritabani-altyapisi-raporu.md) | Tamamlandı · PDD-039 kapalı |
| PDD-039-C/D | Arıza Listeleme ve İstatistik API'leri | 2026-12-23 | Backend | [Prompt](039-CD-ariza-listeleme-ve-istatistik-api.md) | [Rapor](../reports/039-CD-ariza-listeleme-ve-istatistik-api-raporu.md) | C/D tamamlandı · PDD-039 kapalı |
| PDD-039-E/F | Frontend Entegrasyonu ve Filtreleme | 2026-12-23 | Frontend / Backend | [Prompt](039-EF-ariza-frontend-entegrasyonu-ve-filtreleme.md) | [Rapor](../reports/039-EF-ariza-frontend-entegrasyonu-ve-filtreleme-raporu.md) | E/F tamamlandı · PDD-039 kapalı |
| PDD-039-G/H | Arıza Yönetimi Dışa Aktarma ve Modül Kapanışı | 2026-12-23 | Entegrasyon | [Prompt](039-GH-ariza-disa-aktarma-ve-kapanis.md) | [Aşama](../reports/039-GH-ariza-disa-aktarma-ve-kapanis-raporu.md) · [Genel](../reports/039-ariza-yonetimi-modulu-raporu.md) | Kapalı |
| PDD-040 | Arıza Yönetimi ve Listeleme Unit Testleri | 2026-12-23 | Backend | [Prompt](040-ariza-yonetimi-ve-listeleme-unit-testleri.md) | [Rapor](../reports/040-ariza-yonetimi-ve-listeleme-unit-testleri-raporu.md) | Kapalı |
| PDD-041-A | Yeni Arıza Kaydı Sayfa İskeleti | 2026-12-24 | Frontend | [Prompt](041-A-yeni-ariza-kaydi-sayfa-iskeleti.md) | [Rapor](../reports/041-A-yeni-ariza-kaydi-sayfa-iskeleti-raporu.md) | PDD-041 kapalı |
| PDD-041-C | Sağ Panel ve Kritik Arıza Onay Penceresi | 2026-12-24 | Frontend | [Prompt](041-C-sag-panel-ve-kritik-ariza-onayi.md) | [Rapor](../reports/041-C-sag-panel-ve-kritik-ariza-onayi-raporu.md) | PDD-041 kapalı |
| PDD-041-D | Yeni Arıza Kaydı Veritabanı Altyapısı | 2026-12-24 | Veritabanı | [Prompt](041-D-yeni-ariza-kaydi-veritabani.md) | [Rapor](../reports/041-D-yeni-ariza-kaydi-veritabani-raporu.md) | PDD-041 kapalı |
| PDD-041-E/F | Seçim ve Arıza Oluşturma API’leri | 2026-12-24 | Backend | [Prompt](041-EF-ariza-secim-ve-olusturma-api.md) | [Rapor](../reports/041-EF-ariza-secim-ve-olusturma-api-raporu.md) | PDD-041 kapalı |
| PDD-041-G/H | Belge Yönetimi ve Frontend API Entegrasyonu | 2026-12-24 | Backend ve Frontend | [Prompt](041-GH-ariza-belge-yonetimi-ve-frontend-entegrasyonu.md) | [Rapor](../reports/041-GH-ariza-belge-yonetimi-ve-frontend-entegrasyonu-raporu.md) | PDD-041 kapalı |
| PDD-041-I/J | Arıza Kaydı ve Nihai Kapanış | 2026-12-24 | Backend ve Frontend | [Prompt](041-IJ-ariza-kaydi-ve-kapanis.md) | [I/J](../reports/041-IJ-ariza-kaydi-ve-kapanis-raporu.md) · [Modül](../reports/041-yeni-ariza-kaydi-modulu-raporu.md) | PDD-041 kapalı |
| PDD-041-K | Mockito Hatalarının Düzeltilmesi ve Kapanış | 2026-12-24 | Backend testleri | [Prompt](041-K-regresyon-duzeltmesi.md) | [Rapor](../reports/041-K-regresyon-duzeltmesi-raporu.md) | PDD-041 kapalı |
| PDD-042 | Yeni Arıza Kaydı Unit Testleri | 2026-12-24 | Backend testleri | [Prompt](042-yeni-ariza-kaydi-unit-testleri.md) | [Rapor](../reports/042-yeni-ariza-kaydi-unit-testleri-raporu.md) | Kapalı |
| PDD-043-A | Arıza Detay Sayfası İskeleti | 2026-12-24 | Frontend | [Prompt](043-A-ariza-detay-ekran-iskeleti.md) | [Rapor](../reports/043-A-ariza-detay-ekran-iskeleti-raporu.md) | PDD-043 kapalı |
| PDD-043-B | Arıza Detayı Genel Bakış Entegrasyonu | 2026-12-24 | Arıza Yönetimi | [Prompt](043-B-ariza-detay.md) | [Rapor](../reports/043-B-ariza-detay-raporu.md) | PDD-043 kapalı |
| PDD-043-C | Müdahale Kayıtları | 2026-12-24 | Arıza Yönetimi | [Prompt](043-C-mudahale-kayitlari.md) | [Rapor](../reports/043-C-mudahale-kayitlari-raporu.md) | PDD-043 kapalı |
| PDD-043-D | Teknik Bulgular | 2026-12-24 | Arıza Yönetimi | [Prompt](043-D-teknik-bulgular.md) | [Rapor](../reports/043-D-teknik-bulgular-raporu.md) | PDD-043 kapalı |
| PDD-043-E | Çözüm ve Sonuç | 2026-12-24 | Arıza Yönetimi | [Prompt](043-E-cozum-ve-sonuc.md) | [Rapor](../reports/043-E-cozum-ve-sonuc-raporu.md) | PDD-043 kapalı |
| PDD-043-F/G | Fotoğraflar ve Belgeler, İşlem Geçmişi | 2026-12-24 | Arıza Yönetimi | [Prompt](043-FG-belgeler-ve-islem-gecmisi.md) | [Rapor](../reports/043-FG-belgeler-ve-islem-gecmisi-raporu.md) | PDD-043 kapalı |
| PDD-044-A | Arıza Müdahale ve Çözüm İşlemleri | 2026-12-24 | Frontend | [Prompt](044-A-ariza-mudahale.md) | [Rapor](../reports/044-A-ariza-mudahale-raporu.md) | PDD-044 kapalı |
| PDD-044-B | Arıza Müdahale Backend Altyapısı | 2026-12-24 | Backend | [Prompt](044-B-ariza-mudahale-backend.md) | [Rapor](../reports/044-B-ariza-mudahale-backend-raporu.md) | PDD-044 kapalı |
| PDD-044-C/D | Teknik inceleme, teşhis, müdahale ve bulgu | 2026-12-24 | Arıza Yönetimi | [Prompt](044-CD-teknik-mudahale.md) | [Rapor](../reports/044-CD-teknik-mudahale-raporu.md) | PDD-044 kapalı |
| PDD-044-E/F | Belge yönetimi, kontroller ve çözüm | 2026-12-24 | Arıza Yönetimi | [Prompt](044-EF-belge-kontrol-cozum.md) | [Rapor](../reports/044-EF-belge-kontrol-cozum-raporu.md) | PDD-044 kapalı |
| PDD-044-G/H | Taslak kayıt ve müdahale tamamlama | 2026-12-25 | Arıza Yönetimi | [Prompt](044-GH-taslak-ve-tamamlama.md) | [Rapor](../reports/044-GH-taslak-ve-tamamlama-raporu.md) | PDD-044 kapalı |
| PDD-043-H | Toplu doğrulama ve kapanış | 2026-12-25 | Arıza Yönetimi | [Prompt](043-H-044-I-toplu-dogrulama.md) | [Rapor](../reports/043-H-044-I-toplu-dogrulama-raporu.md) | PASS · Kapalı |
| PDD-044-I | Toplu doğrulama ve kapanış | 2026-12-25 | Arıza Yönetimi | [Prompt](043-H-044-I-toplu-dogrulama.md) | [Rapor](../reports/043-H-044-I-toplu-dogrulama-raporu.md) | PASS · Kapalı |
| PDD-045-A/B | Arıza Bilgilerini Düzenleme | 2026-12-25 | Arıza Yönetimi | [Prompt](045-AB-ariza-bilgilerini-duzenleme.md) | [Rapor](../reports/045-AB-ariza-bilgilerini-duzenleme-raporu.md) | PDD-045 açık |
| PDD-045-C/D | Form, personel, planlama ve belge entegrasyonu | 2026-12-25 | Arıza Yönetimi | [Prompt](045-CD-form-personel-planlama-belge.md) | [Rapor](../reports/045-CD-form-personel-planlama-belge-raporu.md) | PDD-045 açık |
| PDD-045-E/F | Dinamik karşılaştırma ve güncelleme onayı | 2026-12-25 | Arıza Yönetimi | [Prompt](045-EF-degisiklik-ve-guncelleme-onayi.md) | [Rapor](../reports/045-EF-degisiklik-ve-guncelleme-onayi-raporu.md) | PDD-045 açık |
| PDD-045-G | Tasarım 17 kapanış kontrolü | 2026-12-25 | Arıza Yönetimi | [Prompt](045-G-kapanis.md) | [Rapor](../reports/045-G-kapanis-raporu.md) | PARTIAL |
| PDD-046-A | Güvenlik Denetimleri listeleme ekranı | 2026-12-25 | Güvenlik Denetimleri | [Prompt](046-A-denetim-listesi.md) | [Rapor](../reports/046-A-denetim-listesi-raporu.md) | PDD-046 CLOSED |
| PDD-046-B | Backend ve listeleme entegrasyonu | 2026-12-25 | Güvenlik Denetimleri | [Prompt](046-B-denetim-entegrasyonu.md) | [Rapor](../reports/046-B-denetim-entegrasyonu-raporu.md) | PDD-046 CLOSED |
| PDD-046-C | Migration ve canlı entegrasyon doğrulaması | 2026-12-25 | Güvenlik Denetimleri | [Prompt](046-C-canli-dogrulama.md) | [Rapor](../reports/046-C-canli-dogrulama-raporu.md) | PASS · PDD-046 CLOSED |
| PDD-046-D | Güvenlik Denetimleri tablo işlemleri | 2026-12-25 | Güvenlik Denetimleri | [Prompt](046-D-tablo-islemleri.md) | [Rapor](../reports/046-D-tablo-islemleri-raporu.md) | PDD-046 CLOSED |
| PDD-046-E | Nihai doğrulama ve kapanış | 2026-12-25 | Güvenlik Denetimleri | [Prompt](046-E-kapanis.md) | [Rapor](../reports/046-E-kapanis-raporu.md) | PASS · PDD-046 CLOSED |
| PDD-047-A | Yeni Güvenlik Denetimi Planla | 2026-12-25 | Güvenlik Denetimleri | [Prompt](047-A-denetim-planlama.md) | [Rapor](../reports/047-A-denetim-planlama-raporu.md) | PDD-047 PARTIAL |
| PDD-047-B | Denetim planlama API | 2026-12-25 | Güvenlik Denetimleri | [Prompt](047-B-denetim-planlama.md) | [Rapor](../reports/047-B-denetim-planlama-raporu.md) | PDD-047 PARTIAL |
| PDD-047-C | Asansör seçimi ve denetim bilgileri | 2026-12-25 | Güvenlik Denetimleri | [Prompt](047-C-asansor-secimi.md) | [Rapor](../reports/047-C-asansor-secimi-raporu.md) | PDD-047 PARTIAL |
| PDD-047-D | Denetim takvimi ve personel müsaitliği | 2026-12-25 | Güvenlik Denetimleri | [Prompt](047-D-musaitlik.md) | [Rapor](../reports/047-D-musaitlik-raporu.md) | PDD-047 PARTIAL |
| PDD-047-E | Denetim kontrol listesi | 2026-12-25 | Güvenlik Denetimleri | [Prompt](047-E-kontrol-listesi.md) | [Rapor](../reports/047-E-kontrol-listesi-raporu.md) | PDD-047 PARTIAL |
| PDD-047-F | Denetim belgeleri ve teknik talimatlar | 2026-12-26 | Güvenlik Denetimleri | [Prompt](047-F-belgeler.md) | [Rapor](../reports/047-F-belgeler-raporu.md) | PDD-047 PARTIAL |
| PDD-047-G | Denetim planı kaydı | 2026-12-26 | Güvenlik Denetimleri | [Prompt](047-G-plan-kaydi.md) | [Rapor](../reports/047-G-plan-kaydi-raporu.md) | PDD-047 PARTIAL |
| PDD-047-H | Denetim planlama doğrulaması | 2026-12-26 | Güvenlik Denetimleri | [Prompt](047-H-dogrulama.md) | [Rapor](../reports/047-H-dogrulama-raporu.md) | PDD-047 PARTIAL |
| PDD-048 | Sol menü temizliği | 2026-12-26 | Şirket yönetimi | [Prompt](048-menu-temizligi.md) | [Rapor](../reports/048-menu-temizligi-raporu.md) | CLOSED |
| PDD-049-A | Ayarlar iskeleti | 2026-12-26 | Şirket yönetimi | [Prompt](049-A-ayarlar.md) | [Rapor](../reports/049-A-ayarlar-raporu.md) | PDD-049 PARTIAL |
| PDD-049-B | Profil ve fotoğraf | 2026-12-26 | Şirket yönetimi | [Prompt](049-B-profil.md) | [Rapor](../reports/049-B-profil-raporu.md) | PDD-049 PARTIAL |
| PDD-049-C | Güvenlik özeti | 2026-12-26 | Şirket yönetimi | [Prompt](049-C-guvenlik.md) | [Rapor](../reports/049-C-guvenlik-raporu.md) | PDD-049 PARTIAL |
| PDD-049-D | Kullanıcı ve bildirim tercihleri | 2026-12-26 | Şirket yönetimi | [Prompt](049-D-tercihler.md) | [Rapor](../reports/049-D-tercihler-raporu.md) | PDD-049 PARTIAL |
| PDD-049-E | Hesap özeti ve hareketler | 2026-12-26 | Şirket yönetimi | [Prompt](049-E-ozet.md) | [Rapor](../reports/049-E-ozet-raporu.md) | PDD-049 PARTIAL |
| PDD-049-E-1 | Ayarlar iç navigasyonu | 2026-12-26 | Şirket yönetimi | [Prompt](049-E-1-navigasyon.md) | [Rapor](../reports/049-E-1-navigasyon-raporu.md) | PDD-049 PARTIAL |
| PDD-049-E-2 | Ayarlar menüsü | 2026-12-26 | Şirket yönetimi | [Prompt](049-E-2-ayar-menusu.md) | [Rapor](../reports/049-E-2-ayar-menusu-raporu.md) | PDD-049 PARTIAL |
| PDD-050 | JUnit ve JaCoCo | 2026-12-26 | Backend birim testleri | [Prompt](050-junit-jacoco.md) | [Rapor](../reports/050-junit-jacoco-raporu.md) | CLOSED |
| PDD-051-A | Kullanıcı Yönetimi iskeleti | 2026-12-26 | Şirket yönetimi | [Prompt](051-A-kullanici-yonetimi.md) | [Rapor](../reports/051-A-kullanici-yonetimi-raporu.md) | PDD-051 PARTIAL |
| PDD-051-B | Kullanıcı Yönetimi API | 2026-12-26 | Şirket yönetimi | [Prompt](051-B-kullanici-api.md) | [Rapor](../reports/051-B-kullanici-api-raporu.md) | PDD-051 PARTIAL |
| PDD-051-C | Kullanıcı özetleri | 2026-12-26 | Şirket yönetimi | [Prompt](051-C-kullanici-ozetleri.md) | [Rapor](../reports/051-C-kullanici-ozetleri-raporu.md) | PDD-051 PARTIAL |
| PDD-051-D | Kullanıcı listesi ve dışa aktarma | 2026-12-26 | Şirket yönetimi | [Prompt](051-D-kullanici-listesi.md) | [Rapor](../reports/051-D-kullanici-listesi-raporu.md) | PDD-051 PARTIAL |
| PDD-051-E | Hesap durumu ve denetim geçmişi | 2026-12-26 | Şirket yönetimi | [Prompt](051-E-hesap-durumu.md) | [Rapor](../reports/051-E-hesap-durumu-raporu.md) | PDD-051 PARTIAL |
| PDD-052 | Raporlar menüsünün kaldırılması | 2026-12-26 | Şirket yönetimi | [Prompt](052-raporlar-menusu.md) | [Rapor](../reports/052-raporlar-menusu-raporu.md) | CLOSED |
| PDD-053 | Kullanıcı yönetimi JUnit ve JaCoCo | 2026-12-26 | Backend | [Prompt](053-junit-jacoco.md) | [Rapor](../reports/053-junit-jacoco-raporu.md) | CLOSED |
| PDD-054 | İzole PostgreSQL entegrasyon testleri | 2026-12-26 | Backend ve Jenkins | [Prompt](054-entegrasyon.md) | [Rapor](../reports/054-entegrasyon.md) | Yerel PASS |
| PDD-055-A | Yeni Kullanıcı Ekle | 2026-12-26 | Frontend | [Prompt](055-A-yeni-kullanici.md) | [Rapor](../reports/055-A-yeni-kullanici-raporu.md) | CLOSED |
| PDD-055-B | Kullanıcı oluşturma API’si | 2026-12-26 | Backend | [Prompt](055-B-yeni-kullanici.md) | [Rapor](../reports/055-B-yeni-kullanici-raporu.md) | CLOSED |
| PDD-055-C | Yeni kullanıcı form entegrasyonu | 2026-12-26 | Frontend | [Prompt](055-C-yeni-kullanici.md) | [Rapor](../reports/055-C-yeni-kullanici-raporu.md) | CLOSED |
| PDD-055-D | Fotoğraf ve teknik yeterlilik belgeleri | 2026-12-26 | Backend ve frontend | [Prompt](055-D-yeni-kullanici.md) | [Rapor](../reports/055-D-yeni-kullanici-raporu.md) | CLOSED |
| PDD-055-E | Kayıt ve ilk giriş | 2026-12-26 | Backend ve frontend | [Prompt](055-E-yeni-kullanici.md) | [Rapor](../reports/055-E-yeni-kullanici-raporu.md) | CLOSED |
| PDD-055-F | Yeni Kullanıcı Ekle doğrulaması | 2026-12-26 | Backend ve frontend | [Prompt](055-F-dogrulama.md) | [Rapor](../reports/055-F-dogrulama.md) | PDD-055 CLOSED |
| PDD-056-A | Kullanıcı Detayı | 2026-12-26 | Frontend | [Prompt](056-A-kullanici-detay.md) | [Rapor](../reports/056-A-kullanici-detay.md) | CLOSED |
| PDD-056-B | Kullanıcı Detayı | 2026-12-26 | Backend | [Prompt](056-B-kullanici-detay.md) | [Rapor](../reports/056-B-kullanici-detay.md) | CLOSED |
| PDD-056-C | Kullanıcı Detayı | 2026-12-26 | Frontend | [Prompt](056-C-kullanici-detay.md) | [Rapor](../reports/056-C-kullanici-detay.md) | CLOSED |
| PDD-056-D | Kullanıcı Detayı | 2026-12-26 | Backend | [Prompt](056-D-kullanici-detay.md) | [Rapor](../reports/056-D-kullanici-detay.md) | CLOSED |
| PDD-056-E | Kullanıcı Detayı | 2026-12-26 | Frontend | [Prompt](056-E-kullanici-detay.md) | [Rapor](../reports/056-E-kullanici-detay.md) | CLOSED |
| PDD-056-F | Kullanıcı işlemleri | 2026-12-26 | Backend ve frontend | [Prompt](056-F-kullanici-detay.md) | [Rapor](../reports/056-F-kullanici-detay.md) | CLOSED |
| PDD-056-G | A–G doğrulaması | 2026-12-26 | Backend ve frontend | [Prompt](056-G-kullanici-detay.md) | [Rapor](../reports/056-G-kullanici-detay.md) | CLOSED |
| PDD-057-A | Selenium giriş testleri | 2026-12-26 | E2E | [Prompt](057-A-selenium.md) | [Rapor](../reports/057-A-selenium.md) | CLOSED |
| PDD-057-D1 | Test ve kod kalitesi | 2026-12-26 | Dashboard | [Prompt](057-D1-dashboard.md) | [Rapor](../reports/057-D1-dashboard.md) | CLOSED |
| PDD-057-B1 | Gerçek HTTP ile 10 Selenium senaryosu | 2026-12-26 | E2E | [Prompt](057-B1-selenium.md) | [Rapor](../reports/057-B1-selenium.md) | CLOSED |
| PDD-057-C1 | Güvenlik ve asansör yönetimiyle 20 Selenium senaryosu | 2026-12-29 | E2E | [Prompt](057-C1-selenium.md) | [Rapor](../reports/057-C1-selenium.md) | CLOSED |
| PDD-057-C2 | Bakım ve arıza için 10 Selenium senaryosu | 2026-12-29 | E2E | [Prompt](057-C2-selenium.md) | [Rapor](../reports/057-C2-selenium.md) | CLOSED |
| PDD-057-C3 | Denetim ve kullanıcı yönetimi için 10 Selenium senaryosu | 2026-12-29 | E2E | [Prompt](057-C3-selenium.md) | [Rapor](../reports/057-C3-selenium.md) | CLOSED |
| PDD-057-C4 | Super Admin platform ve finans için 10 Selenium senaryosu | 2026-12-29 | E2E | [Prompt](057-C4-selenium.md) | [Rapor](../reports/057-C4-selenium.md) | CLOSED |
| PDD-058-A | Platform Genel Bakış | 2026-12-26 | Frontend | [Prompt](058-A-platform-genel-bakis.md) | [Rapor](../reports/058-A-platform-genel-bakis.md) | CLOSED |
| PDD-059-A | Super Admin Şirket Yönetimi | 2026-12-26 | Frontend | [Prompt](059-A-sirket-yonetimi.md) | [Rapor](../reports/059-A-sirket-yonetimi.md) | CLOSED |
| PDD-059-B | Şirket Yönetimi API | 2026-12-26 | Backend | [Prompt](059-B-sirket-yonetimi.md) | [Rapor](../reports/059-B-sirket-yonetimi.md) | CLOSED |
| PDD-059-C | Şirket Yönetimi entegrasyonu | 2026-12-26 | Frontend | [Prompt](059-C-sirket-yonetimi.md) | [Rapor](../reports/059-C-sirket-yonetimi.md) | CLOSED |
| PDD-059-D | Şirket listesi ve aktarım | 2026-12-26 | Backend ve frontend | [Prompt](059-D-sirket-yonetimi.md) | [Rapor](../reports/059-D-sirket-yonetimi.md) | CLOSED |
| PDD-059-E | Şirket durumu ve denetim geçmişi | 2026-12-26 | Backend ve frontend | [Prompt](059-E-sirket-yonetimi.md) | [Rapor](../reports/059-E-sirket-yonetimi.md) | CLOSED |
| PDD-059-F | Platform testleri ve canlı kontrol | 2026-12-27 | Backend | [Prompt](059-F-sirket-yonetimi.md) | [Rapor](../reports/059-F-sirket-yonetimi.md) | OPEN |
| PDD-060-A | Super Admin Yeni Şirket Oluştur | 2026-12-27 | Frontend | [Prompt](060-A-yeni-sirket.md) | [Rapor](../reports/060-A-yeni-sirket.md) | CLOSED |
| PDD-060-B | Yeni şirket altyapısı ve ön izleme API’si | 2026-12-27 | Backend | [Prompt](060-B-yeni-sirket.md) | [Rapor](../reports/060-B-yeni-sirket.md) | CLOSED |
| PDD-060-C | Şirket ve ilk yönetici form entegrasyonu | 2026-12-27 | Frontend | [Prompt](060-C-yeni-sirket.md) | [Rapor](../reports/060-C-yeni-sirket.md) | CLOSED |
| PDD-060-D | Şirket yapılandırma API’leri | 2026-12-27 | Backend | [Prompt](060-D-yeni-sirket.md) | [Rapor](../reports/060-D-yeni-sirket.md) | CLOSED |
| PDD-060-E | Yapılandırma ve dosya entegrasyonu | 2026-12-27 | Frontend | [Prompt](060-E-yeni-sirket.md) | [Rapor](../reports/060-E-yeni-sirket.md) | CLOSED |
| PDD-060-F | Atomik Şirket kaydı | 2026-12-27 | API | [Kurtarma promptu](060-F-yeni-sirket.md) | [Rapor](../reports/060-F-yeni-sirket.md) | CLOSED |
| PDD-060-G | Chrome ve kapsam doğrulaması | 2026-12-27 | Test | [Ortak prompt](060-F-yeni-sirket.md) | [Rapor](../reports/060-G-yeni-sirket.md) | PARTIAL |
| PDD-061-A | Super Admin Şirket Detayı | 2026-12-27 | Frontend | [Prompt](061-A-sirket-detayi.md) | [Rapor](../reports/061-A-sirket-detayi.md) | CLOSED |
| PDD-061-B | Şirket detayı API | 2026-12-27 | Backend | [Prompt](061-B-sirket-detayi.md) | [Rapor](../reports/061-B-sirket-detayi.md) | CLOSED |
| PDD-061-C | Şirket analitiği ve tarih filtresi | 2026-12-27 | Entegrasyon | [Prompt](061-C-sirket-analizi.md) | [Rapor](../reports/061-C-sirket-analizi.md) | CLOSED |
| PDD-061-D | Şirket yöneticileri, abonelik ve kotalar | 2026-12-27 | Entegrasyon | [Prompt](061-D-sirket-yonetimi.md) | [Rapor](../reports/061-D-sirket-yonetimi.md) | CLOSED |
| PDD-061-E | Finans ve şirket belgeleri | 2026-12-27 | Entegrasyon | [Prompt](061-E-finans-belge.md) | [Rapor](../reports/061-E-finans-belge.md) | CLOSED |
| PDD-061-F | Şirket güvenliği, hareketler ve dahili notlar | 2026-12-27 | Entegrasyon | [Prompt](061-F-sirket-guvenligi.md) | [Rapor](../reports/061-F-sirket-guvenligi.md) | CLOSED |
| PDD-061-G | Şirket yönetim işlemleri ve rapor | 2026-12-27 | Entegrasyon | [Prompt](061-G-sirket-islemleri.md) | [Rapor](../reports/061-G-sirket-islemleri.md) | CLOSED |
| PDD-061-H | Şirket detayı A–G doğrulaması | 2026-12-27 | Test | [Prompt](061-H-sirket-detayi-dogrulama.md) | [Rapor](../reports/061-H-sirket-detayi-dogrulama.md) | PARTIAL |
| PDD-062-A | Abonelik ve Paket Yönetimi | 2026-12-27 | Frontend | [Prompt](062-A-abonelik-paket-yonetimi.md) | [Rapor](../reports/062-A-abonelik-paket-yonetimi.md) | CLOSED |
| PDD-062-B | Abonelik altyapısı ve V32 | 2026-12-27 | Backend | [Prompt](062-B-abonelik-altyapisi.md) | [Rapor](../reports/062-B-abonelik-altyapisi.md) | CLOSED |
| PDD-062-C | Abonelik analitiği | 2026-12-27 | Entegrasyon | [Prompt](062-C-abonelik-analitigi.md) | [Rapor](../reports/062-C-abonelik-analitigi.md) | CLOSED |
| PDD-062-D | Paket karşılaştırma ve kapasite | 2026-12-27 | Entegrasyon | [Prompt](062-D-paket-kapasite.md) | [Rapor](../reports/062-D-paket-kapasite.md) | CLOSED |
| PDD-062-E | Abonelik takibi ve V33 | 2026-12-27 | Entegrasyon | [Prompt](062-E-abonelik-takibi.md) | [Rapor](../reports/062-E-abonelik-takibi.md) | CLOSED |
| PDD-062-F | Paket yönetimi ve Audit Log | 2026-12-27 | Entegrasyon | [Prompt](062-F-paket-islemleri.md) | [Rapor](../reports/062-F-paket-islemleri.md) | CLOSED |
| PDD-062-G | Abonelik ve talep işlemleri | 2026-12-27 | Entegrasyon | [Prompt](062-G-abonelik-islemleri.md) | [Rapor](../reports/062-G-abonelik-islemleri.md) | CLOSED |
| PDD-062-H | Abonelik ve paket doğrulaması | 2026-12-27 | Test | [Prompt](062-H-abonelik-dogrulama.md) | [Rapor](../reports/062-H-abonelik-dogrulama.md) | PARTIAL |
| PDD-063-A | Ödeme ve Finans Yönetimi | 2026-12-27 | Frontend | [Prompt](063-A-finans.md) | [Rapor](../reports/063-A-finans.md) | PARTIAL |
| PDD-063-B | Finans API ve veri modeli | 2026-12-27 | Backend | [Prompt](063-B-finans-api.md) | [Rapor](../reports/063-B-finans-api.md) | PARTIAL |
| PDD-063-C | Finansal analitik | 2026-12-27 | Entegrasyon | [Prompt](063-C-finans-analitik.md) | [Rapor](../reports/063-C-finans-analitik.md) | PARTIAL |
| PDD-063-D | Fatura ve tahsilat kayıtları | 2026-12-27 | Entegrasyon | [Prompt](063-D-finans-kayitlari.md) | [Rapor](../reports/063-D-finans-kayitlari.md) | PARTIAL |
| PDD-063-E | Alacak yönetimi ve ödeme inceleme | 2026-12-27 | Entegrasyon | [Prompt](063-E-alacak-yonetimi.md) | [Rapor](../reports/063-E-alacak-yonetimi.md) | PARTIAL |
| PDD-063-F | İade ve fatura düzeltme | 2026-12-27 | Entegrasyon | [Prompt](063-F-iade-duzeltme.md) | [Rapor](../reports/063-F-iade-duzeltme.md) | PARTIAL |
| PDD-063-G | Finansal raporlar ve PDF | 2026-12-27 | Entegrasyon | [Prompt](063-G-finans-raporlari.md) | [Rapor](../reports/063-G-finans-raporlari.md) | PARTIAL |
| PDD-063-H | Ödeme ve Finans Yönetimi doğrulaması | 2026-12-27 | Test | [Prompt](063-H-finans-dogrulama.md) | [Rapor](../reports/063-H-finans-dogrulama.md) | PARTIAL |
| PDD-064-A | Sistem İzleme | 2026-12-28 | Frontend | [Prompt](064-A-sistem-izleme.md) | [Rapor](../reports/064-A-sistem-izleme.md) | PARTIAL |
| PDD-064-B | Sistem İzleme API | 2026-12-28 | Backend | [Prompt](064-B-sistem-izleme-api.md) | [Rapor](../reports/064-B-sistem-izleme-api.md) | PARTIAL |
| PDD-064-C | Sistem İzleme metrikleri | 2026-12-28 | Entegrasyon | [Prompt](064-C-sistem-izleme-metrik.md) | [Rapor](../reports/064-C-sistem-izleme-metrik.md) | PARTIAL |
| PDD-064-D | Veritabanı izleme | 2026-12-28 | Entegrasyon | [Prompt](064-D-veritabani.md) | [Rapor](../reports/064-D-veritabani.md) | PARTIAL |
| PDD-064-E | CI/CD ve yazılım kalitesi | 2026-12-28 | Entegrasyon | [Prompt](064-E-ci-kalite.md) | [Rapor](../reports/064-E-ci-kalite.md) | PARTIAL |
| PDD-064-F | Güvenlik ve teknik loglar | 2026-12-28 | Entegrasyon | [Prompt](064-F-guvenlik-log.md) | [Rapor](../reports/064-F-guvenlik-log.md) | PARTIAL |
| PDD-064-G | Operasyon ve sistem raporu | 2026-12-28 | Entegrasyon | [Prompt](064-G-operasyon.md) | [Rapor](../reports/064-G-operasyon.md) | PARTIAL |
| PDD-064-H | Sistem İzleme doğrulaması | 2026-12-28 | Test | [Prompt](064-H-sistem-izleme-dogrulama.md) | [Rapor](../reports/064-H-sistem-izleme-dogrulama.md) | PARTIAL |
| PDD-065-A | Sistem Ayarları | 2026-12-28 | Frontend | [Prompt](065-A-sistem-ayarlari.md) | [Rapor](../reports/065-A-sistem-ayarlari.md) | PARTIAL |
| PDD-065-B | Platform ayarları API | 2026-12-28 | Backend | [Prompt](065-B-platform-ayar-api.md) | [Rapor](../reports/065-B-platform-ayar-api.md) | PARTIAL |
| PDD-065-C | İlk dört ayar kategorisi | 2026-12-28 | Entegrasyon | [Prompt](065-C-platform-politikalari.md) | [Rapor](../reports/065-C-platform-politikalari.md) | PARTIAL |
| PDD-065-D | Abonelik ve finans politikaları | 2026-12-28 | Entegrasyon | [Prompt](065-D-abonelik-finans.md) | [Rapor](../reports/065-D-abonelik-finans.md) | PARTIAL |
| PDD-065-E | Operasyon, bildirim ve dosya politikaları | 2026-12-28 | Entegrasyon | [Prompt](065-E-operasyon-dosya.md) | [Rapor](../reports/065-E-operasyon-dosya.md) | PARTIAL |
| PDD-065-F | Yedekleme, izleme ve entegrasyonlar | 2026-12-28 | Entegrasyon | [Prompt](065-F-izleme-entegrasyon.md) | [Rapor](../reports/065-F-izleme-entegrasyon.md) | PARTIAL |
| PDD-065-G | Gizlilik, bakım ve yapılandırma işlemleri | 2026-12-28 | Entegrasyon | [Prompt](065-G-bakim-yapilandirma.md) | [Rapor](../reports/065-G-bakim-yapilandirma.md) | PARTIAL |
| PDD-065-H | Sistem Ayarları test ve kalite doğrulaması | 2026-12-28 | Doğrulama | [Prompt](065-H-sistem-ayarlari-dogrulama.md) | [Rapor](../reports/065-H-sistem-ayarlari-dogrulama.md) | PARTIAL |
| PDD-066-A | Super Admin İşlem Geçmişi | 2026-12-28 | Frontend | [Prompt](066-A-islem-gecmisi.md) | [Rapor](../reports/066-A-islem-gecmisi.md) | PARTIAL |
| PDD-066-B | Merkezi denetim API’si | 2026-12-28 | Backend | [Prompt](066-B-merkezi-denetim.md) | [Rapor](../reports/066-B-merkezi-denetim.md) | PARTIAL |
| PDD-066-C | Denetim ekranı entegrasyonu | 2026-12-28 | Entegrasyon | [Prompt](066-C-denetim-entegrasyonu.md) | [Rapor](../reports/066-C-denetim-entegrasyonu.md) | PARTIAL |
| PDD-066-D | Denetim kaynakları | 2026-12-28 | Backend | [Prompt](066-D-denetim-kaynaklari.md) | [Rapor](../reports/066-D-denetim-kaynaklari.md) | PARTIAL |
| PDD-066-E | Denetim analizi | 2026-12-28 | Entegrasyon | [Prompt](066-E-denetim-analizi.md) | [Rapor](../reports/066-E-denetim-analizi.md) | PARTIAL |
| PDD-066-F | Denetim güvenliği ve bütünlüğü | 2026-12-28 | Entegrasyon | [Prompt](066-F-denetim-butunlugu.md) | [Rapor](../reports/066-F-denetim-butunlugu.md) | PARTIAL |
| PDD-066-G | Denetim raporları | 2026-12-28 | Entegrasyon | [Prompt](066-G-denetim-raporu.md) | [Rapor](../reports/066-G-denetim-raporu.md) | PARTIAL |
| PDD-066-H | Audit Log doğrulaması | 2026-12-28 | Test | [Prompt](066-H-denetim-dogrulama.md) | [Rapor](../reports/066-H-denetim-dogrulama.md) | PARTIAL |
| PDD-067-A | AI Agent altyapı analizi | 2026-12-29 | AI Agent | [Prompt](067-A-ai-agent.md) | [Rapor](../reports/067-A-ai-agent.md) | Analiz tamamlandı |
| PDD-067-B | Bağımsız Groq adaptörü | 2026-12-29 | AI Agent | [Prompt](067-B-ai-agent.md) | [Rapor](../reports/067-B-ai-agent.md) | PASS |
| PDD-067-C | Gereksinimler ve envanter | 2026-12-29 | AI Agent | [Prompt](067-C-ai-agent.md) | [Rapor](../reports/067-C-ai-agent.md) | PASS |
| PDD-067-D | Eksik senaryo analizi | 2026-12-29 | AI Agent | [Prompt](067-D-ai-agent.md) | [Rapor](../reports/067-D-ai-agent.md) | PASS |
| PDD-067-E | Dinamik senaryo üretimi | 2026-12-29 | AI Agent | [Prompt](067-E-ai-agent.md) | [Rapor](../reports/067-E-ai-agent.md) | PASS |
| PDD-067-F | İzole HTTP çalıştırıcısı | 2026-12-29 | AI Agent | [Prompt](067-F-ai-agent.md) | [Rapor](../reports/067-F-ai-agent.md) | PASS |
| PDD-067-G | Kalıcı hata hafızası | 2026-12-29 | AI Agent | [Prompt](067-G-ai-agent.md) | [Rapor](../reports/067-G-ai-agent.md) | PASS |
| PDD-067-H | Raporlama | 2026-12-29 | AI Agent | [Prompt](067-H-ai-agent.md) | [Rapor](../reports/067-H-ai-agent.md) | PASS |
| PDD-068-A | Super Admin Kullanıcı Yönetimi | 2026-12-29 | Frontend | [Prompt](068-A-super-admin-kullanicilar.md) | [Rapor](../reports/068-A-super-admin-kullanicilar.md) | Build PASS |
| PDD-068-B | Merkezi kullanıcı API’leri | 2026-12-29 | Backend | [Prompt](068-B-merkezi-kullanicilar.md) | [Rapor](../reports/068-B-merkezi-kullanicilar.md) | Compile PASS |
| PDD-068-C | Merkezi kullanıcı arayüzü | 2026-12-29 | Frontend | [Prompt](068-C-merkezi-kullanicilar.md) | [Rapor](../reports/068-C-merkezi-kullanicilar.md) | Build PASS |
| PDD-068-D | Super Admin kullanıcı oluşturma | 2026-12-29 | Entegrasyon | [Prompt](068-D-platform-kayit.md) | [Rapor](../reports/068-D-platform-kayit.md) | Derleme PASS |
| PDD-068-E | Super Admin kullanıcı detayı | 2026-12-29 | Entegrasyon | [Prompt](068-E-platform-detay.md) | [Rapor](../reports/068-E-platform-detay.md) | Derleme PASS |
| PDD-068-F | Kullanıcı bilgilerini düzenleme | 2026-12-29 | Entegrasyon | [Prompt](068-F-platform-duzenle.md) | [Rapor](../reports/068-F-platform-duzenle.md) | Derleme PASS |
| PDD-068-G | Kritik hesap yönetimi | 2026-12-29 | Entegrasyon | [Prompt](068-G-platform-kritik.md) | [Rapor](../reports/068-G-platform-kritik.md) | Derleme PASS |
| PDD-068-H | Kullanıcı yönetimi doğrulaması | 2026-12-29 | Test | [Prompt](068-H-platform-dogrulama.md) | [Rapor](../reports/068-H-platform-dogrulama.md) | Otomatik PASS |
| PDD-067-H2 | Eksik test ve hata tespiti | 2026-12-29 | Test | [Prompt](067-H2-ai-agent.md) | [Rapor](../reports/067-H2-ai-agent.md) | Demo PASS |
| PDD-067-I | Jenkins AI Agent entegrasyonu | 2026-12-29 | CI | [Prompt](067-I-ai-agent.md) | [Rapor](../reports/067-I-ai-agent.md) | Statik doğrulandı |
| PDD-067-J | Jenkins canlı doğrulama | 2026-12-29 | CI | [Prompt](067-J-ai-agent.md) | [Rapor](../reports/067-J-ai-agent.md) | #58 FAILURE · AI BLOCKED |
| PDD-067-J2 | Jenkins hizmet hesabı ön kontrolü | 2026-12-29 | CI | [Prompt](067-J2-ai-agent.md) | [Rapor](../reports/067-J2-ai-agent.md) | BLOCKED |
| PDD-067-J3 | Jenkins #59 hata incelemesi | 2026-12-29 | CI | [Prompt](067-J3-ai-agent.md) | [Rapor](../reports/067-J3-ai-agent.md) | FAILURE · HTTP 400 |
| PDD-067-J4 | Groq izole ret incelemesi | 2026-12-29 | CI | [Prompt](067-J4-ai-agent.md) | [Rapor](../reports/067-J4-ai-agent.md) | BLOCKED |
| PDD-067-J5 | İzole canlı ajan doğrulaması | 2026-12-29 | CI | [Prompt](067-J5-ai-agent.md) | [Rapor](../reports/067-J5-ai-agent.md) | İzole READY |
| PDD-067-J6 | Jenkins #60 fixture düzeltmesi | 2026-12-29 | CI | [Prompt](067-J6-ai-agent.md) | [Rapor](../reports/067-J6-ai-agent.md) | İzole READY |
| PDD-067-K | AI Agent A–K kapanışı | 2026-12-29 | CI | [Prompt](067-K-ai-agent.md) | [Rapor](../reports/067-K-ai-agent.md) | #61 SUCCESS |
| PDD-069 | Birleşik JaCoCo | 2026-12-30 | CI | [Prompt](069-jacoco.md) | [Rapor](../reports/069-jacoco.md) | İzole kontrol |
| PDD-070 | Dinamik ajan | 2026-12-30 | CI | [Prompt](070-dinamik-ajan.md) | [Rapor](../reports/070-dinamik-ajan.md) | 5 HTTP geçti, Groq çevrimdışı |
| PDD-071 | Kapsam regresyonu | 2026-12-30 | CI | [Prompt](071-kapsam-regresyonu.md) | [Rapor](../reports/071-kapsam-regresyonu.md) | 5 izole test geçti |
| PDD-072 | Test önerileri | 2026-12-30 | CI | [Prompt](072-test-onerileri.md) | [Rapor](../reports/072-test-onerileri.md) | 4 çevrimdışı örnek kabul edildi |
| PDD-073 | Test hatası analizi | 2026-12-30 | CI | [Prompt](073-hata-analizi.md) | [Rapor](../reports/073-hata-analizi.md) | 14 hedefli test geçti |
| PDD-074 | Güvenli dağıtım | 2026-12-30 | CI | [Prompt](074-guvenli-dagitim.md) | [Rapor](../reports/074-guvenli-dagitim.md) | BLOCKED · Hedef yok |
| PDD-075-F2 | Docker ve kapsam referansı | 2026-12-30 | CI | [Prompt](075-F2-on-kontrol.md) | [Rapor](../reports/075-F2-on-kontrol.md) | SYSTEM ve #66 PASS · Yayın BLOCKED |
| PDD-075-F3 | Jenkins ve dağıtım hazırlığı | 2026-12-31 | CI/CD | [Prompt](075-F3-jenkins.md) | [Rapor](../reports/075-F3-jenkins.md) | BLOCKED |
| PDD-075-F4 | Yerel ChromeDriver ve oturum temizliği | 2026-12-31 | Selenium | [Prompt](075-F4-selenium.md) | [Rapor](../reports/075-F4-selenium.md) | 9/9 PASS · Yayın BLOCKED |
| PDD-075-F5 | Jenkins #68 denetimi | 2026-12-31 | CI | [Prompt](075-F5-denetim.md) | [Rapor](../reports/075-F5-denetim.md) | 665/665 PASS · Deploy BLOCKED |
| PDD-075-G1 | İlk yerel yayın | 2026-12-31 | CD | [Prompt](075-G1-yerel.md) | [Rapor](../reports/075-G1-yerel.md) | #68 blue PASS |
| PDD-075-G2 | Otomatik güncelleme hazırlığı | 2026-12-31 | CD | [Prompt](075-G2-hazirlik.md) | [Rapor](../reports/075-G2-hazirlik.md) | Blue READY · Otomatik yayın BLOCKED |
| PDD-075-G2.1 | Jenkins deploy ortamı | 2026-12-31 | CD | [Prompt](075-G2.1-jenkins.md) | [Rapor](../reports/075-G2.1-jenkins.md) | Yerel ayarlar READY |
| PDD-075-G2.2 | Jenkins #69 | 2026-12-31 | CI | [Prompt](075-G2.2-jenkins.md) | [Rapor](../reports/075-G2.2-jenkins.md) | rolVeYetki 1/1 PASS |
| PDD-075-G2.3 | #69 yarış ve #68 sağlık | 2026-12-31 | CI/CD | [Prompt](075-G2.3-jenkins.md) | [Rapor](../reports/075-G2.3-jenkins.md) | Push BLOCKED |
| PDD-075-G2.4 | #68 ve webhook | 2026-12-31 | CI/CD | [Prompt](075-G2.4-jenkins.md) | [Rapor](../reports/075-G2.4-jenkins.md) | Push READY |
| PDD-076-A | Jenkins süreleri | 2026-12-31 | CI | [Prompt](076-A-analiz.md) | [Rapor](../reports/076-A-analiz.md) | Analiz |
| PDD-076-B | AI ve CI optimizasyonu | 2026-12-31 | CI | [Prompt](076-B-optimizasyon.md) | [Rapor](../reports/076-B-optimizasyon.md) | Hedefli PASS |
| PDD-078-A | Türkçe Streamlit paneli | 2026-12-31 | AI | [Prompt](078-A-panel.md) | [Rapor](../reports/078-A-panel.md) | Chrome ve çevrimdışı analiz doğrulandı |
| PDD-078-B | Gereksinim ayrıntıları ve hedefli test | 2026-12-31 | AI | [Prompt](078-B-panel.md) | [Rapor](../reports/078-B-panel.md) | Chrome ve 12 test geçti, canlı zincir ve #71 kısmi |
| PDD-078-C | DR-01 canlı zinciri ve Docker | 2026-12-31 | AI | [Prompt](078-C-panel.md) | [Rapor](../reports/078-C-panel.md) | Zincir PASS, #71 PARTIAL |
| PDD-078-C2/D | SYSTEM ve DR-01 onay akışı | 2026-12-31 | AI | [Prompt](078-C2-D-panel.md) | [Rapor](../reports/078-C2-D-panel.md) | SYSTEM, mutasyon ve onaylı Maven testi geçti |
| PDD-079 | Jenkins #73 | 2026-12-31 | CI/CD | [Prompt](079-jenkins.md) | [Rapor](../reports/079-jenkins.md) | Gate ve deploy PASS, SQLite BLOCKED |
| PDD-080-A | Güvenilirlik | 2026-12-31 | CI/CD | [Prompt](080-A-jenkins.md) | [Rapor](../reports/080-A-jenkins.md) | SQLite, Gate ve rollback PASS, panel ayrıntıları FAIL |
| PDD-081-E | Canlı demo hazırlığı | 2026-12-31 | CI/AI | [Prompt](081-E-demo.md) | [Rapor](../reports/081-E-demo.md) | #76 green · Final PARTIAL |
| PDD-085 | Kritik eksik denetimi | 2027-01-01 | İzlenebilirlik | [Prompt](085-p0-denetimi.md) | [Rapor](../reports/085-p0-denetimi.md) | 107/107 · PARTIAL |
| PDD-084-A/B | Açık gereksinim denetimi | 2027-01-01 | İzlenebilirlik | [Prompt](084-denetim.md) | [Rapor](../reports/084-denetim.md) | [96 karar](../../prompts/084-inceleme.md) · PARTIAL |
| PDD-083 | Final teslim denetimi | 2027-01-01 | Dokümantasyon | [Prompt](083-final-denetim.md) | [Rapor](../reports/083-final-denetim.md) | PARTIAL |
| PDD-082 | Konu ve modül dizini | 2026-12-31 | Dokümantasyon | [Prompt](082-pdd-hiyerarsisi.md) | [Rapor](../reports/082-pdd-hiyerarsisi.md) | [İzlenebilirlik](../../prompts/traceability.md) · PARTIAL |
| PDD-081-D | Son push ve demo | 2026-12-31 | CI/AI | [Prompt](081-D-jenkins.md) | [Rapor](../reports/081-D-jenkins.md) | #76 SUCCESS · Final PARTIAL |
| PDD-081-C | Docker ve canlı erişim | 2026-12-31 | CI/AI | [Prompt](081-C-docker.md) | [Rapor](../reports/081-C-docker.md) | #74 PASS · #75 FAIL · Final PARTIAL |
| PDD-081-B | Final teslim ve canlı demo | 2026-12-31 | CI/AI | [Prompt](081-B-final.md) | [Rapor](../reports/081-B-final.md) · [Matris](../reports/081-B-matris.md) | #75 FAILURE · 8185 erişilemedi |
| PDD-081-A | Final CI/CD ve AI Agent | 2026-12-31 | CI/AI | [Prompt](081-A-jenkins.md) | [Rapor](../reports/081-A-jenkins.md) | #74 SUCCESS · 666/666 · Genel PARTIAL |
| PDD-080-B | Panel ve test hazırlığı | 2026-12-31 | AI | [Prompt](080-B-panel.md) | [Rapor](../reports/080-B-panel.md) | Chrome PASS, 128 entegrasyon ve 10 Selenium PASS |
| PDD-075-F1 | Dağıtım ön kontrolü | 2026-12-30 | CI | [Prompt](075-F1-on-kontrol.md) | [Rapor](../reports/075-F1-on-kontrol.md) | BLOCKED · #66 referans hazır |
| PDD-075-E | Yerel Compose dağıtımı | 2026-12-30 | CI | [Prompt](075-E-deploy.md) | [Rapor](../reports/075-E-deploy.md) | 14 test geçti · Canlı doğrulama bekliyor |
| PDD-075-D3 | Anonim Java ve onarım | 2026-12-30 | AI/CI | [Prompt](075-D3-groq.md) | [Rapor](../reports/075-D3-groq.md) | 2 mutasyon · REVIEW_ONLY |
| PDD-075-D2 | Anonim canlı Groq | 2026-12-30 | AI/CI | [Prompt](075-D2-groq.md) | [Rapor](../reports/075-D2-groq.md) | 5 senaryo · Java ve onarım BLOCKED |
| PDD-075-D | Risk bazlı test ve onarım | 2026-12-30 | AI/CI | [Prompt](075-D-dogrulama.md) | [Rapor](../reports/075-D-dogrulama.md) | Docker geçti · Groq BLOCKED |
| PDD-075-C2 | Canlı Docker izolasyonu | 2026-12-30 | AI/CI | [Prompt](075-C2-docker.md) | [Rapor](../reports/075-C2-docker.md) | 5/5 geçti · SYSTEM Engine sorgusu geçti |
| PDD-075-C | JDK 17 Docker izolasyonu | 2026-12-30 | AI/CI | [Prompt](075-C-docker.md) | [Rapor](../reports/075-C-docker.md) | Canlı doğrulama BLOCKED |
| PDD-075-B | Jenkins ve şirket askıya alma | 2026-12-30 | CI/E2E | [Prompt](075-B-jenkins-selenium.md) | [Rapor](../reports/075-B-jenkins-selenium.md) | Chrome 3/3 · Jenkins build çalıştırılmadı |

PDD-058 ve PDD-059 açık. PDD-059 ve PDD-060-G için Stitch karşılaştırması bekleniyor.
