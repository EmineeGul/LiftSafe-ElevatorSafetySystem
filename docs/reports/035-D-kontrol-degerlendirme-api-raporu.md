# PDD-035-D – Kontrol Maddesi Değerlendirme API

[Özgün prompt](../prompts/035-D-kontrol-degerlendirme-api.md)

- Atanmış teknisyen `GET /api/bakimlar/{id}/kontrol-maddeleri` ile planlanan veya devam eden bakımın maddelerini listeleyebilir.
- `PUT /api/bakimlar/{id}/kontrol-maddeleri/{maddeId}` yalnızca devam eden bakımda `sonuc`, `aciklama` ve `version` alır. Sunucu kullanıcıyı ve zamanı belirler. Şirket ve atama kontrolünden sonra bakım kilitlenir. V8 satırı güncellenir, eski sürüm 409 döndürür. Şablon değişmez.
- DEGERLENDIRILMEDI, UYGUN, UYGUN_DEGIL ve UYGULANAMAZ desteklenir. Son ikisinde açıklama zorunludur. Sınır 1000 karakterdir. Mevcut metin maddelerinde izin yoktur. Yalnızca açıkça `zorunlu: false` taşıyan maddeler isteğe bağlı kabul edildi.
- `mvn.cmd -DskipTests compile` başarılı. Maven sınıfları güncel buldu. Test çalıştırılmadı. Sunucu başlatılmadı, PID yok. 8085 ve 5175 üzerinde dinleyici görülmedi.
