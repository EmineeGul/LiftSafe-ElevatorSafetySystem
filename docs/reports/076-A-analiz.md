# PDD-076-A · [İstek](../prompts/076-A-analiz.md)

Önceki salt okunur analizden özet. Jenkins #68 482,6 sn SUCCESS, #69 405,8 sn Selenium hatası, #70 496,1 sn Gate hatası. #68 ve #70 ortalama 489,4 sn. Selenium 244–253 sn, entegrasyon 98–102 sn, AI 64–67 sn. oturumSuresiDolar 18,66–18,93 sn. Her build 50 Chrome oturumu ve dört Spring/Vite başlangıcı içeriyor. npm ci tek kez, 2–3 sn. #69 ve #70 Maven indirmesi yok. Docker yerel imajı kullanıyor. Tek ajan tahmini 410–445 sn. [Uygulama ve ölçüm](076-B-optimizasyon.md).
