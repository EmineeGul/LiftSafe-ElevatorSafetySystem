# PDD-043-F/G – Fotoğraflar ve Belgeler, İşlem Geçmişi

[Prompt](../prompts/043-FG-belgeler-ve-islem-gecmisi.md) · 24.12.2026 · PDD-043 açık

## F – Fotoğraflar ve Belgeler

Mevcut belge ve içerik API’leri ile arıza bildirim ekleri listelenir. Ortak ön izleme ve indirme işlevleri kullanılır. API yükleyen kişiyi kullanıcı kimliğiyle döndürür.

## G – İşlem Geçmişi

GET /api/arizalar/{id}/islem-gecmisi şirket yöneticisine kendi şirketinin kayıtlarını en yeniden eskiye döndürür. İşlem zamanı, kullanıcı, işlem türü, durum, personel ve açıklama gösterilir. Personel değişimi kimlikle karşılaştırılır.

İki sekme açıldığında veri alınır. Ortak yükleme, hata ve tekrar deneme akışı ile boş durum mesajları kullanılır. İlk dört sekmenin içeriği korundu.

Backend derlemesi ve frontend build geçti. Unit test yazılmadı veya çalıştırılmadı. Canlı API ve tarayıcı doğrulaması yapılmadı. Sunucu başlatılmadı. 8085 ve 5175 boş.
