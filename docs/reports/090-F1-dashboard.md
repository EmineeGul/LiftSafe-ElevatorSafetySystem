# PDD-090-F1 · Yerel Quality Dashboard

2027-01-01 · [İstek](../prompts/090-F1-dashboard.md) · [Dashboard](../../backend/target/site/quality-dashboard/index.html) · [JaCoCo](../../backend/target/site/jacoco/index.html)

**Chrome doğrulaması** 215/215 başarılı, başarısız 0, atlanan 0. Üç grubun sayıları, iki kapsam sayacı ve eski kayıt uyarısı bulunmadığı yerel HTML üzerinde başsız Chrome ile kontrol edildi.

| Gerçek koşu | XML | Test | JaCoCo oturumu |
|---|---:|---:|---|
| [B2](090-B2-unit.md) | 35 | 125 | unit |
| [C](090-C-integration.md) | 3 | 60 | integration |
| [D FULL A](090-D-selenium.md) | 1 | 17 | selenium |
| [D FULL B](090-D-selenium.md) | 3 | 13 | selenium-b |

[Üretim betiği](../../backend/quality_090f1.py) XML zamanlarını ilgili kaynak ve oturum aralığıyla, exec başlıklarını katman raporlarının oturum kimliği ve başlangıç/bitiş zamanlarıyla karşılaştırdı. 42 XML ayrı dizinde işlendi. Eski iki Selenium XML’i, 29 Aralık tarihli jacoco.exec, FAST ve Jenkins arşivleri kullanılmadı. Güncel kayıtlar yeterliydi, testler yeniden çalıştırılmadı. Entegrasyon koşusunda Maven başarılıydı. Sonraki 118 testi arayan betik kontrolü başarısızdı.

JaCoCo 0.8.13 dört akışı birlikte okuyarak 365 sınıf için birleşik kapsamı hesapladı. **Satır 4111/6281 (%65,45), dal 1963/4684 (%41,91)**. Dashboard tek ondalık gösterir. Birleşik veri backend/target/090f1-full.exec içinde saklandı.

## Yeniden üretme ve açma

Windows PowerShell'de mevcut yerel kayıtlarla çalışır. Maven çevrimdışı kullanılır. target temizlenirse bu koşuların XML, exec, referans XML ve sınıf dosyaları gerekir. Tek başına quality.py eski yerel XML’leri de okuyabilir.

~~~powershell
Set-Location C:\YDG\LiftSafe
python backend\quality_090f1.py
if ($LASTEXITCODE -ne 0) { throw 'Rapor üretilemedi' }
Start-Process 'C:\Program Files\Google\Chrome\Application\chrome.exe' -ArgumentList 'file:///C:/YDG/LiftSafe/backend/target/site/quality-dashboard/index.html'
~~~

## Onaya sunulan alt sınırlar

| Denetim | Mevcut | Öneri |
|---|---|---|
| [FULL](../../ai-agent/ci.py#L182) | 488 / 128 / 50 | 125 / 60 / 30 |
| [FAST](../../ai-agent/ci.py#L164) | 488 / 128 ve planla birebir 15–20 Selenium | 125 / 60 ve aynı seçim kuralı, bugün 18 |
| [Panel üretimi](../../ai-agent/panel/worker.py#L79) | 487 / 128 / 50 | 125 / 60 / 30 |
| [İzolasyon betiği](../../backend/integration.ps1#L97) | 118 | 60 |
| [Python](../../ai-agent/ci.py#L60) | 72 | Ayrı koşuda 80 doğrulandıktan sonra 80 |

Grup bazlı alt sınırlar bir katmandaki eksikliği diğerinin gizlemesini önler. FAST seçimi, başarısız ve atlanan test denetimleri ile kapsam kontrolleri korunmalı. Hiçbir eşik değiştirilmedi. Python bu 215 Java sonucuna dahil değildir. Bu yerel rapor bir Jenkins veya Quality Gate onayı sağlamaz.
