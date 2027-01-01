# PDD-089-A/B · 2027-01-01

[Ortak özgün istek](../prompts/089-AB-pr.md) · [İşletim](../../ai-agent/README.md) · [Testler](../../ai-agent/test_pull_requests.py)

## PDD-089-A

FULL son işleminde Gate geçen yeni öneri için kabul kaydı, dosya özeti, yerel Java kalıbı ve mevcut testler kontrol edilir. Docker’da derlenen ReviewTest sınıfı çakışmayı önlemek için yayın sırasında türe göre adlandırılır. Yeni adla Maven çalıştırılmadı. Sahte DOM özelliğine bağlı Selenium önerisi yalnızca incelemeye gider.

## PDD-089-B

Tek TEST olayı, SQLite olay kaydı, doğrulanmış Docker örneği, değişmemiş DosyaBicimi ve başarılı referans özeti gerekir. Docker hedefli metodu sınar. Yayıncı uzak dosyayı karşılaştırır ve yalnızca 30 karakterlik girdiyi 300’e döndürür. Diğer teşhisler otomatik onarım dışındadır. Gate BLOCKED kalır.

## Doğrulama

ai-agent altında `python -B -m unittest test_pull_requests test_failures test_review test_panel_details test_memory test_deployment test_generator` ile 47 test geçti. Sahte taşıma ile başarı, 403, zaman aşımı, tekrar, aynı revizyon, eski main, değiştirilmiş kanıt ve uygulama hatası kontrol edildi. Panel Python sözdizimi kontrol edildi. Gerçek GitHub, Docker, Groq, Jenkins, panel arayüzü, deploy ve önceki 738 test yeniden çalıştırılmadı. Eşikler, paralel Selenium ve dağıtım adımları değiştirilmedi.
