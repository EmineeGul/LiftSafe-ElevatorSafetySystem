# Selenium

[PDD-088-C](../../docs/reports/088-C-jenkins.md) · FAST 9+9 · FULL 20+30 · [Seçim](../../ai-agent/selenium.json)

[PDD-057](../history/README.md#pdd-057) · C2–C4 senaryolarını ad ve numarayla eşleştir. Toplam geçişten bireysel sonuç çıkarma.

Uygulama · [SirketAdminLayout](../../frontend/src/layouts/SirketAdminLayout.jsx) · [SuperAdminLayout](../../frontend/src/layouts/SuperAdminLayout.jsx)

Test ve kontrol kaynakları · [GirisE2E](../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java) · [BakimArizaE2E](../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java) · [DenetimKullaniciE2E](../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java) · [PlatformE2E](../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java)

[Dizin](../README.md) · [PDD-081](../history/README.md#pdd-081) · [Gereksinim ve test eşlemeleri](../traceability.md) · [#76 test raporu](../../docs/reports/081-B-final.md) · [#75 kanıtları](../../docs/reports/081-B-matris.md)

[PDD-085](../../docs/reports/085-p0-denetimi.md) · PARTIAL · 325 doğrulanmış, 42 kısmi, 6 eksik. 3 tablo başlığı hariç.

## PDD-084 · XML eşlemesi

[Kararlar](../084-inceleme.md#r55) · [Kaynak tablo](../../docs/testing/04-gereksinim-test-izlenebilirligi.md#pdd-057-c2)

| PDD | No | Sınıf ve #77 arşiv çıktısı |
|---|---|---|
| [C2](../../docs/reports/057-C2-selenium.md) | 21–30 | [BakimArizaE2E](http://127.0.0.1:8080/job/LiftSafe-CI-CD/77/artifact/backend/target/surefire-reports/TEST-com.liftsafe.e2e.BakimArizaE2E.xml) |
| [C3](../../docs/reports/057-C3-selenium.md) | 31–40 | [DenetimKullaniciE2E](http://127.0.0.1:8080/job/LiftSafe-CI-CD/77/artifact/backend/target/surefire-reports/TEST-com.liftsafe.e2e.DenetimKullaniciE2E.xml) |
| [C4](../../docs/reports/057-C4-selenium.md) | 41–50 | [PlatformE2E](http://127.0.0.1:8080/job/LiftSafe-CI-CD/77/artifact/backend/target/surefire-reports/TEST-com.liftsafe.e2e.PlatformE2E.xml) |

No satırlarını dışarıda bırakın. Numarayı kaynak tablodaki yöntemle, yöntemi XML içindeki sınıf ve testcase adıyla eşleştirin. C2 ve C4 özgün yerel XML bağlantıları MISSING. Sonraki koşular ayrı kanıttır.
