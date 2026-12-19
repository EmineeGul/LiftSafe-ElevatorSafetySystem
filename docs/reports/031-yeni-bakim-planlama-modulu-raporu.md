# PDD-031 – Yeni Bakım Planlama Modülü

19 Aralık 2026 · [Özgün prompt](../prompts/031-yeni-bakim-planlama-modulu.md) · [Gereksinim matrisi](../requirements/05-izlenebilirlik-matrisi.md) · [Veri sözlüğü](../database/03-veri-sozlugu.md)

## Amaç ve dosyalar

FR-16, NFR-08, BR-08 ve DR-06 kapsamında şirket yöneticisi tek ekranda asansör, sorumlu, zaman aralığı, kapsam ve isteğe bağlı referans belgelerini seçerek bakım planlar.

- frontend/src altında yeni pages/YeniBakimPlanlamaSayfasi.jsx, hooks/useBakimPlanlama.js, components/bakim altında PlanSecimleri.jsx, PlanBelgeleri.jsx, PlanOzetleri.jsx ve styles/yeni-bakim-planlama.css.
- Güncellenen frontend dosyaları layouts/SirketAdminLayout.jsx, pages/BakimYonetimiSayfasi.jsx, pages/AsansorDetaySayfasi.jsx, components/dashboard/HizliIslemler.jsx, hooks/useBakimListeleme.js ve services/BakimServisi.js.
- backend/src/main/java/com/liftsafe altında yeni dto/BakimPlani.java, controller/BakimPlanlamaController.java, service/BakimPlanlamaServisi.java ve repository/BakimPlanlamaRepository.java. Güncellenen sınıflar service/AsansorServisi.java ve exception/AsansorHataYonetimi.java.
- [V7 migration](../../backend/src/main/resources/db/migration/V7__yeni_bakim_planlama_altyapisi.sql) eklendi. V1–V6 korunuyor. Test kaynakları, Jenkinsfile ve tasarım arşivi değiştirilmedi.
- docs ana dizini ve prompt/rapor indeksleri, mimari 02–03, gereksinimler 02–05, veritabanı 02–04, bakım ve asansör modülleri ve test belgeleri 03–05 güncellendi.

## REST sözleşmesi

| Yöntem | /api/bakimlar altındaki yol | İşlev |
|---|---|---|
| GET | /planlama/asansorler | Aktif asansörler, ana fotoğraf kimliği, periyodik tarih ve ilk açık görev |
| GET | /planlama/asansorler/{id}/ilk-gorev | Şirket ve asansör kapsamındaki en erken açık görev tarihi |
| GET | /planlama/personeller | Aktif TEKNISYEN ve açık görev sayısı |
| GET | /planlama/kontrol-listeleri?asansor=…&tur=… | Uyumlu ortak şablonlar ve kategoriler |
| POST | /planlama/musaitlik-kontrolu | Asansör çakışması, dolu personel kimlikleri ve seçilen teknisyenin günlük işleri |
| POST | Ana yol | multipart/form-data içinde plan JSON ve sıralı belgeler. HTTP 201 yanıtında id, numara, baslik, tarih ve durum |

Mevcut JWT zinciri etkin kullanıcıyı, şirketi ve rolleri yeniden okur. SIRKET_ADMIN rolü gerekir. Şirket ve aktör oturumdan alınır. PDD-030 bulgusu doğrulandı. AsansorServisi.sirketKimligi artık şirket nesnesindeki null kimliği de 403 ile reddeder. Form hataları 400, çakışma 409, desteklenmeyen dosya türü 415 ve multipart boyut aşımı 413 dönebilir.

## Kayıt ve veri bütünlüğü

