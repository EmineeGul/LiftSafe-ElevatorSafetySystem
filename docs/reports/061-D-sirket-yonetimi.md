# PDD-061-D · Yönetici, abonelik ve kapasite

2026-12-27 · [Özgün prompt](../prompts/061-D-sirket-yonetimi.md) · [Finans ve belgeler](061-E-finans-belge.md)

B/C raporları ve kaynak kodu incelendi. Önceki derlemeler başarılıydı. Çalışma zamanı doğrulaması yapılmamıştı.

Mevcut SUPER_ADMIN detay API’si seçilen şirketin yöneticilerini, rollerini, etkinlik durumunu ve son başarılı girişini getirir. Başarılı giriş aktivasyonu gösterir. Giriş kaydı yoksa ilk parola değişimi gereken hesap bekliyor, diğerleri bilinmiyor görünür. Kimlik doğrulama verisi yanıta eklenmez.

Yenileme süresi İstanbul tarihine göre hesaplanır. Kotalarda kullanım, limit, kalan kapasite, aşım ve %80/90/100 renk eşikleri gösterilir. Depolama, arşiv dahil şirket dosyaları ve profil fotoğraflarının bayt toplamıdır. 1 GB için 1.000.000.000 bayt kabul edildi. Paket kapsamındaki seçili modüller ve zorunlu güvenlik ile audit salt okunurdur. Yönetim F/G kapsamındadır.

D/E için ortak backend compile ve frontend build birer kez başarılı oldu. Test, sunucu, migration uygulama ve Git işlemi yapılmadı.
