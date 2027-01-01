# PDD-090 — Jenkins #86 Kalıcı Hata Düzeltmesi

Jenkins #86 FULL başarısız.



215 Java testi (125 Unit, 60 Integration, 30 Selenium) ve JaCoCo rapor üretimi PASS.



Sorunlar:

1. `ai-agent/test_failures.py:118` — `test_application_change_blocks_repair`: KeyError 'repair'.
2. `ai-agent/test_failures.py:124` — `test_review_never_flips_gate`: check çağrısı 1 yerine 0.
3. Quality Gate: BLOCKED: coverage regression.

Görevler:

- İki Python hatasının kök nedenini bul ve düzelt. Testleri silme veya doğrulamaları zayıflatma.
- Bilinçli test sadeleştirmesi sonrası eski coverage baseline, test sayısı ve eksik test eşiklerini tüm CI/CD dosyalarında denetle.
- Gerçek JaCoCo ölçümlerine dayalı, yalnızca bu kontrollü geçişe özel yeni baseline mekanizması hazırla. Sonraki regresyon korumasını muhafaza et.
- AI Agent gereksinim matrisi 91 verified, 71 partial, 214 missing sonuçlarını incele. Gerçek eksiklerle eski test referanslarını ayır.
- Jenkinsfile, PowerShell, Python, Maven, FAST/FULL, Quality Gate ve Deploy kontrollerini birlikte incele. Başka eski eşik kalmasın.
- 80 Python testini ve 215 Java testini doğrula.
- Başarısız test, kapsam regresyonu veya AI Agent hatasında deploy engeli korunsun.
- Yerel CI kontrollerini mümkün olduğunca eksiksiz çalıştır.

Sahte PASS, test silme, kapsam manipülasyonu ve güvenlik kontrolü kaldırma yasak.



Git commit/push, canlı Jenkins tetikleme ve deploy yapma. Gereksiz refactoring yapma.



README, PDD ve kısa doğrulama raporunu güncelle. Sonuçları PASS/FAIL/BLOCKED olarak bildir. Minimum token kullan.
