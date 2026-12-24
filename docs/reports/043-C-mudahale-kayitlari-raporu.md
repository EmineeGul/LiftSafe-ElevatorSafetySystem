# PDD-043-C – Müdahale Kayıtları

[Prompt](../prompts/043-C-mudahale-kayitlari.md) · 24.12.2026 · PDD-043 açık

ArizaDetaySayfasi.jsx içinde ikinci sekme etkinleştirildi. Mevcut GET /api/arizalar/{id} yanıtı, şirket ve rol kontrolleri, yükleme, hata ve yeniden deneme davranışı korundu. Genel Bakış içeriği ve diğer dört sekme değişmedi.

API arıza başına tek fiili başlangıç sunuyor. Personel ve plan ayrı gösterilir. Başlangıç yoksa boş durum gösterilir. Süreler bildirim, fiili başlangıç, sorgu, çözüm ve iptal zamanlarından hesaplanır.

mvn.cmd -o compile ve npm.cmd run build geçti. Birim testi yazılmadı veya çalıştırılmadı. Sunucu başlatılmadı. 8085 ve 5175 boş.
