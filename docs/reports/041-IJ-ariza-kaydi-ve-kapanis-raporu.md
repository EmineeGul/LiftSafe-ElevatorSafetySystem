# PDD-041-I/J – Arıza Kaydı ve Nihai Kapanış

[Prompt](../prompts/041-IJ-ariza-kaydi-ve-kapanis.md) · [Modül raporu](041-yeni-ariza-kaydi-modulu-raporu.md) · 24.12.2026 · **Açık**

## I – Kayıt

Yeni Arıza Kaydı formu POST /api/arizalar üzerinden belgesiz JSON veya belgeli multipart gönderir. Form başına bir istek kimliği kullanılır. Gönderim sürerken düğmeler kilitlenir. Kritik kayıt ikinci onayı bekler. Hata durumunda alanlar ve ekler korunur. Başarıda liste açılır ve numara gösterilir. Detay işlemi pasif kalır.

İlk API doğrulamasında kayıt controller’ının ortak hata yönetimine dahil olmadığı görüldü. Eşleme düzeltildi ve hatalı girişlerde 400 doğrulandı. Kaynak ve kanal seçenekleri aynı şirket sorgusunda birleştirildi.

## J – İzole kabul kontrolleri

PostgreSQL 17 üzerinde boş kümede Flyway V1–V11 uygulandı ve validate geçti. İki şirket, iki yönetici, iki teknisyen, dört asansör ve iki bakım yalnızca geçici ortamda kullanıldı. İlk hazırlıkta geçici bakım verisi V7 plan kimliği şartını karşılamadı. Doğrulama verisi gerçek şablonla düzeltildi. Migration dosyaları değiştirilmedi.

| Kontrol | Doğrulanan sonuç |
|---|---|
| Chrome | Boş form engellendi. Bakım çakışması gösterildi. Yeni zamanda teknisyen seçimi, kritik onaydan geri dönüş, PNG ile kayıt, başarı mesajı ve listede Kuyu ve Makine Dairesi görüldü. |
| Hata ve yeniden deneme | Geçersiz PNG reddedildi. Başlık ve ek korundu. Ek kaldırılınca normal öncelikli personelsiz kayıt tamamlandı. |
| API doğrulamaları | Zorunlu alan, uzunluk, gelecek tespit, geçmiş müdahale, eksik süre/zaman çifti, gerekçesiz yüksek ve kritik öncelik reddedildi. |
| Erişim | Yetkisiz istekler, farklı şirketin asansörü, teknisyeni ve bakımı, arşivlenmiş asansör ve yanlış arızaya ait dosya reddedildi. Diğer şirketin listesi boştu. |
| Eş zamanlılık | Aynı anahtarla altı paralel istek tek kayıt döndürdü. Aynı teknisyene iki eş zamanlı plan arasından biri kabul edildi. Bakım ve arıza çakışmaları 409 döndürdü. Bitiş anında yeni plan müsaitti. |
| Belgeler | PNG ön izleme ve indirme başlıkları ile içerik karşılaştırıldı. JPG, JPEG ve PDF baytları indirme sonrasında eşleşti. Belgeli tekrar tek ek üretti. |
| Geri alma | İlk geçerli PNG ardından bozuk içerik, uyumsuz uzantı, yanlış MIME ve 10 MB üstü dosya ayrı isteklerde reddedildi. Arıza, geçmiş, ek ve büyük nesne sayıları değişmedi. Son durumda 6 arıza, 6 geçmiş satırı, 5 ek, 5 büyük nesne ve 0 sahipsiz nesne vardı. |
| İş kuralları | İlk üç kayıt için liste, toplam ve kategori sayısı eşleşti. Tüm arızalar MUDAHALE_BEKLIYOR, müdahale başlangıcı boştu. İşlem kullanıcısı ve zamanı doğrulandı. Bakımlar PLANLANDI ve uygunluklar KOSULLU kaldı. |

## Kapanış engeli

Backend derlemesi ve frontend build başarılı. Tek mvn.cmd test çalıştırması BUILD FAILURE verdi. Surefire 3.5.6 kapsamında 19 XML, 369 test, 367 başarılı, 1 başarısız, 1 hata, 0 atlanan.

- BakimGuncellemeTest.kendiKaydiniHaricTutupSureyiHesaplar satır 190 ek arizaIleMesgul çağrısını doğrulamadığı için başarısız oldu.
- BakimPlanlamaServisiTest.duzelticiBakimPlanlar yeni çakışma sorgusuna karşılık gelen JDBC yanıtını tanımlamadığından Mockito PotentialStubbingProblem verdi.

İki mevcut testin beklentileri bakım ve arıza çakışması kontrolüyle uyumlu hale getirilmeli ve testler yeniden doğrulanmalı. Yeni test yazılmadı, testler değiştirilmedi veya tekrarlanmadı.

## Süreçler

Başlangıçta 8085 ve 5175 boştu. Node doğrulayıcısı Java’yı Check.java üzerinden SpringApplication ile, Vite’ı doğrudan Node CLI ile başlattı. Maven ve npm sunucu başlatıcısı olarak kullanılmadı. PID, başlangıç zamanı, üst ve alt süreçler Windows süreç tablosundan kontrol edildi.

| Doğrulayıcı PID | Java PID · yerel başlangıç | Vite PID · yerel başlangıç | Sonuç |
|---|---|---|---|
| 32332 | 22436 · 16:07:55 | — | Kapandı |
| 13708 | 49076 · 16:08:36 | — | Kapandı |
| 4400 | 18852 · 16:09:29 | 42324 · 16:09:44 | Kapandı |
| 47944 | 53948 · 16:10:42 | 52660 · 16:11:01 | Kapandı |

Geçici PostgreSQL PID’leri 20236, 38608, 3104, 53032 ve 54264 kapandı. İlk pg_ctl bekleme süresi dolduğunda temizleme çalıştı. Chrome PID’leri 52812 ve 53336 kapandı. Geçici dizinler temizlendi. Vite kilidi kalmadı. Son kontrolde 8085 ve 5175 boştu.
