# PDD-072 · İncelemelik testler · 30.12.2026

[Prompt](../prompts/072-test-onerileri.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-072) · [Çalışma koşulları](../../ai-agent/README.md#pdd-072)

Dört sabit çevrimdışı örnek üretildi, dördü incelemeye kabul edildi, reddedilen olmadı. Her örnek JDK 17 altında özgün davranışta geçti. Ayrı kopyadaki değişiklik yalnız beklenen JUnit assertion hatasıyla yakalandı. Geçici SQLite, rapor ve Gate bütünlüğü kontrol edildi.

| Test | Yakalanan kontrollü hata |
|---|---|
| [JUnit 5](../../ai-agent/review/PDD-072/junit/review/ReviewTest.java) | Uzun dosya adında altı karakterlik son ekin kaybı |
| [Mockito](../../ai-agent/review/PDD-072/mockito/review/ReviewTest.java) | Rol varlık sonucunun ters çevrilmesi |
| [Bileşen entegrasyonu](../../ai-agent/review/PDD-072/integration/review/ReviewTest.java) | Spring MockMultipartFile ile fotoğraf alanında PDF kabulü |
| [Selenium sözleşmesi](../../ai-agent/review/PDD-072/selenium/review/ReviewTest.java) | Arıza kanıtı alanının uygulamadan okunan accept değerinde PDF yerine TXT |

Beş hedefli Python testi geçti. Risk ve mevcut test elemesi, izin dışı kod, etkisiz assertion, mutasyondan sağ çıkan testin reddi, ortak çağrı bütçesi, SQLite tekilleştirmesi, dosya bütünlüğü ve mevcut dinamik senaryo seçimi kontrol edildi. Negatif testler yukarıdaki örnek sayılarına dahil değildir.

Docker servisine erişilemedi. İzolasyon JVM izinleri ve kapalı kod kalıplarıyla sağlandı. Selenium WebDriver test çifti kullandı. Gerçek tarayıcı, canlı Groq, Git, Jenkins build ve deploy çalıştırılmadı. Mevcut uygulama ve test kaynaklarına dokunulmadı. 665 test yeniden çalıştırılmadı.
