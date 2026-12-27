# PDD-062-B · Abonelik altyapısı

2026-12-27 · [Özgün B/C promptu](../prompts/062-B-abonelik-altyapisi.md)

SUPER_ADMIN rolü güvenlik katmanında ve PlatformSirketServisi.yetki ile denetlenir. GET yolları `/api/super-admin/sirketler` altında `/paketler`, `/paketler/{id}`, `/abonelikler`, `/abonelikler/ABN-{no}`. Şirket kapsamı mevcut platform sorgusundan gelir. Detay geçmişi şirket ve abonelikle sınırlıdır. Yönetim hareketleri V31 audit kaydından okunur. Dahili notlar aktarılmaz.

V32 benzersiz ABN numarası, katalog sürümü, fiyat geçmişi ve sözleşme gözlemlerini ekler. Eski sözleşmelerin bilinmeyen paket sürümü boş bırakılır. Katalog düzenlemeleri sözleşme tutarını değiştirmez. Aynı paket ve dönemde SirketIslemServisi önceki hesabı korur. Şirket, abonelik ve ödeme ayrı alanlardır. Örnek kayıt eklenmedi.

Maven ilk çağrıda sandbox erişim engeli nedeniyle POM çözümlemesinde durdu. İzinli çağrıda tek javac derlemesi PASS (128 kaynak). V32 uygulanmadı. Yeni API'ler V32 olmadan 503 döndürür.

Test, canlı API ve veritabanı doğrulaması kapsam dışı bırakıldı.
