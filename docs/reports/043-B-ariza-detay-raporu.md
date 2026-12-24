# PDD-043-B – Arıza Detayı Genel Bakış Entegrasyonu

[Prompt ve kapsam açıklaması](../prompts/043-B-ariza-detay.md) · 24.12.2026 · B tamamlandı · PDD-043 açık

Liste API’sinde eksik olan ayrıntılar için GET /api/arizalar/{id} eklendi. Şirket yöneticisi rolü ve oturum şirketi kontrol edilir. Başka şirkete ait kayıtlar ve bulunamayan kayıtlar aynı 404 yanıtını alır.

Kimlik, süreç ve Genel Bakış mevcut düzende gösterilir. Ortak yükleme, hata, tekrar deneme ve zaman biçimlendirmesi kullanıldı. Eksik alanlar boş göstergeyle ayrılır. Diğer beş sekme değişmedi.

Açık kalma süresi bildirimden kapanışa, ilk müdahale süresi bildirimden fiili başlangıca, müdahale süresi başlangıçtan kapanışa, çözüm süresi bildirimden çözüme hesaplanır. Açık kayıtlarda geçen süre sorgu anına kadardır. İptal zamanı işlem geçmişinden alınır. Duruşun başlangıç ve bitiş saatleri tutulmadığı için beşinci kart süre uydurmadan devre dışı bildirimini gösterir.

mvn.cmd -o compile ve npm.cmd run build geçti. Birim testi, canlı API ve tarayıcı doğrulaması yapılmadı. Sunucu başlatılmadı. 8085 ve 5175 boş.
