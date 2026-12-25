# PDD-047-E — Denetim kontrol listesi

[Özgün prompt](../prompts/047-E-kontrol-listesi.md) · 2026-12-25

V18 şirket bazlı sürümlü denetim şablonlarını ve seçilen kapsamın kopyasını tanımlar. Uygulanmadı. Örnek veri eklenmedi. Kullanım için şirketin aktif teknik şablonu gerekir. kategoriler dizisinin her öğesi benzersiz kod, ad, zorunlu (boolean) ve maddeler (metin dizisi) içerir.

GET /api/denetimler/planlama/kontrol-listeleri asansor ve tur parametreleriyle yöneticinin şirketindeki aktif asansöre ve türe uygun aktif sürümleri getirir. POST /api/denetimler isteğinde sablonId, sablonSurumu ve kategoriKodlari zorunludur. Sunucu sürümü kilitler, eksik zorunlu, yinelenen, boş ve kapsam dışı seçimleri reddeder. Kopyayı sunucu verisinden üretir.

Ekranda zorunlu seçimler kilitli, maddeler açılır ve sayılar seçime bağlıdır. Sonuç girişi yoktur. Planlama düğmesi pasiftir.

Maven compile bir kez başarılı döndü, sınıflar güncel olduğundan yeniden derlemedi. Frontend build bir kez geçti, paket boyutu uyarısı verdi. Test, sunucu ve görsel doğrulama çalıştırılmadı.

PDD-045 PARTIAL · PDD-046 CLOSED · PDD-047 AÇIK
