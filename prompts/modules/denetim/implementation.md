# Güvenlik denetimleri · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

FR-09–10 · [Uygulanan kural](business-rules.md)

Ekran · [DenetimListesi](../../../frontend/src/pages/DenetimListesi.jsx) · [YeniDenetimPlanlamaSayfasi](../../../frontend/src/pages/YeniDenetimPlanlamaSayfasi.jsx)

HTTP · [DenetimController](../../../backend/src/main/java/com/liftsafe/controller/DenetimController.java) · [DenetimPlanlamaController](../../../backend/src/main/java/com/liftsafe/controller/DenetimPlanlamaController.java)

Servis bağlantıları · [ArizaAktarimi](../../../backend/src/main/java/com/liftsafe/service/ArizaAktarimi.java) · [DenetimPlanlamaServisi](../../../backend/src/main/java/com/liftsafe/service/DenetimPlanlamaServisi.java) · [DenetimServisi](../../../backend/src/main/java/com/liftsafe/service/DenetimServisi.java)

[PDD-046](../../history/README.md#pdd-046) · [DenetimController](../../../backend/src/main/java/com/liftsafe/controller/DenetimController.java) · [DenetimServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/DenetimServisiTest.java) · [Sonuçlar](../../traceability.md#denetim) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- DenetimController · `/api/denetimler`
- DenetimPlanlamaController · Metot eşlemelerine bakın.
