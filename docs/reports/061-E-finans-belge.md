# PDD-061-E · Finans ve şirket belgeleri

2026-12-27 · [Özgün prompt](../prompts/061-E-finans-belge.md) · [Yönetim](061-D-sirket-yonetimi.md)

V29’da fatura ve tahsilat kaynağı yoktu. V30__sirket_finans_ve_belge.sql hazırlandı, uygulanmadı. Örnek kayıt eklenmedi. V29’da finans altyapısı eksik gösterilir. V30 sonrasında veri yoksa kayıt bulunmadığı belirtilir. Mevcut dosyalara geçmiş tarih veya doğrulama durumu atanmaz.

Son altı takvim ayında faturalar düzenleme, tahsilatlar ödeme ayına göre toplanır. Kısmi tahsilatlar düşülür. Bugün itibarıyla kalan tutar vadesi geçmişse gecikmiş, aksi halde bekleyendir. Sağ özet tüm dönemleri, tablolar son on faturayı ve son on tahsilatı kapsar. Paket fiyatından ödeme üretilmez.

GET /api/super-admin/sirketler/{id}/belgeler/{sira} şirket ve belge sırasını birlikte denetler. Logo hariç PDF, PNG ve JPEG için dosya adı, imza ve MIME denetimi kullanılır. İçerik istek üzerine alınır. Yanıt önbelleğe kapalıdır. Yönetim işlemleri eklenmedi.

D/E ortak derlemeleri başarılı. Vite 634,70 kB JavaScript paketi için uyarı verdi. SQL, migration ve tarayıcı davranışı çalıştırılarak doğrulanmadı. Test, sunucu ve Git işlemi yapılmadı.
