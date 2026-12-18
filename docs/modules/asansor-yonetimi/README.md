# Asansör yönetimi

Asansörleri listeler, kaydeder ve düzenler. Detayda ekler, ana fotoğraf ve işlem geçmişi yönetilir.

| Alan | Karşılık |
|---|---|
| Frontend | AsansorYonetimiSayfasi, YeniAsansorEkleSayfasi, AsansorDetaySayfasi, AsansorDuzenlemeSayfasi, AsansorServisi.js |
| Backend | AsansorController, AsansorServisi, AsansorDosyaServisi, AsansorDegisiklikleri, DosyaBicimi |
| [Veri modeli](../../database/02-erd.md) | asansorler → sirketler ve kullanicilar. asansor_fotograflari, asansor_belgeleri ve asansor_islem_gecmisi → asansorler |
| Yetki | SIRKET_ADMIN ve oturum şirketiyle eşleşme |
| [Promptlar](../../prompts/README.md) | PDD-012, PDD-014, PDD-015, PDD-016, PDD-018, PDD-020, PDD-021 |
| [Testler](../../testing/02-unit-test-envanteri.md) | AsansorServisiTest, AsansorDosyaServisiTest, AsansorGuncellemeIstegiTest, DosyaBicimiTest |
| Sınırlama | Gerçek eşzamanlı güncelleme ve geri alma doğrulanmadı. |

## API

| HTTP | Yol |
|---|---|
| POST | `/api/asansorler` |
| GET | `/api/asansorler` |
| GET | `/api/asansorler/{id}` |
| PUT | `/api/asansorler/{id}` |
| GET | `/api/asansorler/teknisyenler` |
| GET | `/api/asansorler/istatistikler` |
| POST | `/api/asansorler/{id}/fotograflar` |
| POST | `/api/asansorler/{id}/belgeler` |
| GET | `/api/asansorler/{id}/fotograflar` |
| GET | `/api/asansorler/{id}/belgeler` |
| GET | `/api/asansorler/{id}/fotograflar/{dosyaId}/icerik` |
| GET | `/api/asansorler/{id}/belgeler/{dosyaId}/icerik` |
| GET | `/api/asansorler/{id}/islem-gecmisi` |
| PUT | `/api/asansorler/{id}/fotograflar/{dosyaId}/ana` |
| DELETE | `/api/asansorler/{id}/fotograflar/{dosyaId}` |
| DELETE | `/api/asansorler/{id}/belgeler/{dosyaId}` |
