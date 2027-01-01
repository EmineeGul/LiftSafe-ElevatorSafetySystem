# PDD-092-D · Selenium sayfa kapsamı

[Özgün prompt](../prompts/092-DE-selenium-agent.md) · [Testler](../../backend/src/e2e/java/com/liftsafe/e2e/) · [FAST seçimi](../../ai-agent/selenium.json)

Giriş, şirket ve platform yönlendirmeleri üzerinden sayfa eşlemesi. Aynı sayfanın sekmeleri ve diyalogları ayrı sayılmadı. BaslangicSayfasi hiçbir yerden çağrılmıyor. Erişilebilirlik burada uygulama içinden ulaşılabilen ekranları ifade eder.

| Sayfa veya görünüm | Önceki 30 test | Eklenen doğrulama |
|---|---|---|
| Giriş, alan doğrulama | basariliGiris, hataliGiris, bosGirisAlanlariUyariVerir, pasifHesapReddedilir | — |
| Oturum ve korunan sayfalar | cikis, yetkisizErisim, oturumSuresiDolar | — |
| Zorunlu parola | zorunluParola, geciciParolaTekrarKullanilamaz | — |
| Denetçi oturum özeti | — | denetciOturumOzeti |
| Teknisyenin atanmış görevleri | teknisyenAsansorYonetemez | — |
| Şirket genel bakış, ayarlar | Giriş sonrası panel açılışı | panelAyarlarVeKullaniciDetayi |
| Asansör liste, yeni, düzenle, arşiv | asansorFiltreleme, asansorOlusturulur, asansorGuncellenir, asansorArsivlenir | — |
| Asansör kodu ve şirket sınırı | mukerrerKodReddedilir, yabanciSirketKaydiGizlenir | — |
| Asansör detay, uygunluk | asansorGuncellenir | uygunlukYoneticiOnayi |
| Bakım listesi | — | panelAyarlarVeKullaniciDetayi |
| Bakım planı, detay, düzenle, gerçekleştir | planGecmisi, personelCakismasi, planDuzenle, bakimTamamla | — |
| Arıza listesi, yeni kayıt | kritikAriza | — |
| Arıza detay, düzenle, müdahale, çözüm raporu | — | kritikAriza genişletildi |
| Güvenlik denetimi listesi ve planlama | kritikUyari, guvenlikPlani | — |
| Şirket kullanıcı listesi, yeni, detay | kullaniciOlusturma | panelAyarlarVeKullaniciDetayi |
| Platform genel bakış, şirket detayı | basariliGiris oturumu kontrol ediyordu | platformSayfalari |
| Şirket listesi ve oluşturma | askidaAudit, sirketVeIlkYonetici | — |
| Abonelik, finans | abonelikKotasi, odemeTekrari | — |
| Platform kullanıcı listesi, yeni, detay, düzenle | sonYoneticiAudit, rolVeYetki | platformSayfalari |
| Sistem izleme, işlem geçmişi, sistem ayarları | — | platformSayfalari |

Uygunluk testi şirket yöneticisinin gerçek denetim kaydından öneriyi gördüğünü, onay öncesi verinin değişmediğini, onay sonrası geçmiş ve PostgreSQL kararını kontrol eder. Çözüm raporu için izole veri hazırlanır. Müdahalenin kaydedilmesi bu senaryonun kapsamı dışındadır.

FULL A/B 20+14, FAST 10+9. FAST, uygunluk onayını da içeren bir alt kümedir. CI ve panel alt sınırları 130 birim, 60 entegrasyon, 34 Selenium. FAST tam yöntem eşleşmesini arar.
