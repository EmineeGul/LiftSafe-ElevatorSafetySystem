# Arıza ve müdahale · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

FR-08, AR-01–04 · [Uygulanan kural](business-rules.md)

Ekran · [ArizaDetaySayfasi](../../../frontend/src/pages/ArizaDetaySayfasi.jsx) · [ArizaDuzenlemeSayfasi](../../../frontend/src/pages/ArizaDuzenlemeSayfasi.jsx) · [ArizaMudahaleSayfasi](../../../frontend/src/pages/ArizaMudahaleSayfasi.jsx) · [ArizaYonetimiSayfasi](../../../frontend/src/pages/ArizaYonetimiSayfasi.jsx) · [YeniArizaSayfasi](../../../frontend/src/pages/YeniArizaSayfasi.jsx)

HTTP · [ArizaController](../../../backend/src/main/java/com/liftsafe/controller/ArizaController.java) · [ArizaKayitController](../../../backend/src/main/java/com/liftsafe/controller/ArizaKayitController.java) · [ArizaMudahaleController](../../../backend/src/main/java/com/liftsafe/controller/ArizaMudahaleController.java)

Servis bağlantıları · [ArizaAktarimi](../../../backend/src/main/java/com/liftsafe/service/ArizaAktarimi.java) · [ArizaDosyaServisi](../../../backend/src/main/java/com/liftsafe/service/ArizaDosyaServisi.java) · [ArizaDuzenlemeServisi](../../../backend/src/main/java/com/liftsafe/service/ArizaDuzenlemeServisi.java) · [ArizaKayitServisi](../../../backend/src/main/java/com/liftsafe/service/ArizaKayitServisi.java) · [ArizaMudahaleServisi](../../../backend/src/main/java/com/liftsafe/service/ArizaMudahaleServisi.java) · [ArizaServisi](../../../backend/src/main/java/com/liftsafe/service/ArizaServisi.java)

[PDD-039](../../history/README.md#pdd-039) · [ArizaController](../../../backend/src/main/java/com/liftsafe/controller/ArizaController.java) · [Pdd040ArizaTest](../../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java) · [Sonuçlar](../../traceability.md#ariza) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- ArizaController · `/api/arizalar`
- ArizaKayitController · `/api/arizalar`
- ArizaMudahaleController · `/api/arizalar/{id}/mudahale`
