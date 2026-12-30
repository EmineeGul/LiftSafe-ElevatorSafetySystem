# PDD-070 · Dinamik ajan · 30.12.2026

[Prompt](../prompts/070-dinamik-ajan.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-070)

İlk beş şablon korundu. Jenkins değişiklik yollarını mevcut build kaydından alır. Groq kapalı S1–S5 şemasından seçim yapar. Yerel doğrulama mükerrer gereksinimleri ve zorunlu regresyon eksiklerini reddeder. Sınırlar üç çağrı ve çağrı başına 2500 token.

Geçici çalışma kopyasında beş yeni senaryo hedefli olarak yerel sağlayıcı yanıtıyla seçildi. Gerçek Spring Boot ve izole PostgreSQL üzerinde f3375ed546de4c1ebaad4d67fb8c0890 çalışmasında beşi de geçti.

| Gereksinim | Gözlem |
|---|---|
| FR-17 | Bakım detayı kendi şirketinde 200, diğerinde 404 |
| FR-08 | İki şirket de yalnız kendi arızasını gördü |
| FR-09 | Aktif kontrol listesi göründü, pasifleştirilince gizlendi |
| FR-01 | Oturum e-postası giriş yapan kullanıcıyla eşleşti |
| V-Platform yönetimi | Şirket yöneticisinin finans özeti isteği 403 aldı |

26 hedefli çevrimdışı test geçti. Otomatik onay incelemesi proje risk ve test bilgilerinin Groq’a gönderimini reddetti. Canlı model seçimi doğrulanmadı. Git, Jenkins build ve deploy çalıştırılmadı. Spring Boot PID 34404 ve geçici PostgreSQL kapandı. Vite başlatılmadı.
