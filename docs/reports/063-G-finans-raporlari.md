# [PDD-063-G](../prompts/063-G-finans-raporlari.md) · Finansal raporlar ve PDF

Fatura dökümü PDFBox ile oluşturulur. Resmî e-Fatura değildir. Faturalar, ödemeler, gecikmiş alacaklar, yaşlandırma, yaklaşan ödemeler, abonelik geliri, paket gelirleri ve nakit akışı için XLSX, PDF ve CSV seçenekleri eklendi. Raporlar şirket ve dönem kapsamındadır. PDF için mevcut Türkçe font yapılandırması kullanılır.

Son hareketler şirket yönetim geçmişinden, kayıt yoksa dönem işlemlerinden gelir. Yapılandırma salt okunurdur. Ödeme referansları maskelenir. Sağlayıcı ve hatırlatmalar pasiftir.

F/G ortak doğrulamasında backend compile ve frontend build birer kez başarılı oldu. Vite 500 kB üzeri paket uyarısı verdi. V37 hazırlandı, uygulanmadı. Test, sunucu, çıktı ve görsel doğrulama yapılmadı.
