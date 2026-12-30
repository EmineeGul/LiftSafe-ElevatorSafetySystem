PDD-075-B: AGENTS.md ve PDD-075-A denetim sonuçlarını esas al.

1. Jenkins #64: Jenkinsfile 160. satırdaki Declarative Pipeline hatasını gider. if (params.REVIEW_TESTS) kontrolünü uygun script bloğuna al. Jenkinsfile'ın tamamını sözdizimi açısından doğrula.
2. Jenkins #63: PlatformE2E.askidaAudit TimeoutException kök nedenini log, ekran görüntüsü, API ve DOM üzerinden belirle. Gerçek nedeni düzelt; yalnız timeout artırma, assertion zayıflatma veya test atlama yapma.
3. Yalnız başarısız Selenium senaryosunu gerçek Chrome ve izole PostgreSQL ile doğrula. Kararsızlık kontrolü için art arda üç başarılı koşu gerçekleştir.
4. Mevcut 665 uygulama testini, AI Agent, JaCoCo, Quality Gate ve deploy güvenlik kontrollerini koru.
5. PDD, README, rapor, indeks ve izlenebilirliği güncelle. Geçici süreçleri kapat.

Tüm testleri tekrar çalıştırma. Git, Groq, Jenkins build, deploy ve gerçek DB değişikliği yapma. Minimum token kullan. Kök nedenleri ve doğrulama sonuçlarını kısa raporla.
