# PDD-035-D – Kontrol Maddesi Değerlendirme API

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Token hakkı sınırlı, minimum token kullan.



PDD-035-B/C kapsamında oluşturulan V8 altyapısını kullanarak kontrol maddelerinin listelenmesi ve değerlendirilmesinin kaydedilmesi için backend API'lerini geliştir.



İş kuralları:

- Yalnızca yetkili, atanmış teknisyen işlem yapabilsin.
- Şirket, bakım ve kontrol maddesi ilişkisini doğrula.
- Yalnızca DEVAM_EDIYOR durumundaki bakım düzenlenebilsin.
- Dört kontrol sonucu desteklensin: değerlendirilmedi, sorun yok, sorun var, uygulanamaz.
- Sorun varsa açıklama, uygulanamaz ise gerekçe zorunlu olsun.
- Açıklama maksimum 1000 karakter olsun.
- Zorunlu maddelerde uygulanamaz seçimini mevcut teknik kurallara göre doğrula. Tanımlı izin yoksa reddet.
- Kullanıcı ve kayıt zamanını sunucu belirlesin.
- Yinelenen kayıt ve eşzamanlı güncelleme riskini önle.
- Kayıtlı kontrol listesi şablonunu değiştirme.

Yalnızca ilgili backend dosyalarını incele. Mevcut altyapıyı tekrar kullan.



Frontend, migration, teknik bulgu ve dosya yükleme işlemlerine dokunma.



Backend derleme ile doğrula. 256 testi çalıştırma. Sunucu başlatma.



Prompt ve kısa raporu kaydet:



docs/prompts/035-D-kontrol-degerlendirme-api.md



docs/reports/035-D-kontrol-degerlendirme-api-raporu.md



İlgili PDD indekslerini güncelle.



Git, GitHub ve Jenkins işlemleri yapma.



Görev tamamlandığında dur. PDD-035-E aşamasına geçme.
