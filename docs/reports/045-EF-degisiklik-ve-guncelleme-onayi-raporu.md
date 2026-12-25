# Dinamik karşılaştırma ve güncelleme onayı

[PDD-045-E/F](../prompts/045-EF-degisiklik-ve-guncelleme-onayi.md) · 25.12.2026 · PDD-045 açık

## E · Değişiklikler

Sağ panel ve onay tablosu aynı alan farklarını kullanır. Değişen alanlar vurgulanır. Form doğrulaması, müsaitlik ve bekleyen belgeler güncelleme düğmesini yönetir. Yalnızca gerekçe girilmesi veya aynı değerlerin gönderilmesi backend tarafında da reddedilir. Vazgeç ve geri al işlemleri kaydedilmemiş değişiklikler için onay ister. Daha önce yüklenen belgeler korunur.

## F · Onay

Salt okunur API kontrolünden sonra Stitch referanslı pencerede kimlik özeti, farklar, gerekçeler ve kritik öncelik uyarısı gösterilir. Onaylanan istek aynı sürümle PUT `/api/arizalar/{id}` üzerinden gönderilir. Şirket ve yetki denetimleri, satır kilidi ve sürüm kontrolü korunur. Hata formu sıfırlamaz. Başarıda detay yeniden okunup sürüm ve değişen değerler karşılaştırılır. İşlem Geçmişini Göster düğmesi geçmişi açar. A/B aşamasındaki V15 tetikleyicisinin yazdığı istek kimliğiyle eşleşen satır vurgulanır.

## Doğrulama

`mvn.cmd -o compile` ve `npm.cmd run build` birer kez başarılı oldu. Migration, unit test, sunucu ve tarayıcı işlemi yapılmadı. Canlı kayıt, geçmiş eşleşmesi ve birebir görsel uyum doğrulanmadı. G aşamasına geçilmedi.
