# PDD-050 · JUnit ve JaCoCo

[Özgün prompt](../prompts/050-junit-jacoco.md) · 26.12.2026

| Ölçüm | Önce | Sonra |
| --- | ---: | ---: |
| PASS / FAIL / ERROR / SKIP | 384 / 0 / 1 / 0 | 419 / 0 / 0 / 0 |
| Satır | 1611/2901 (%55,53) | 1838/2901 (%63,36) |
| Dal | 869/1702 (%51,06) | 1016/1702 (%59,69) |
| Komut | 12088/22255 (%54,32) | 14281/22255 (%64,17) |

Başlangıçta KimlikDogrulamaServisiTest.dogruBilgilerleGirisOturumVeJwtDonmeli hata verdi. PDD-049-C sonrası başarılı giriş kaydı için Mockito dönüşü eksikti. Hazırlık düzeltildi. Başarılı ve hatalı girişte kayıt davranışı doğrulandı. Üretim kodu değişmedi.

34 yeni JUnit senaryosu (parametreli çalıştırmalar dahil)

- PDD-047 · DenetimPlanlamaServisiTest (12) yetki, şirket, personel, ilişkili kayıtlar, sürüm, zorunlu kapsam, belge ve boyut sınırı.
- PDD-049 · ProfilServisiTest (10) kritik tercihler, doğrulama, şirket ve hesap kapsamı, çakışma, güvenlik özeti ve fotoğraf.
- PDD-046 · DenetimServisiTest (4) tarih sınırları, uyarı sırası, iptaller ve aktarım.
- PDD-045 · ArizaDuzenlemeServisiTest (5) kapalı kayıt, asansör, öncelik ve personel değişikliği.
- PDD-044 · Pdd044MudahaleTest (3 yeni) açık kritik bulgu, başarısız kontrol ve geçerli kapanış.
- PDD-048 yalnızca frontend değişikliği içerdiğinden JUnit senaryosu eklenmedi.

JaCoCo 0.8.13 proje XML sayaçları kullanıldı. Başlangıçta rapor üretimi için hata sonrası devam edildi. İlk ölçüm ayrı kopyada tekrarlandı, CSV dosyaları birebir eşleşti. Son çalıştırmada hata toleransı kapalıydı. Veritabanı davranışı ve HTTP güvenlik zinciri birim testleriyle doğrulanmadı. Entegrasyon, Selenium, migration, sunucu ve Git işlemi yapılmadı.

Backend dizininde son ölçümü tekrarlamak için

```powershell
mvn.cmd -B org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report "-Dtest=com.liftsafe.unit.**.*Test,com.liftsafe.service.DosyaBicimiTest,com.liftsafe.config.GuvenlikYapilandirmasiTest" "-Djacoco.append=false"
```

Yerel raporlar backend/target altında pdd050-baseline/target/site/jacoco/index.html ve site/jacoco/index.html dosyalarındadır.
