# [PDD-063-D](../prompts/063-D-finans-kayitlari.md) · Fatura ve tahsilat kayıtları

Mevcut içerikte yedi sekme, API tabanlı arama, durum, sıralama ve sayfalama eklendi. Liste servisi dönem kayıtlarını bellekte filtreleyip sayfalıyor. Raporlar mevcut özet API'sini kullanıyor. Fatura kaydı, TXT dökümü (resmî e-fatura değildir), manuel ödeme ve ödeme geçmişi bağlandı. Vergi dahil tutardan yalnızca girilen oranla vergi hesaplanır.

V36 dekont depolama, ret durumu ve kayıt koruması ekler. SUPER_ADMIN, şirket kapsamı, kilitleme, benzersiz referans ve istek kimliği, BigDecimal bakiye kontrolü ve aynı işlemde şirket Audit Log kaydı kullanıldı.

D/E ortak doğrulamasında backend compile ve frontend build birer kez başarılı oldu. Vite 500 kB üzeri paket uyarısı verdi. V36 uygulanmadı. Test, sunucu ve görsel doğrulama yapılmadı.
