# PDD-067-F · Gerçek HTTP doğrulaması · PASS

[Prompt](../prompts/067-F-ai-agent.md) · 2026-12-29 · [Çalıştırıcı](../../ai-agent/runner.py) · [Yerel sonuç](../../ai-agent/reports/execution-results.json)

backend/integration.ps1 -AiAgent ile geçici PostgreSQL 17 üzerinde iki şirket, dört başlangıç kullanıcısı ve iki bakım kaydı oluşturuldu. Geçici kaynak kopyası Maven ile çevrimdışı paketlendi. Java ve React uygulaması değiştirilmedi. 625 test yeniden çalıştırılmadı. 78 Surefire dosyasının önceki ve sonraki SHA-256 değerleri eşleşti.

| Kimlik | Kural | HTTP ve ek kanıt | ms | Sonuç |
|---|---|---|---:|---|
| S1 | DR-01 | 201, dönen kullanıcı kimliği, şirket ve teknisyen rolü veritabanıyla eşleşti | 796 | PASS |
| S2 | NFR-01 | Aynı JWT ile 200, süre aşımından sonra 401, kimlik dönmedi | 7110 | PASS |
| S3 | NFR-02 | Teknisyene 403, kullanıcı tablosu değişmedi | 203 | PASS |
| S4 | BR-01 | Aynı hesapla şirket aktifken 200, pasifken 401, token yok | 406 | PASS |
| S5 | NFR-07 | İki yönetici de ilk sayfada yalnız kendi bakımını gördü, iki yanıt da 200 | 250 | PASS |

067-E.1 beklentileri, sabit yerel işlemler ve HTTP için 5 saniye zaman aşımı kullanıldı. Yeni model çağrısı yok. S2 beklemesi istekler arasındadır. Veri hazırlığı ve HTTP doğrulaması 9,140 saniye, izole derleme ile Java yaşam döngüsü dahil 31,823 saniye sürdü. İkinci ölçüm PostgreSQL kurulum ve kapanışını içermez. 21 Python testi geçti.

Spring Boot PID 4408, üst PowerShell PID 26292. Java başlangıcı 1798551326279 Unix ms. Java doğrudan AgentHost.java üzerinden çalıştırıldı, standart giriş kapanınca normal çıkış yaptı. Kapanış sonrası alt süreç sayısı sıfır. PostgreSQL 60803 kapandı ve geçici dizin kaldırıldı. 8085 ve 5175 başlangıçta ve sonda boştu. Vite başlatılmadı.