- bakimlar tablosuna istek_id, bakim_basligi, planlanan_baslangic_saati, tahmini_bitis_saati, tahmini_sure_dakika, ozel_talimatlar, sablon_id ve sablon_kopyasi eklendi. Eski kayıtlara değer atanmadı. Yeni planlarda başlık 1–160, talimat en çok 1000 karakterdir.
- PostgreSQL bakim_numara_sirasi ortak sıra değerinden BKM-0001 biçiminde numara üretir. V6 ile örtüşen şirket numaraları atlanır. UNIQUE son denetimdir. İptal edilen işlemler veya başka şirketler nedeniyle boşluk olabilir. Aynı aktör ve istek UUID’si için mevcut yanıt döner. İstemci form değişince yeni UUID kullanır.
- Europe/Istanbul Clock ile geçmiş zaman reddedilir. Aynı gün başlangıçtan sonra bitiş gerekir. Süre sunucuda dakika olarak hesaplanır. PLANLANDI ve DEVAM_EDIYOR için başlangıç dahil, bitiş hariç aralıklar kullanılır. Geciken plan açıktır. Saati bilinmeyen eski açık iş aynı kaynak için tüm günü kapatır.
- READ COMMITTED altında önce aktif asansör, sonra aktif teknisyen kilitlenir. Rol ilişkisi de paylaşım kilidi alır. Kilitler alındıktan sonra günün işleri yeniden sorgulanır. Arşivleme aynı asansör satırını kilitler. Doğrudan SQL ile yazacak başka sistemler bu protokolü uygulamazsa zaman çakışmasını engelleyen bağımsız bir veritabanı kısıtı yoktur.
- bakim_sablonlari altı ortak örneği kategori ve maddelerle JSONB olarak tutar. Tür ve asansör uyumu kayıt sorgusunda yeniden aranır. Plan, şablonun sürümünü ve tamamını kopyalar. Örnekler resmî standart değildir. Saha kullanımından önce yetkili teknik uzman doğrulamalıdır.
- bakim_belgeleri şirket ve bakım bileşik anahtarına bağlı bytea referans belgeleridir. En fazla beş dosya, tekil ve toplam 10 MiB. Dosya adı temizlenir, uzantı ve imza DosyaBicimi ile doğrulanır, bildirilen MIME ile karşılaştırılır. PDF, JPEG ve PNG kabul edilir. Geçici ön izleme adresleri serbest bırakılır. Kayıt sonrası belge yönetimi ekranı eklenmedi.
- Plan, şablon, belgeler ve bakim_islem_gecmisi aynı transaction içindedir. BAKIM_PLANLANDI olayı kullanıcı, işlem zamanı ve açıklama ile null durumdan PLANLANDI durumuna geçişi kaydeder. Başlama, tamamlanma, sonuç ve iptal bilgileri boştur.

## Ekranlar

#/bakimlar/yeni mevcut panel, menü seçimi ve ayrılma onayını kullanır. Aramalar şirkete ait seçenekler içinde yapılır. Önceki müsaitlik istekleri iptal edilir. Çizelge yalnız açık bakım görevlerini gösterir. İzin, vardiya ve uzmanlık bilgisi üretilmez. İlişkili arıza, güvenlik bulgusu ve takvim pasiftir.

Başarıda liste numarayla aranır. Liste ve Dashboard mevcut özet, performans ve yaklaşan bakım sorgularını yeniden yükler. Asansör detayında ilk açık görev MIN(planlanan_tarih) ile türetilir. Düzeltici işler periyodik sonraki_bakim değerini değiştirmez. Son bakım, son denetim ve uygunluk korunur.

## Doğrulama

