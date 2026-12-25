# PDD-047-B — Denetim planlama

[Özgün prompt](../prompts/047-B-denetim-planlama.md) · 2026-12-25

POST /api/denetimler, DenetimPlani.Istek alır ve 201 ile DenetimPlani.Yanit döndürür. Şirket kimliği SIRKET_ADMIN oturumundan gelir. V17 mevcut tabloyu genişletir. DNT- numarası otomatik üretilir. İsteğe bağlı arıza ve bakım aynı şirket ve asansöre ait olmalıdır.

BakimPlanlamaServisi aktif asansörü ve teknisyeni kilitler, tarih ve saatleri doğrular. Ortak takvim açık denetimleri de hesaba katar. Saati bilinmeyen açık kayıtlar ilgili günü dolu sayar. PLANLANDI kaydı gerçekleşen tarihi, teknik sonucu ve kullanım uygunluğunu değiştirmez.

mvn.cmd compile tek çalıştırmada başarılı oldu. Migration uygulanmadı. Test ve sunucu çalıştırılmadı. Frontend değişmedi.

PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK
