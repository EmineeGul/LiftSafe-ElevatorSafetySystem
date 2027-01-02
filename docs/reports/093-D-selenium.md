# PDD-093-D · Selenium sayfa ve işlem kapsamı

2027-01-02 · [Özgün istek](../prompts/093-D-selenium.md) · [Önceki kapsam](092-D-selenium.md) · [Test kaynakları](../../backend/src/e2e/java/com/liftsafe/e2e/)

Git yasağı nedeniyle geçmiş kaynak kodu incelenmedi. [090-D senaryo kaydından](090-D-selenium.md) belge yükleme, talimatlı plan ve normal arıza kaydı güncel ekranlara uyarlandı. Önceki Surefire XML dosyalarındaki 34 metodun tamamı kaynakta korundu.

## Sayfa kontrolü

`frontend/src/pages` altındaki 31 JSX dosyasından 30'u giriş veya panel yönlendirmelerine bağlı. BaslangicSayfasi hiçbir yerden çağrılmıyor. Aşağıdaki eşleme kaynak ve tarayıcı senaryolarına dayanır. Sekmeler, açılır pencereler ve bütün rol kombinasyonları ayrı sayılmadı.

| Ekran | Örnek kanıt |
|---|---|
| Giriş, oturum doğrulama ve parola | basariliGiris, denetciOturumOzeti, zorunluParola |
| Şirket paneli, ayarlar ve teknisyen görevleri | panelAyarlarVeKullaniciDetayi, profilUnvaniKaydedilir, teknisyenAsansorYonetemez |
| Asansör listesi, oluşturma, detay, düzenleme ve arşiv | asansorFiltreleme, belgeYeniAsansoreBaglanir, asansorGuncellenir, asansorArsivlenir |
| Bakım listesi, planlama, detay, düzenleme ve gerçekleştirme | panelAyarlarVeKullaniciDetayi, talimatliBakimPlanlanir, planGecmisi, planDuzenle, bakimTamamla |
| Arıza listesi, oluşturma, detay, düzenleme, müdahale ve rapor | normalArizaOnaysizKaydedilir, kritikAriza |
| Denetim listesi ve planlama | guvenlikPlani, ekDenetimKategorisiPlanaYansir |
| Şirket kullanıcı listesi, yeni kullanıcı ve detay | kullaniciAramasiYalnizEslesenPersoneliGosterir, kullaniciOlusturma, panelAyarlarVeKullaniciDetayi |
| Platform genel bakış, şirket listesi, detay ve yeni şirket | platformSayfalari, askidaAudit, sirketVeIlkYonetici |
| Platform kullanıcıları, abonelik ve finans | rolVeYetki, sonYoneticiAudit, abonelikKotasi, odemeTekrari |
| İşlem geçmişi, sistem izleme ve sistem ayarları | platformSayfalari |

Arıza düzenleme ve müdahale ekranlarında açılış kontrol edilir. Çözüm raporu için veritabanında örnek sonuç hazırlanır. Sistem izleme, işlem geçmişi ve sistem ayarlarında sayfa açılışı kontrol edilir.

## Yeni senaryolar

- GirisE2E (9) · gecersizEpostaDuzeltilinceUyariKalkar, sifreGosterilipTekrarGizlenir, profilUnvaniKaydedilir, profilDegisikligindenVazgecilir, kullaniciAramasiYalnizEslesenPersoneliGosterir, bosAsansorFormuKaydedilmez, sonucVermeyenAsansorAramasiListeyiBosaltir, belgeYeniAsansoreBaglanir, sirketYoneticisiPlatformYonetimineGiremez.
- BakimArizaE2E (4) · talimatliBakimPlanlanir, bitisSaatiDegisinceTahminiSureGuncellenir, kritikOncelikGerekceGerektirir, normalArizaOnaysizKaydedilir.
- DenetimKullaniciE2E (2) · zorunluKontrolKategorisiKaldirilamaz, ekDenetimKategorisiPlanaYansir.
- PlatformE2E (1) · sirketAskisiOnayOlmadanKaydedilemez.

## Çalıştırma ve ölçüm

Gerçek Chrome 159.0.8154.113 headless, ChromeDriver 159.0.8154.112 ve her grup için ayrı geçici PostgreSQL kümesi kullanıldı. Önceki worker dizinlerini korumak için test betiği, derlenmiş sınıflar ve test kaynakları ayrı çalışma dizinlerine kopyalandı. Kopyadaki frontend yolu çalışma alanına yönlendirildi.

İlk FULL koşusunda sabit alt çubuk iki tıklamayı engelledi. Kritik öncelik ve ek denetim kategorisi seçimlerinde mevcut centeredClick yardımcısı kullanıldı. Yeni koşularda hata, başarısızlık ve atlama yok.

| Seçim | A | B | Sonuç |
|---|---:|---:|---:|
| FULL | 29 | 21 | 50/50 |
| FAST | 10 | 9 | 19/19 |

FAST XML metotları [seçim planıyla](../../ai-agent/selenium.json) birebir eşleşti. FAST, FULL içindeki alt kümedir. [CI test betiği](../../backend/integration.ps1) grup alt sınırlarını ve atlanan testleri kontrol eder. AI Agent ve panelin kendi içindeki 34 alt sınırı değiştirilmedi. Jenkins paralel adımlarında betik FULL için toplam 50 testi zorunlu tutar.

[Dashboard](../../backend/target/site/quality-dashboard/index.html) ve CI envanterinde 463 başarılı JUnit kaydı var. [093-B/C](093-C-docker.md) ölçümündeki 310 birim ve 103 entegrasyon sonucu yeni FULL 50 ile birleştirildi. Önceki 82 Python testi ayrı tutuldu. Bu üç grup tekrar çalıştırılmadı.

[JaCoCo](../../backend/target/site/jacoco/index.html) XML kök sayaçları unit, integration, selenium ve selenium-b oturumlarını kapsar. Satır 4593/6381 (%71,98), dal 2255/4712 (%47,86), komut 35925/51608 (%69,61).

## Süreç kontrolü

| Koşu | Spring Boot A/B | Vite A/B |
|---|---|---|
| İlk FULL | 19916 / 31632 | 57056 / 62284 |
| Son FULL | 65812 / 56628 | 12696 / 5368 |
| FAST | 24920 / 22356 | 54728 / 31864 |

Tüm sunucular kapandı. PID ve başlangıç zamanı karşılaştırmasında kalan süreç yok. 8085 ve 5175 boş, Vite command-lock kaydı yok. Docker, Jenkins ve dağıtım değiştirilmedi.
