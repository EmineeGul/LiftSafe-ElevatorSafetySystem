# Sistem ayarları ve duyurular · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

Platform politikaları, dosya ve bakım ayarları · [Uygulanan kural](business-rules.md)

Ekran · [SistemAyarlari](../../../frontend/src/components/SistemAyarlari.jsx)

HTTP · [PlatformAyarController](../../../backend/src/main/java/com/liftsafe/controller/PlatformAyarController.java) · [PlatformDuyuruController](../../../backend/src/main/java/com/liftsafe/controller/PlatformDuyuruController.java)

Servis bağlantıları · [PlatformAyarServisi](../../../backend/src/main/java/com/liftsafe/service/PlatformAyarServisi.java)

[PDD-065](../../history/README.md#pdd-065) · [PlatformAyarController](../../../backend/src/main/java/com/liftsafe/controller/PlatformAyarController.java) · [PlatformPolitikaTest](../../../backend/src/test/java/com/liftsafe/unit/service/PlatformPolitikaTest.java) · [Sonuçlar](../../traceability.md#ayarlar) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- PlatformAyarController · `/api/super-admin/sistem-ayarlari`
- PlatformDuyuruController · Metot eşlemelerine bakın.
