# PDD-030 – Bakım Yönetimi ve Listeleme Unit Testleri

[Özgün prompt](../prompts/030-bakim-yonetimi-ve-listeleme-unit-testleri.md) · [Metot envanteri](../testing/02-unit-test-envanteri.md) · [PDD-029](029-bakim-yonetimi-ve-listeleme-modulu-raporu.md)

## Amaç ve kapsam

PDD-029’un şirket izolasyonu, filtreler, sayaçlar ve arşiv engeli için Java davranışlarını JUnit 5 ve Mockito ile sınadık. BakimController, BakimServisi, BakimRepository, Bakim, OturumBilgisi, AsansorServisi, AsansorRepository, AsansorApiException ve V6 incelendi. Production kodu değiştirilmedi.

- Yeni BakimServisiTest beş sorgunun şirket ve gün aktarımını, 31 Aralık UTC ile 1 Ocak İstanbul sınırını, sayfalama ve filtre doğrulamasını kapsıyor. Ortak yetki kontrolü liste üzerinden sınandı. Reddedilen istekler repository’ye ulaşmadı.
- Yeni BakimRepositoryTest gerçek Java sorgu kurulumunu, sayfa hesabını, grup toplamlarını, farklı asansör sayısını, yıl geçişini ve seçeneklerin ayrılmasını mock JDBC ile sınadı. Durum ve gün hesabı SQL içinde. Dashboard aynı API’leri frontend üzerinden kullanıyor. Ayrı Java hesaplaması bulunmadı.
- AsansorArsivServisiTest genişletildi. Mevcut başarılı yol korundu. Açık bakım için tek boolean döndüğünden ret testi tek senaryodur. İlk denemede mevcut yardımcı metot kullanıcı referansı okunmasını da engellediği için yeni test başarısız oldu. Yeni test 409 yanıtını, durum ve tarihleri ve persist çağrısı yapılmadığını doğrudan doğruluyor.

## Sonuç

19 Aralık 2026 tarihinde backend dizininde `mvn.cmd test` sonucu **BUILD SUCCESS**. Surefire 3.5.6 toplam 217 çalıştırma, 217 başarılı, 0 failures, 0 errors, 0 skipped bildirdi. Yeni 11 metodun 2’si parametreli (3 + 6 girdi), 9’u tekil. Önceki XML raporlarındaki 199 sınıf ve test adı çiftinin tamamı son raporlarda bulundu. Kod kapsamı ölçülmedi.

| Test sınıfı | Önceki | Yeni | Toplam |
|---|---:|---:|---:|
| BakimServisiTest | 0 | 11 | 11 |
| BakimRepositoryTest | 0 | 6 | 6 |
| AsansorArsivServisiTest | 33 | 1 | 34 |
| Diğer 11 sınıf | 166 | 0 | 166 |
| **Toplam** | **199** | **18** | **217** |

## Production bulgusu

AsansorServisi.sirketKimligi şirket nesnesi yoksa 403 üretir ancak SirketBilgisi.id null ise null döndürür. BakimServisi bunu long değerine dönüştürürken NullPointerException oluşabilir. Bu, kod incelemesinde görülen bozuk oturum riskidir. Gerçek JWT ile oluşabilirliği doğrulanmadı. Ortak kontrolde null şirket kimliğinin de 403 ile reddedilmesi önerilir.

## Entegrasyon aşaması

Mockito gerçek PostgreSQL filtreleme, sıralama veya satır dönüşümünü kanıtlamaz. Sunucu, Spring Boot context, Flyway veya gerçek HTTP kullanılmadı.

PostgreSQL üzerinde iki şirketle yabancı asansör ve personel filtrelerini, arşivli geçmişi, pasif seçenek etiketlerini, Satir eşlemesini ve tamamlanmamış işlerde null sonuç ve gerçekleşme tarihini doğrula. V6 için şirket içi tekillik, birleşik yabancı anahtarlar ve tarih kısıtlarını sına (DR-05).

Dün, bugün ve yarın için PLANLANDI → GECIKTI geçişini, işaretli gün farkını, DEVAM_EDIYOR durumunun korunmasını ve kapalı işlerin gecikme dışında kalmasını denetle. Yaklaşan işlerde 0 ve 6 dahil, −1 ve 7 hariç sınırlarını, boş sonucu, tarih/id sırasını ve arşivli ya da başlamış işlerin dışlanmasını sına. Arşiv engelini planlı, gecikmiş ve devam eden işler ile yalnız tamamlanmış veya iptal edilmiş geçmiş için ayrı ayrı doğrula.

SQL gruplarında tekil durum, arşiv istisnaları ve farklı asansör sayısını kontrol et. Altı ayın boş aylarını, plan, gecikme ve bitiş aylarını ve arşivli geçmişi karşılaştır. HTTP/JWT, Spring Security filtre zinciri, hatalı enum ve sıralama dönüşümleri ayrıca sınanmalı.
