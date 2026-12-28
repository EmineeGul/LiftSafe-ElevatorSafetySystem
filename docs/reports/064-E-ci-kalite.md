# PDD-064-E — CI/CD ve yazılım kalitesi

[Özgün ortak prompt](../prompts/064-E-ci-kalite.md) · 2026-12-28

[PDD-064-D](064-D-veritabani.md) detay API’si üzerinden yalnızca GET çağrıları hazırlanmıştır. Dış kaynaklar 90 saniye, yerel raporlar 60 saniye önbellekte tutulur. API en fazla 9 saniye bekler. Eksik kaynaklar Veri Yok olarak gösterilir.

- LIFTSAFE_JENKINS_URL Jenkins kök adresidir. HTTPS veya yerel HTTP kullanılabilir. LIFTSAFE_JENKINS_USER ve LIFTSAFE_JENKINS_TOKEN salt okunur hesap içindir. LiftSafe-CI-CD son altı çalışma, tamamlananların başarı oranı, dal, kısa commit, tetikleyici, test ve wfapi aşamalarını sunar. Build iki derleme aşamasına bağlıdır. Deploy aşaması yoksa sonuç bilinmez.
- LIFTSAFE_GITHUB_REPO sahip/depo biçimindedir. LIFTSAFE_GITHUB_TOKEN ve LIFTSAFE_GITHUB_HOOK_ID webhook durumu ve son teslim için kullanılır. Jenkins tetikleyicisi çalışma nedeninden okunur.
- LIFTSAFE_QUALITY_TARGET isteğe bağlı Maven target dizinidir. Quality Dashboard çıktısı, Surefire, Failsafe ve JaCoCo XML okunur. Sınıf başına en yeni yerel rapor alınır. Atlananlar ayrı tutulur. Jenkins sonuçlarıyla yerel sayılar toplanmaz. Build kapsamı yalnızca ilgili arşivde jacoco.xml varsa gösterilir. Mevcut Jenkinsfile bu dosyayı arşivlemiyor.

Jenkinsfile ve Quality Dashboard değiştirilmedi. Ortak derleme sonuçları PDD-064-D raporunda kayıtlıdır. Test, sunucu, Jenkins, Git ve GitHub işlemi yapılmadı. Canlı entegrasyon doğrulanmadı.
