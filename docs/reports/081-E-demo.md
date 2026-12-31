# PDD-081-E · 31.12.2026 · Canlı demo

[İstek](../prompts/081-E-demo.md) · [Sunum adımları](081-B-final.md) · [#76 CI/CD kanıtları](081-D-jenkins.md)

**Canlı #76 green PASS.** Kullanıcı onayıyla Docker Desktop başlatıldı. Docker Engine 29.4.2 mevcut db, green ve frontend konteynerlerini otomatik açtı. Blue kapalı kaldı. Yeni dağıtım, konteyner oluşturma, veri geri yükleme veya birim silme yapılmadı.

| Kontrol | Sonuç |
|---|---|
| 8185 · PID 35912 | / ve /release.json HTTP 200, SHA `14e025bea71de7b2a251b580fc0017ab4b8cf9ff`, oturum isteği 401 Bearer |
| 8501 · PID 48724 | Panel ve /_stcore/health HTTP 200, sağlık yanıtı ok. Başlatıcı 20144 |
| 8080 · PID 8540 | Jenkins /login HTTP 200, hizmet LocalSystem |
| PostgreSQL | Mevcut liftsafe-release_data bağlı, db ve green sağlıklı. Salt okunur kontrol 44 Flyway kaydını, SQL dosya adlarını ve geçmiş özetini doğruladı. Öncesine ait satır dökümü olmadığı için satır bazında karşılaştırma yapılmadı |
| SYSTEM | UAC onayı sonrası geçici LocalSystem görevi Docker Linux borusunda eclipse-temurin:17-jdk-jammy imajını sorguladı, çıkış 0. Görev kaldırıldı. [Salt okunur SQLite özeti](081-E-sqlite.json) #76 run_id ile eşleşti. S1–S5 PASS, quick_check ok, FK ihlali 0 |

## Uyku ve başlangıç

Yerel saatte Docker backend günlüğünde 18.02.37–38 kapanış kayıtları var. Windows System olay 187 winlogon.exe üzerinden uyku isteği, olay 42 saat 18.02.39 Application API, uyanma 18.48.53. İkinci uyku 18.50.29, uyanma 19.24.17. Docker kapanışının ilk tetikleyicisi kesinleşmedi. Dengeli planda boşta uyku AC ve DC için 0 (hiçbir zaman). Docker Desktop AutoStart kapalı. Oturum açılışı ve uykudan dönüş ayrı olaylardır. Ayar değiştirilmedi.

## Doğrulama kapsamı

[Dinamik kontrol](../../deploy/check_74.py) sayısal Jenkins dizinlerini azalan sırada tarar. Tamamlanmış SUCCESS ve confirmed PASS kaydı seçilir. Gate, dağıtım, ZIP özeti, manifest, aktif rota, JAR, Flyway, canlı SHA ve ana sayfa doğrulanır. Uyuşmazlıkta durur. #74–75 arşivleriyle #74 blue, tüm kayıtlarla #76 green seçildi.

[Hazırlık komutu](../../deploy/demo.py) çalışan servislerde iki kez geçti. Kapalı durumdan ilk açılış ayrı yapıldı. Komutun soğuk başlangıç yolu ayrıca denenmedi. Servisler açık bırakıldı. Spring Boot ve Vite geliştirme sunucuları başlatılmadı. 8085 ve 5175 boş.

**CI/CD #76 SUCCESS · Genel proje PARTIAL.** Mevcut 666 Java ve 72 Python testinin sonucu #76 arşivine aittir. Testler ve eşikler değiştirilmedi, yeniden çalıştırılmadı. [376 madde](081-B-matris.md) için 280 doğrulanmış, 50 kısmi, 46 eksik. Yeni build veya Groq çağrısı yapılmadı.
