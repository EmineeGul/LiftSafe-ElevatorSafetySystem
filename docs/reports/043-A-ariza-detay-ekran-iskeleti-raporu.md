# PDD-043-A – Arıza Detay Sayfası İskeleti

[Prompt](../prompts/043-A-ariza-detay-ekran-iskeleti.md) · 24.12.2026 · PDD-043 açık

#/arizalar/:id rotası listeye, kritik kayıtlar listesine ve kayıt sonrası başarı bildirimine bağlandı. Ortak başlık, gezinme, listeye dönüş, kimlik kartı, süreç göstergesi, beş performans kartı ve altı sekme eklendi. Genel Bakış aktif. Diğer sekmeler pasif. Rotadaki kimlik dışında kayıt verisi gösterilmez.

Stitch görseli kritik kayıt penceresini gösterdiği için detay düzeninde ortak bakım detay stilleri kullanıldı. Performans başlıkları geçicidir. Backend, API ve veritabanı değişmedi.

npm.cmd run build geçti. Unit test ve tarayıcı doğrulaması yapılmadı. Sunucu başlatılmadı. 8085 ve 5175 boş.
