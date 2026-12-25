# PDD-046-B · Güvenlik Denetimleri

[Prompt](../prompts/046-B-denetim-entegrasyonu.md) · [Önceki aşama](046-A-denetim-listesi-raporu.md) · 2026-12-25 · PDD-045 PARTIAL · PDD-046 AÇIK

Asansör modelinde sadece son ve sonraki tarihler vardı. Bağımsız denetim ve bulgu kaydı için V16 eklendi. Eski tarihler ayrı sekmede okunur. Denetim üretilmedi. Yeni tablolar kayıt girilene kadar boştur.

DenetimController, DenetimServisi, DenetimRepository ve DenetimYaniti mevcut JDBC ve oturum yapısını kullanır. GET /api/denetimler filtreli sayfa, GET /api/denetimler/ozet şirket özeti döndürür. SIRKET_ADMIN ve oturum şirketi kontrol edilir. Arşivlenmiş asansörler hariçtir. DenetimListesi ortak listeleme kancasını kullanır. Asansör başına detay isteği kaldırıldı.

Gecikenler, plan tarihi geçmiş planlı veya devam eden kayıtlardır. Yaklaşanlar bugün ve sonraki yedi gündeki planlardır. İptaller teknik göstergelere ve uyarılara girmez. Kapanış tarihi olmayan kritik bulgular tek tek sayılır. Uyarılar denetim bazında gruplanır. Grafiklerde plan ve gerçekleşme ayları ayrıdır. Dağılım yalnızca sonucu kayıtlı tamamlanmış denetimleri kapsar. Uygunluk güncellenmez.

Backend compile ve frontend build birer kez başarılı. V16 uygulanmadı. SQL, canlı yetki izolasyonu ve tarayıcı görünümü doğrulanmadı. Sunucu ve unit test çalıştırılmadı.
