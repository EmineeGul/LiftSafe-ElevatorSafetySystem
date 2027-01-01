# PDD-088-B · 01.01.2027

[İstek](../prompts/088-B-jenkins.md) · [#80 konsol](http://127.0.0.1:8080/job/LiftSafe-CI-CD/80/console) · [Arşiv](http://127.0.0.1:8080/job/LiftSafe-CI-CD/80/artifact/ai-agent/reports/)

Devam eden #80 kendiliğinden SUCCESS ile bitti. Değişiklik öncesi Gate PASS, 488 unit + 128 integration + 50 Selenium + 72 Python = 738. Deployment PASS, 80-fcf5dbfa8ab9, altı kontrol olumlu. #76–77 PASS, #78–79 Deploy BLOCKED ve Jenkins FAIL.

## Aşama süreleri (saniye)

LiftSafe-CI-CD builds/76–80/pipeline-graph-view-tree.v3.json totalDurationMillis. Build içindeki iki paralel dal ayrıca gösterildi. Kaydedilen aşama duraklaması sıfır.

| Aşama | #76 | #77 | #78 | #79 | #80 |
|---|---:|---:|---:|---:|---:|
| Tool Install | 0.13 | 0.12 | 0.12 | 0.16 | 0.17 |
| Checkout | 7.98 | 6.88 | 6.72 | 7.72 | 7.20 |
| Build | 17.43 | 31.15 | 20.83 | 31.57 | 26.80 |
| ↳ Backend Package | 17.34 | 31.04 | 20.75 | 31.45 | 26.72 |
| ↳ Frontend Build | 6.33 | 10.98 | 7.14 | 7.53 | 7.40 |
| Unit Test | 19.59 | 19.85 | 16.93 | 27.35 | 18.08 |
| Integration Test | 68.94 | 68.95 | 68.90 | 83.07 | 72.42 |
| Selenium E2E | 184.88 | 182.63 | 182.92 | 195.97 | 198.82 |
| Coverage | 6.01 | 8.83 | 5.94 | 8.22 | 10.21 |
| AI Agent | 62.29 | 54.01 | 50.24 | 44.64 | 55.09 |
| Quality Dashboard | 1.43 | 1.28 | 1.06 | 1.04 | 1.45 |
| Quality Gate | 1.95 | 1.93 | 1.90 | 1.86 | 1.96 |
| Deploy | 26.99 | 26.94 | 2.44 | 2.41 | 32.54 |
| Post Actions | 2.67 | 2.69 | 2.55 | 2.06 | 2.67 |

## Darboğazlar

- Selenium her seferinde en uzun aşama. #80 Surefire sınıfları toplam 165,23 sn. Kalan 33,59 sn içinde Maven, izole PostgreSQL ve süreç yönetimi var. Her testte yeni Chrome izolasyonu korunuyor. oturumSuresiDolar 17,659 sn, 401 yanıtını saniyede bir sorguluyor. 30 sn üst sınırını düşürmek geçerli oturum testini riske atar.
- #80 Integration Maven 60 sn. Spring başlangıçları IT 12,05 ve E2E 14,204 sn. Beş konsolda da iki test context başlangıcı görülüyor. E2E sınıfları arasında tekrar saptanmadı. AI Agent ayrıca paketlenmiş uygulamayı izole çalıştırıyor (Java 36,65 sn, senaryolar 8,666 sn).
- #80 Maven package 158 ana ve 39 test kaynağı, E2E profili dört ek kaynak derliyor. Unit ve IT doğrudan Surefire kullanıyor. Coverage ayrı JaCoCo işlemi. Tekrarlı tam derleme kanıtı yok.

## Docker ve beklemeler

Jenkins Windows hizmeti Running/LocalSystem. Yerleşik ajan üzerinden #80 Compose dağıtımının onaylanması SYSTEM erişiminin işlevsel kanıtı. Ayrı kullanıcı oturumunda aynı dockerDesktopLinuxEngine için docker info PASS, 16 CPU, 16.401.903.616 bayt. Desktop com.docker.backend.exe.log 31 Aralık 20.02.55 TSİ WSL shutdown requested ve stopping, 1 Ocak 15.33.45 running. Kapatmayı kimin istediği ve [#78–79](088-A-jenkins.md) stderr içeriği belirsiz.

Jenkins motor başlatmıyor. Güncellemede bootstrap kapalı, yalnız aday slot yeniden oluşturuluyor. review_box her invoke için image inspect (10 sn) ve sabit kimlikle --pull=never kullanıyor. Normal ve mutant doğrulamalarında yinelenebilen kontrolün gerçek maliyeti ayrıştırılamadı. Güvenlik kontrolü korundu.

Compose komutlarında otomatik retry yok. Genel sınır 150 sn, rota ve SQL 12 sn, HTTP 6 sn, Jenkins Deploy 10 dk. Uygulama healthcheck 5 sn aralık, 4 sn sınır, 24 deneme, DB 3 sn aralık ve 20 deneme. Geçici rota 75 sn, denetim 2 sn. Bunlar sabit bekleme süreleri değildir.

## Yerel değişiklik ve ölçüm

[İlk aktif rota okuması](../../ai-agent/local_deploy.py) artık 5 sn içinde yanıt gelmezse compose_active_route_timeout ile BLOCKED döner. Yavaş fakat sağlıklı motor da bu sınırı aşabilir. Aktivasyon, geri alma, yedek ve sağlık süreleri aynı. #78–79 zaten hızlı hata verdiğinden bu değişiklik yalnızca asılı kalan sorguyu hızlandırır.

Geçici ZIP ile rollout çağrısında Docker yerine 25 sn uyuyan Python alt süreci kullanıldı. Tek ölçümde önce 12,047 sn, sonra 5,032 sn, ikisinde de tek çağrı. Gerçek build hızlanması ölçülmedi. ai-agent içinde python -B -m unittest test_local_deploy test_deployment test_review_box PASS 22/22. [Mevcut test](../../ai-agent/test_local_deploy.py) genişletildi. Tam paket yeniden koşulmadı. Dağıtım, veri, container, volume ve eşiklere müdahale edilmedi.

## Paralel çalışma planı (uygulanmadı)

1. Unit sonrası iki ayrı Jenkins çalışma dizininde IT ve E2E dallarını dene. #80 ideal üst kazancı 72,42 sn. Docker kapasitesi Windows JVM ve Chrome için boş kaynak garantisi vermiyor. Önce ana makine bellek, CPU ve disk kullanımını ölç.
2. Derleme çıktısını dallara ayrı kopyala. Her dal kendi geçici PostgreSQL kümesini, portunu, kimlik bilgilerini, JVM, target ve Surefire dizinini kullansın. Vite ve tarayıcı profilleri yalnız E2E dalında kalsın. Ortak kayıtları değiştiren seed ve fixture nedeniyle metotlar seri kalsın.
3. Her dal kendi süreçlerini finally ile temizlesin. İki sonuç da toplandıktan sonra ayrı JaCoCo dosyalarını birleştir. Her iki dal başarılı olmadan Gate ve Deploy ilerlemesin. 128 IT, 50 E2E, toplam 738, assertion ve kapsam eşdeğerliğini doğrula. Çakışma veya kararsızlıkta seri düzene dön.
