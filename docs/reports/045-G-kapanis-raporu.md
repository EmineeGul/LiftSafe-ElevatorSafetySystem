# PDD-045-G · Tasarım 17 · PARTIAL

25.12.2026 · [Prompt](../prompts/045-G-kapanis.md) · [A/B](045-AB-ariza-bilgilerini-duzenleme-raporu.md) · [C/D](045-CD-form-personel-planlama-belge-raporu.md) · [E/F](045-EF-degisiklik-ve-guncelleme-onayi-raporu.md)

## PostgreSQL 17 ve API

İzole kümede Flyway V15 başarı kaydı okundu. Mevcut veritabanına dokunulmadı. Başlık ve kritik öncelik, PNG eki, ardından personel ve 45 dakikalık plan kaydedildi. Sürüm 0’dan 3’e çıktı. Durum MUDAHALE_BEKLIYOR kaldı. SQL geçmişinde iki düzenlemenin eski ve yeni değerleri, gerekçeleri ve istek kimlikleri doğrulandı.

Düzenleme kontrolü, belge listesi ve geçmiş için şirket yöneticisi 200, diğer şirket yöneticisi 404, teknisyen 403 aldı. PUT aynı yetki sınırlarını korudu. Çözülmüş ve iptal edilmiş kayıtlar, müdahale sırasında asansör değişimi ve eski sürüm 409 verdi. Değişikliksiz istek ve gerekçesiz öncelik veya personel değişimi 400 verdi.

## Chrome

- A–B · Mevcut başlık ve pasif güncelleme düğmesi görüldü. 1440 px genişlikte sütunlar 792 ve 339 px, 390 px genişlikte tek sütun 358 px ölçüldü.
- C–D · Kritik uyarı, personel gerekçesi, müsaitlik ve çakışmada kayıt engeli geçti. PNG ön izlemesi 300 × 150, indirme 1572 bayt. 10 MB sınırını bir bayt aşan PDF reddedildi.
- E–F · Geri alma, ayrılmayı iptal edince formun korunması, fark tablosu, onay, 409 sonrası gerekçenin korunması, başarılı kayıt sonrası detay ve geçmiş doğrulandı.

Stitch referansları bulunamadığı için ekran ve onay penceresi görsel olarak karşılaştırılamadı. Teknik kayıtların ve uygunluğun korunması kod üzerinden incelendi. Dolu teknik geçmişle canlı karşılaştırma yapılmadı. Uygulama hatası saptanmadı. Kod değişmedi.

## Kapanış

Başlangıçta iki port boştu. 14:15:55’te Python 37716 doğrudan Java 37492 (G.java üzerinden LiftSafeUygulamasi) ve Node 41448 (Vite createServer) başlattı. İkisi de normal kapandı, alt süreç ve Vite command-lock kalmadı. Geçici PostgreSQL durduruldu. 8085 ve 5175 boş.
