# [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) · Asansör arşivi geliştirme raporu

18 Aralık 2026 · FR-11–14. Amaç bakım hizmeti biten asansörleri geçmişiyle saklamak ve yeniden hizmete alabilmektir.

## Dosyalar

- Yeni dosyalar arasında özgün prompt, bu rapor, V5__asansor_arsivi.sql, dto/Arsiv.java, components/asansor/ArsivIslemleri.jsx ve styles/arsiv.css bulunur.
- Backend değişiklikleri application.properties, GuvenlikYapilandirmasi, Asansor, AsansorController, AsansorServisi, AsansorDosyaServisi, AsansorSorgulari, AsansorRepository, AsansorListeSatiri ve AsansorIstatistikYaniti dosyalarındadır.
- Frontend değişiklikleri SirketAdminLayout, AsansorServisi.js, DashboardSayfasi, AsansorYonetimiSayfasi, AsansorDetaySayfasi, AsansorDuzenlemeSayfasi, AsansorTablosu, AsansorIstatistikleri, FotografBelgelerSekmesi ve IslemGecmisiSekmesi dosyalarındadır.
- Belgelerde prompt, rapor ve test indeksleri, gereksinimler 02/04/05, veritabanı 01–04, asansör modülü README ve test matrisi 04 güncellendi.

## Veri ve iş kuralları

[V5](../../backend/src/main/resources/db/migration/V5__asansor_arsivi.sql) durum alanını genişletir, arşiv alanları, tutarlılık kontrolü, kullanıcı FK ve indeksler ekler. Dosya FK’leri RESTRICT oldu. Gelecekteki silme denetimi asansör FK’sından bağımsız tasarlandı.

Oturumdan SIRKET_ADMIN ve şirket kimliği doğrulanır. Asansör şirket kapsamında kilitlenir ve sürüm kontrol edilir. Arşivlenmiş kayıtta düzenleme ve dosya değişiklikleri engellenir. Fotoğraf, belge, geçmiş, kod ve uygunluk korunur. Arşivleme ile geri yükleme geçmişe yazılır. Geri yükleme önceki aktif veya pasif durumu getirir ve güvenliğin yeniden değerlendirilmesini ister.

Toplam, arşiv dışındaki aktif ve pasif kayıtların toplamıdır. Aktif bunun alt kümesidir. Arşiv ayrı sayılır ve bakım sayaçlarına girmez. `liftsafe.asansor.arsiv.saklama-suresi-gun` varsayılanı 365 gündür. Sıfır aynı anda değerlendirmeye izin verir. Negatif, sayısal olmayan veya 3.650.000 günü aşan değerler reddedilir. Son tarih kayıt anında hesaplanır.

Süre dolunca otomatik silme yapılmaz. Yasal ve sözleşmesel yükümlülükler doğrulanamadığından kalıcı silme kapalıdır. İlişkili dosyalar ve geçmiş korunur. İleride silme açılırsa yükümlülük kanıtı ve ilişkili kayıt politikası doğrulanmalı, aynı transaction içinde bağımsız denetim satırı yazılmalıdır. Açık iş emri ve görev modeli yoktur. Bu modüller geldiğinde arşivlemeden önce devam eden işler kontrol edilmelidir.

## API

`/api/asansorler` altında aşağıdaki işlemler kullanılır.

| İşlem | Sözleşme |
|---|---|
| PATCH /{id}/arsivle | JSON surum, neden, aciklama |
| GET /arsiv | arama, tarih (YYYY-MM-DD), neden, doldu, sirala, yon, sayfa (0 tabanlı), boyut |
| GET /{id} | Mevcut detay içinde asansor.arsiv |
| PATCH /{id}/geri-yukle | JSON surum |
| GET /{id}/silme-uygunlugu | uygun ve engel |
| DELETE /{id} | JSON surum, kod, neden, onay. Doğrulanmış istek de mevcut politikada 409 alır. |

## Doğrulama

`mvn.cmd package` başarılı. 113 test, 0 hata, 0 başarısız, 0 atlanan. liftsafe-0.0.1-SNAPSHOT.jar üretildi. `npm.cmd run build` başarılı, 69 modül işlendi.

Mevcut 113 birim testi geçti. Yeni arşiv birim testleri yazılmadı. Geçici Java kontrolünde yapay entity ve Mockito bağımlılıklarıyla AKTIF ve PASIF dönüşleri, aynı kimlik, 365 gün, boş Diğer açıklaması, tekrar arşivleme, düzenleme engeli, oturumsuz ve kapsamda bulunmayan kayıt, arşiv dışı ve süre öncesi/sonrası silme reddi ile dört geçmiş yazma çağrısı doğrulandı.

PostgreSQL için izole initdb çalıştırmasını Windows Uygulama Denetimi engelledi. V5 çalıştırılmadı. Tarayıcı, HTTP, gerçek şirketler arası izolasyon, dosya bütünlüğü, liste ve sayaçlar uçtan uca doğrulanmadı. Sonraki aşamada bu senaryolar, kod tekilliği, eşzamanlılık, tarih sınırı, yapılandırma değişikliği, filtreler ve transaction geri alma test edilmelidir.
