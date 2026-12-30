# PDD-075-D3 · 30.12.2026 · İki hedef doğrulandı

[İstek](../prompts/075-D3-groq.md) · [Dashboard](../../ai-agent/review/PDD-075-D3/index.html) · [İlk iki çağrı](../../ai-agent/review/PDD-075-D3/usage.jsonl) · [Son çağrı](../../ai-agent/review/PDD-075-D3/repair-retry.json)

## Ret nedenleri

[D2 kaydı](../../ai-agent/review/PDD-075-D2/usage.jsonl) Java gövdesinin tam eşleşme kontrolünü geçmediğini gösteriyor. Şema herhangi bir metne izin veriyordu. Ham çıktı saklanmadığı için hangi sözdizimi, sayı veya son ekin uyuşmadığı belirlenemiyor. Onarımda neden fixture olarak doğru seçildi ancak model change_limit döndürdü. failures.repair yalnız restore_input kabul ediyor. Üretim sınırını değiştirme önerisi bu yüzden uygulanmadı.

## Canlı sonuçlar

Yalnız anonim sentetik veriler gönderildi. openai/gpt-oss-20b ile 3 çağrı, toplam 1084 token. Her çağrı 2500 sınırının altında. Önceki beş senaryo tekrarlanmadı.

| Görev | Token | Sonuç |
|---|---:|---|
| Java | 460 | Son ek, beklenen uzunluk ve tam assertion ayrı doğrulandı. |
| Onarım | 339 | not_exact_restoration. Hangi alanın uyuşmadığı kayıtlı değil. |
| Onarım tekrarı | 285 | Kapalı seçeneklerden fixture, restore_input ve 300 seçildi. |

[Java testinde](../../ai-agent/review/PDD-075-D3/review/ReviewTest.java) modelin assertEquals satırı aynen kullanıldı. Sınıf, test metodu ve clean yardımcı metodu yerel. 256 karakterlik gövde ve altı karakterlik uzantı için 249 karakter korunuyor. Docker JDK 17 üzerinde PASS, sonEk sınırı 6 dahil olmaktan çıkarılınca ASSERTION.

[Onarım](../../ai-agent/review/PDD-075-D3/repairs/ReviewTest.java) için model eylemi ve girdi uzunluğunu seçti. Yerel doğrulayıcı referans özetini ve uygulama dosyasını kontrol edip dört assertion içeren sabit testi oluşturdu. Docker sonuçları sırasıyla 30 karakterle ASSERTION, 300 ile PASS, 255 yerine 355 sınırıyla ASSERTION. Kaynak test değiştirilmedi. REVIEW_ONLY ve Quality Gate BLOCKED korundu. Gate kontrolünün hedefli birim testi geçti.

[Doğrulayıcı](../../ai-agent/verify_anonymous.py) yeni API çağrısı yapmaz. Kalan test container sayısı 0. Docker Desktop ve backend PID 8956, 42752 kapandı. Başlangıçta otomatik açılan dashboard-postgres ile işlem yapılmadı. Spring Boot ve Vite başlatılmadı. Git, Jenkins build ve deploy çalıştırılmadı.
