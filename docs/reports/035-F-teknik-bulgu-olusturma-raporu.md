# PDD-035-F – Teknik Bulgu Oluşturma

[Özgün prompt](../prompts/035-F-teknik-bulgu-olusturma.md) · PDD-035 açık

GET ve POST `/api/bakimlar/{id}/bulgular` eklendi. Şirket yöneticisi ve atanmış teknisyen listeleyebilir. Yalnızca atanmış teknisyen devam eden bakımın kayıtlı UYGUN_DEGIL maddesine bulgu ekleyebilir. Sunucu kullanıcıyı ve zamanı belirler. Bakım kilidi altında aynı istek kimliği tekrar kayıt oluşturmaz. Oluşturma olayı aynı işlemde geçmişe yazılır.

V8’de ayrı sütun bulunmadığından öneri, istek kimliği ve kaydeden adı açıklamayla birlikte sürümlü JSON olarak saklanır. Eski düz metinler okunabilir. Numara BLG- ve veritabanı kimliğinden oluşur. Durum API’de ACIK döner. Orta seviyesi NORMAL kodunu kullanır.

Sorun seçimi formu açar. Önce kontrol sonucu kaydedilir. Kritik uyarısı, sağ panel sayaçları ve detay sekmesi eklendi. Asansörün kullanım uygunluğu değişmez.

`mvn.cmd -DskipTests compile` ve `npm.cmd run build` başarılı. Testler ve canlı akış çalıştırılmadı. Sunucu başlatılmadı, PID yok. 8085 ve 5175 üzerinde dinleyici görülmedi.
