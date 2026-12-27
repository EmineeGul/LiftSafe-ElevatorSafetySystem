# [PDD-063-B](../prompts/063-B-finans-api.md) · Finans API ve veri modeli

SUPER_ADMIN için `/api/super-admin/sirketler/finans/{faturalar|odemeler|ozet}` GET uçları eklendi. Opsiyonel sirketId kapsamı daraltır. Teknik ve test şirketleri hariçtir. Faturalar dönem içi kayıtları ve devreden açık borçları içerir. İşlemler salt okunur.

V35 platform kimlikleri, şirket bazında benzersiz referans ve istek anahtarı, isteğe bağlı vergi bilgileri, doğrulama ve gerçekleşmiş iade kayıtlarını ekler. V30 kesinleşmiş kayıtları korunur. Yeni ödemeler doğrulama bekler. Kısmi ödeme ve kalan borç BigDecimal ile hesaplanır. İadeler fatura borcunu yeniden açmaz. Sağlayıcı entegrasyonu yok.

Backend compile tek çalıştırmada başarılı. V35 uygulanmadı. Test ve sunucu çalıştırılmadı. Çalışma zamanı doğrulaması bekliyor.
