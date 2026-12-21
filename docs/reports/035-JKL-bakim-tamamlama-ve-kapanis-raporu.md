# PDD-035-J/K/L – Bakım Tamamlama ve Modül Kapanışı

[Özgün prompt](../prompts/035-JKL-bakim-tamamlama-ve-kapanis.md) · [Genel rapor](035-bakim-gerceklestirme-modulu-raporu.md) · 2026-12-21

## J – Koşullar

Atama, başlangıç, durum, şablonla eşleşen değerlendirmeler, gerekçe, maddeye bağlı bulgu ve zorunlu kanıtlar denetlenir. İşlemler ve genel açıklama zorunludur. Eksikler ilgili alana yönlendirir. Kaydedilmemiş değişiklikler tamamlamayı engeller. Onay penceresi güncel özeti ve açık bulguları gösterir.

## K – Tamamlama

Sunucu bakım ve asansör kilidi altında sürümleri, koşulları ve sonucu yeniden denetler. Bitiş, süre, bakım sonucu, asansör tarihleri ve geçmiş aynı işlemde yazılır. Tekrar istekleri durum kontrolüyle reddedilir. Teknik yazma işlemleri devam eden bakımla sınırlıdır. Başarı ekranı doğrulanmış yanıta bağlıdır. Detay, liste, dashboard ve asansör bilgileri yeniden sorgulanır. Rapor ve PDF üretimi eklenmedi.

## L – Doğrulama

A–K bağlantıları kod üzerinden incelendi. `mvn.cmd compile -q` ve `npm.cmd run build` başarılı. `mvn.cmd test` bir kez çalıştı. 256 geçti, hata, başarısızlık ve atlama yok. Yeni test yazılmadı. Sunucu başlatılmadı, PID yok. 8085 ve 5175 üzerinde dinleyici görülmedi. Gerçek veritabanına müdahale edilmedi. Tarayıcı ve canlı entegrasyon doğrulaması bekliyor.
