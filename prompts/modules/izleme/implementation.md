# Sistem izleme · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

Metrikler, veritabanı, CI ve operasyonlar · [Uygulanan kural](business-rules.md)

Ekran · [SistemIzleme](../../../frontend/src/components/SistemIzleme.jsx)

HTTP · [IzlemeDetayController](../../../backend/src/main/java/com/liftsafe/izleme/IzlemeDetayController.java) · [OperasyonController](../../../backend/src/main/java/com/liftsafe/izleme/OperasyonController.java) · [SistemIzlemeController](../../../backend/src/main/java/com/liftsafe/izleme/SistemIzlemeController.java)

Servis bağlantıları · [IslemPolitikasi](../../../backend/src/main/java/com/liftsafe/service/IslemPolitikasi.java) · [PlatformAyarServisi](../../../backend/src/main/java/com/liftsafe/service/PlatformAyarServisi.java)

[PDD-064](../../history/README.md#pdd-064) · [IzlemeDetayController](../../../backend/src/main/java/com/liftsafe/izleme/IzlemeDetayController.java) · [SistemIzlemeTest](../../../backend/src/test/java/com/liftsafe/izleme/SistemIzlemeTest.java) · [Sonuçlar](../../traceability.md#izleme) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- IzlemeDetayController · `/api/super-admin/sistem-izleme`
- OperasyonController · `/api/super-admin/sistem-izleme`
- SistemIzlemeController · `/api/super-admin/sistem-izleme`
