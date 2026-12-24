# Geçmiş yerel test sonuçları

Kaynak — [PDD-022](../prompts/022-gelistirme-raporlari-ve-izlenebilirlik.md) içinde kullanıcının sağladığı geçmiş Codex raporu. Bu bölüm PDD-022 sırasında derlenen tarihsel sonuçları içerir.

1. PDD-013 · Kimlik doğrulama 26/26 başarılı.
2. PDD-016 · 9 yeni testle 35/35 başarılı.
3. PDD-021 · 78 yeni testle 113/113 başarılı.

| Sınıf | Mevcut metot | Geçmiş çalıştırma |
|---|---|---|
| GuvenlikYapilandirmasiTest | 7 | 7 |
| KimlikDogrulamaServisiTest | 8 | 8 |
| KullaniciServisiTest | 11 | 11 |
| AsansorServisiTest | 28 | 30 |
| AsansorDosyaServisiTest | 23 | 35 |
| AsansorGuncellemeIstegiTest | 5 | 14 |
| DosyaBicimiTest | 4 | 8 |

Toplam 86 metot. PDD-021 Maven kaydı `Tests run: 113, Failures: 0, Errors: 0, Skipped: 0` · BUILD SUCCESS. %100 test başarısı %100 kod kapsamı anlamına gelmez. JaCoCo yüzdesi ve Jenkins sonucu doğrulanmadı.

## [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · [Test raporu](../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md)

18 Aralık 2026 · Backend dizininde `mvn.cmd test` · BUILD SUCCESS

`Tests run: 199, Failures: 0, Errors: 0, Skipped: 0`

Önceki 7 sınıfta 113/113, yeni 5 sınıfta 86/86 başarılı. Yeni 31 metodun 22 tanesi parametreli, 9 tanesi tekil. Parametreli metotlar 77 kez çalıştı. Toplam 117 test metodu ve 199 başarılı çalıştırma var. Kod kapsamı ölçülmedi.

| Sınıf | Metot | Parametreli metot | Önceki çalıştırma | Yeni çalıştırma | Toplam |
|---|---:|---:|---:|---:|---:|
| AsansorArsivDosyaTest | 2 | 2 | 0 | 7 | 7 |
| AsansorArsivIstegiTest | 4 | 2 | 0 | 21 | 21 |
| AsansorArsivPolitikasiTest | 7 | 6 | 0 | 16 | 16 |
| AsansorArsivServisiTest | 12 | 9 | 0 | 33 | 33 |
| AsansorArsivSorguTest | 6 | 3 | 0 | 9 | 9 |
| AsansorDosyaServisiTest | 23 | 9 | 35 | 0 | 35 |
| AsansorGuncellemeIstegiTest | 5 | 3 | 14 | 0 | 14 |
| AsansorServisiTest | 28 | 1 | 30 | 0 | 30 |
| DosyaBicimiTest | 4 | 1 | 8 | 0 | 8 |
| GuvenlikYapilandirmasiTest | 7 | 0 | 7 | 0 | 7 |
| KimlikDogrulamaServisiTest | 8 | 0 | 8 | 0 | 8 |
| KullaniciServisiTest | 11 | 0 | 11 | 0 | 11 |

## PDD-029 · 2026-12-19

Arşivleme mock doğrulaması güncellendikten sonra mvn.cmd test ve mvn.cmd package ayrı ayrı 199 test, 0 başarısızlık, 0 hata, 0 atlama ile tamamlandı. npm.cmd run build başarılı. Bakım testleri PDD-030 için planlandı. [Doğrulama kapsamı](../reports/029-bakim-yonetimi-ve-listeleme-modulu-raporu.md)

[PDD-030](../prompts/030-bakim-yonetimi-ve-listeleme-unit-testleri.md) · [Test raporu](../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md)

19 Aralık 2026 tarihinde backend dizininde `mvn.cmd test` sonucu **BUILD SUCCESS**. Surefire 3.5.6 toplam 217 çalıştırma, 217 başarılı, 0 failures, 0 errors, 0 skipped bildirdi. Yeni 11 metodun 2’si parametreli (3 + 6 girdi), 9’u tekil. Önceki XML raporlarındaki 199 sınıf ve test adı çiftinin tamamı son raporlarda bulundu. Kod kapsamı ölçülmedi.

