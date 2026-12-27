# PDD-060-E · Yeni Şirket Oluştur

2026-12-27 · [Özgün prompt](../prompts/060-E-yeni-sirket.md)

Katalog, dönem, kotalar, gerekçe, modüller, faturalandırma, başlangıç ayarları, notlar ve sağ panel API yanıtlarına bağlandı. V29 ve etkin paket verisi olmadan fiyat gösterilmez. Logo için 2 MB, en fazla beş belge için dosya başına 5 MB sınırı seçildi. Ön izleme sunucu doğrulamasından sonra açılır. Kalıcı kayıt F aşamasına bırakıldı.

npm.cmd run build bir kez çalıştı ve YeniSirket.jsx içinde eksik kapanış parantezinde durdu. Düzeltme sonrası Rolldown ayrıştırıcısı iki değişen frontend dosyasında sözdizimi hatası bildirmedi. Build tekrarlanmadı. Test ve sunucu çalıştırılmadı.

## 2026-12-27 · CLOSED

[Kurtarma kontrolünde](060-G-yeni-sirket.md) mevcut JSX düzeltmesiyle npm.cmd run build başarılı oldu. 500 kB üzerindeki paketler için uyarı var. Chrome üzerinden form kaydı doğrulandı.
