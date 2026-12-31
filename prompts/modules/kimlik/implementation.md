# Kimlik ve oturum · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

FR-01, NFR-01, BR-01 · [Uygulanan kural](business-rules.md)

Ekran · [BaslangicSayfasi](../../../frontend/src/pages/BaslangicSayfasi.jsx) · [GirisSayfasi](../../../frontend/src/pages/GirisSayfasi.jsx) · [OturumDogrulamaSayfasi](../../../frontend/src/pages/OturumDogrulamaSayfasi.jsx)

HTTP · [KimlikDogrulamaController](../../../backend/src/main/java/com/liftsafe/controller/KimlikDogrulamaController.java) · [OturumCikisController](../../../backend/src/main/java/com/liftsafe/controller/OturumCikisController.java)

Servis bağlantıları · [ErisimDenetimi](../../../backend/src/main/java/com/liftsafe/service/ErisimDenetimi.java) · [KimlikDogrulamaServisi](../../../backend/src/main/java/com/liftsafe/service/KimlikDogrulamaServisi.java)

[PDD-008](../../history/README.md#pdd-008) · [KimlikDogrulamaController](../../../backend/src/main/java/com/liftsafe/controller/KimlikDogrulamaController.java) · [KimlikDogrulamaServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java) · [Sonuçlar](../../traceability.md#kimlik) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- KimlikDogrulamaController · `/api/auth`
- OturumCikisController · Metot eşlemelerine bakın.
