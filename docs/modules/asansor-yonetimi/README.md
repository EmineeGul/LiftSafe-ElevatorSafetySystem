# Asansör yönetimi

Asansörleri listeler, kaydeder ve düzenler. Detayda ekler, ana fotoğraf ve işlem geçmişi yönetilir.

| Alan | Karşılık |
|---|---|
| Frontend | AsansorYonetimiSayfasi, YeniAsansorEkleSayfasi, AsansorDetaySayfasi, AsansorDuzenlemeSayfasi, AsansorServisi.js |
| Backend | AsansorController, AsansorServisi, AsansorDosyaServisi, AsansorDegisiklikleri, DosyaBicimi |
| [Veri modeli](../../database/02-erd.md) | asansorler → sirketler ve kullanicilar. asansor_fotograflari, asansor_belgeleri ve asansor_islem_gecmisi → asansorler |
| Yetki | SIRKET_ADMIN ve oturum şirketiyle eşleşme |
| [Promptlar](../../prompts/README.md) | PDD-012, PDD-014, PDD-015, PDD-016, PDD-018, PDD-020, PDD-021 |
| [Testler](../../testing/02-unit-test-envanteri.md) | AsansorServisiTest, AsansorDosyaServisiTest, AsansorGuncellemeIstegiTest, DosyaBicimiTest |
| Sınırlama | Gerçek eşzamanlı güncelleme ve geri alma doğrulanmadı. |

## API

| HTTP | Yol |
|---|---|
| POST | `/api/asansorler` |
| GET | `/api/asansorler` |
| GET | `/api/asansorler/{id}` |
| PUT | `/api/asansorler/{id}` |
| GET | `/api/asansorler/teknisyenler` |
| GET | `/api/asansorler/istatistikler` |
| POST | `/api/asansorler/{id}/fotograflar` |
| POST | `/api/asansorler/{id}/belgeler` |
| GET | `/api/asansorler/{id}/fotograflar` |
| GET | `/api/asansorler/{id}/belgeler` |
| GET | `/api/asansorler/{id}/fotograflar/{dosyaId}/icerik` |
| GET | `/api/asansorler/{id}/belgeler/{dosyaId}/icerik` |
| GET | `/api/asansorler/{id}/islem-gecmisi` |
| PUT | `/api/asansorler/{id}/fotograflar/{dosyaId}/ana` |
| DELETE | `/api/asansorler/{id}/fotograflar/{dosyaId}` |
| DELETE | `/api/asansorler/{id}/belgeler/{dosyaId}` |

## [PDD-027](../../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) · Arşiv

Asansör Yönetimi üzerinden `#/asansorler/arsiv` açılır. Tarih filtresi İstanbul gününü kullanır.

`/api/asansorler` altında aşağıdaki işlemler kullanılır.

| İşlem | Sözleşme |
|---|---|
| PATCH /{id}/arsivle | JSON surum, neden, aciklama |
| GET /arsiv | arama, tarih (YYYY-MM-DD), neden, doldu, sirala, yon, sayfa (0 tabanlı), boyut |
| GET /{id} | Mevcut detay içinde asansor.arsiv |
| PATCH /{id}/geri-yukle | JSON surum |
| GET /{id}/silme-uygunlugu | uygun ve engel |
| DELETE /{id} | JSON surum, kod, neden, onay. Doğrulanmış istek de mevcut politikada 409 alır. |

Oturumdan SIRKET_ADMIN ve şirket kimliği doğrulanır. Asansör şirket kapsamında kilitlenir ve sürüm kontrol edilir. Arşivlenmiş kayıtta düzenleme ve dosya değişiklikleri engellenir. Fotoğraf, belge, geçmiş, kod ve uygunluk korunur. Arşivleme ile geri yükleme geçmişe yazılır. Geri yükleme önceki aktif veya pasif durumu getirir ve güvenliğin yeniden değerlendirilmesini ister.

Toplam, arşiv dışındaki aktif ve pasif kayıtların toplamıdır. Aktif bunun alt kümesidir. Arşiv ayrı sayılır ve bakım sayaçlarına girmez. `liftsafe.asansor.arsiv.saklama-suresi-gun` varsayılanı 365 gündür. Sıfır aynı anda değerlendirmeye izin verir. Negatif, sayısal olmayan veya 3.650.000 günü aşan değerler reddedilir. Son tarih kayıt anında hesaplanır.

Süre dolunca otomatik silme yapılmaz. Yasal ve sözleşmesel yükümlülükler doğrulanamadığından kalıcı silme kapalıdır. İlişkili dosyalar ve geçmiş korunur. İleride silme açılırsa yükümlülük kanıtı ve ilişkili kayıt politikası doğrulanmalı, aynı transaction içinde bağımsız denetim satırı yazılmalıdır. Açık iş emri ve görev modeli yoktur. Bu modüller geldiğinde arşivlemeden önce devam eden işler kontrol edilmelidir.

## [PDD-028](../../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · [Birim test raporu](../../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md)

FR-11–14 için 31 metot ve 86 yeni çalıştırma başarılı. [Test eşlemesi](../../testing/04-gereksinim-test-izlenebilirligi.md) servis ve DTO doğrulamalarını açıklar. Gerçek sorgu, eşzamanlılık ve HTTP yetkilendirmesi entegrasyon aşamasındadır.

[PDD-030](../../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md) kapsamında açık bakım bildirildiğinde arşivlemenin 409 ile reddedildiği, durumun değişmediği ve geçmiş yazılmadığı doğrulandı.

[PDD-031](../../reports/031-yeni-bakim-planlama-modulu-raporu.md) asansör detayında en erken açık bakım görevini şirket ve asansör bazında gösterir. Bu değer PLANLANDI ve DEVAM_EDIYOR kayıtlarının en küçük plan tarihidir. Gecikmiş görev de görünür. Periyodik sonraki_bakim, son bakım, denetim ve uygunluk değişmez. Yeni plan yalnız aktif asansöre atanır. Açık iş arşivi engeller.
