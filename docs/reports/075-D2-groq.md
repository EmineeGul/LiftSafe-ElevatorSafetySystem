# PDD-075-D2 · 30.12.2026 · BLOCKED

[İstek](../prompts/075-D2-groq.md) · [Dashboard](../../ai-agent/review/PDD-075-D2/index.html) · [Çağrı kaydı](../../ai-agent/review/PDD-075-D2/usage.jsonl)

[Anonim doğrulayıcı](../../ai-agent/anonymous_review.py) Groq openai/gpt-oss-20b modeline yalnız sabit anonim test tanımları, sentetik örnekler ve yanıt şemaları gönderdi. Kimlik doğrulama yalnız HTTPS başlığında yapıldı. Proje kaynakları, gerçek kayıtlar ve günlükler modele aktarılmadı.

| Canlı çağrı | Token | Sonuç |
|---|---:|---|
| Risk seçimi | 766 | B, C, E, A, D. İlk üç kritik alan ve zorunlu A dahil. |
| Java üretimi | 669 | BLOCKED · statement_rejected |
| Hata analizi | 264 | Girdi hatası doğru. Önerilen sınır değişikliği reddedildi. |
| Toplam | 1699 | 3/3 çağrı, bilinmeyen kullanım yok |

[Senaryolar](../../ai-agent/review/PDD-075-D2/scenarios.json) yerelde NFR-01, NFR-02, NFR-07, DR-01 ve BR-01 ile eşlendi. generator.review ve runner.validate_batch geçti. HTTP çalıştırması yapılmadı.

Java yanıtı tam eşleşme denetiminden geçmedi. Ham yanıt tutulmadığından hangi bölümün uyuşmadığı bilinmiyor. Kod çalıştırılmadı, mutasyon kanıtı yok. Önceki yerel başarılar bu çalışmaya taşınmadı.

Sentetik hatada 300 karakterlik girdi 30 karaktere düşmüştü. Model fixture nedenini buldu ancak change_limit önerdi. failures.repair kontrolünde çalıştırıcı çağrılmadı. Güvenli seçenek girdiyi eski haline döndürmektir. Uygulama değiştirilmedi.

Çağrı bütçesi dolduğu için tekrar yapılmadı. Docker, Spring Boot ve Vite başlatılmadı. Geçici container oluşmadı. Git, Jenkins build ve deploy çalıştırılmadı.
