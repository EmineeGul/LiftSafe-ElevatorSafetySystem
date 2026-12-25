# PDD-047-D — Denetim takvimi ve personel müsaitliği

[Özgün prompt](../prompts/047-D-musaitlik.md) · 2026-12-25

Mevcut personel seçimi ve zaman doğrulaması kullanıldı. Süre aynı gün için dakika olarak hesaplanır. Şirket yöneticisi kendi şirketindeki aktif teknisyenleri seçebilir.

POST /api/denetimler/planlama/musaitlik-kontrolu asansör ve personeli doğrular. Açık bakım ve denetimler ile personelin planlı arızaları kontrol edilir. Seçilen teknisyenin görevleri ve çakışmaları gösterilir. Başlangıcı bilinmeyen arızalar uyarı olarak gösterilir. Arıza takvimi de açık denetimleri dikkate alır.

Sabit denetim türü kodu bulunmadığından C eşlemesi korundu. Planlama butonu pasif kaldı. Compile ve build birer kez başarılı. Migration uygulanmadı. Sunucu, test ve görsel doğrulama çalıştırılmadı.

PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK
