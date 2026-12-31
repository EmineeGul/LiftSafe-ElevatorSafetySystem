# Merkezi işlem geçmişi · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

Denetim kaynakları, bütünlük ve rapor · [Uygulanan kural](business-rules.md)

Ekran · [IslemGecmisi](../../../frontend/src/pages/IslemGecmisi.jsx)

HTTP · [MerkeziDenetimController](../../../backend/src/main/java/com/liftsafe/controller/MerkeziDenetimController.java)

Servis bağlantıları · [ArizaAktarimi](../../../backend/src/main/java/com/liftsafe/service/ArizaAktarimi.java) · [MerkeziDenetimServisi](../../../backend/src/main/java/com/liftsafe/service/MerkeziDenetimServisi.java)

[PDD-066](../../history/README.md#pdd-066) · [MerkeziDenetimController](../../../backend/src/main/java/com/liftsafe/controller/MerkeziDenetimController.java) · [MerkeziDenetimTest](../../../backend/src/test/java/com/liftsafe/unit/service/MerkeziDenetimTest.java) · [Sonuçlar](../../traceability.md#gecmis) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- MerkeziDenetimController · `/api/super-admin/islem-gecmisi`
