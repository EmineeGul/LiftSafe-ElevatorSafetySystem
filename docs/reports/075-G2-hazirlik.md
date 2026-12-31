# PDD-075-G2 · 31.12.2026 · Otomatik yayın BLOCKED

[İstek](../prompts/075-G2-hazirlik.md) · [Etkinleştirme](../../deploy/README.md) · [Geçmiş](../../deploy/history.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-075-g2)

G1 ve kullanıcının manuel kontrolü esas alındı. Git push öncesi kod ve çevrimdışı kontroller READY. Otomatik green ve canlı Docker mutasyonlu Jenkins çalışması BLOCKED.

| Ön kontrol | Kanıt |
|---|---|
| Mevcut yayın | #68 blue ve DB healthy. Ön yüz ve release.json 200, özetler ve çalışan JAR eşleşti. Kimliksiz oturum 401 ve blue başlığı doğrulandı. |
| Kalıcılık | liftsafe-release_data bağlı. 44 Flyway kaydının özeti manifestle eşleşti. DB ve konteynerler yeniden oluşturulmadı. |
| SYSTEM | Docker, Compose, üç imaj, etkin rota, blue sağlığı, dizin yazma, #68 ZIP özeti ve SQLite 665 kayıt kontrolü geçti. Geçici görev kaldırıldı. |
| Credential | Jenkins Secret file ve Groq Secret text dolu. Korumalı F3 kopyası blue ile eşleşiyor. Jenkins şifreli dosyasının içeriği ayrıca açılmadı. Bağlanan dosya ilk yetkili çalışmada denetlenir. |
| Gate | Jenkinsfile SUCCESS ve Gate bayrağı ister. Python ayrıca PASS belgesi, iş, build, revizyon, ZIP özeti ve manifesti denetler. Başarısız, eksik veya eski Gate için çevrimdışı engelleme testleri geçti. |
| Denetleyici | Bootstrap kapalı. Mevcut hizmetlere up uygulanmaz. Sırlar, Flyway geçmişi ve geri yükleme kontrolünden sonra karşı yuva hazırlanır. Docker uygulama ve DB sağlığı, API gövdesi ve yuva, frontend ve SHA zorunlu. |
| AI | #68 Groq 5/5. REVIEW_TESTS varsayılanı false. Docker Temurin 17 mevcut. Mutasyon için parametre açılmalı. Benzersiz hedef yoksa no_unique_target kabul edilir, mutasyon kanıtı sayılmaz. Gerçek doğrulama için proposals.json içinde baseline_pass_mutation_killed aranır. |

LIFTSAFE_DEPLOY_ENABLED ve LIFTSAFE_DEPLOY_REF tanımlı değil. İşe özel etkinleştirme, credential teyidi ve canlı öneri parametresi bekleniyor. 24 çevrimdışı test ve Dashboard JavaScript sözdizimi geçti. Yeni build, Git, Groq, deploy veya geliştirme DB işlemi yapılmadı. Yeni sunucu yok. 8085 ve 5175 boş. G1 yayını 8185 üzerinde korundu.
