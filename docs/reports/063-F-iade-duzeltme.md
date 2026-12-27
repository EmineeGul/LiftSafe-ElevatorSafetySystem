# [PDD-063-F](../prompts/063-F-iade-duzeltme.md) · İade ve fatura düzeltme

Mevcut finans sekmelerine talep, onay, ret, işleme alma ve manuel tamamlama eklendi. Sadece harici işlem referansı ve kullanıcı teyidiyle tamamlanan iadeler nakit çıkışıdır. Sistem para göndermez. Ödeme başına tek açık talep, kalan iade limiti, benzersiz referans ve istek kimliği denetlenir.

Bekleyen veya doğrulanmış ödemesi bulunmayan faturalar iptal edilebilir. Düzeltme eski kaydı korur ve bugünün tarihli yeni faturaya bağlar. SUPER_ADMIN, şirket kapsamı, satır kilidi ve işlem bütünlüğü korunur. Şirket Audit Log kaydı önceki ve sonraki değerleri, tutarı, gerekçeyi, kullanıcıyı ve zamanı içerir. Güvenlik kayıtlarına erişim değişmedi.

F/G ortak doğrulamasında backend compile ve frontend build birer kez başarılı oldu. Vite 500 kB üzeri paket uyarısı verdi. V37 hazırlandı, uygulanmadı. Test, sunucu, çıktı ve görsel doğrulama yapılmadı.
