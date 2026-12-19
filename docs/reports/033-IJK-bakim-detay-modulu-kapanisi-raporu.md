# [PDD-033-I/J/K](../prompts/033-IJK-bakim-detay-modulu-kapanisi.md) · Bakım Detay Modülü Kapanışı

## I · İşlem Geçmişi

Şirket ve bakım kapsamlı GET servisi ile salt okunur tablo, İstanbul tarih aralığı, kullanıcı ve işlem türü filtreleri ve ortak sayfalama eklendi. Geçmiş rol saklanmadığından “Kaydedilmedi” gösteriliyor. Önceki ve yeni değerler kayıtlı durumlardan geliyor.

## J · Durum ve yetki

Şirket yöneticisinin beş bakım durumundaki kısayolları ayrıldı. Geliştirilmemiş işlemler açıklamalı ve pasif. Plan kaydı artık dönen kimlikle detaya gider. Belgelerde plan oluşturucusu ve plan zamanı açıkça etiketlendi. İşlem yazan kodda teknik kontrol tamamlanma kaydı bulunmadığından B/C aşamasındaki varsayımsal kod kaldırıldı.

## K · Doğrulama

- Maven test aşaması backend derlemesini içerdi. 241 test geçti, hata, başarısızlık ve atlama yok. Frontend üretim derlemesi geçti.
- Geçici PostgreSQL 17 ve gerçek Spring API ile kayıt, detay, şablon değişikliği sonrası plan kopyası, tarih/kullanıcı/tür filtreleri ve sayfalama doğrulandı. Başka şirketin detay, geçmiş ve belgesi ile aynı şirkette yanlış bakıma ait belge 404, teknisyen detay isteği 403 döndürdü.
- Chrome’da liste ve yeni plan formundan detaya geçiş, kimlik, süreç, altı sekme, PNG ön izleme ve indirilen baytlar, geçmiş filtreleme, sayfalama, boş sonuç, hatalı tarih, sıfırlama, durum kısayolları ve bulunamayan kayıt kontrol edildi.

**Sınırlar** — PDF/JPEG ön izleme ve indirme, tüm rol ve durum kombinasyonları ile görsel birebirlik sınanmadı. Kullanıcı veritabanına bağlanılmadı.

**Temizlik** — İlk geçici veritabanı başlatıcısı zaman aşımına uğradı. İlk Spring denemesi test verisi koşulunda, ikinci deneme geçici şablon verisinin benzersizlik kuralında durdu. Düzeltilen izole akışlar geçti. Spring PID 31668, 11780, 3724, 39404 ve statik arayüz PID 12484, 6852 kapandı. Vite başlatılmadı. Geçici PostgreSQL ve Chrome süreçleri kapandı. Alt süreç kalmadı. 8085 ve 5175 boş.
