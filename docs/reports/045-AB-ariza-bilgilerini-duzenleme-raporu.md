# Arıza Bilgilerini Düzenleme

[PDD-045-A/B](../prompts/045-AB-ariza-bilgilerini-duzenleme.md) · 25.12.2026 · PDD-045 açık

## A · Ekran

Açık arızaların detayından `#/arizalar/:id/duzenle` rotasına geçilir. İki Stitch görseli yerleşim ve eski/yeni değer karşılaştırması için referans alındı. Bakım düzenleme kartları ve fark listesi ortaklaştırıldı. Kimlik kartı, %70/%30 düzen, dar ekranda tek sütun, belge görüntüleme, plan ve personel müsaitliği, gerekçeler, sağ özet ve sabit işlem çubuğu eklendi. Güncelleme düğmesi pasif. Onay ve kayıt akışı bağlanmadı.

## B · Backend

`PUT /api/arizalar/{id}` sürüm, bilgiler (istekId dahil mevcut kayıt DTO'su), gerekçe ve personel değişikliğinde personelGerekcesi alır. Yeni sürümü döndürür. Öncelik değişikliğinde ve yüksek ya da kritik öncelikte oncelikGerekcesi gerekir. Aynı arıza personelin çakışma hesabından çıkarılır.

Şirket yöneticisi ve şirket kapsamı, satır kilidi, sürüm ve açık durum kontrol edilir. Fiili başlangıç ya da teknik işlem varsa asansör değiştirilemez. Numara, durum, fiili zaman, teknik kayıtlar, bulgular, kanıtlar ve asansör uygunluğu güncelleme kapsamı dışındadır.

V10 geçmiş satırını korur ve yalnız mevcut açıklamayı yazar. V15 mevcut tetikleyici işlevini güncelleyerek gerekçe ve alan farklarını aynı geçmiş satırına ekler. Yeni tablo oluşturulmadı. Migration uygulanmadı.

## Doğrulama

`mvn.cmd -o compile` ve `npm.cmd run build` birer kez başarılı oldu. Unit test, tarayıcı ve veritabanı doğrulaması yapılmadı. Birebir görsel uyum doğrulanmadı. Sunucu başlatılmadı. C aşamasına geçilmedi.
