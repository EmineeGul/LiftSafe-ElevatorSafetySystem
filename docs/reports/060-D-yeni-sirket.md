# PDD-060-D · Yeni Şirket Oluştur

2026-12-27 · [Özgün prompt](../prompts/060-D-yeni-sirket.md)

SUPER_ADMIN için /api/super-admin/sirketler/yeni altında katalog, ayarlar ve dosya POST uçları eklendi. V29 hazırlandı, uygulanmadı. Katalog boş başlar. Fiyatlar TRY ve KDV hariç kabul edildi. İndirim sonrası KDV ile tek dönem toplamı hesaplanır. Ödeme doğrulanmadı.

Paket modülleri, değişen kota gerekçesi, varsayılan roller, ortak bakım listeleri ve dosyalar sunucuda doğrulanır. Güvenlik ve Audit Log zorunlu. Asansör, bakım, arıza ve kullanıcı API’leri yapılandırılmış şirketin modüllerini denetler. Ayarı olmayan mevcut şirketlerin rol kontrolleri korunur. Kayıt servisi yapılandırmayı aynı transaction içinde işler. Nihai kayıt ucu F aşamasına bırakıldı.

mvn.cmd compile tek çalıştırmada başarılı. Test ve sunucu çalıştırılmadı.
