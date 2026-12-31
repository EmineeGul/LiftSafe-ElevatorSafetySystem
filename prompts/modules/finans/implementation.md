# Finans · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

Alacak, tahsilat, iade ve rapor · [Uygulanan kural](business-rules.md)

Ekran · [FinansIcerigi](../../../frontend/src/components/FinansIcerigi.jsx)

HTTP · [FinansController](../../../backend/src/main/java/com/liftsafe/controller/FinansController.java)

Servis bağlantıları · [ArizaAktarimi](../../../backend/src/main/java/com/liftsafe/service/ArizaAktarimi.java) · [FinansListeServisi](../../../backend/src/main/java/com/liftsafe/service/FinansListeServisi.java) · [FinansRaporServisi](../../../backend/src/main/java/com/liftsafe/service/FinansRaporServisi.java) · [FinansServisi](../../../backend/src/main/java/com/liftsafe/service/FinansServisi.java) · [TahsilatServisi](../../../backend/src/main/java/com/liftsafe/service/TahsilatServisi.java)

[PDD-063](../../history/README.md#pdd-063) · [FinansController](../../../backend/src/main/java/com/liftsafe/controller/FinansController.java) · [FinansTest](../../../backend/src/test/java/com/liftsafe/service/FinansTest.java) · [Sonuçlar](../../traceability.md#finans) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- FinansController · `/api/super-admin/sirketler/finans`
