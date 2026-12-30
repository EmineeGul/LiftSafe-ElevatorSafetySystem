# PDD-075-B · 30.12.2026

Jenkinsfile sözdizimi PASS · Groovy derleyicisi ve kurulu Jenkins ModelParser 11 aşamayı çevrimdışı ayrıştırdı (Java çıkışı 0). HTTP doğrulayıcı 403 döndüğü için eklenti tür eşlemeleri yerel doğrulayıcıya sağlandı. Canlı Jenkins yapılandırması ve build doğrulanmadı.

[Prompt](../prompts/075-B-jenkins-selenium.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-075-b)

PDD-075-A bulgusu #64 · Jenkinsfile satır 160'taki koşul Declarative adımı olarak ayrıştırılamıyordu. REVIEW_TESTS kontrolü ve verify çağrısı script bloğuna taşındı.

#63 · PlatformE2E.askidaAudit, Lift C4 84 işlem menüsünü 12 saniyede bulamadı. Arşivde ekran görüntüsü yoktu. SirketYonetimi ilk 10 kaydı ada göre getiriyor. SirketListeServisi LIMIT/OFFSET uyguluyor. Paylaşılan test verisi hedefi sonraki sayfaya taşıyabiliyor.

Tanı koşusunda 12 öncelikli şirket eklenince 13 kayıt arasında ilk sayfanın DOM'unda yalnız AAA Audit şirketleri vardı. Şirket ara sonrası /liste HTTP 200, toplam 1 ve hedef unvanı döndü. Görüntüler ve DOM tek sonucu doğruladı. Yerel kanıtlar backend/target/audit-before.png, audit-after.png ve audit075-0.log. Geçici veri ve tanı kodu kaldırıldı.

Kalıcı test şirket adıyla arayıp yüklemesi bitmiş tablodaki tam menü etiketini bekliyor. Süre, durum mesajı ve veritabanı doğrulamaları korundu. Gerçek Chrome ve her koşuda yeni PostgreSQL 17 ile yalnız PlatformE2E#askidaAudit 3/3 geçti. Hata ve atlama yok. Kayıtlar backend/target/audit075-1.log ile audit075-3.log arasında.

Spring Boot / Vite PID çiftleri tanıda 26308/24252, doğrulamada 12840/13568, 30252/32236 ve 12468/12180. Tümü kapandı. 8085 ve 5175 boş. 665 testlik paket tekrar çalıştırılmadı. AI Agent, JaCoCo, Gate ve deploy kuralları değişmedi.
