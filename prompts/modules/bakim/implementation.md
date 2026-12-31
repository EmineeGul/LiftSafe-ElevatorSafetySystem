# Bakım · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

FR-07, FR-15–18, BR-07–08, DR-05–06 · [Uygulanan kural](business-rules.md)

Ekran · [BakimDetaySayfasi](../../../frontend/src/pages/BakimDetaySayfasi.jsx) · [BakimDuzenlemeSayfasi](../../../frontend/src/pages/BakimDuzenlemeSayfasi.jsx) · [BakimGerceklestirmeSayfasi](../../../frontend/src/pages/BakimGerceklestirmeSayfasi.jsx) · [BakimYonetimiSayfasi](../../../frontend/src/pages/BakimYonetimiSayfasi.jsx) · [YeniBakimPlanlamaSayfasi](../../../frontend/src/pages/YeniBakimPlanlamaSayfasi.jsx)

HTTP · [BakimBulguController](../../../backend/src/main/java/com/liftsafe/controller/BakimBulguController.java) · [BakimController](../../../backend/src/main/java/com/liftsafe/controller/BakimController.java) · [BakimKanitController](../../../backend/src/main/java/com/liftsafe/controller/BakimKanitController.java) · [BakimPlanlamaController](../../../backend/src/main/java/com/liftsafe/controller/BakimPlanlamaController.java) · [BakimTamamlamaController](../../../backend/src/main/java/com/liftsafe/controller/BakimTamamlamaController.java) · [BakimTaslakController](../../../backend/src/main/java/com/liftsafe/controller/BakimTaslakController.java)

Servis bağlantıları · [BakimBulguServisi](../../../backend/src/main/java/com/liftsafe/service/BakimBulguServisi.java) · [BakimKanitServisi](../../../backend/src/main/java/com/liftsafe/service/BakimKanitServisi.java) · [BakimPlanlamaServisi](../../../backend/src/main/java/com/liftsafe/service/BakimPlanlamaServisi.java) · [BakimServisi](../../../backend/src/main/java/com/liftsafe/service/BakimServisi.java) · [BakimTamamlamaServisi](../../../backend/src/main/java/com/liftsafe/service/BakimTamamlamaServisi.java) · [BakimTaslakServisi](../../../backend/src/main/java/com/liftsafe/service/BakimTaslakServisi.java)

[PDD-029](../../history/README.md#pdd-029) · [BakimBulguController](../../../backend/src/main/java/com/liftsafe/controller/BakimBulguController.java) · [BakimServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java) · [Sonuçlar](../../traceability.md#bakim) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- BakimBulguController · `/api/bakimlar/{id}/bulgular`
- BakimController · `/api/bakimlar`
- BakimKanitController · `/api/bakimlar/{id}/kanitlar`
- BakimPlanlamaController · `/api/bakimlar`
- BakimTamamlamaController · `/api/bakimlar/{id}`
- BakimTaslakController · `/api/bakimlar/{id}`