| Test sınıfı | Önceki | Yeni | Toplam |
|---|---:|---:|---:|
| BakimServisiTest | 0 | 11 | 11 |
| BakimRepositoryTest | 0 | 6 | 6 |
| AsansorArsivServisiTest | 33 | 1 | 34 |
| Diğer 11 sınıf | 166 | 0 | 166 |
| **Toplam** | **199** | **18** | **217** |

## [PDD-031](../reports/031-yeni-bakim-planlama-modulu-raporu.md) · 19 Aralık 2026

mvn.cmd test ile mevcut 217 çalıştırma başarılı, failures 0, errors 0, skipped 0. Backend paketi ve React üretim derlemesi başarılı. İzole Flyway, gerçek HTTP/JWT, eşzamanlı kayıt ve Chrome doğrulamaları birim test sayısına dahil değildir.

## [PDD-032](../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md)

19 Aralık 2026 · Backend dizininde `mvn.cmd test` ile **BUILD SUCCESS**. Surefire XML toplamı 217 mevcut ve 24 yeni çalıştırma ile 241/241 başarılı. Failures 0, errors 0, skipped 0. Yeni 12 metodun 4’ü parametreli.

## [PDD-036](../reports/036-bakim-gerceklestirme-unit-testleri-raporu.md)

21 Aralık 2026 · `mvn.cmd test` · BUILD SUCCESS. Önceki yürütme sayısı 256. Yeni 15 test metodu (7 parametrik) ile 38 yeni yürütme eklendi. Surefire XML toplamı **294/294 başarılı**. Başarısız, hatalı ve atlanan test sayıları sıfır.

## [PDD-037-F/G/H](../reports/037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis-raporu.md)

22.12.2026 · Tek Maven test koşusu, 16 Surefire XML, 294 başarılı, 0 başarısız, 0 hatalı, 0 atlanan. Yeni test eklenmedi. Son kod izole PostgreSQL 17.9, Flyway V1–V9, gerçek API ve Chrome ile doğrulandı.

## [PDD-038](../reports/038-bakim-duzenleme-unit-testleri-raporu.md)

22.12.2026 · backend dizininde tek `mvn.cmd test` koşusu başarılı. Önceki 16 Surefire XML dosyasındaki 294 yürütmenin sınıfları, adları ve sonuçları korundu. BakimGuncellemeTest ile 16 metot (9 parametrik), 32 yürütme eklendi. 17 XML toplamında 326 başarılı, 0 başarısız, 0 hatalı, 0 atlanan.

## [PDD-039-G/H](../reports/039-GH-ariza-disa-aktarma-ve-kapanis-raporu.md)

23.12.2026 · İzole PostgreSQL 17, V1–V10, API, Chrome ve üç çıktı biçimi başarılı. Backend compile ve frontend build geçti. Tek Maven test koşusunda 17 Surefire XML toplamı 326 başarılı, 0 hata, 0 başarısız, 0 atlanan.

## [PDD-040](../reports/040-ariza-yonetimi-ve-listeleme-unit-testleri-raporu.md) · Kapalı

23.12.2026 · İlk Maven koşusu, 19 Surefire XML. 326 önceki + 43 yeni = 369 yürütme. 366 başarılı, 0 başarısız, 3 hatalı, 0 atlanan. Büyük sayfa ofseti, atanmamış personel ve filtreli aktarım testlerinde JDBC mock’u kayıt sayısı için null döndürdü. Bu üç teste 0L dönüşü eklendi. Son doğrulamada backend dizininde mvn.cmd test bir kez çalıştırıldı. BUILD SUCCESS. 19 Surefire XML dosyasında önceki 326 ve yeni 43 testin tamamı geçti. 369/369 başarılı, 0 hata, 0 başarısız, 0 atlanan. Üç Mockito düzeltmesi doğrulandı.

## [PDD-041-K](../reports/041-K-regresyon-duzeltmesi-raporu.md) · Kapalı

24.12.2026 · I/J sonucu 367/369. K düzeltmeleri sonrası tek mvn.cmd test çalıştırması BUILD SUCCESS. 19 Surefire XML, 369/369 başarılı, 0 başarısız, 0 hata, 0 atlanan.

## [PDD-042](../reports/042-yeni-ariza-kaydi-unit-testleri-raporu.md) · Kapalı

24.12.2026 · Tek mvn.cmd test çalıştırması BUILD SUCCESS. 20 Surefire XML raporunda eski 369 yürütmenin sınıf ve test adları korundu. 12 yeni metot, 14 yeni yürütme. 383/383 başarılı, 0 başarısız, 0 hata, 0 atlanan.
