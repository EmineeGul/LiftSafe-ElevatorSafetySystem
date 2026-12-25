# Form, personel, planlama ve belge entegrasyonu

[PDD-045-C/D](../prompts/045-CD-form-personel-planlama-belge.md) · 25.12.2026 · PDD-045 açık

## C · Form

Arıza detayı formu doldurur. Bildirim kaynağı ve kanal önerileri şirketin filtre seçeneklerinden gelir. Öncelik değişince gerekçe istenir. Kritik öncelikte uyarı gösterilir. Teknik notlar 1000 karakterle sınırlıdır. Alanları Kontrol Et düğmesi, POST `/api/arizalar/{id}/duzenleme-kontrolu` ile güncelleme kurallarını salt okunur işlemde uygular. Nihai güncelleme pasiftir.

## D · Personel, plan ve belgeler

Mevcut ve seçilen personel ayrı gösterilir. Değişiklik gerekçesi zorunludur. Müsaitlik kontrolü düzenlenen arızayı çakışmalardan çıkarır. Fiili başlangıç salt okunur, plan zamanı ve süre düzenlenebilir.

POST `/api/arizalar/{id}/belgeler` şirket ve yönetici yetkisini, sürümü ve açık durumu denetler. Ekler formdan bağımsız ve kalıcı olarak yüklenir. Formu geri almak yüklenmiş ekleri silmez. Mevcut dosya servisi içerik ve MIME denetimini yapar. Tek seferde en fazla beş JPG, JPEG, PNG veya PDF kabul edilir. Dosya başına üst sınır 10 MB. Yeni arıza ve düzenleme ekranları dosya seçicisini paylaşır. Geçmiş teknik kanıtlar yalnız ön izleme ve indirmeye açıktır.

## Doğrulama

`mvn.cmd -o compile` ve `npm.cmd run build` birer kez başarılı oldu. Migration oluşturulmadı veya uygulanmadı. Unit test, tarayıcı ve canlı API doğrulaması yapılmadı. Sunucu başlatılmadı. E aşamasına geçilmedi.