| Kontrol | Gözlenen sonuç |
|---|---|
| mvn.cmd test | BUILD SUCCESS. 217 çalıştırma, 217 başarılı, failures 0, errors 0, skipped 0 |
| mvn.cmd package -DskipTests | Testler ayrı çalıştırıldı. JAR paketi BUILD SUCCESS |
| npm.cmd run build | Vite üretim derlemesi başarılı, 82 modül |
| PostgreSQL 17.9 ve Flyway | Geçici boş şemada V1–V7 başarılı. İkinci şemada V6’ya yapay kayıt eklenip V7 uygulandı. Numara korundu, başlık, başlangıç saati ve personel null kaldı |
| HTTP ve JWT | Gerçek giriş ve multipart kayıt başarılı. Diğer şirketin asansörü veya teknisyeni, arşivli asansör, uyumsuz şablon, boş başlık ve ters saat 400 aldı |
| Geri alma ve tekrar | Hatalı PDF imzası 415, ardından toplam sıfır. Aynı UUID iki kez aynı kayıt kimliğini verdi |
| Eşzamanlı istekler | Aynı teknisyen ve ayrı asansörler ile aynı asansör ve ayrı teknisyenler için her çiftte bir 201 ve bir 409. 09.00–11.00 sonrasında 11.00 başlangıcı kabul edildi |
| Arşivleme | Açık bakımda arşivleme 409 aldı. Eşzamanlı başka denemede arşivleme 204, planlama 400 aldı |
| Chrome 1440 × 900 | Yerel üretim paketi ve gerçek Spring Boot API ile giriş, seçimler, çakışma, müsaitlik, 90 dakika, şablon, kayıt, listede numara, Dashboard yaklaşan işler, hızlı işlem ve vazgeçme onayı doğrulandı. Yatay taşma görülmedi |
| SQL son kontrolü | 4 plan, 4 geçmiş satırı, 1 belge. Şablon sürümü 1, süreler 120, 60, 60, 90 dakika. Sonuç ve gerçek başlangıç null |

Yalnız izole yapay veriler kullanıldı. İlk tarayıcı denemelerinde yerel ağ erişimi ve kontrol seçicisi sorunları giderildi. Son doğrulamada gerçek API kullanıldı. Vite geliştirme sunucusu açılmadı. Geçici üretim paketi sunucusu Node üzerinden çalıştı.

| Spring Boot PID | Başlangıç UTC | Üst PowerShell | Node alt süreç | Son durum |
|---|---|---|---|---|
| 34748 | 08:20:54 | 18132 | 22168 | Kapandı |
| 32248 | 08:21:58 | 26848 | 29424 | Kapandı |
| 33092 | 08:22:58 | 7488 | 21560 | Kapandı |
| 32676 | 08:23:44 | 8828 | 19268 | Kapandı |
| 25484 | 08:26:12 | 2268 | 14572 | Kapandı |

19 Aralık 2026 tarihli çalıştırmalarda java @cp.txt Deneme uygulama bağlamını 8085 üzerinde açtı, node backend/target/pdd031/dene.cjs kontrolleri yürüttü. Son üç Node süreci 5175 üzerinden paketi sundu. Bağlamlar normal kapandı. PID 7488 daha sonra başka bir Windows hizmetine atanmıştı, müdahale edilmedi. Süreç tablosunda ilgili alt süreç kalmadı. Geçici veritabanları ve doğrulama dosyaları kaldırıldı. 8085 ve 5175 boş.

## Sınırlar ve sonraki testler

Denemeler tüm eşzamanlılık sıralamalarını veya yüksek yükü kanıtlamaz. Canlı veritabanına migration uygulanmadı. Tarayıcıda her dosya türü, sürükle bırak ve tüm ekran boyutları ayrı ayrı denenmedi. Görsel karşılaştırma piksel düzeyinde yapılmadı. Asansör ve teknisyen araması mevcut şirket listesini istemcide süzer. Çok büyük listelerde sunucu araması gerekebilir.

PDD-032 için sabit İstanbul saatiyle dün, bugün, geçmiş dakika, bitiş eşitliği ve gün aşımı sınırlarını, bitişik ve kesişen aralıkları, saatsiz V6 işlerini ve kapalı durumları sına. Şirket nesnesinde null kimlik için 403 ve sıfır repository çağrısı regresyonu ekle. Yabancı şirket, pasif veya arşivli asansör, uygunsuz ama aktif asansör, pasif teknisyen, rol, şablon uyumu, istek kimliği tekrarı, başlık ve talimat sınırları, dosya sayısı, toplam boyut, MIME, imza ve geçmiş yazımını doğrula. Gerçek kilit, arşiv yarışı, rollback ve Flyway kontrollerini entegrasyon düzeyinde ayrıca otomatikleştir.
