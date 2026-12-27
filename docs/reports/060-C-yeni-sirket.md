# PDD-060-C · Yeni Şirket Oluştur

2026-12-27 · [Özgün prompt](../prompts/060-C-yeni-sirket.md)

Şirket ve ilk yönetici alanları PDD-060-B ön izleme API’sine bağlandı. Değişikliklerden 400 ms sonra doğrulama yapılır. Eski istekler iptal edilir. E-posta kısa ad üzerinden sunucuda üretilir. Parola, dosyalar ve sonraki aşamaların alanları gönderilmez. Nihai kayıt pasiftir.

npm.cmd run build bir kez başarılı. Vite 500 kB paket boyutu uyarısı verdi. Test, sunucu ve canlı API kontrolü yapılmadı.
